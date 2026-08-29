# State and recovery

A template. The question it answers: **when a task fails halfway, what happens to the half that succeeded?**

## The failure this prevents

```
Step 1 completed
  → Step 2 changed external state
    → Step 3 failed
      → the runner retried the plan
        → Step 2 happened twice
```

Run `labs/partial-side-effects` to watch it. The task reports success, the order ships, and the customer is
charged three times.

## Two mechanisms, different problems

**Idempotency — the step protects itself.** The step carries a key derived from the work (an order id, a
payment-intent key), records it with the effect, and returns the existing result when it sees the key again.
Local, composable, and survives a caller that knows nothing about it. Requires the downstream system to
cooperate, and many do offer an idempotency key precisely for this.

**Checkpoints — the run remembers itself.** Each completed step is recorded against a run id before the next
begins. A retry resumes at the first unrecorded step instead of the first step. Needed once a task has more
steps than a person can hold in their head, and it is what "resume" means when a framework offers it.

Production systems usually need both. Idempotency protects a step called twice by anything; checkpoints stop
the second call from being made at all.

## When neither is available: compensation

Some effects cannot be made idempotent, because the other side will not cooperate — a third-party API with
no key, an email already read. For these, record what you did and issue a correcting action: a refund rather
than an un-charge, a retraction rather than an unsend.

Compensation is a design decision, not a fallback. Deciding which effects get idempotency and which get
compensation is the architectural work, and doing it after the first incident is doing it late.

## The checklist

For every step that changes state outside the process:

- [ ] Can it be repeated safely? If not, what key makes it so?
- [ ] Is completion recorded somewhere a retry can read *before* the next step begins?
- [ ] If it cannot be made idempotent, what is the compensating action, and who triggers it?
- [ ] Does a human need to approve it after an uncertain outcome — a step that may or may not have run?
