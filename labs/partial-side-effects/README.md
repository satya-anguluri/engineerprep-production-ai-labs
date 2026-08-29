# Partial Side Effects — the retry that charged the customer three times

A task with three steps. Step one validates. Step two charges the customer and emails a receipt. Step three
schedules a shipment and times out. The runner retries, and step two happens again.

**This lab fails on purpose.** Nothing is misconfigured. Two of its three tests fail on a fresh clone, and
the failure is the exercise.

- **Requires:** Java 17+. Maven comes with the project (`./mvnw`).
- **No AI account, no API key, no model, no network.** The failure has nothing to do with which model wrote
  the plan. Any orchestrator that retries a partially-completed task has it — LangChain, Spring AI, a
  Kubernetes job restart, or fifteen lines of your own. Removing the LLM removes the only nondeterminism,
  which is what makes this reproduce on every run instead of most of them.

## Run it

```
sh run.sh          # macOS / Linux
run.cmd            # Windows
```

## What you see

```
attempt 1
  step 1  validate ORD-1001  [ok]
    [email] -> customer@example.com : Receipt for ORD-1001
  step 2  charge ORD-1001  [external state changed]
  step 3  FAILED: shipment API timed out (call 1)  -> retrying the whole task
attempt 2
  step 1  validate ORD-1001  [ok]
    [email] -> customer@example.com : Receipt for ORD-1001
  step 2  charge ORD-1001  [external state changed]
  step 3  FAILED: shipment API timed out (call 2)  -> retrying the whole task
attempt 3
  step 1  validate ORD-1001  [ok]
    [email] -> customer@example.com : Receipt for ORD-1001
  step 2  charge ORD-1001  [external state changed]
  step 3  ship ORD-1001  [ok] SHIP-ORD-1001

================================================================
 the order shipped: SHIP-ORD-1001
================================================================
 payments recorded for ORD-1001 : 3
 receipts emailed             : 3

 The task succeeded. The customer was charged 3 times.
================================================================
```

Read the last two lines together. **The task reported success.** Every retry did what retries are for, the
order shipped, and the run would be green in any dashboard you have. Nothing in the log says "incident".

## Why this is hard to see in review

Open the three steps and each is correct. `validate` is pure. `charge` writes a payment and sends a receipt,
which is what charging is. `ship` calls the shipment API. There is no bug inside any of them.

The defect is in `TaskRunner`, and it is eleven lines that look like every retry you have ever written:

```java
for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
    try {
        task.validate(orderId);
        task.charge(orderId, amountCents);
        return task.ship(orderId);
    } catch (RuntimeException e) {
        // retry the whole task
    }
}
```

**The retry restarts the plan, not the attempt.** Steps one and two already completed — but completing a step
left no record anywhere the runner can read, so it cannot know. It begins again at step one and walks back
through the charge on its way to the step that actually failed.

That is the whole failure mode, and it is why "just add retries" is not a reliability strategy. A retry is
correct for a task that reads. For a task that writes, it is a second write unless something prevents it,
and nothing in the shape of the code tells you which kind you are holding.

## Your job

Make these pass, without editing them:

```
[ERROR] chargesOnce   payments recorded — a retry must not become a second charge
                      Expected size: 1 but was: 3
[ERROR] emailsOnce    receipts emailed — an email cannot be rolled back
                      Expected size: 1 but was: 3
```

The third test, `stillSucceeds`, passes already and must keep passing. It is there on purpose: the lazy way
to stop the duplicate charge is to stop retrying, which trades a double charge for an order that never
ships. Retrying is correct. Repeating completed work is not.

Two rules:

1. **Do not make `ShipmentApi` reliable.** A step that never fails is not a fix, it is a longer wait for the
   same incident. Assume the third step fails, because in production it does.
2. **Do not change the tests.** They state the requirement.

### Where to look

`TaskRunner` and what `OrderTask.charge` records. Two routes, and they solve different problems:

**Make the step idempotent.** Give the charge a key derived from the work, not the attempt — the order id
will do here, a payment-intent key in real life. Step two asks whether this key has already been charged and
returns the existing result if so. Note `Payment` has no such column: adding it is part of the fix.

**Make the run resumable.** Record each completed step against a run id before moving on, and have the runner
skip what is already recorded rather than starting at step one. This is a checkpoint, and it is what
"resume" means when a framework offers it.

The first is local and composes; the second is what you want once a task has more steps than you can hold in
your head. Production systems generally need both, and knowing why is most of the lesson.

### The part you cannot fix here

Some effects cannot be made idempotent, because the other side will not cooperate — a third-party API with no
idempotency key, an email already read. For those the answer is **compensation**: record what you did and
issue a correcting action, a refund rather than an un-charge. Deciding which effects get idempotency and
which get compensation is a design decision, and it is the one this lab exists to make you think about.

## What broke while this lab was written

Worth reading, because it is the same class of bug one level up.

`Demo` was originally a `CommandLineRunner` on the application class. That made it execute during every
`@SpringBootTest` context boot — charging ORD-1001 three times *before any test method ran*, which consumed
`ShipmentApi`'s failure counter. The test's own task then succeeded on its first attempt, never retried,
recorded one payment, and `chargesOnce` **passed** against a codebase that charges three times.

A test that goes green because the thing it was meant to catch already happened elsewhere is worse than no
test. `Demo` is now `@Profile("!test")` and the tests set `@ActiveProfiles("test")`.

---

Part of [EngineerPrep](https://engineerprep.io) — the full lesson on retry budgets, checkpoints, idempotency
versus compensation, and execution traces is in the AI Agents module.
