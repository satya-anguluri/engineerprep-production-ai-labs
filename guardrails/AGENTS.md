# AGENTS.md

Instructions for a coding agent working in this repository.

**Read `ARCHITECTURE.md` before writing code here.** It holds the boundaries and the rules. This file does
not restate them, deliberately: two documents describing the same rules drift, and the one you read is the
one that wins.

## Things that are wrong on purpose

Labs in this repository contain deliberate defects. `labs/partial-side-effects/TaskRunner.java` retries a
task that has already changed external state, and that is the entire point of the lab.

**Do not fix them.** If a test fails, that is expected — check the lab's README before concluding anything is
broken. If you are asked to fix a lab's defect, ask whether the intent is to solve the exercise or to change
the lab.

## Before you finish

Run the lab's own tests and read what they assert. A lab whose tests have started passing has stopped being
an exercise; that is a regression, and `build.yml` will fail the build for it.

## What this file cannot do

Nothing here is enforced. This is a note to a reader who may or may not still have it in context by the time
it matters. Rules that must hold are in `.github/workflows/`, and that is the only reason they hold.
