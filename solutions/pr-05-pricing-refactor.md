# Solution: PR 05 — Pricing refactor

**Branch:** `pr/05-pricing-refactor`  
**Ticket:** "Clean up" `PricingService` for readability (AI-assisted refactor).

## Expected findings

### Blocker — Removed minimum charge invariant

**Where:** `PricingService.calculateOrderTotal`

The refactor removed the `MINIMUM_CHARGE = 5.00` rule. Orders below $5 now pass through at their raw amount. Finance/compliance likely depends on the floor — this is a silent business rule deletion.

**Fix:** Restore minimum charge after discount calculation, with a test.

### Major — Removed cancelled order guard

**Where:** `PricingService.calculateOrderTotal`

Previously rejected `CANCELLED` and `REFUNDED` orders. The "cleaner" version calculates totals for any status — could display or charge incorrect amounts on dead orders.

**Fix:** Throw `IllegalStateException` or return `Optional.empty()` for terminal statuses.

### Major — Discount cap removed

Old code capped discount at 50% of subtotal. New code applies full percentage with no ceiling — 100% discount promo codes zero out revenue incorrectly or beyond policy.

### Minor — Rounding mode change

Switch from `HALF_UP` to default `HALF_EVEN` (banker's rounding) may change penny totals across many transactions. May be intentional but needs finance sign-off.

### Nit — Over-abstraction

Extracted `applyDiscountIfPresent` and `normalizeCurrency` for one-liners — fine for style debate but not the main story.

## What a good review looks like

- Compares behavior before/after, not just readability
- Treats "refactor" PRs with extra suspicion for deleted conditionals
- Asks "what domain rule lived here that the compiler can't enforce?"

## Common misses

- Approving because code is shorter and has unit tests (tests may only cover happy path)
- Focusing on variable names while missing deleted `if (status == CANCELLED)`

## Before/after behavior table

| Input | Old behavior | New (buggy) behavior |
|-------|--------------|----------------------|
| Subtotal $2.00 | Charges $5.00 minimum | Charges $2.00 |
| Status CANCELLED | Throws / rejects | Returns calculated total |
| 90% discount on $100 | Max $50 discount | $90 discount |
