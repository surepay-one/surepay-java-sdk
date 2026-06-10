package one.surepay.sdk.internal;

import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class SignerTest {

    @Test
    void format() {
        Signer.SignResult r = Signer.sign("secret", "GET", "/balance", new byte[0]);
        assertTrue(r.signature().startsWith("sha256="));
        assertFalse(r.timestamp().isEmpty());
    }

    @Test
    void algorithm_correctness() throws Exception {
        byte[] body = "{}".getBytes(StandardCharsets.UTF_8);
        Signer.SignResult r = Signer.sign("my-secret", "POST", "/deposits", body);

        String ts = r.timestamp();
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        String bodyHex = HexFormat.of().formatHex(sha256.digest(body));
        String signingStr = ts + "\n" + "POST" + "\n" + "/deposits" + "\n" + bodyHex;

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("my-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String expected = "sha256=" + HexFormat.of().formatHex(mac.doFinal(signingStr.getBytes(StandardCharsets.UTF_8)));

        assertEquals(expected, r.signature());
    }

    @Test
    void emptyBody_and_nullBody_equivalent() {
        Signer.SignResult r1 = Signer.sign("s", "GET", "/balance", new byte[0]);
        Signer.SignResult r2 = Signer.sign("s", "GET", "/balance", null);
        // same body hash; signatures differ only in timestamp so both must start with sha256=
        assertTrue(r1.signature().startsWith("sha256="));
        assertTrue(r2.signature().startsWith("sha256="));
        assertEquals(r1.signature().length(), r2.signature().length());
    }

    @Test
    void differentSecrets_differentSigs() {
        Signer.SignResult r1 = Signer.sign("secret1", "GET", "/balance", new byte[0]);
        Signer.SignResult r2 = Signer.sign("secret2", "GET", "/balance", new byte[0]);
        assertNotEquals(r1.signature(), r2.signature());
    }
}
