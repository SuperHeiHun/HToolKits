package com.heihun.toolkits.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Deterministic dependency resolution and lifecycle owner for internal modules. */
public final class ModuleManager {
    private final ModuleRuntimeSide runtimeSide;
    private final Logger logger;
    private final Map<Class<?>, Object> services;
    private final Map<String, HtkModule> modules;
    private final Map<String, ModuleStatus> statuses = new LinkedHashMap<String, ModuleStatus>();
    private final List<String> order = new ArrayList<String>();
    private boolean resolved;
    private boolean stopped;

    public ModuleManager(ModuleRegistry registry, ModuleRuntimeSide runtimeSide, Logger logger, Map<Class<?>, Object> services) {
        if (registry == null || runtimeSide == null || logger == null || services == null)
            throw new IllegalArgumentException("Registry, runtime side, logger and services are required");
        this.runtimeSide = runtimeSide;
        this.logger = logger;
        this.services = Collections.unmodifiableMap(new LinkedHashMap<Class<?>, Object>(services));
        this.modules = registry.freezeAndSnapshot();
        for (Map.Entry<String, HtkModule> entry : modules.entrySet()) {
            statuses.put(entry.getKey(), new ModuleStatus(entry.getValue().descriptor()));
        }
    }

    public synchronized void resolve() {
        ensureRunning();
        if (resolved) return;
        for (ModuleStatus status : statuses.values()) {
            if (!applies(status.descriptor.side())) {
                status.state = ModuleState.DISABLED;
                status.message = "Not available on " + runtimeSide;
            }
        }
        validateDependencies();
        propagateDependencyFailures();
        Set<String> visiting = new HashSet<String>();
        Set<String> visited = new HashSet<String>();
        List<String> visitStack = new ArrayList<String>();
        for (String id : modules.keySet()) visit(id, visiting, visited, visitStack);
        propagateDependencyFailures();
        for (int index = order.size() - 1; index >= 0; index--)
            if (statuses.get(order.get(index)).state == ModuleState.FAILED) order.remove(index);
        for (String id : order) {
            ModuleStatus status = statuses.get(id);
            if (status.state == ModuleState.DISCOVERED) status.state = ModuleState.RESOLVED;
        }
        resolved = true;
    }

    private void validateDependencies() {
        for (ModuleStatus status : statuses.values()) {
            if (status.state != ModuleState.DISCOVERED) continue;
            for (ModuleDependency dependency : status.descriptor.dependencies()) {
                ModuleStatus required = statuses.get(dependency.moduleId());
                if (required == null) {
                    if (!dependency.optional()) failResolution(status, "Missing dependency " + dependency.moduleId());
                    continue;
                }
                if (required.state == ModuleState.DISABLED && !dependency.optional()) {
                    failResolution(status, "Dependency is not available on this side: " + dependency.moduleId());
                    break;
                }
                if (required.descriptor.version().compareTo(dependency.minimumVersion()) < 0 && !dependency.optional()) {
                    failResolution(status, "Dependency " + dependency.moduleId() + " requires >= " + dependency.minimumVersion());
                    break;
                }
            }
        }
    }

    private void propagateDependencyFailures() {
        boolean changed;
        do {
            changed = false;
            for (ModuleStatus status : statuses.values()) {
                if (status.state != ModuleState.DISCOVERED) continue;
                for (ModuleDependency dependency : status.descriptor.dependencies()) {
                    if (dependency.optional()) continue;
                    ModuleStatus required = statuses.get(dependency.moduleId());
                    if (required != null && (required.state == ModuleState.FAILED || required.state == ModuleState.DISABLED)) {
                        failResolution(status, "Dependency could not be resolved: " + dependency.moduleId());
                        changed = true;
                        break;
                    }
                }
            }
        } while (changed);
    }

    private void visit(String id, Set<String> visiting, Set<String> visited, List<String> visitStack) {
        ModuleStatus status = statuses.get(id);
        if (status == null || status.state != ModuleState.DISCOVERED || visited.contains(id)) return;
        if (visiting.contains(id)) {
            failCycle(id, visitStack);
            return;
        }
        visiting.add(id);
        visitStack.add(id);
        for (ModuleDependency dependency : status.descriptor.dependencies()) {
            if (dependency.optional()) continue;
            ModuleStatus target = statuses.get(dependency.moduleId());
            if (target != null && target.state == ModuleState.DISCOVERED)
                visit(dependency.moduleId(), visiting, visited, visitStack);
            if (status.state == ModuleState.FAILED) break;
        }
        visitStack.remove(visitStack.size() - 1);
        visiting.remove(id);
        visited.add(id);
        if (status.state == ModuleState.DISCOVERED) order.add(id);
    }

