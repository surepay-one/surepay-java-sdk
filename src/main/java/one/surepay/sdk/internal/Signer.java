package one.surepay.sdk.internal;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public final class Signer {
    private Signer() {}

    /**
     * Signs a request using HMAC-SHA256.
     *
     * signing_str = timestamp + "\n" + METHOD + "\n" + path + "\n" + hex(SHA-256(body))
     * signature   = "sha256=" + HMAC-SHA256-hex(secret, signing_str)
     */
    public static SignResult sign(String secret, String method, String path, byte[] body) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            String bodyHashHex = HexFormat.of().formatHex(sha256.digest(body != null ? body : new byte[0]));

            String timestamp = String.valueOf(System.currentTimeMillis() / 1000L);
            String signingStr = timestamp + "\n" + method + "\n" + path + "\n" + bodyHashHex;

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String sig = "sha256=" + HexFormat.of().formatHex(mac.doFinal(signingStr.getBytes(StandardCharsets.UTF_8)));
            return new SignResult(sig, timestamp);
        } catch (Exception e) {
            throw new RuntimeException("signing failed", e);
        }
    }

    public record SignResult(String signature, String timestamp) {}
}
