# How to Practice

Each challenge simulates a teammate (or AI assistant) opening a pull request against `main`. Your job is to review it like production code.

## Workflow

### 1. Pick a challenge

Start with `pr/01-order-search-by-reference` and work in order within a round — later challenges
in the same round assume familiarity with the codebase. Round 1 (`pr/01`-`pr/05`) is HTTP/REST
Spring layer work. Round 2 (`pr/06`-`pr/08`) drops the controller layer entirely and focuses on
general Java/OOP — builder misuse, collections contracts, executor lifecycle — closer to a
"write plain Java from scratch" style interview than a REST PR review.

### 2. Read the diff

```powershell
git checkout pr/01-order-search-by-reference
git diff main...HEAD
```

Or stay on `main` and compare:

```powershell
git diff main..pr/01-order-search-by-reference
```

Review tips:

- Read the PR description (in the branch commit message or solutions file intro)
- Scan files outside the diff — imports, related services, repository methods
- Ask: "What happens if another tenant calls this?"
- Ask: "Does this compile and run on the happy path but fail in production?"

### 3. Write your review

For each finding, capture:

1. **Severity** — blocker / major / minor / nit
2. **Location** — file and line
3. **Problem** — what goes wrong and when
4. **Fix** — concrete suggestion

Example comment:

> **Blocker** — `OrderService.searchByReference` queries by reference only. Organization 2 can fetch Organization 1's order if they guess the reference. Scope the repository query with `organizationId` from `TenantContextHolder`.

### 4. Check the answer key

Open `solutions/pr-01-order-search-by-reference.md` only after you've written your review.

Compare:

- What you caught that the key didn't mention (good!)
- What you missed (add it to your personal checklist)
- Whether you prioritized severity correctly

### 5. Reset and continue

```powershell
git checkout main
```

Move to the next branch.

## Timed drill (optional)

Give yourself 20–30 minutes per PR. Set a timer. Production reviews happen under time pressure — practice that way occasionally.

## GitHub PR mode (recommended)

Push to GitHub and open real Pull Requests from each `pr/*` branch into `main`. Use GitHub's inline comment UI. This matches how most teams actually review.

## Spoiler policy

The `solutions/` folder is the answer key. Treat it like the back of the textbook.

If you're practicing with a partner, one person reviews while the other holds the key.
