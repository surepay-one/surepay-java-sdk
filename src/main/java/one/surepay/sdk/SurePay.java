package one.surepay.sdk;

import one.surepay.sdk.balance.BalanceService;
import one.surepay.sdk.bankinquiry.BankInquiryService;
import one.surepay.sdk.deposits.DepositsService;
import one.surepay.sdk.internal.HttpDoer;
import one.surepay.sdk.payouts.PayoutsService;
import one.surepay.sdk.webhook.WebhookVerifier;

import java.time.Duration;

/**
 * Entry point for the SurePay SDK.
 *
 * <pre>{@code
 * SurePay client = SurePay.builder(
 *     System.getenv("SUREPAY_API_KEY"),
 *     System.getenv("SUREPAY_API_SECRET")
 * ).build();
 *
 * Balance bal = client.balance.get();
 * }</pre>
 */
public final class SurePay {

    public static final String DEFAULT_BASE_URL = "https://api.surepay.one/merchant/v1";

    public final BalanceService    balance;
    public final DepositsService   deposits;
    public final PayoutsService    payouts;
    public final BankInquiryService bankInquiry;
    public final WebhookVerifier   webhooks;

    private SurePay(Builder b) {
        HttpDoer doer = new HttpDoer(b.apiKey, b.apiSecret, b.baseUrl, b.maxRetries, b.timeout);
        this.balance     = new BalanceService(doer);
        this.deposits    = new DepositsService(doer);
        this.payouts     = new PayoutsService(doer);
        this.bankInquiry = new BankInquiryService(doer);
        this.webhooks    = new WebhookVerifier(b.apiSecret);
    }

    public static Builder builder(String apiKey, String apiSecret) {
        return new Builder(apiKey, apiSecret);
    }

    public static final class Builder {
        private final String apiKey;
        private final String apiSecret;
        private String   baseUrl    = DEFAULT_BASE_URL;
        private int      maxRetries = 3;
        private Duration timeout    = Duration.ofSeconds(30);

        private Builder(String apiKey, String apiSecret) {
            this.apiKey    = apiKey;
            this.apiSecret = apiSecret != null ? apiSecret : "";
        }

        public Builder baseUrl(String v)    { this.baseUrl    = v; return this; }
        public Builder maxRetries(int v)    { this.maxRetries = v; return this; }
        public Builder timeout(Duration v)  { this.timeout    = v; return this; }

        public SurePay build() { return new SurePay(this); }
    }
}
