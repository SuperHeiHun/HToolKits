package com.heihun.toolkits.compat.xaero;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Called only by client GUI hooks; reflection failures disable this integration, not the map or the mod. */
public final class XaeroMapClicks {
    private static final XaeroMapClicks INSTANCE = new XaeroMapClicks();
    private static final Logger LOGGER = Logger.getLogger("HToolKits.Xaero");
    private final DoubleClickTracker clicks = new DoubleClickTracker();
    private BooleanSupplier integrationAvailable;
    private BooleanSupplier safeMode;
    private BooleanSupplier nativeSafetyRequired;
    private Runnable failureSound;
    private final ClassValue<Access> access = new ClassValue<Access>() {
        @Override protected Access computeValue(Class<?> type) {
            Access result = new Access();
            try { result.bridge = new XaeroMapAccess(type); }
            catch (ReflectiveOperationException | RuntimeException | LinkageError error) { warn(error); }
            return result;
        }
    };

    XaeroMapClicks() { this(() -> true, () -> true, () -> true, () -> { }); }

    XaeroMapClicks(BooleanSupplier safeMode, BooleanSupplier nativeSafetyRequired, Runnable failureSound) {
        this(() -> true, safeMode, nativeSafetyRequired, failureSound);
    }

    XaeroMapClicks(BooleanSupplier integrationAvailable, BooleanSupplier safeMode,
                   BooleanSupplier nativeSafetyRequired, Runnable failureSound) {
        this.integrationAvailable = Objects.requireNonNull(integrationAvailable);
        this.safeMode = Objects.requireNonNull(safeMode);
        this.nativeSafetyRequired = Objects.requireNonNull(nativeSafetyRequired);
        this.failureSound = Objects.requireNonNull(failureSound);
    }

    /** Installed only by the client. The shared Java 8 bridge never links game or sound classes. */
    public static void configure(BooleanSupplier safeMode, BooleanSupplier nativeSafetyRequired, Runnable failureSound) {
        configure(() -> true, safeMode, nativeSafetyRequired, failureSound);
    }

    public static void configure(BooleanSupplier integrationAvailable, BooleanSupplier safeMode,
                                 BooleanSupplier nativeSafetyRequired, Runnable failureSound) {
        INSTANCE.integrationAvailable = Objects.requireNonNull(integrationAvailable);
        INSTANCE.safeMode = Objects.requireNonNull(safeMode);
        INSTANCE.nativeSafetyRequired = Objects.requireNonNull(nativeSafetyRequired);
        INSTANCE.failureSound = Objects.requireNonNull(failureSound);
        INSTANCE.clicks.reset();
    }

    public static void mapClicked(Object screen, int button, int mouseX, int mouseY) {
        INSTANCE.click(screen, button, mouseX, mouseY, System.nanoTime());
    }

    public static void screenChanged(Object screen) { INSTANCE.clicks.screenChanged(screen); }

    boolean click(Object screen, int button, int mouseX, int mouseY, long now) {
        if (!integrationAvailable.getAsBoolean()) {
            clicks.reset();
            return false;
        }
        if (screen == null || button != 0) {
            clicks.reset();
            return false;
        }
        Access cached = access.get(screen.getClass());
        if (cached.bridge == null) {
            if (clicks.click(screen, screen.getClass(), button, mouseX, mouseY, now)) unavailable();
            return false;
        }
        boolean attempted = false;
        try {
            Object context = cached.bridge.context(screen);
            if (context == null) { clicks.reset(); return false; }
            if (!clicks.click(screen, context, button, mouseX, mouseY, now)) return false;
            attempted = true;
            boolean result = cached.bridge.teleport(screen, safeMode.getAsBoolean(), nativeSafetyRequired.getAsBoolean());
            if (!result) unavailable();
            return result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            cached.bridge = null;
            clicks.reset();
            warn(error);
            if (attempted) unavailable();
            return false;
        }
    }

    private void unavailable() {
        try { failureSound.run(); }
        catch (RuntimeException | LinkageError error) {
            failureSound = () -> { };
            LOGGER.log(Level.WARNING, "Could not play the local map teleport failure sound; teleport controls are unchanged", error);
        }
    }

    private static void warn(Throwable error) {
        LOGGER.log(Level.WARNING, "Xaero World Map double-click teleport disabled for an incompatible map API; native map controls are unchanged", error);
    }

    private static final class Access { private XaeroMapAccess bridge; }
}
