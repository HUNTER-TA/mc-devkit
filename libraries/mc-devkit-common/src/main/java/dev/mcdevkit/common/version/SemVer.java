package dev.mcdevkit.common.version;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Immutable Semantic Versioning representation with parsing and ordering support.
 */
public record SemVer(int major, int minor, int patch, String preRelease) implements Comparable<SemVer> {

    private static final Pattern PATTERN = Pattern.compile(
            "^[vV]?(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:-([0-9A-Za-z.-]+))?(?:\\+[0-9A-Za-z.-]+)?$"
    );

    public SemVer {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException("Version numbers must be non-negative.");
        }
        preRelease = (preRelease == null || preRelease.isBlank()) ? "" : preRelease.trim();
    }

    public static Optional<SemVer> parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        Matcher matcher = PATTERN.matcher(raw.trim());
        if (!matcher.matches()) {
            return Optional.empty();
        }
        try {
            int major = Integer.parseInt(matcher.group(1));
            int minor = Integer.parseInt(matcher.group(2));
            int patch = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;
            String pre = matcher.group(4) != null ? matcher.group(4) : "";
            return Optional.of(new SemVer(major, minor, patch, pre));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    public boolean isPreRelease() {
        return !preRelease.isEmpty();
    }

    public boolean isNewerThan(SemVer other) {
        Objects.requireNonNull(other, "other");
        return this.compareTo(other) > 0;
    }

    @Override
    public int compareTo(SemVer other) {
        Objects.requireNonNull(other, "other");
        int cmp = Integer.compare(this.major, other.major);
        if (cmp != 0) {
            return cmp;
        }
        cmp = Integer.compare(this.minor, other.minor);
        if (cmp != 0) {
            return cmp;
        }
        cmp = Integer.compare(this.patch, other.patch);
        if (cmp != 0) {
            return cmp;
        }
        if (this.preRelease.isEmpty() && other.preRelease.isEmpty()) {
            return 0;
        }
        if (this.preRelease.isEmpty()) {
            return 1; // Stable release is newer than pre-release of the same version.
        }
        if (other.preRelease.isEmpty()) {
            return -1;
        }
        return comparePreRelease(this.preRelease, other.preRelease);
    }

    private static int comparePreRelease(String left, String right) {
        String[] leftParts = left.split("\\.");
        String[] rightParts = right.split("\\.");
        int len = Math.min(leftParts.length, rightParts.length);
        for (int i = 0; i < len; i++) {
            String lp = leftParts[i];
            String rp = rightParts[i];
            if (lp.equals(rp)) {
                continue;
            }
            boolean lNum = isNumeric(lp);
            boolean rNum = isNumeric(rp);
            if (lNum && rNum) {
                int numCmp = Long.compare(Long.parseLong(lp), Long.parseLong(rp));
                if (numCmp != 0) {
                    return numCmp;
                }
            } else if (lNum) {
                return -1; // Numeric identifiers have lower precedence than non-numeric.
            } else if (rNum) {
                return 1;
            } else {
                int strCmp = lp.compareTo(rp);
                if (strCmp != 0) {
                    return strCmp;
                }
            }
        }
        return Integer.compare(leftParts.length, rightParts.length);
    }

    private static boolean isNumeric(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        String base = major + "." + minor + "." + patch;
        return preRelease.isEmpty() ? base : base + "-" + preRelease;
    }
}
