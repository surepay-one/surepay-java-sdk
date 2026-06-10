package one.surepay.sdk.bankinquiry;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record BankInquiryRequest(String bankCode, String accountNumber) {
    public static BankInquiryRequest of(String bankCode, String accountNumber) {
        return new BankInquiryRequest(bankCode, accountNumber);
    }
}
