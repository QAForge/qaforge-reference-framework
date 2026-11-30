# T09 – Contract for creating a pet

Poziom: **Contract** · Rola główna: `api-generator` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T09: Contract for creating a pet (Contract).

Context: Consumer contract with Pact (see PetstoreConsumerPactTest). Interaction: POST /pet.

Acceptance criteria:
1. Request body and response body defined with type/regex matchers, not literal values only.
2. Provider state describes the precondition.
3. The consumer test uses the generated PetApi client; the pact file is written to target/pacts.

Read AGENTS.md first and follow it strictly. Work through these roles in order, using their definitions in
.claude/agents/: planner, then api-generator, then fixer, then reviewer.
For this task the plan is pre-approved by the task definition below: write it to docs/test-plans/T09.md
with "Status: APPROVED (agent trial)" and continue without waiting.
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
Zmień w teście oczekiwaną ścieżkę żądania na /pets: test Pact musi paść.
