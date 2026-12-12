package com.heihun.toolkits.integration;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Numeric release intervals, not a replacement for the Loader's Maven-version dependency resolver. */
public final class IntegrationVersionRange {
    private static final Pattern NUMERIC_PREFIX = Pattern.compile("^(\\d+(?:\\.\\d+)*)(?:[-+].*)?$");
    private final String source;
    private final String minimum;
    private final String maximum;
    private final boolean minimumInclusive;
    private final boolean maximumInclusive;

    private IntegrationVersionRange(String source, String minimum, String maximum,
                                     boolean minimumInclusive, boolean maximumInclusive) {
        this.source = source;
        this.minimum = minimum;
        this.maximum = maximum;
        this.minimumInclusive = minimumInclusive;
        this.maximumInclusive = maximumInclusive;
    }

    public static IntegrationVersionRange parse(String value) {
        if (value == null || value.length() < 3) throw new IllegalArgumentException("Integration version range is required");
        char first = value.charAt(0);
        char last = value.charAt(value.length() - 1);
        if ((first != '[' && first != '(') || (last != ']' && last != ')'))
            throw new IllegalArgumentException("Invalid integration version range: " + value);
        int comma = value.indexOf(',');
        if (comma < 0 || comma != value.lastIndexOf(',')) throw new IllegalArgumentException("Invalid integration version range: " + value);
        String minimum = value.substring(1, comma).trim();
        String maximum = value.substring(comma + 1, value.length() - 1).trim();
        if (minimum.isEmpty() && maximum.isEmpty()) throw new IllegalArgumentException("Unbounded integration range is not useful");
        if (!minimum.isEmpty()) numericParts(minimum);
        if (!maximum.isEmpty()) numericParts(maximum);
        if (minimum.indexOf('-') >= 0 || minimum.indexOf('+') >= 0 || maximum.indexOf('-') >= 0 || maximum.indexOf('+') >= 0)
            throw new IllegalArgumentException("Integration interval bounds must be numeric releases: " + value);
        IntegrationVersionRange range = new IntegrationVersionRange(value, minimum, maximum, first == '[', last == ']');
        if (!minimum.isEmpty() && !maximum.isEmpty()) {
            int compared = compare(minimum, maximum);
            if (compared > 0 || (compared == 0 && !(range.minimumInclusive && range.maximumInclusive)))
                throw new IllegalArgumentException("Empty integration version range: " + value);
        }
        return range;
    }

    public boolean includes(String version) {
        List<Integer> actual = numericParts(version);
        if (!minimum.isEmpty()) {
            int compared = compare(actual, numericParts(minimum));
            if (compared < 0 || (compared == 0 && !minimumInclusive)) return false;
            // A pre-release at the minimum release is not evidence that the supported release API exists.
            if (compared == 0 && isPreRelease(version)) return false;
        }
        if (!maximum.isEmpty()) {
            int compared = compare(actual, numericParts(maximum));
            if (compared > 0 || (compared == 0 && !maximumInclusive)) return false;
        }
        return true;
    }

    public String source() { return source; }

    private static int compare(String left, String right) { return compare(numericParts(left), numericParts(right)); }

    private static int compare(List<Integer> left, List<Integer> right) {
        int length = Math.max(left.size(), right.size());
        for (int index = 0; index < length; index++) {
            int l = index < left.size() ? left.get(index) : 0;
            int r = index < right.size() ? right.get(index) : 0;
            if (l != r) return l < r ? -1 : 1;
        }
        return 0;
    }

    private static List<Integer> numericParts(String version) {
        if (version == null) throw new IllegalArgumentException("Integration version is required");
        Matcher matcher = NUMERIC_PREFIX.matcher(version.trim());
        if (!matcher.matches()) throw new IllegalArgumentException("Integration version must start with numeric components: " + version);
        String[] parts = matcher.group(1).split("\\.");
        List<Integer> result = new ArrayList<Integer>(parts.length);
        try {
            for (String part : parts) result.add(Integer.valueOf(part));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Integration version component is too large: " + version, error);
        }
        return result;
    }

    private static boolean isPreRelease(String version) {
        Matcher matcher = NUMERIC_PREFIX.matcher(version.trim());
        if (!matcher.matches()) return false;
        String suffix = version.trim().substring(matcher.group(1).length());
        return suffix.startsWith("-");
    }
}
