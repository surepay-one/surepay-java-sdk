package one.surepay.sdk.balance;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import one.surepay.sdk.SurePay;
import one.surepay.sdk.SurePayException;
import one.surepay.sdk.model.Balance;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

class BalanceServiceTest {

    @RegisterExtension
    static final WireMockExtension wm = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private SurePay client() {
        return SurePay.builder("test-key", "test-secret")
                .baseUrl("http://localhost:" + wm.getPort())
                .maxRetries(0)
                .build();
    }

    @Test
    void get_success() throws Exception {
        wm.stubFor(get(urlEqualTo("/balance"))
                .willReturn(okJson("""
                    {"data":{"balance":100000,"hold":5000,"available":95000,"currency":"VND"}}
                    """)));

        Balance b = client().balance.get();
        assertEquals(100_000L, b.balance());
        assertEquals(5_000L, b.hold());
        assertEquals(95_000L, b.available());
        assertEquals("VND", b.currency());
    }

    @Test
    void get_unauthorized() {
        wm.stubFor(get(urlEqualTo("/balance"))
                .willReturn(aResponse().withStatus(401)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {"code":"unauthorized","message":"Invalid API key"}
                            """)));

        SurePayException ex = assertThrows(SurePayException.class, () -> client().balance.get());
        assertEquals(401, ex.getStatusCode());
        assertEquals("unauthorized", ex.getCode());
        assertTrue(ex.getMessage().contains("Invalid API key"));
    }

    @Test
    void request_has_auth_headers() throws Exception {
        wm.stubFor(get(urlEqualTo("/balance"))
                .willReturn(okJson("""
                    {"data":{"balance":0,"hold":0,"available":0,"currency":"VND"}}
                    """)));

        client().balance.get();

        wm.verify(getRequestedFor(urlEqualTo("/balance"))
                .withHeader("X-API-Key", equalTo("test-key"))
                .withHeader("X-Signature", matching("sha256=.*"))
                .withHeader("X-Timestamp", matching("\\d+")));
    }
}
