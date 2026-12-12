package com.heihun.toolkits.module;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small numeric semantic-version value used for internal module dependencies. */
public final class ModuleVersion implements Comparable<ModuleVersion> {
    private static final Pattern FORMAT = Pattern.compile("(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)(?:-([0-9A-Za-z.-]+))?");
    private final int major;
    private final int minor;
    private final int patch;
    private final String qualifier;

    private ModuleVersion(int major, int minor, int patch, String qualifier) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.qualifier = qualifier;
    }

    public static ModuleVersion parse(String value) {
        if (value == null) throw new IllegalArgumentException("Module version is required");
        Matcher matcher = FORMAT.matcher(value);
        if (!matcher.matches()) throw new IllegalArgumentException("Module version must be major.minor.patch: " + value);
        try {
            return new ModuleVersion(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)), matcher.group(4));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Module version component is too large: " + value, error);
        }
    }

    @Override public int compareTo(ModuleVersion other) {
        if (other == null) throw new IllegalArgumentException("Compared module version is required");
        int comparison = Integer.compare(major, other.major);
        if (comparison != 0) return comparison;
        comparison = Integer.compare(minor, other.minor);
        if (comparison != 0) return comparison;
        comparison = Integer.compare(patch, other.patch);
        if (comparison != 0) return comparison;
        if (qualifier == null) return other.qualifier == null ? 0 : 1;
        if (other.qualifier == null) return -1;
        return qualifier.compareTo(other.qualifier);
    }

    @Override public String toString() {
        return major + "." + minor + "." + patch + (qualifier == null ? "" : "-" + qualifier);
    }
}
