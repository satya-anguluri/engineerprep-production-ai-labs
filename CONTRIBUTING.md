# Contributing

## The most useful contribution is a setup failure

If a lab does not run on your machine, open an issue with your operating system and `java -version` output.
A lab that only works on the author's laptop teaches nobody anything, and this is the feedback that is
hardest to get any other way.

## What a lab has to be

Every lab here meets the same bar, and a new one is only merged when it does:

- **It fails on a fresh clone**, and the failure is the exercise. Say so at the top of its README, because a
  reader whose first run goes red will otherwise assume they broke it.
- **The failure is deterministic.** Pin the flakiness to a counter or a seed. An intermittent lab is a war
  story, not an exercise — the reader needs the same output as the README, every time.
- **It runs in one command**, on Windows and on Unix, with no account, no key and no network.
- **The tests state the requirement** and are not to be edited by the reader. The fix goes in the code.
- **The README shows real measured output**, pasted from an actual run. Invented output is the fastest way
  to lose a reader who is looking at something different on their screen.
- **It is one thing.** A lab that demonstrates three failure modes teaches none of them.

## What does not belong here

Material from the paid EngineerPrep catalogue. This repository is Apache 2.0 and genuinely free; the guided
curriculum, the AI Mentor and the advanced projects are licensed differently and stay in the product.

## Style

Comments explain *why*, especially where the code is deliberately wrong — a reader who does not know a line
is intentional will "fix" it and lose the lesson.
