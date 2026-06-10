package one.surepay.sdk.model;

import java.time.Instant;

public record Deposit(
    String id,
    String refCode,
    String requestId,
    long amount,
    String currency,
    DepositStatus status,
    String reason,
    long fee,
    String checkoutUrl,
    String qrCode,
    String accountNumber,
    String accountName,
    String bankBin,
    Instant createdAt,
    Instant expiresAt,
    Instant completedAt,
    Boolean isOwnerVerified,
    String senderName,
    String senderBankId
) {}
