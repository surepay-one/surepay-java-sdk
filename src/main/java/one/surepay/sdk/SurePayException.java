package one.surepay.sdk;

public final class SurePayException extends Exception {
    private final int statusCode;
    private final String code;

    public SurePayException(int statusCode, String code, String message) {
        super(String.format("SurePay API error [HTTP %d / %s]: %s", statusCode, code, message));
        this.statusCode = statusCode;
        this.code = code;
    }

    public int getStatusCode() { return statusCode; }
    public String getCode() { return code; }

    public boolean isNotFound()            { return ErrorCode.NOT_FOUND.equals(code); }
    public boolean isRateLimit()           { return ErrorCode.RATE_LIMIT_EXCEEDED.equals(code); }
    public boolean isDuplicate()           { return ErrorCode.DUPLICATE_REQUEST.equals(code); }
    public boolean isInsufficientBalance() { return ErrorCode.INSUFFICIENT_BALANCE.equals(code); }
}
