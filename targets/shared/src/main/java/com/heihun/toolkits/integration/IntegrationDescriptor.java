package com.heihun.toolkits.integration;

import java.util.regex.Pattern;

/** Immutable optional-integration identity; it contains no loader or third-party types. */
public final class IntegrationDescriptor {
    private static final Pattern ID = Pattern.compile("htk:[a-z0-9][a-z0-9_.-]*");
    private final String id;
    private final String name;
    private final String optionalModId;
    private final IntegrationSide side;
    private final IntegrationVersionRange versionRange;

    public IntegrationDescriptor(String id, String name, String optionalModId, IntegrationSide side) {
        this(id, name, optionalModId, side, "[0,)");
    }

    public IntegrationDescriptor(String id, String name, String optionalModId, IntegrationSide side, String versionRange) {
        if (id == null || !ID.matcher(id).matches()) throw new IllegalArgumentException("Invalid integration ID: " + id);
        if (name == null || name.trim().isEmpty() || optionalModId == null || optionalModId.trim().isEmpty()
                || side == null || versionRange == null)
            throw new IllegalArgumentException("Integration identity and side are required");
        this.id = id;
        this.name = name.trim();
        this.optionalModId = optionalModId.trim();
        this.side = side;
        this.versionRange = IntegrationVersionRange.parse(versionRange);
    }

    public String id() { return id; }
    public String name() { return name; }
    public String optionalModId() { return optionalModId; }
    public IntegrationSide side() { return side; }
    public IntegrationVersionRange versionRange() { return versionRange; }
}