    private void failCycle(String id, List<String> visitStack) {
        int start = visitStack.indexOf(id);
        for (int index = Math.max(0, start); index < visitStack.size(); index++)
            failResolution(statuses.get(visitStack.get(index)), "Dependency cycle includes " + id);
    }

    private void failResolution(ModuleStatus status, String message) {
        if (status == null || status.state == ModuleState.FAILED) return;
        status.state = ModuleState.FAILED;
        status.message = message;
        logger.warning("Module " + status.descriptor.id() + " could not be resolved: " + message);
        if (status.descriptor.failurePolicy() == ModuleFailurePolicy.PROTECTION_CRITICAL)
            throw new ModuleInitializationException(status.descriptor.id(), message, null);
    }

    public synchronized void initialize() {
        resolve();
        ensureRunning();
        for (String id : order) initializeOne(id);
    }

    private void initializeOne(String id) {
        ModuleStatus status = statuses.get(id);
        if (status.state != ModuleState.RESOLVED && status.state != ModuleState.DISABLED) return;
        if (status.state == ModuleState.DISABLED) return;
        for (ModuleDependency dependency : status.descriptor.dependencies()) {
            if (dependency.optional()) continue;
            ModuleStatus required = statuses.get(dependency.moduleId());
            if (required == null || required.state != ModuleState.ENABLED) {
                failInitialization(status, "Required dependency is not enabled: " + dependency.moduleId(), null);
                return;
            }
        }
        status.context = new ModuleContext(status.descriptor, runtimeSide, logger, services);
        status.state = ModuleState.INITIALIZING;
        try {
            modules.get(id).initialize(status.context);
            status.state = ModuleState.ENABLED;
            status.message = "Enabled";
        } catch (Exception error) {
            failInitialization(status, "Initialization failed", error);
        } catch (LinkageError error) {
            failInitialization(status, "Linkage failed during initialization", error);
        }
    }

    private void failInitialization(ModuleStatus status, String message, Throwable error) {
        status.state = ModuleState.FAILED;
        status.message = message;
        status.failure = error;
        cleanup(status);
        if (error == null) logger.warning("Module " + status.descriptor.id() + ": " + message);
        else logger.log(Level.SEVERE, "Module " + status.descriptor.id() + ": " + message, error);
        if (status.descriptor.failurePolicy() == ModuleFailurePolicy.PROTECTION_CRITICAL)
            throw new ModuleInitializationException(status.descriptor.id(), message, error);
    }

    public synchronized void reload() {
        ensureResolvedAndRunning();
        for (String id : order) {
            ModuleStatus status = statuses.get(id);
            if (status.state != ModuleState.ENABLED) continue;
            try {
                modules.get(id).reload(status.context);
            } catch (Exception error) {
                failInitialization(status, "Reload failed", error);
            } catch (LinkageError error) {
                failInitialization(status, "Linkage failed during reload", error);
            }
        }
    }

    public synchronized ModuleActionResult setEnabled(String id, boolean enabled) {
        ensureResolvedAndRunning();
        ModuleStatus status = statuses.get(id);
        if (status == null) throw new IllegalArgumentException("Unknown module ID: " + id);
        if (!applies(status.descriptor.side())) return new ModuleActionResult(false, false, "Module is not available on this side");
        if (status.state == ModuleState.ENABLED && enabled) return new ModuleActionResult(true, false, "Already enabled");
        if (status.state != ModuleState.ENABLED && !enabled) return new ModuleActionResult(true, false, "Already disabled");
        if (status.descriptor.lifecycle() == ModuleLifecycle.STARTUP_ONLY)
            return new ModuleActionResult(false, true, "This module requires a restart");
        if (enabled) {
            for (ModuleDependency dependency : status.descriptor.dependencies()) {
                ModuleStatus required = statuses.get(dependency.moduleId());
                if (!dependency.optional() && (required == null || required.state != ModuleState.ENABLED))
                    return new ModuleActionResult(false, false, "Dependency is not enabled: " + dependency.moduleId());
            }
            status.state = ModuleState.RESOLVED;
            initializeOne(id);
            return new ModuleActionResult(status.state == ModuleState.ENABLED, false, status.message);
        }
        for (ModuleStatus dependent : statuses.values()) {
            if (dependent.state != ModuleState.ENABLED) continue;
            for (ModuleDependency dependency : dependent.descriptor.dependencies()) {
                if (!dependency.optional() && id.equals(dependency.moduleId()))
                    return new ModuleActionResult(false, false, "Required by enabled module: " + dependent.descriptor.id());
            }
        }
        stopOne(status, ModuleState.DISABLED);
        return new ModuleActionResult(status.state == ModuleState.DISABLED, false, status.message);
    }

