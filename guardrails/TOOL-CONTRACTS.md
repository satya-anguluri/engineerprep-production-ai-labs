# Tool contracts

A template for the boundary between an agent and the things it can do.

## A tool call has four outcomes, not two

Most code handles the first two:

1. **Succeeded**, response received.
2. **Failed**, nothing happened.
3. **Failed, and something happened anyway.** A validation error after the write. The response is an error;
   the effect is real.
4. **Succeeded, response lost.** Timeout, connection reset, process killed. The effect is real and you have
   no record of it.

Outcomes 3 and 4 are where duplicates come from, and both look identical to a caller that only checks for an
exception. Assume every failed call *may* have had its effect, and design for it —
[STATE-AND-RECOVERY.md](STATE-AND-RECOVERY.md).

## Every tool declares

- **Whether it changes state.** The single most important fact about a tool, and the one most schemas omit.
  A read-only tool is free to retry; a writing tool is not.
- **Its idempotency key**, if it changes state, and what the key is derived from.
- **Its timeout**, and what an exceeded timeout means — did the work happen or not?
- **Its cost**, where a call costs money.
- **A schema for its output**, validated on the way back. A tool that returns free text has no contract.

## Duplicate calls

An agent that calls the same tool with the same arguments twice in one run is usually confused rather than
thorough — it lost the first result from its context. Detect it: hash the call, keep the hashes for the run,
and on a repeat return the previous result rather than making the call. This is cheap, and it catches
silent context loss you would otherwise never see.

## Traces are evidence

Record for every call: which tool, arguments, outcome (all four), duration, cost, and which attempt of which
step. When someone asks "why was this customer charged twice", the trace is the answer, and without it the
answer is a reconstruction.
