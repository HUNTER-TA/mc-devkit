package dev.mcdevkit.common.update;

import dev.mcdevkit.common.version.SemVer;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Zero-dependency, on-demand GitHub Releases update checker.
 * Designed for startup or manual admin checks (no background polling).
 */
public final class GitHubUpdateChecker {

    private static final String DEFAULT_API_BASE = "https://api.github.com";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(8);
    private static final int MAX_REDIRECTS = 3;

    private static final Pattern TAG_NAME_PATTERN = Pattern.compile("\"tag_name\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern HTML_URL_PATTERN = Pattern.compile("\"html_url\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    private final String repository;
    private final String currentVersionRaw;
    private final String apiBaseUrl;
    private final String bearerToken;
    private final Duration timeout;
    private final HttpClient httpClient;

    public GitHubUpdateChecker(String repository, String currentVersion) {
        this(repository, currentVersion, DEFAULT_API_BASE, null, DEFAULT_TIMEOUT);
    }

    public GitHubUpdateChecker(
            String repository,
            String currentVersion,
            String apiBaseUrl,
            String bearerToken,
            Duration timeout
    ) {
        this.repository = Objects.requireNonNull(repository, "repository").trim();
        if (!this.repository.contains("/")) {
            throw new IllegalArgumentException("repository must be in 'owner/repo' format.");
        }
        this.currentVersionRaw = Objects.requireNonNull(currentVersion, "currentVersion").trim();
        this.apiBaseUrl = stripTrailingSlash(Objects.requireNonNull(apiBaseUrl, "apiBaseUrl"));
        this.bearerToken = (bearerToken == null || bearerToken.isBlank()) ? null : bearerToken.trim();
        this.timeout = Objects.requireNonNull(timeout, "timeout");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    /**
     * Checks GitHub Releases asynchronously on the common pool.
     */
    public CompletableFuture<Optional<UpdateCheckResult>> checkAsync() {
        return checkAsync(ForkJoinPool.commonPool());
    }

    /**
     * Checks GitHub Releases asynchronously on the supplied executor.
     */
    public CompletableFuture<Optional<UpdateCheckResult>> checkAsync(Executor executor) {
        Objects.requireNonNull(executor, "executor");
        return CompletableFuture.supplyAsync(this::checkBlocking, executor);
    }

    /**
     * Executes a single on-demand HTTP request to check for a newer release.
     */
    public Optional<UpdateCheckResult> checkBlocking() {
        Optional<SemVer> currentOpt = SemVer.parse(currentVersionRaw);
        if (currentOpt.isEmpty()) {
            return Optional.empty();
        }
        SemVer current = currentOpt.get();

        URI initialUri = URI.create(apiBaseUrl + "/repos/" + repository + "/releases/latest");
        try {
            HttpResponse<String> response = sendWithSafeRedirects(initialUri);
            if (response == null || response.statusCode() != 200) {
                return Optional.empty();
            }
            String body = response.body();
            if (body == null || body.isBlank()) {
                return Optional.empty();
            }

            Optional<String> tagOpt = extractJsonString(body, TAG_NAME_PATTERN);
            if (tagOpt.isEmpty()) {
                return Optional.empty();
            }
            String tagName = tagOpt.get();
            Optional<SemVer> latestOpt = SemVer.parse(tagName);
            if (latestOpt.isEmpty()) {
                return Optional.empty();
            }
            SemVer latest = latestOpt.get();
            String releaseUrl = extractJsonString(body, HTML_URL_PATTERN)
                    .orElse("https://github.com/" + repository + "/releases/tag/" + tagName);

            return Optional.of(new UpdateCheckResult(
                    current,
                    latest,
                    latest.isNewerThan(current),
                    tagName,
                    releaseUrl
            ));
        } catch (IOException ex) {
            return Optional.empty();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    private HttpResponse<String> sendWithSafeRedirects(URI initialUri) throws IOException, InterruptedException {
        URI currentUri = initialUri;
        String initialHost = initialUri.getHost();

        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder(currentUri)
                    .GET()
                    .timeout(timeout)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "mc-devkit-common-update-checker");

            // Never send Authorization header to a different host after redirect.
            if (bearerToken != null && initialHost != null && initialHost.equalsIgnoreCase(currentUri.getHost())) {
                reqBuilder.header("Authorization", "Bearer " + bearerToken);
            }

            HttpResponse<String> response = httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                Optional<String> location = response.headers().firstValue("Location");
                if (location.isEmpty()) {
                    return response;
                }
                currentUri = currentUri.resolve(location.get());
                continue;
            }
            return response;
        }
        return null;
    }

    private static Optional<String> extractJsonString(String json, Pattern pattern) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(unescapeJson(matcher.group(1)));
    }

    private static String unescapeJson(String value) {
        return value
                .replace("\\/", "/")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    private static String stripTrailingSlash(String url) {
        String trimmed = url.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
