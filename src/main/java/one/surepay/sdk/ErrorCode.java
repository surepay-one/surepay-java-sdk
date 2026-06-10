package one.surepay.sdk;

public final class ErrorCode {
    private ErrorCode() {}

    public static final String VALIDATION_ERROR     = "validation_error";
    public static final String UNAUTHORIZED         = "unauthorized";
    public static final String SIGNATURE_INVALID    = "signature_invalid";
    public static final String PERMISSION_DENIED    = "permission_denied";
    public static final String IP_NOT_ALLOWED       = "ip_not_allowed";
    public static final String NOT_FOUND            = "not_found";
    public static final String DUPLICATE_REQUEST    = "duplicate_request";
    public static final String INSUFFICIENT_BALANCE = "insufficient_balance";
    public static final String INVALID_TRANSITION   = "invalid_state_transition";
    public static final String RATE_LIMIT_EXCEEDED  = "rate_limit_exceeded";
    public static final String NO_CHANNEL_AVAILABLE = "no_channel_available";
    public static final String INTERNAL_ERROR       = "internal_error";
}
