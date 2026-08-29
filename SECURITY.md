# Security

## What is in this repository

Runnable teaching projects. They use in-memory databases, stand-in gateways, and no network calls. **None of
them should ever be pointed at a real payment provider, mail provider or customer database** — the code is
written to demonstrate failures, and several files are deliberately wrong.

## No credentials, ever

No lab in this repository requires an API key, and none should ever contain one. If a future lab needs a
model, it will use a locally-run model by default and read any optional key from the environment — never
from a file in the repository, and never from ours.

`.github/workflows/secret-scan.yml` runs on every push and pull request for exactly this reason. It exists
because the risk is real rather than theoretical: a `.claude/settings.json` holding a plaintext credential
was once committed and pushed in a related repository before review caught it, and an amend does not make a
pushed blob unreachable — the credential had to be rotated. A scan in CI would have refused the push.

## Reporting

If you find a vulnerability in a lab, or a credential committed anywhere in this repository, open an issue
for the former and email security@engineerprep.io for the latter. Please do not open a public issue for a
committed credential — report it privately so it can be rotated first.
