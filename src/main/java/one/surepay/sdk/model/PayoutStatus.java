package one.surepay.sdk.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PayoutStatus {
    PENDING("pending"),
    PROCESSING("processing"),
    SUCCESS("success"),
    FAILED("failed");

    private final String value;

    PayoutStatus(String value) { this.value = value; }

    @JsonValue
    public String getValue() { return value; }

    @JsonCreator
    public static PayoutStatus fromValue(String v) {
        for (PayoutStatus s : values()) {
            if (s.value.equals(v)) return s;
        }
        return null;
    }
}
