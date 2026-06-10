package one.surepay.sdk.deposits;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import one.surepay.sdk.SurePay;
import one.surepay.sdk.model.Deposit;
import one.surepay.sdk.model.DepositStatus;
import one.surepay.sdk.model.ListResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

class DepositsServiceTest {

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
        wm.stubFor(post(urlEqualTo("/deposits"))
                .willReturn(okJson("""
                    {"data":{"id":"dep_123","ref_code":"REF","request_id":"req_1",
                    "amount":50000,"currency":"VND","status":"pending","fee":0,
                    "checkout_url":"https://pay.example.com/dep_123",
                    "account_number":"1234567","account_name":"SurePay","bank_bin":"970415",
                    "created_at":"2025-01-01T00:00:00Z","expires_at":"2025-01-01T00:30:00Z"}}
                    """)));

        Deposit dep = client().deposits.create(CreateDepositRequest.builder(50_000L).build());
        assertEquals("dep_123", dep.id());
        assertEquals(50_000L, dep.amount());
        assertEquals(DepositStatus.PENDING, dep.status());
    }

    @Test
    void list_queryParams() throws Exception {
        wm.stubFor(get(urlPathEqualTo("/deposits"))
                .withQueryParam("page", equalTo("2"))
                .withQueryParam("page_size", equalTo("20"))
                .withQueryParam("status", equalTo("success"))
                .willReturn(okJson("""
                    {"data":{"items":[],"total":0,"page":2,"page_size":20,"total_pages":0}}
                    """)));

        ListResult<Deposit> result = client().deposits.list(
                ListDepositsParams.create().page(2).pageSize(20).status("success"));
        assertEquals(0, result.total());
        assertEquals(2, result.page());
    }

    @Test
    void getById() throws Exception {
        wm.stubFor(get(urlEqualTo("/deposits/dep_456"))
                .willReturn(okJson("""
                    {"data":{"id":"dep_456","ref_code":"REF2","request_id":"req_2",
                    "amount":10000,"currency":"VND","status":"success","fee":100,
                    "checkout_url":"https://pay.example.com/dep_456",
                    "account_number":"9876543","account_name":"SurePay","bank_bin":"970415",
                    "created_at":"2025-01-01T00:00:00Z","expires_at":"2025-01-01T00:30:00Z",
                    "completed_at":"2025-01-01T00:05:00Z"}}
                    """)));

        Deposit dep = client().deposits.get("dep_456");
        assertEquals("dep_456", dep.id());
        assertEquals(DepositStatus.SUCCESS, dep.status());
        assertNotNull(dep.completedAt());
    }

    @Test
    void create_with_idempotency_key() throws Exception {
        wm.stubFor(post(urlEqualTo("/deposits"))
                .withHeader("Idempotency-Key", equalTo("idem-abc"))
                .willReturn(okJson("""
                    {"data":{"id":"dep_789","ref_code":"REF3","request_id":"req_3",
                    "amount":20000,"currency":"VND","status":"pending","fee":0,
                    "checkout_url":"https://pay.example.com/dep_789",
                    "account_number":"1111111","account_name":"SurePay","bank_bin":"970415",
                    "created_at":"2025-01-01T00:00:00Z","expires_at":"2025-01-01T00:30:00Z"}}
                    """)));

        Deposit dep = client().deposits.create(CreateDepositRequest.builder(20_000L).build(), "idem-abc");
        assertEquals("dep_789", dep.id());
    }
}
