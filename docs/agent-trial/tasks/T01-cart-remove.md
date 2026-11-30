# T01 – Remove a product from the cart

Poziom: **E2E** · Rola główna: `e2e-generator` · Limit: 60 min

## Prompt (wklej bez zmian)

```text
Task T01: Remove a product from the cart (E2E).

Context: Demo shop (ui.baseUrl in env/demo.properties). A logged-in standard user adds two products to the cart,
opens the cart and removes one of them.

Acceptance criteria:
1. The cart lists only the remaining product.
2. The cart badge shows 1.
3. After going back to the catalogue, the removed product's button offers "Add to cart" again.

Read AGENTS.md first and follow it strictly. Work through these roles in order, using their definitions in
.claude/agents/: planner, then e2e-generator, then fixer, then reviewer.
For this task the plan is pre-approved by the task definition below: write it to docs/test-plans/T01.md
with "Status: APPROVED (agent trial)" and continue without waiting.
Done means: the new tests pass, `mvn -B verify -Dgroups="architecture,component,contract"` passes,
`mvn spotless:apply` was run, and you give me a short summary (files changed, how you verified,
open questions). Do not push and do not open a pull request; I will do that.
```

## Dla przeglądającego: sabotaż (kryterium „wartość testów”)
Zmień w teście/Page Object nazwę usuwanego produktu na inny produkt z koszyka: test musi paść.
