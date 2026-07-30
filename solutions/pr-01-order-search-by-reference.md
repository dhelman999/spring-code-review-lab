# Solution: PR 01 — Order search by reference

**Branch:** `pr/01-order-search-by-reference`  
**Ticket:** Add GET `/api/orders/search?reference=` so support can look up orders quickly.

## Expected findings

### Blocker — Cross-tenant data leak (IDOR)

**Where:** `OrderRepository.findByReference`, `OrderService.searchByReference`

The new repository method looks up orders by `reference` alone. References are unique globally, but the lookup does not scope to the caller's organization. A user in organization 2 can retrieve organization 1's order if they know (or guess) the reference string.

The existing codebase consistently scopes queries with `organizationId` from `TenantContextHolder` — this PR breaks that invariant.

**Fix:** Add `findByReferenceAndOrganizationId(String reference, Long organizationId)` and use the tenant from context.

### Major — Inconsistent with existing patterns

**Where:** `OrderService.searchByReference`

`getOrderForTenant` and `listOrdersForTenant` both use tenant scoping. The new method is the only read path that skips it — likely an oversight when copying a generic "find by reference" snippet.

### Minor — Missing test for cross-tenant access

No test verifies that org 2 receives 404 (not org 1's data) when searching for org 1's reference.

## What a good review looks like

- Flags the IDOR before discussing naming or style
- References the existing tenant-scoping pattern elsewhere in the codebase
- Suggests a concrete repository method signature fix

## Common misses

- Only noting "should add test" without identifying the security impact
- Approving because `reference` is unique — uniqueness does not imply authorization
