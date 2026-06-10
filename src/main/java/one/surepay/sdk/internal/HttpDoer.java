package one.surepay.sdk.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import one.surepay.sdk.SurePayException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public final class HttpDoer {

    public static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final String apiKey;
    private final String apiSecret;
    private final String baseUrl;
    private final int maxRetries;
    private final HttpClient httpClient;

    public HttpDoer(String apiKey, String apiSecret, String baseUrl, int maxRetries, Duration timeout) {
        this.apiKey = apiKey;
        this.apiSecret = apiSecret != null ? apiSecret : "";
        this.baseUrl = baseUrl;
        this.maxRetries = maxRetries;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
    }

    public <T> T execute(String method, String path, Object body, TypeReference<T> responseType) throws SurePayException {
        return attempt(method, path, body, responseType, null, 0);
    }

    public <T> T execute(String method, String path, Object body, TypeReference<T> responseType, String idempotencyKey) throws SurePayException {
        return attempt(method, path, body, responseType, idempotencyKey, 0);
    }

    private <T> T attempt(String method, String path, Object body, TypeReference<T> responseType, String idempotencyKey, int n) throws SurePayException {
        try {
            byte[] bodyBytes = body != null ? MAPPER.writeValueAsBytes(body) : new byte[0];

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .header("X-API-Key", apiKey)
                    .header("Accept", "application/json");

            if (body != null) {
                builder.header("Content-Type", "application/json")
                       .method(method, HttpRequest.BodyPublishers.ofByteArray(bodyBytes));
            } else {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            }

            if (!apiSecret.isEmpty()) {
                URI uri = URI.create(baseUrl + path);
                Signer.SignResult signed = Signer.sign(apiSecret, method, uri.getPath(), bodyBytes);
                builder.header("X-Signature", signed.signature());
                builder.header("X-Timestamp", signed.timestamp());
            }

            if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
                builder.header("Idempotency-Key", idempotencyKey);
            }

            HttpResponse<byte[]> resp = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
            int status = resp.statusCode();
            byte[] respBody = resp.body();

            if (status >= 500 && n < maxRetries) {
                sleepBackoff(n);
                return attempt(method, path, body, responseType, idempotencyKey, n + 1);
            }
            if (status >= 400) {
                throw parseError(status, respBody);
            }
            return unwrapData(respBody, responseType);

        } catch (SurePayException e) {
            throw e;
        } catch (IOException e) {
            if (n < maxRetries) {
                sleepBackoff(n);
                return attempt(method, path, body, responseType, idempotencyKey, n + 1);
            }
            throw new SurePayException(0, "network_error", e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SurePayException(0, "interrupted", "request interrupted");
        }
    }

    private static <T> T unwrapData(byte[] respBody, TypeReference<T> responseType) throws SurePayException {
        if (responseType == null) return null;
        try {
            Map<String, Object> envelope = MAPPER.readValue(respBody, new TypeReference<>() {});
            Object data = envelope.get("data");
            if (data == null) return null;
            return MAPPER.readValue(MAPPER.writeValueAsBytes(data), responseType);
        } catch (IOException e) {
            throw new SurePayException(0, "parse_error", "failed to parse response: " + e.getMessage());
        }
    }

    private static SurePayException parseError(int status, byte[] body) {
        try {
            Map<String, String> err = MAPPER.readValue(body, new TypeReference<>() {});
            return new SurePayException(status,
                    err.getOrDefault("code", "unknown"),
                    err.getOrDefault("message", "Unknown error"));
        } catch (IOException e) {
            return new SurePayException(status, "unknown", new String(body, StandardCharsets.UTF_8));
        }
    }

    private static void sleepBackoff(int n) {
        try {
            Thread.sleep(Math.min(500L * (1L << n), 30_000L));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
