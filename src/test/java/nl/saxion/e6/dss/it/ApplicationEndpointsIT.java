package nl.saxion.e6.dss.it;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Black-box integration test suite executed by Maven Failsafe against a deployed WildFly application.
 * Opt-in via `mvn verify -Pit` (or `-DskipITs=false`).
 */
public class ApplicationEndpointsIT {

    private static final String BASE_URL = System.getProperty("test.server.url", "http://localhost:8080/dss-app");
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .proxy(ProxySelector.of(null))
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private static boolean serverReachable = false;

    @BeforeAll
    static void checkServerAvailability() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/v1/brands"))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            serverReachable = (response.statusCode() == 200);
        } catch (Exception e) {
            serverReachable = false;
        }
    }

    @Test
    @DisplayName("GET /api/v1/brands should return 200 OK and JSON array when server is running")
    void testListBrandsEndpoint() throws IOException, InterruptedException {
        Assumptions.assumeTrue(serverReachable, "WildFly server is not reachable at " + BASE_URL + "; skipping integration test.");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/v1/brands"))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").contains("json"));
        assertNotNull(response.body());
    }

    @Test
    @DisplayName("GET /api/v1/device-types should return 200 OK and JSON array when server is running")
    void testSearchDeviceTypesEndpoint() throws IOException, InterruptedException {
        Assumptions.assumeTrue(serverReachable, "WildFly server is not reachable at " + BASE_URL + "; skipping integration test.");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/v1/device-types"))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").contains("json"));
        assertNotNull(response.body());
    }
}
