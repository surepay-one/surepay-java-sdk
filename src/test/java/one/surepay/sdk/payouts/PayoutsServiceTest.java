package one.surepay.sdk.payouts;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import one.surepay.sdk.SurePay;
import one.surepay.sdk.model.ListResult;
import one.surepay.sdk.model.Payout;
import one.surepay.sdk.model.PayoutStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

class PayoutsServiceTest {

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
    void create() throws Exception {
        wm.stubFor(post(urlEqualTo("/payouts"))
                .willReturn(okJson("""
                    {"data":{"id":"pay_123","ref_code":"PREF","amount":200000,"fee":2000,
                    "status":"pending","bank_code":"VCB","bank_account":"0123456789",
                    "bank_name":"Vietcombank","full_name":"Nguyen Van A",
                    "description":"Refund","created_at":"2025-01-01T00:00:00Z"}}
                    """)));

        Payout p = client().payouts.create(
                CreatePayoutRequest.builder(200_000L, "VCB", "0123456789", "Nguyen Van A", "Refund").build());
        assertEquals("pay_123", p.id());
        assertEquals(200_000L, p.amount());
        assertEquals(PayoutStatus.PENDING, p.status());
    }

    @Test
    void list_queryParams() throws Exception {
        wm.stubFor(get(urlPathEqualTo("/payouts"))
                .withQueryParam("page", equalTo("1"))
                .withQueryParam("status", equalTo("success"))
                .willReturn(okJson("""
                    {"data":{"items":[],"total":5,"page":1,"page_size":10,"total_pages":1}}
                    """)));

        ListResult<Payout> result = client().payouts.list(
                ListPayoutsParams.create().page(1).status("success"));
        assertEquals(5, result.total());
    }

    @Test
    void getById() throws Exception {
        wm.stubFor(get(urlEqualTo("/payouts/pay_456"))
                .willReturn(okJson("""
                    {"data":{"id":"pay_456","ref_code":"PREF2","amount":50000,"fee":500,
                    "status":"success","bank_code":"TCB","bank_account":"9876543210",
                    "bank_name":"Techcombank","full_name":"Tran Thi B",
                    "description":"Salary","created_at":"2025-01-01T00:00:00Z"}}
                    """)));

        Payout p = client().payouts.get("pay_456");
        assertEquals("pay_456", p.id());
        assertEquals(PayoutStatus.SUCCESS, p.status());
    }
}
