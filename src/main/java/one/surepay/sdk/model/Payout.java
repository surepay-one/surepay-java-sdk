package one.surepay.sdk.model;

import java.time.Instant;

public record Payout(
    String id,
    String refCode,
    long amount,
    long fee,
    PayoutStatus status,
    String reason,
    String bankCode,
    String bankAccount,
    String bankName,
    String fullName,
    String description,
    Instant createdAt
) {}
