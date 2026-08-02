# Solution: PR 08 — Retrying executor for outbound notifications

**Branch:** `pr/08-notification-retry-executor`
**Ticket:** Retry a flaky third-party notification send a few times with backoff.

## Expected findings

### Blocker — New `ExecutorService` created per call, never shut down

**Where:** `NotificationRetryExecutor.sendWithRetry`

`Executors.newSingleThreadExecutor()` is created fresh on every call and there is no
`executor.shutdown()` / `shutdownNow()` anywhere — not even in a `finally` block. Each thread pool
(and its backing thread) leaks. Under any real call volume this accumulates live, non-daemon
threads that never terminate; eventually the JVM runs out of native threads or fails to shut down
cleanly.

**Fix:** Either share one long-lived `ExecutorService` as a field (shut down on bean destruction,
e.g. `@PreDestroy`) and submit retries to it, or wrap the per-call executor in
`try { ... } finally { executor.shutdown(); }`.

### Major — Swallowed `InterruptedException` without restoring interrupt status

**Where:** the backoff `Thread.sleep(...)` call

`catch (InterruptedException ex) { // ignore and retry }` eats the interrupt and keeps retrying
regardless. If something tries to cancel this operation (e.g. a timeout, shutdown, or the calling
thread being interrupted), that signal is silently discarded and the retry loop keeps running
anyway. This breaks cooperative cancellation for the entire call chain above this method.

**Fix:** At minimum call `Thread.currentThread().interrupt();` in the catch block; ideally,
treat an interrupt as "stop retrying now" and return/throw rather than continuing the loop.

### Major — Broad catch discards the real failure cause

**Where:** `catch (Exception ex) { log.warn(...) }` around `future.get()`

`future.get()` wraps task failures in `ExecutionException`; the actual cause (the real exception
thrown inside the `Callable`) is available via `ex.getCause()` but is never unwrapped — only
`ex.getMessage()` on the wrapper is logged, so a `NullPointerException` inside the notification
task and a network timeout both produce a generic-looking log line with no stack trace. This makes
production incident diagnosis materially harder. It's also indistinguishable from an
`InterruptedException` surfaced through the same `Future.get()` call, which should arguably be
handled differently (stop retrying) rather than treated as "attempt failed, retry."

**Fix:** Catch `ExecutionException` and `InterruptedException` separately; log
`ex.getCause()` (or pass it as the log framework's throwable argument, not just its message) so
the stack trace is preserved.

## What a good review looks like

- Traces object lifetimes across the whole method body, not just the retry logic — "who calls
  `shutdown()` on this?" is a one-line question that catches the Blocker immediately
- Treats a swallowed `InterruptedException` as a correctness bug, not a style nit — this is a
  common interview topic precisely because it's easy to write and easy to miss
- Distinguishes "the task legitimately returned false/failed" from "we lost the real exception"

## Common misses

- Focusing only on the retry/backoff logic (which is functionally fine) and not on resource
  lifecycle of the `ExecutorService` itself
- Treating `catch (InterruptedException) {}` as harmless boilerplate rather than a broken
  cancellation path
- Approving because the one provided test passes — it only exercises the immediate-success path
  and never triggers a retry, a failure, or executor accumulation across multiple calls
