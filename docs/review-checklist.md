# Review checklist for test code

Every AI-generated test is read by a human. The reviewer agent fills this in first, a human confirms.

## Value
- [ ] The test catches a real bug: if the feature were broken, this test would fail (name the bug).
- [ ] It covers a scenario from the approved plan (ID referenced) and the right level was chosen (API before E2E).
- [ ] No duplicate of an existing test.

## Assertions
- [ ] Assertions check business outcomes, not only "no exception" or "status 200".
- [ ] No assertion was removed, loosened or changed to match actual behaviour without evidence.
- [ ] API: status + JSON Schema + business data. UI: web-first assertions on visible state.
- [ ] Failure messages are understandable without reading the code (`@DisplayName`, `as(...)` where needed).

## Stability
- [ ] No `Thread.sleep` / `waitForTimeout`; waits are on states or responses.
- [ ] Selectors: test id or role + accessible name; no XPath/CSS chains/index-based selectors.
- [ ] Independent: own data, unique ids, no order dependence, safe to run in parallel.
- [ ] Ran 3 times locally without a failure.

## Maintainability
- [ ] Page Objects hold actions, tests hold assertions.
- [ ] Builders/factories for data; tests change only the field under test.
- [ ] No copy-paste blocks that should be a step or helper; no dead code.
- [ ] Generated client used instead of hand-written DTOs.

## Security and data
- [ ] No secrets, tokens, real credentials or personal data in code, test data, logs or attachments.
- [ ] Only synthetic data (Datafaker) or anonymised fixtures approved by the client.

## Process
- [ ] PR says which parts are AI-generated and what was changed by a human.
- [ ] CI green: architecture, component, contract; API/E2E results attached (Allure).
