# Solution: PR 07 — Customer directory cleanup utilities

**Branch:** `pr/07-customer-directory-dedup`
**Ticket:** Collapse duplicate customer records by email; drop placeholder rows from a bad import.

## Expected findings

### Major — Email de-dup is case- and whitespace-sensitive

**Where:** `CustomerDirectoryService.deduplicateByEmail`

`seenEmails.add(customer.getEmail())` compares raw strings. `"jane@acme.com"` and
`"Jane@Acme.com"` (or `"jane@acme.com "` with trailing whitespace from a bad import — exactly the
scenario in the ticket) are treated as distinct emails and both survive de-dup, defeating the
purpose of the method for the exact data quality problem it was written to fix.

**Fix:** Normalize before comparing/storing — e.g.
`seenEmails.add(customer.getEmail().trim().toLowerCase(Locale.ROOT))`. This is also a good spot to
ask whether email normalization should live on `Customer`/at ingestion time instead of being
re-implemented at every call site.

### Blocker — Mutating a `List` while iterating it with a for-each loop

**Where:** `CustomerDirectoryService.purgePlaceholderCustomers`

`for (Customer customer : customers) { ... customers.remove(customer); }` structurally modifies
the list it's iterating. `ArrayList`'s iterator is fail-fast: this throws
`ConcurrentModificationException` in the general case. Worse, it does **not always throw** —
removing the second-to-last element (or specific positions relative to the iterator's cursor) can
silently skip the element that shifts into the removed slot instead of throwing anything. That
means this method can appear to work in some data shapes, throw in others, and silently
under-purge in a third case, depending on exactly which rows are placeholders and where they sit
in the list.

**Fix:** Use `Iterator.remove()`, `customers.removeIf(CustomerDirectoryService::isPlaceholder)`, or
build a new filtered list instead of mutating in place.

## What a good review looks like

- Flags `list.remove(item)` inside a `for (Item item : list)` loop on sight — this is a
  memorize-the-pattern red flag, not something you need to trace step by step every time
- Points out that the bug's behavior (throws vs. silently skips vs. works) depends on data shape,
  so "it worked when I tried it" is not evidence it's correct
- Tests the dedup fix with mixed-case/whitespace duplicates specifically, not just exact-string
  duplicates

## Common misses

- Approving `deduplicateByEmail` because the provided test only uses exact-match duplicate strings
  — the test never exercises the case/whitespace scenario the ticket is actually about
- Not running (or mentally simulating) `purgePlaceholderCustomers` against a list with **two or
  more consecutive** placeholders, which is where this throws most reliably; a list with exactly
  one placeholder followed by one real customer can happen to avoid throwing and look "fine"
