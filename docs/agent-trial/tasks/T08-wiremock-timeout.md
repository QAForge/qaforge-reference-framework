# T08 – Provider timeout

Poziom: **Component** · Rola główna: `api-generator` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T08: Provider timeout (Component).

Context: Component level with WireMock (see PetClientResilienceTest). The provider answers GET /pet/{id} too slowly.

Acceptance criteria:
1. A WireMock stub with a fixed delay longer than the client read timeout.
2. The test proves the client fails fast with a timeout instead of hanging; total test time stays well under 10 s.
3. Use the existing api.timeoutMs configuration (override it for this test only, without changing other tests).
4. No sleeps in test code.

Read AGENTS.md first and follow it strictly. Work through these roles in order, using their definitions in
.claude/agents/: planner, then api-generator, then fixer, then reviewer.
For this task the plan is pre-approved by the task definition below: write it to docs/test-plans/T08.md
with "Status: APPROVED (agent trial)" and continue without waiting.
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
Usuń opóźnienie ze stuba: test oczekujący timeoutu musi paść.
