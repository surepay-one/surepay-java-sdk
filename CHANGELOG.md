# Changelog

## [0.1.0] — 2026-06-10

### Added
- `SurePay` client with builder pattern (`SurePay.builder(apiKey, apiSecret).build()`)
- `BalanceService` — `get()`
- `DepositsService` — `list(params)`, `create(req)`, `create(req, idempotencyKey)`, `get(id)`
- `PayoutsService` — `list(params)`, `create(req)`, `create(req, idempotencyKey)`, `get(id)`
- `BankInquiryService` — `verify(req)`
- `WebhookVerifier` — `verify(body)`, `verify(body, sig)` with constant-time HMAC compare
- `ListDepositsParams` / `ListPayoutsParams` builder-style filter objects
- `CreateDepositRequest` / `CreatePayoutRequest` builder pattern with optional fields
- `SurePayException` with `getStatusCode()`, `getCode()`, convenience predicates
- `ErrorCode` constants matching all API error codes
- Automatic HMAC-SHA256 request signing (`X-Signature`, `X-Timestamp` headers)
- Exponential backoff retry on 5xx and network errors (default 3 retries)
- Idempotency key support via second argument on `create()` methods
- Java 17 records for all model types
- CI: GitHub Actions matrix on Java 17 and 21
