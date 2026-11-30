# T05 – Find pets by status

Poziom: **API** · Rola główna: `api-generator` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T05: Find pets by status (API).

Context: Petstore API (api.baseUrl). Operation GET /pet/findByStatus from openapi/petstore.yaml.

Acceptance criteria:
1. Parameterised over all three statuses defined in the spec (read them from the spec/enum, not hard-coded strings).
2. First create one pet with that status (unique id), then search.
3. Assert: status code, every returned pet has the requested status, the created pet is in the result, the body matches a JSON Schema for an array of pets.

Read AGENTS.md first and follow it strictly. Work through these roles in order, using their definitions in
.claude/agents/: planner, then api-generator, then fixer, then reviewer.
For this task the plan is pre-approved by the task definition below: write it to docs/test-plans/T05.md
with "Status: APPROVED (agent trial)" and continue without waiting.
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
Zmień status tworzonego zwierzęcia na inny niż wyszukiwany: test musi paść.
