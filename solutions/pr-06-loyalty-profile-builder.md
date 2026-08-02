# Solution: PR 06 — Loyalty profile builder

**Branch:** `pr/06-loyalty-profile-builder`
**Ticket:** Compute perk lists (free shipping, priority support) for a batch of customers.

## Expected findings

### Blocker — Shared mutable list aliased across every built profile

**Where:** `LoyaltyService.buildProfiles`

`perks` is created once, outside the loop, and the **same `List<String>` reference** is handed to
`builder.withPerks(perks)` on every iteration. `LoyaltyProfile`'s constructor stores that reference
directly (`this.perks = perks;`) with no defensive copy. Every `LoyaltyProfile` built in the batch
ends up pointing at the exact same underlying list.

Concretely: if customer #1 has 200 points and customer #2 has 1200 points, the loop appends
`"priority-support"` to `perks` on iteration 2 — but customer #1's *already-built* profile object
now also reports `"priority-support"`, because `profiles.get(0).getPerks()` and
`profiles.get(1).getPerks()` are the same list in memory. A customer who never crossed the
threshold silently gets a perk they didn't earn, and it only shows up once a *later* customer in
the batch does.

**Fix:** Give each profile its own copy — e.g. `new ArrayList<>(perks)` when calling
`withPerks(...)`, or better, have `LoyaltyProfile`'s constructor defensively copy
(`List.copyOf(perks)`), which also fixes the second finding below for free.

### Major — "Immutable" value object exposes a mutable internal list

**Where:** `LoyaltyProfile` constructor and `getPerks()`

`LoyaltyProfile` has no setters and final fields, which reads as immutable, but `getPerks()`
returns the live internal list directly. Any caller can do
`profile.getPerks().add("something")` and mutate a supposedly immutable domain object after
construction — independent of the aliasing bug above.

**Fix:** Store `List.copyOf(perks)` in the constructor and/or return
`Collections.unmodifiableList(perks)` (or just `List.copyOf`) from the getter.

### Minor — Builder instance reused across the loop

**Where:** `LoyaltyService.buildProfiles`

A single `LoyaltyProfile.Builder` is created once and mutated/reused for every customer. This
isn't wrong by itself here (every field is overwritten each iteration before `build()`), but it's
fragile — a builder is conventionally single-use, and reuse is exactly what let the aliasing bug
above hide in plain sight. Reviewers should flag builder reuse as a smell even when it happens to
work, because the next field added to the builder might not get reset every iteration.

**Fix:** Call `LoyaltyProfile.builder()` fresh inside the loop.

## What a good review looks like

- Traces the `perks` reference through the loop rather than reading each line in isolation —
  this bug is invisible if you review `LoyaltyService` and `LoyaltyProfile` separately
- Asks "what does the *second* call to `.build()` see, given the builder/list are reused?"
- Distinguishes the aliasing bug (data corruption) from the missing-defensive-copy bug
  (encapsulation violation) — they compound but are two separate findings

## Common misses

- Reading `LoyaltyProfile` as "obviously immutable" because fields are `final` and there are no
  setters — final fields don't make the *referenced* object immutable
- Only checking the test's assertion (`profiles.get(1)`) instead of asking what `profiles.get(0)`
  would report after the loop finishes
