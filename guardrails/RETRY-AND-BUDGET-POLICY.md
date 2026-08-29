# Retry and budget policy

A template. Replace the numbers; keep the shape.

## Retry is not a reliability strategy on its own

A retry is correct for an operation that reads. For one that writes, it is a second write unless something
prevents it. Before adding a retry anywhere, answer one question: **what has already happened when this
runs?** If the answer is "some of the work", the retry needs a way to skip it — see
[STATE-AND-RECOVERY.md](STATE-AND-RECOVERY.md).

`labs/partial-side-effects` is this failure, in eleven lines, with the customer charged three times.

## Two budgets, nested

These are different limits and conflating them is a common way to burn money:

- **Iteration budget** — how many steps one task may take. Bounds a plan that never terminates.
- **Retry budget** — how many attempts one *step* may make. Bounds a step that keeps failing.

The retry budget sits *inside* the iteration budget. A loop of 10 iterations each retrying 5 times is 50
model calls, not 15. State the product, not the factors, or nobody will notice it is a hundred.

```
max_iterations      = 10        # steps in one task
max_retries_per_step = 3        # attempts within a step
worst case           = 30 tool calls, ~N tokens, ~$X
```

## Cost is a budget, not a report

A per-run token and cost ceiling, enforced in the loop and checked *before* each call rather than tallied
afterwards. A run that exceeds it stops and surfaces, rather than completing expensively and telling you on
a dashboard the next morning.

## Retry only what retrying can fix

| Failure | Retry? |
|---|---|
| Timeout, 429, 503, connection reset | Yes, with backoff |
| 400, schema validation, auth failure | No — the same input produces the same failure |
| A step whose effect is not idempotent | Not until it is, or until the run is resumable |

Backoff is exponential with jitter. Without jitter, every caller that failed together retries together.

## What to record

Every attempt: which step, which try, why it failed, what it cost. Without it the second incident is
diagnosed from the same position as the first — see [TOOL-CONTRACTS.md](TOOL-CONTRACTS.md).
