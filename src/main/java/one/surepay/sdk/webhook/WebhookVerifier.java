package one.surepay.sdk.webhook;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import one.surepay.sdk.internal.HttpDoer;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

public final class WebhookVerifier {
    private final String secret;
    private static final ObjectMapper MAPPER = HttpDoer.MAPPER;

    public WebhookVerifier(String secret) { this.secret = secret; }

    /** Verify using signature extracted from the "signature" field inside the body. */
    public boolean verify(byte[] body) {
        return verify(body, null);
    }

    /** Verify using an explicit signature (e.g. from X-Surepay-Signature header). */
    public boolean verify(byte[] body, String sig) {
        try {
            Map<String, Object> payload = MAPPER.readValue(body, new TypeReference<>() {});

            if (sig == null || sig.isEmpty()) {
                sig = (String) payload.get("signature");
            }
            if (sig == null || sig.isEmpty()) return false;

            payload.remove("signature");

            byte[] canonical = marshalSorted(payload);

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String computed = HexFormat.of().formatHex(mac.doFinal(canonical));

            return MessageDigest.isEqual(
                    computed.getBytes(StandardCharsets.UTF_8),
                    sig.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] marshalSorted(Map<String, Object> map) throws Exception {
        List<String> keys = new ArrayList<>(map.keySet());
        Collections.sort(keys);

        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < keys.size(); i++) {
            String k = keys.get(i);
            sb.append(MAPPER.writeValueAsString(k))
              .append(":")
              .append(MAPPER.writeValueAsString(map.get(k)));
            if (i < keys.size() - 1) sb.append(",");
        }
        return sb.append("}").toString().getBytes(StandardCharsets.UTF_8);
    }
}
