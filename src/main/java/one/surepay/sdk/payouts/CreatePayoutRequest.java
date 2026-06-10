package one.surepay.sdk.payouts;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreatePayoutRequest(
    long amount,
    String bankCode,
    String bankAccount,
    String fullName,
    String description,
    String bankName
) {
    public static Builder builder(long amount, String bankCode, String bankAccount, String fullName, String description) {
        return new Builder(amount, bankCode, bankAccount, fullName, description);
    }

    public static final class Builder {
        private final long amount;
        private final String bankCode;
        private final String bankAccount;
        private final String fullName;
        private final String description;
        private String bankName;

        private Builder(long amount, String bankCode, String bankAccount, String fullName, String description) {
            this.amount = amount;
            this.bankCode = bankCode;
            this.bankAccount = bankAccount;
            this.fullName = fullName;
            this.description = description;
        }

        public Builder bankName(String v) { this.bankName = v; return this; }

        public CreatePayoutRequest build() {
            return new CreatePayoutRequest(amount, bankCode, bankAccount, fullName, description, bankName);
        }
    }
}
