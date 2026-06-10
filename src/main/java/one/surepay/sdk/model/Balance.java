package one.surepay.sdk.model;

public record Balance(
    long balance,
    long hold,
    long available,
    String currency
) {}
