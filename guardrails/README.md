# Guardrails

The engineering documents these labs assume, written so you can drop them into your own repository.

**Read this first: Markdown is description, not enforcement.** Every file here is advisory. An agent reads
an instruction file once, three thousand tokens before it writes the line that breaks the rule, and the code
it produces still compiles. A rule that is only written down is a rule you will discover was broken during
review, or later.

So these documents have one job: to be the place a team decides what the rule *is*, in prose a human can
argue with. Making the rule true is the pipeline's job — `.github/workflows/` in this repository, and
whatever equivalent you have in yours. Where a document states a rule that has an executable check, it says
which check.

`ARCHITECTURE.md` is the single source of truth. `AGENTS.md` and `CLAUDE.md` deliberately do not restate it;
they point at it. Three files describing the same boundaries is three files that drift into three different
rule sets, and the one the agent read is the one that wins.
