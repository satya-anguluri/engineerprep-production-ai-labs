# Production AI Failure Labs for Java Engineers

Runnable Spring Boot projects that deliberately fail, so you can trace, diagnose and repair real AI-system
failure modes.

```
Step 1 completed
  → Step 2 changed external state
    → Step 3 failed
      → Agent retried
        → Step 2 happened twice
```

Most AI material shows the happy path: a prompt, a response, a working demo. Production is the part
afterwards — the retry that charges twice, the context that silently drops the middle of a document, the
agent loop that spends eighteen dollars before anyone notices. These labs are that part, as code you can run.

Every lab **fails on a fresh clone**. That is the exercise, not a defect.

## The labs

| Lab | The failure | Needs a model? |
|---|---|---|
| [partial-side-effects](labs/partial-side-effects) | Step three times out, the runner retries the plan, and the customer is charged three times — on a run that reports success | No |

One lab, finished, tested, and runnable in a single command. More will land here as they are written to the
same standard; there are no placeholder directories, because a folder that describes a lab you have not
written is a promise, not a repository.

## Run one

```
cd labs/partial-side-effects
sh run.sh          # macOS / Linux
run.cmd            # Windows
```

Java 17+ is the only prerequisite. Maven ships with each lab. **No AI account, no API key, no network.**
That is deliberate: these failures are properties of orchestration, not of any particular model, and
removing the model removes the only source of nondeterminism — so the bug reproduces on every run rather
than most of them.

## Guardrails

[`guardrails/`](guardrails) holds the engineering documents these labs assume: retry and budget policy,
state and recovery, tool contracts, and the `AGENTS.md` / `CLAUDE.md` / `ARCHITECTURE.md` set that tells a
coding agent what the boundaries are.

They come with a warning printed on them. **Markdown is description; only executable checks enforce.** An
instruction file is advisory — it is read once, three thousand tokens ago, and an agent that ignores it
produces code that still compiles. The pipeline is what actually holds a boundary. Documents here are for
humans deciding what the rule should be; the CI in `.github/workflows/` is what makes it true.

## How this relates to EngineerPrep

These labs are free, under Apache 2.0, and yours to fork, modify and use at work.

Each one links back to the [EngineerPrep](https://engineerprep.io) lesson that teaches the failure in full —
the reading, the narrated episode, and the assessments. The guided curriculum, the AI Mentor, the
certification track and the advanced projects live there.

Clone this first. Run something that breaks. Decide afterwards whether the rest is worth your time.

## Issues welcome

Especially setup failures. If a lab does not run on your machine, that is a bug in the lab — open an issue
with your OS and `java -version`. A lab that only works on the author's laptop teaches nothing.
