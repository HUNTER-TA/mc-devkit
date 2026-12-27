package dev.mcdevkit.common.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class GitHubUpdateCheckerTest {

    @Test
    void detectsNewerVersionFromLatestReleaseJson() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/repos/example/demo/releases/latest", exchange -> {
            byte[] body = """
                    {
                      "tag_name": "v1.2.0",
                      "html_url": "https://github.com/example/demo/releases/tag/v1.2.0"
                    }
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
            GitHubUpdateChecker checker = new GitHubUpdateChecker(
                    "example/demo",
                    "1.1.0",
                    baseUrl,
                    null,
                    Duration.ofSeconds(5)
            );
            UpdateCheckResult result = checker.checkBlocking().orElseThrow();
            assertTrue(result.updateAvailable());
            assertEquals("v1.2.0", result.tagName());
            assertEquals("1.2.0", result.latestVersion().toString());
            assertEquals("https://github.com/example/demo/releases/tag/v1.2.0", result.releaseUrl());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void doesNotLeakAuthorizationHeaderAcrossHostsOnRedirect() throws IOException {
        AtomicReference<String> receivedAuth = new AtomicReference<>();

        HttpServer targetServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        targetServer.createContext("/redirected", exchange -> {
            receivedAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] body = "{\"tag_name\":\"v1.0.0\",\"html_url\":\"https://example.invalid/r\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        targetServer.start();

        HttpServer initialServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        initialServer.createContext("/repos/example/demo/releases/latest", exchange -> {
            String targetUrl = "http://localhost:" + targetServer.getAddress().getPort() + "/redirected";
            exchange.getResponseHeaders().add("Location", targetUrl);
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });
        initialServer.start();

        try {
            String baseUrl = "http://127.0.0.1:" + initialServer.getAddress().getPort();
            GitHubUpdateChecker checker = new GitHubUpdateChecker(
                    "example/demo",
                    "1.0.0",
                    baseUrl,
                    "secret-token",
                    Duration.ofSeconds(5)
            );
            Optional<UpdateCheckResult> result = checker.checkBlocking();
            assertTrue(result.isPresent());
            assertFalse(result.get().updateAvailable());
            assertNull(receivedAuth.get(), "Authorization header must not be sent to redirected host");
        } finally {
            initialServer.stop(0);
            targetServer.stop(0);
        }
    }

    @Test
    void returnsEmptyOnHttpError() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/repos/example/demo/releases/latest", exchange -> {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.start();
        try {
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
            GitHubUpdateChecker checker = new GitHubUpdateChecker(
                    "example/demo",
                    "1.0.0",
                    baseUrl,
                    null,
                    Duration.ofSeconds(5)
            );
            assertTrue(checker.checkBlocking().isEmpty());
        } finally {
            server.stop(0);
        }
    }
}
