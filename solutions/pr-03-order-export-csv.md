# Solution: PR 03 — Order export CSV

**Branch:** `pr/03-order-export-csv`  
**Ticket:** Add GET `/api/orders/export.csv` for finance team reporting.

## Expected findings

### Major — N+1 query problem

**Where:** `OrderExportService.buildExportRows`

For each order in the tenant, the code loads the customer with `customerRepository.findById(order.getCustomerId())` inside a loop. With 1,000 orders this executes 1,001 queries (1 list + N lookups).

**Fix:** Batch-load customers by ID (`findAllById` or a custom `IN` query), or use a JPQL join/projection query that fetches order + customer in one round trip.

### Major — Unbounded export

**Where:** `OrderExportService.exportCsv`

Loads all orders for the tenant into memory with no pagination or date filter. Large tenants can OOM or timeout.

**Fix:** Stream results, add date range params, or paginate export jobs.

### Minor — Missing read-only transaction

Export is a read operation but the service method lacks `@Transactional(readOnly = true)`.

### Minor — CSV injection not handled

If customer display names or references contain formula characters (`=`, `+`, `-`, `@`), spreadsheet tools may interpret them as formulas. Consider prefixing or escaping.

## What a good review looks like

- Spots the per-row `findById` in the loop immediately
- Connects it to production scale ("works in dev with 2 seed orders")
- Suggests fetch join or batch load, not just "use cache"

## Common misses

- Approving because seed data only has 2 orders
- Suggesting `@Transactional` on the export without fixing N+1
