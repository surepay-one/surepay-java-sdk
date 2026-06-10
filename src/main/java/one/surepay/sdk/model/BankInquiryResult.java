package one.surepay.sdk.model;

public record BankInquiryResult(
    String accountName,
    String accountNumber,
    String bankCode
) {}
