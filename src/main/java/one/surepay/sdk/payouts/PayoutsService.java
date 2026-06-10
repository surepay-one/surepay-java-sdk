package one.surepay.sdk.payouts;

import com.fasterxml.jackson.core.type.TypeReference;
import one.surepay.sdk.SurePayException;
import one.surepay.sdk.internal.HttpDoer;
import one.surepay.sdk.model.ListResult;
import one.surepay.sdk.model.Payout;

public final class PayoutsService {
    private final HttpDoer doer;

    public PayoutsService(HttpDoer doer) { this.doer = doer; }

    public ListResult<Payout> list(ListPayoutsParams params) throws SurePayException {
        String path = "/payouts" + (params != null ? params.toQueryString() : "");
        return doer.execute("GET", path, null, new TypeReference<ListResult<Payout>>() {});
    }

    public Payout create(CreatePayoutRequest req) throws SurePayException {
        return doer.execute("POST", "/payouts", req, new TypeReference<Payout>() {});
    }

    public Payout create(CreatePayoutRequest req, String idempotencyKey) throws SurePayException {
        return doer.execute("POST", "/payouts", req, new TypeReference<Payout>() {}, idempotencyKey);
    }

    public Payout get(String id) throws SurePayException {
        return doer.execute("GET", "/payouts/" + id, null, new TypeReference<Payout>() {});
    }
}
