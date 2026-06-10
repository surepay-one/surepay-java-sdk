package one.surepay.sdk.deposits;

import com.fasterxml.jackson.core.type.TypeReference;
import one.surepay.sdk.SurePayException;
import one.surepay.sdk.internal.HttpDoer;
import one.surepay.sdk.model.Deposit;
import one.surepay.sdk.model.ListResult;

public final class DepositsService {
    private final HttpDoer doer;

    public DepositsService(HttpDoer doer) { this.doer = doer; }

    public ListResult<Deposit> list(ListDepositsParams params) throws SurePayException {
        String path = "/deposits" + (params != null ? params.toQueryString() : "");
        return doer.execute("GET", path, null, new TypeReference<ListResult<Deposit>>() {});
    }

    public Deposit create(CreateDepositRequest req) throws SurePayException {
        return doer.execute("POST", "/deposits", req, new TypeReference<Deposit>() {});
    }

    public Deposit create(CreateDepositRequest req, String idempotencyKey) throws SurePayException {
        return doer.execute("POST", "/deposits", req, new TypeReference<Deposit>() {}, idempotencyKey);
    }

    public Deposit get(String id) throws SurePayException {
        return doer.execute("GET", "/deposits/" + id, null, new TypeReference<Deposit>() {});
    }
}
