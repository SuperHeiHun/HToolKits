package com.heihun.toolkits.integration;

/** Probe result supplied by a version-specific adapter. */
public final class ProbeResult {
    private final IntegrationState state;
    private final String version;
    private final String message;

    private ProbeResult(IntegrationState state, String version, String message) {
        this.state = state;
        this.version = version == null ? "" : version;
        this.message = message == null ? "" : message;
    }

    public static ProbeResult available(String version) { return new ProbeResult(IntegrationState.AVAILABLE, version, "Available"); }
    public static ProbeResult absent(String message) { return new ProbeResult(IntegrationState.ABSENT, "", message); }
    public static ProbeResult incompatible(String version, String message) { return new ProbeResult(IntegrationState.INCOMPATIBLE, version, message); }

    public IntegrationState state() { return state; }
    public String version() { return version; }
    public String message() { return message; }
}
