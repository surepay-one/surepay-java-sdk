package one.surepay.sdk.balance;

import com.fasterxml.jackson.core.type.TypeReference;
import one.surepay.sdk.SurePayException;
import one.surepay.sdk.internal.HttpDoer;
import one.surepay.sdk.model.Balance;

public final class BalanceService {
    private final HttpDoer doer;

    public BalanceService(HttpDoer doer) { this.doer = doer; }

    public Balance get() throws SurePayException {
        return doer.execute("GET", "/balance", null, new TypeReference<Balance>() {});
    }
}
