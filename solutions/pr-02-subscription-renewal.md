# Solution: PR 02 — Subscription renewal

**Branch:** `pr/02-subscription-renewal`  
**Ticket:** Add POST `/api/subscriptions/{id}/renew` to extend active subscriptions.

## Expected findings

### Blocker — @Transactional self-invocation (transaction not applied)

**Where:** `SubscriptionService.renewSubscription` calling `persistRenewal`

`persistRenewal` is a private method annotated with `@Transactional` on the same class. Spring AOP proxies do not intercept internal calls. The renewal write runs **outside** a transaction — partial failure can leave inconsistent state (e.g. renew date updated in memory but not flushed, or vice versa).

**Fix:** Move `persistRenewal` to a separate `@Service` bean, or make the public entry method `@Transactional` and keep persistence logic inline / in a collaborator.

### Major — Missing status guard

**Where:** `SubscriptionService.renewSubscription`

No check that subscription status is `ACTIVE` before renewal. Cancelled or past-due subscriptions can be renewed — likely violates business rules.

**Fix:** Reject non-ACTIVE subscriptions with `409 Conflict` or similar.

### Minor — No idempotency consideration

Repeated POST renew could extend the date multiple times. Depending on product rules, may need idempotency key or "already renewed this period" guard.

## What a good review looks like

- Identifies the proxy/self-invocation issue specifically (not just "transactions might be wrong")
- Asks about allowed statuses for renewal
- Mentions that the code "looks like" it has `@Transactional` but won't behave that way at runtime

## Common misses

- Seeing `@Transactional` on the private method and assuming it's fine
- Only reviewing the controller layer
