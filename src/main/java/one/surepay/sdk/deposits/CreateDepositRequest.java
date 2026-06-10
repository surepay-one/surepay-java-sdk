package one.surepay.sdk.deposits;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateDepositRequest(
    long amount,
    String currency,
    String requestId,
    String senderBankId,
    String senderBankName,
    String senderAccount,
    String senderName
) {
    public static Builder builder(long amount) { return new Builder(amount); }

    public static final class Builder {
        private final long amount;
        private String currency;
        private String requestId;
        private String senderBankId;
        private String senderBankName;
        private String senderAccount;
        private String senderName;

        private Builder(long amount) { this.amount = amount; }

        public Builder currency(String v)        { this.currency = v;        return this; }
        public Builder requestId(String v)       { this.requestId = v;       return this; }
        public Builder senderBankId(String v)    { this.senderBankId = v;    return this; }
        public Builder senderBankName(String v)  { this.senderBankName = v;  return this; }
        public Builder senderAccount(String v)   { this.senderAccount = v;   return this; }
        public Builder senderName(String v)      { this.senderName = v;      return this; }

        public CreateDepositRequest build() {
            return new CreateDepositRequest(amount, currency, requestId, senderBankId, senderBankName, senderAccount, senderName);
        }
    }
}
