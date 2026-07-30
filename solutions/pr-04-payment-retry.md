# Solution: PR 04 — Payment retry

**Branch:** `pr/04-payment-retry`  
**Ticket:** Add POST `/api/orders/{id}/retry-payment` for failed checkout attempts.

## Expected findings

### Blocker — Silent failure swallowing

**Where:** `PaymentRetryService.retryPayment`

The catch block logs a warning and returns `RetryPaymentResult.failed()` without rethrowing or recording failure state. Callers (and operators) cannot distinguish "payment gateway down" from "order not found" from "success" without reading logs.

Production impact: failed payments appear handled; orders stay stuck in `PENDING_PAYMENT`; support has no alert trail.

**Fix:** Propagate structured errors, update order/payment status to a failed state, or use a result type that includes error code. Never empty-return on exception for money paths.

### Major — No status guard before retry

Retries allowed on orders that are already `PAID` or `CANCELLED`. Could double-charge or create confusing gateway calls.

**Fix:** Only allow retry from `PENDING_PAYMENT` (or explicit failed-payment substate).

### Major — Not idempotent

Double-click or retry storm can invoke the payment gateway multiple times for the same order.

**Fix:** Idempotency key, database lock, or "payment in progress" flag.

### Minor — Simulated gateway always succeeds

The fake `PaymentGateway.charge` hides real failure modes — tests may pass while production behavior is unreviewed.

## What a good review looks like

- Treats swallowed exceptions on payment paths as blocker severity
- Asks "if this catch fires at 2am, will anyone know?"
- Checks order status transitions, not just the new endpoint shape

## Common misses

- Happy-path testing only ("I called retry and it returned 200")
- Not tracing what happens when `charge()` throws
