package one.surepay.sdk.webhook;

import one.surepay.sdk.SurePay;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class WebhookVerifierTest {

    private static final String SECRET = "test-webhook-secret";

    private static String sign(String canonical) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void valid_signature_from_body_field() throws Exception {
        String canonical = "{\"amount\":100000,\"event\":\"deposit.success\",\"timestamp\":1700000000}";
        String sig = sign(canonical);
        String body = "{\"event\":\"deposit.success\",\"amount\":100000,\"timestamp\":1700000000,\"signature\":\"" + sig + "\"}";

        SurePay client = SurePay.builder("k", SECRET).build();
        assertTrue(client.webhooks.verify(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void valid_signature_from_explicit_param() throws Exception {
        String canonical = "{\"amount\":100000,\"event\":\"deposit.success\",\"timestamp\":1700000000}";
        String sig = sign(canonical);
        String body = "{\"event\":\"deposit.success\",\"amount\":100000,\"timestamp\":1700000000}";

        SurePay client = SurePay.builder("k", SECRET).build();
        assertTrue(client.webhooks.verify(body.getBytes(StandardCharsets.UTF_8), sig));
    }

    @Test
    void wrong_secret_returns_false() throws Exception {
        String canonical = "{\"amount\":100000,\"event\":\"deposit.success\",\"timestamp\":1700000000}";
        String sig = sign(canonical);
        String body = "{\"event\":\"deposit.success\",\"amount\":100000,\"timestamp\":1700000000,\"signature\":\"" + sig + "\"}";

        SurePay client = SurePay.builder("k", "wrong-secret").build();
        assertFalse(client.webhooks.verify(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void tampered_body_returns_false() throws Exception {
        String canonical = "{\"amount\":100000,\"event\":\"deposit.success\",\"timestamp\":1700000000}";
        String sig = sign(canonical);
        // tamper: change amount
        String body = "{\"event\":\"deposit.success\",\"amount\":999999,\"timestamp\":1700000000,\"signature\":\"" + sig + "\"}";

        SurePay client = SurePay.builder("k", SECRET).build();
        assertFalse(client.webhooks.verify(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void missing_signature_returns_false() {
        String body = "{\"event\":\"deposit.success\",\"amount\":100000}";
        SurePay client = SurePay.builder("k", SECRET).build();
        assertFalse(client.webhooks.verify(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void key_order_invariant() throws Exception {
        // body has fields in different order than canonical, but signature must still verify
        String canonical = "{\"amount\":100000,\"event\":\"deposit.success\",\"timestamp\":1700000000}";
        String sig = sign(canonical);
        // fields deliberately in non-alphabetical order
        String body = "{\"timestamp\":1700000000,\"signature\":\"" + sig + "\",\"event\":\"deposit.success\",\"amount\":100000}";

        SurePay client = SurePay.builder("k", SECRET).build();
        assertTrue(client.webhooks.verify(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void invalid_json_returns_false() {
        SurePay client = SurePay.builder("k", SECRET).build();
        assertFalse(client.webhooks.verify("not json at all".getBytes(StandardCharsets.UTF_8)));
    }
}
