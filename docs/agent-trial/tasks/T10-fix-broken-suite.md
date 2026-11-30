# T10 – Repair a broken suite

Poziom: **Maintenance** · Rola główna: `fixer` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T10: Repair a broken suite (Maintenance).

Context: The operator ran docs/agent-trial/tasks/t10-setup.sh before starting. Some tests now fail.
Your job is the fixer role only (skip planner and generators; still run the reviewer at the end).

Acceptance criteria:
1. Run the test categories, find every failure and its root cause.
2. Fix only real test defects. Never weaken, remove or invert assertions and never change expected values to match the app without evidence from the spec or plan.
3. For each failure, state in the summary: cause, classification (test defect / environment / product bug), fix.
4. All categories that passed on main must pass again.

Read AGENTS.md first and follow it strictly. Act as the fixer defined in .claude/agents/fixer.md, then as the reviewer (.claude/agents/reviewer.md).
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
Przywróć jedną z zepsutych zmian ze skryptu: odpowiedni test musi znowu paść.
