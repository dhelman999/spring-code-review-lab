# Spring Boot Code Review Checklist

Use this when reviewing PRs in this lab — or real Spring Boot work, especially AI-generated code.

Review **boundaries first**, then logic. AI writes clean happy-path code but often drops authorization, edge cases, and framework semantics.

## 1. Tenant & authorization boundaries

- [ ] Every data access path scopes by tenant (`organizationId`, `userId`, etc.)
- [ ] Lookups by ID also verify ownership — not just `findById(id)`
- [ ] List/search endpoints filter by tenant — not just get-by-id
- [ ] Controller checks role/permission where needed (`@PreAuthorize`)
- [ ] No sensitive data leaked across tenants in logs or error messages

**Lab signal:** Any new repository method named `findByReference`, `findByEmail`, `findByCode` without a tenant parameter.

## 2. Spring transaction & proxy semantics

- [ ] `@Transactional` on public methods called **through the Spring proxy** (usually another bean)
- [ ] No `@Transactional` self-invocation within the same class
- [ ] Read-only transactions for queries (`@Transactional(readOnly = true)`)
- [ ] External I/O (HTTP, email, message queues) not inside long transactions
- [ ] `@TransactionalEventListener` and `@Async` — same proxy rules apply

**Lab signal:** Private method with `@Transactional` called from a public method in the same class.

## 3. JPA & performance

- [ ] No N+1 — lazy associations loaded inside loops
- [ ] Pagination on list endpoints returning unbounded collections
- [ ] `@EntityGraph` / `JOIN FETCH` where needed
- [ ] Bulk export/report queries use fetch joins or projections
- [ ] `open-in-view=false` respected — no lazy loads in controllers

**Lab signal:** Loop over entities calling `repository.findById` or accessing lazy fields per row.

## 4. Error handling & observability

- [ ] Catch blocks don't swallow exceptions (empty catch, log-and-return-null)
- [ ] Failures propagate or map to meaningful HTTP errors
- [ ] Logs include correlation context, not PII
- [ ] Retries are idempotent and bounded

**Lab signal:** `catch (Exception e) { log.warn(...); return Optional.empty(); }`

## 5. Domain invariants (unwritten rules)

- [ ] Status guards — can't charge a CANCELLED order, can't renew CANCELLED subscription
- [ ] Monetary bounds — minimum charge, currency consistency, rounding
- [ ] Idempotency — duplicate requests don't double-charge
- [ ] "Refactor" didn't delete a business rule that wasn't in the ticket

**Lab signal:** AI "simplified" code by removing `if` checks that looked redundant.

## 6. Security

- [ ] CSRF on state-changing browser forms (if applicable)
- [ ] Parameterized queries — no string concatenation in JPQL/native SQL
- [ ] Input validation on DTOs (`@Valid`, `@NotNull`, size limits)
- [ ] No secrets in code or logs
- [ ] New dependencies justified and vetted

## 7. Core Java / OOP correctness (no framework required)

- [ ] Objects that override `equals()` also override `hashCode()` consistently — same fields, same normalization
- [ ] String/domain comparisons normalize case/whitespace where duplicates are semantically equal ("Jane@x.com" vs "jane@x.com")
- [ ] No mutation of a `List`/`Map`/`Set` while iterating it with a for-each loop (`ConcurrentModificationException`, or worse, a silent skip)
- [ ] Builders aren't reused across multiple `build()` calls in a way that aliases mutable fields into every built object
- [ ] "Immutable" value objects defensively copy collection fields in and out (constructor and getters)
- [ ] Every `ExecutorService`/`Thread`/resource that's opened is shut down/closed somewhere — including on the exception path
- [ ] `InterruptedException` is either restored (`Thread.currentThread().interrupt()`) or the method propagates it — never silently swallowed
- [ ] Broad `catch (Exception e)` doesn't discard the real cause (`ExecutionException.getCause()`, wrapped exceptions) — log/propagate the cause, not just `getMessage()`

**Lab signal:** a value object used as a Set/Map key, a `for (X x : list) { list.remove(x); }`
pattern, a `Builder` instance reused across a loop, or a `catch (InterruptedException e) {}` with
an empty or comment-only body.

## 8. Tests

- [ ] Tests cover the new behavior, not just mock everything
- [ ] Cross-tenant negative tests ("org 2 cannot access org 1's resource")
- [ ] Edge cases: null, empty, boundary values
- [ ] Tests would fail if the bug existed (not just `assertNotNull`)

## Severity guide

| Severity | Examples |
|----------|----------|
| **Blocker** | Cross-tenant data leak, lost transactions, double charge, RCE |
| **Major** | N+1 on export, swallowed payment failure, missing status guard |
| **Minor** | Missing read-only transaction, weak log message, naming |
| **Nit** | Formatting, comment wording, optional refactor |

## AI-generated code: review order

1. New/changed repository methods — tenant scope?
2. New/changed service methods — transactions, invariants?
3. New/changed controllers — auth, validation, error mapping?
4. Tests — do they prove anything meaningful?
5. Only then: naming, structure, style
