package io.testomat.junit5.api;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestomatApiClient {
    private static final Logger logger = LoggerFactory.getLogger(TestomatApiClient.class);
    private static final String BASE_URL = "https://app.testomat.io/api/reporter";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);
    
    private final String apiKey;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public TestomatApiClient(String apiKey) {
        this.apiKey = apiKey;
        this.objectMapper = new ObjectMapper();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    public String createTestRun(String runTitle) throws TestomatApiException {
        try {
            String url = buildUrl(BASE_URL, Map.of("api_key", apiKey));
            Map<String, String> body = Map.of("title", runTitle != null ? runTitle : "Test Run");
            String jsonBody = objectMapper.writeValueAsString(body);
            
            logger.info("Creating test run: {}", runTitle);
            HttpResponse<String> response = sendRequest(url, "POST", jsonBody);
            
            if (isSuccess(response.statusCode())) {
                @SuppressWarnings("unchecked")
                Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);
                String uid = (String) responseMap.get("uid");
                logger.info("Test run created successfully with UID: {}", uid);
                return uid;
            } else {
                throw new TestomatApiException(
                    String.format("Failed to create test run. Status: %d, Response: %s", 
                        response.statusCode(), response.body())
                );
            }
        } catch (IOException | InterruptedException e) {
            handleException(e, "Error creating test run");
            throw new TestomatApiException("Error creating test run: " + e.getMessage(), e);
        }
    }

    public void reportTest(String runUid, TestData testData) throws TestomatApiException {
        try {
            String url = buildUrl(BASE_URL + "/" + runUid + "/testrun", Map.of("api_key", apiKey));
            
            @SuppressWarnings("unchecked")
            Map<String, Object> body = objectMapper.convertValue(testData, Map.class);
            body.put("create", true);
            String jsonBody = objectMapper.writeValueAsString(body);
            
            logger.info("Reporting test: {} with status: {}", testData.title(), testData.status());
            HttpResponse<String> response = sendRequest(url, "POST", jsonBody);
            
            if (isSuccess(response.statusCode())) {
                logger.debug("Test reported successfully");
            } else {
                logger.warn("Failed to report test. Status: {}, Response: {}", response.statusCode(), response.body());
            }
        } catch (IOException | InterruptedException e) {
            logger.warn("Error reporting test result", e);
            handleException(e, "Error reporting test result");
        }
    }

    public void finishTestRun(String runUid, double duration) throws TestomatApiException {
        try {
            String url = buildUrl(BASE_URL + "/" + runUid, Map.of("api_key", apiKey));
            Map<String, Object> body = Map.of("status_event", "finish", "duration", duration);
            String jsonBody = objectMapper.writeValueAsString(body);

            logger.info("Finishing test run: {}", runUid);
            HttpResponse<String> response = sendRequest(url, "PUT", jsonBody);

            if (isSuccess(response.statusCode())) {
                logger.info("Test run finished successfully");
            } else {
                throw new TestomatApiException(
                    String.format("Failed to finish test run. Status: %d, Response: %s", 
                        response.statusCode(), response.body())
                );
            }
        } catch (IOException | InterruptedException e) {
            handleException(e, "Error finishing test run");
            throw new TestomatApiException("Error finishing test run: " + e.getMessage(), e);
        }
    }

    public void close() {
    }

    private String buildUrl(String baseUrl, Map<String, String> params) {
        StringBuilder url = new StringBuilder(baseUrl);
        if (!params.isEmpty()) {
            url.append("?");
            params.forEach((key, value) -> {
                if (url.length() > baseUrl.length() + 1) {
                    url.append("&");
                }
                url.append(URLEncoder.encode(key, StandardCharsets.UTF_8))
                   .append("=")
                   .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
            });
        }
        return url.toString();
    }

    private HttpResponse<String> sendRequest(String url, String method, String jsonBody)
            throws IOException, InterruptedException {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(URI.create(url))
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/json");

        HttpRequest request;
        if ("PUT".equals(method)) {
            request = requestBuilder.PUT(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
        } else {
            request = requestBuilder.POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
        }

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private boolean isSuccess(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }

    private void handleException(Exception e, String message) {
        logger.error(message, e);
        if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
