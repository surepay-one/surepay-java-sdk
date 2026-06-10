package one.surepay.sdk.bankinquiry;

import com.fasterxml.jackson.core.type.TypeReference;
import one.surepay.sdk.SurePayException;
import one.surepay.sdk.internal.HttpDoer;
import one.surepay.sdk.model.BankInquiryResult;

public final class BankInquiryService {
    private final HttpDoer doer;

    public BankInquiryService(HttpDoer doer) { this.doer = doer; }

    public BankInquiryResult verify(BankInquiryRequest req) throws SurePayException {
        return doer.execute("POST", "/bank-inquiry", req, new TypeReference<BankInquiryResult>() {});
    }
}
