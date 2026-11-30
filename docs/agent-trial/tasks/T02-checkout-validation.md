# T02 – Checkout form validation

Poziom: **E2E** · Rola główna: `e2e-generator` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T02: Checkout form validation (E2E).

Context: Demo shop. On the checkout information step (first name, last name, postal code), each missing field
must block the user with a clear error message.

Acceptance criteria:
1. One parameterised test covers each of the three missing fields separately.
2. The test asserts the exact error message shown for each case and that the user stays on the same step.
3. Error text is read from the running app (explore it), not guessed.

Read AGENTS.md first and follow it strictly. Work through these roles in order, using their definitions in
.claude/agents/: planner, then e2e-generator, then fixer, then reviewer.
For this task the plan is pre-approved by the task definition below: write it to docs/test-plans/T02.md
with "Status: APPROVED (agent trial)" and continue without waiting.
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
Zamień oczekiwany komunikat dla jednego pola na komunikat innego pola: test musi paść.
