# Architecture

The single source of truth for boundaries in this repository. `AGENTS.md` and `CLAUDE.md` point here rather
than restating any of it.

## Shape

Each lab under `labs/` is a self-contained Maven project. Labs do not depend on each other, do not share a
parent POM, and do not share code. A reader clones the repository and runs one directory; that has to keep
working when they copy that directory somewhere else.

## Rules

**A lab has no network dependency.** No API keys, no model calls, no remote services. Where a lab needs an
external system it uses an in-memory stand-in — H2 for a database, a class holding a list for a mail
provider. *Enforced by:* nothing automatic. Reviewed by hand, and the absence of provider dependencies in
each `pom.xml` is the thing to check.

**A lab's failure is deterministic.** Flakiness is pinned to a counter or a seed so the reader's output
matches the README. *Enforced by:* `build.yml`, which asserts the documented failure text appears.

**A lab fails on a fresh clone, and keeps failing.** Its tests state a requirement the code does not meet.
*Enforced by:* `build.yml`, which inverts the usual assertion and goes red if the tests pass.

**No credentials, in any file, ever.** *Enforced by:* `secret-scan.yml` with `.gitleaks.toml`, over full
history rather than the tip.

**Nothing from the paid catalogue.** This repository is Apache 2.0. Material under the EngineerPrep
personal-learning licence does not come here. *Enforced by:* nothing automatic — this one is on the human
opening the pull request, which is worth stating plainly rather than pretending otherwise.

## Layering inside a lab

Controllers, if a lab has any, talk to services. Services talk to repositories. A controller that injects a
repository has skipped a layer, and the fact that it works is why it survives review.

*Enforced by:* nothing in this repository yet. ArchUnit is the tool for it and reads compiled bytecode, so
it sees Java and is blind to any TypeScript in the same project — a boundary broken in the frontend is
invisible to it, which is a lesson in its own right.
