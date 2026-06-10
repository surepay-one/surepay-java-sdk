package one.surepay.sdk.bankinquiry;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import one.surepay.sdk.SurePay;
import one.surepay.sdk.SurePayException;
import one.surepay.sdk.model.BankInquiryResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

class BankInquiryServiceTest {

    @RegisterExtension
    static final WireMockExtension wm = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private SurePay client() {
        return SurePay.builder("key", "secret")
                .baseUrl("http://localhost:" + wm.getPort())
                .maxRetries(0)
                .build();
    }

    @Test
    void verify_success() throws Exception {
        wm.stubFor(post(urlEqualTo("/bank-inquiry"))
                .willReturn(okJson("""
                    {"data":{"account_name":"NGUYEN VAN A","account_number":"0123456789","bank_code":"VCB"}}
                    """)));

        BankInquiryResult r = client().bankInquiry.verify(BankInquiryRequest.of("VCB", "0123456789"));
        assertEquals("NGUYEN VAN A", r.accountName());
        assertEquals("0123456789", r.accountNumber());
        assertEquals("VCB", r.bankCode());
    }

    @Test
    void verify_notFound() {
        wm.stubFor(post(urlEqualTo("/bank-inquiry"))
                .willReturn(aResponse().withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {"code":"not_found","message":"Account not found"}
                            """)));

        SurePayException ex = assertThrows(SurePayException.class,
                () -> client().bankInquiry.verify(BankInquiryRequest.of("VCB", "0000000000")));
        assertEquals(404, ex.getStatusCode());
        assertTrue(ex.isNotFound());
    }
}
