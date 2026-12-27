package dev.mcdevkit.common.update;

import dev.mcdevkit.common.version.SemVer;

/**
 * Result of an on-demand GitHub Releases update check.
 */
public record UpdateCheckResult(
        SemVer currentVersion,
        SemVer latestVersion,
        boolean updateAvailable,
        String tagName,
        String releaseUrl
) {
}