    public synchronized boolean requiresRestart(String id) {
        ModuleStatus status = statuses.get(id);
        if (status == null) throw new IllegalArgumentException("Unknown module ID: " + id);
        return status.descriptor.lifecycle() == ModuleLifecycle.STARTUP_ONLY;
    }

    public synchronized void shutdown() {
        if (stopped) return;
        if (resolved) {
            for (int index = order.size() - 1; index >= 0; index--) {
                ModuleStatus status = statuses.get(order.get(index));
                if (status.state == ModuleState.ENABLED || status.state == ModuleState.FAILED
                        || status.state == ModuleState.RESOLVED || status.state == ModuleState.INITIALIZING)
                    stopOne(status, ModuleState.STOPPED);
            }
        }
        stopped = true;
    }

    private void stopOne(ModuleStatus status, ModuleState finalState) {
        if (status.context == null) {
            status.state = finalState;
            status.message = finalState == ModuleState.STOPPED ? "Stopped" : "Disabled";
            return;
        }
        Exception failure = null;
        try {
            modules.get(status.descriptor.id()).shutdown(status.context);
        } catch (Exception error) {
            failure = error;
        } finally {
            try {
                status.context.closeResources();
            } catch (Exception error) {
                if (failure == null) failure = error;
                else failure.addSuppressed(error);
            }
            status.context = null;
        }
        if (failure != null) {
            logger.log(Level.WARNING, "Could not fully stop module " + status.descriptor.id(), failure);
            status.failure = failure;
        }
        status.state = finalState;
        String label = finalState == ModuleState.STOPPED ? "Stopped" : "Disabled";
        status.message = failure == null ? label : label + " with cleanup warnings";
    }

    public synchronized ModuleStatus status(String id) {
        ModuleStatus status = statuses.get(id);
        if (status == null) throw new IllegalArgumentException("Unknown module ID: " + id);
        return status.copy();
    }

    public synchronized List<ModuleStatus> statuses() {
        List<ModuleStatus> result = new ArrayList<ModuleStatus>();
        for (ModuleStatus status : statuses.values()) result.add(status.copy());
        return Collections.unmodifiableList(result);
    }

    public synchronized List<String> initializationOrder() {
        return Collections.unmodifiableList(new ArrayList<String>(order));
    }

    private void ensureResolvedAndRunning() {
        ensureRunning();
        if (!resolved) throw new IllegalStateException("Resolve and initialize modules first");
    }

    private void ensureRunning() {
        if (stopped) throw new IllegalStateException("Module manager is stopped");
    }

    private boolean applies(ModuleSide side) {
        return side == ModuleSide.COMMON
                || (side == ModuleSide.CLIENT && runtimeSide == ModuleRuntimeSide.CLIENT)
                || (side == ModuleSide.SERVER && runtimeSide == ModuleRuntimeSide.SERVER);
    }

    private void cleanup(ModuleStatus status) {
        if (status.context == null) return;
        try {
            status.context.closeResources();
        } catch (Exception error) {
            if (status.failure == null) status.failure = error;
            else status.failure.addSuppressed(error);
            logger.log(Level.WARNING, "Could not clean resources for failed module " + status.descriptor.id(), error);
        }
        status.context = null;
    }

    public static final class ModuleStatus {
        private final ModuleDescriptor descriptor;
        private ModuleState state = ModuleState.DISCOVERED;
        private String message = "Discovered";
        private Throwable failure;
        private ModuleContext context;

        private ModuleStatus(ModuleDescriptor descriptor) { this.descriptor = descriptor; }
        private ModuleStatus copy() {
            ModuleStatus result = new ModuleStatus(descriptor);
            result.state = state;
            result.message = message;
            result.failure = failure;
            return result;
        }
        public ModuleDescriptor descriptor() { return descriptor; }
        public ModuleState state() { return state; }
        public String message() { return message; }
        public Throwable failure() { return failure; }
    }

    public static final class ModuleActionResult {
        private final boolean applied;
        private final boolean restartRequired;
        private final String message;
        private ModuleActionResult(boolean applied, boolean restartRequired, String message) {
            this.applied = applied;
            this.restartRequired = restartRequired;
            this.message = message;
        }
        public boolean applied() { return applied; }
        public boolean restartRequired() { return restartRequired; }
        public String message() { return message; }
    }

    public static final class ModuleInitializationException extends RuntimeException {
        public final String moduleId;
        private ModuleInitializationException(String moduleId, String message, Throwable cause) {
            super("Protection-critical module " + moduleId + " could not initialize: " + message, cause);
            this.moduleId = moduleId;
        }
    }
}
