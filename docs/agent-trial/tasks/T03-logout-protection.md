# T03 – Logout and protected pages

Poziom: **E2E** · Rola główna: `e2e-generator` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T03: Logout and protected pages (E2E).

Context: Demo shop. A logged-in user logs out through the side menu.

Acceptance criteria:
1. After logout the login page is shown.
2. Opening the inventory page URL directly after logout does not show the catalogue and shows an error on the login page.
3. Menu interaction lives in a reusable Page Object component, not in the test.

Read AGENTS.md first and follow it strictly. Work through these roles in order, using their definitions in
.claude/agents/: planner, then e2e-generator, then fixer, then reviewer.
For this task the plan is pre-approved by the task definition below: write it to docs/test-plans/T03.md
with "Status: APPROVED (agent trial)" and continue without waiting.
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
Usuń krok wylogowania (zakomentuj wywołanie): test musi paść.
