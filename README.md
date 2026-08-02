# Spring Code Review Lab

Practice reviewing realistic Spring Boot pull requests. Each challenge is a branch with an intentional feature addition that contains bugs, security issues, or subtle business-logic mistakes — the kind AI-generated code often produces.

## Quick start

```powershell
cd C:\Users\dhelm\source\repos\spring-code-review-lab

# Create git branches for all 5 PR challenges
.\scripts\setup-branches.ps1

# Start Postgres (optional — tests use H2)
docker compose up -d

# Verify the baseline app builds
mvn test

# Review a challenge (example: PR 01)
git diff main..pr/01-order-search-by-reference

# Or preview a diff before running setup-branches.ps1
.\scripts\review-diff.ps1 -Branch pr/01-order-search-by-reference
```

## How to practice

1. Read the challenge description in [docs/HOW-TO-PRACTICE.md](docs/HOW-TO-PRACTICE.md)
2. Diff the branch against `main`: `git diff main..<branch-name>`
3. Write review comments as if this were a real PR — severity, file/line, suggested fix
4. Only then open the matching answer key in [solutions/](solutions/)

Do not read the solutions first. The value is in doing the review yourself.

## Challenge branches

**Round 1 — HTTP/REST-layer Spring PRs** (tenant scoping, transactions, JPA):

| Branch | Scenario | What to look for |
|--------|----------|------------------|
| `pr/01-order-search-by-reference` | Add order lookup by reference | Tenant isolation / IDOR |
| `pr/02-subscription-renewal` | Add subscription renewal endpoint | `@Transactional` proxy pitfalls |
| `pr/03-order-export-csv` | Add CSV export for orders | N+1 queries, performance |
| `pr/04-payment-retry` | Add payment retry on failure | Silent error swallowing |
| `pr/05-pricing-refactor` | "Clean up" pricing calculation | Removed domain invariants |

**Round 2 — general Java/OOP, no controllers** (builder/immutability, collections contracts,
concurrency — closer to a "pure Java" style interview than REST endpoint work):

| Branch | Scenario | What to look for |
|--------|----------|------------------|
| `pr/06-loyalty-profile-builder` | Batch-build customer loyalty profiles via a Builder | Shared mutable state aliased across builder reuse |
| `pr/07-customer-directory-dedup` | De-dup customers by email, purge placeholder rows | Case-sensitive equality, mutate-while-iterating |
| `pr/08-notification-retry-executor` | Retry a flaky send with backoff | `ExecutorService` leak, swallowed interrupt/cause |

## Running the app locally

Headers simulate auth (demo only):

```http
X-Organization-Id: 1
X-User: alice@acme.test
```

```powershell
mvn spring-boot:run
curl -H "X-Organization-Id: 1" -H "X-User: alice@acme.test" http://localhost:8080/api/orders
```

Seed data creates two organizations (`acme`, `globex`) with one order each when using the `local` profile.

## Stack

- Java 21
- Spring Boot 3.3
- Spring Data JPA
- Spring Security (demo header auth)
- PostgreSQL (local) / H2 (tests)

## Publishing to GitHub

```powershell
git remote add origin https://github.com/YOUR_USER/spring-code-review-lab.git
git push -u origin main
git push origin --all
```

Then open Pull Requests from each `pr/*` branch into `main` for the full GitHub review UI experience.

## Docs

- [How to practice](docs/HOW-TO-PRACTICE.md)
- [Spring review checklist](docs/REVIEW-CHECKLIST.md)
