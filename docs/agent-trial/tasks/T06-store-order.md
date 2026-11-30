# T06 – Store order lifecycle

Poziom: **API** · Rola główna: `api-generator` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T06: Store order lifecycle (API).

Context: Petstore API. Operations under /store/order in openapi/petstore.yaml.

Acceptance criteria:
1. Builder for a valid synthetic order in tech.qaforge.testdata, JSON Schema for Order derived from the spec.
2. Place an order, read it back (status + schema + business data), delete it, then reading it returns 404.
3. Use the generated StoreApi client, no hand-written DTOs.

Read AGENTS.md first and follow it strictly. Work through these roles in order, using their definitions in
.claude/agents/: planner, then api-generator, then fixer, then reviewer.
For this task the plan is pre-approved by the task definition below: write it to docs/test-plans/T06.md
with "Status: APPROVED (agent trial)" and continue without waiting.
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
W builderze zmień ilość/status zamówienia po wysłaniu (porównanie z odpowiedzią): test musi paść.
