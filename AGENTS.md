# AGENTS.md – rules for AI agents (and humans) working in this repository

This file is the single source of truth for conventions. Claude Code reads it through `CLAUDE.md`,
Codex and OpenCode read it directly. Sub-agent definitions live in `.claude/agents/`.

**Motto: AI accelerates, a human is accountable.** Agents propose changes; only humans approve plans and merge.

## 1. What this repository is

Reference test automation framework of QAForge and the template we install in client repositories.

| Area | Technology |
| --- | --- |
| Language / build | Java 21, Maven |
| Test runner / assertions | JUnit 5, AssertJ, Playwright web-first assertions |
| E2E | Playwright for Java, Page Object pattern |
| API | REST Assured, client generated from OpenAPI (`openapi-generator`), JSON Schema validation |
| Service virtualisation / contracts | WireMock, Pact (consumer side) |
| Environments / data | Testcontainers, Datafaker (synthetic data only) |
| Reporting / CI | Allure, GitHub Actions (GitLab CI and Jenkins variants in `ci/`) |
| Conventions as code | ArchUnit (`ConventionsTest`), Spotless (palantir-java-format) |

## 2. Commands

```bash
mvn -B verify -Dgroups="architecture,component,contract"   # fast, offline, deterministic
mvn -B test -Dgroups=api                                    # API tests (public demo + Testcontainers if Docker runs)
mvn -B test -Dgroups=e2e                                    # E2E tests (needs browsers, see README)
mvn -B test -Dgroups=e2e -Dheadless=false -Dtrace=always    # debug a UI test locally
mvn spotless:apply                                          # format before committing
mvn allure:serve                                            # open the report locally
```

Configuration: `src/test/resources/env/<env>.properties`, selected with `-Denv=<env>`. Any key can be
overridden by a system property or an environment variable (`ui.baseUrl` -> `UI_BASEURL`).

## 3. Structure

```
src/main/java/tech/qaforge/framework/   reusable core: config, Playwright lifecycle, API specs, test data, annotations
src/test/java/tech/qaforge/pages/       Page Objects (one class per page or component)
src/test/java/tech/qaforge/clients/     entry points to generated API clients
src/test/java/tech/qaforge/testdata/    builders for valid synthetic payloads
src/test/java/tech/qaforge/tests/{e2e,api,component,contract,architecture}/
src/test/resources/openapi/             API specifications (input for the client generator)
src/test/resources/schemas/             JSON Schemas for response validation
docs/test-plans/                        plans written by the planner agent, approved by a human
```

Generated code (`tech.qaforge.generated..`, under `target/`) is never edited or committed.

## 4. Hard rules

These are non-negotiable. Several are enforced by `ConventionsTest`; the reviewer checks the rest.

1. **No fixed waits.** No `Thread.sleep`, no `page.waitForTimeout`. Wait for a state: web-first
   assertions (`assertThat(locator).hasText(...)`), `locator.waitFor()`, `page.waitForResponse(...)`.
2. **Stable selectors only:** `getByTestId` first, then `getByRole` with an accessible name, then
   `getByLabel`/`getByText` for user-visible text. No CSS chains, no XPath, no nth-child. If an element has
   no test id, propose adding one to the application instead of writing a brittle selector.
3. **Never weaken an assertion to make a test pass.** Do not delete assertions, loosen expected values,
   widen tolerances, add `@Disabled`, retries or `try/catch` around assertions. A failing test is either a
   product bug (report it) or a wrong test (fix the cause and explain it in the PR).
4. **Page Objects contain no assertions** and expose user intentions (`loginAs`, `addToCart`), returning the next page.
5. **Every test class carries a category** annotation: `@E2ETest`, `@ApiTest`, `@ComponentTest`, `@ContractTest`.
6. **Tests are independent:** no ordering, no shared mutable state, each test creates its own data.
   Use unique ids on shared environments (`TestData.uniqueId()`).
7. **API tests assert three things:** status code, schema (`matchesJsonSchemaInClasspath`), business data
   (AssertJ, preferably `usingRecursiveComparison`).
8. **Synthetic data only.** No production data, no personal data, no real credentials in code, prompts,
   logs or reports. Secrets come from CI variables.
9. **No console output.** Use Allure `@Step`, attachments or a logger.
10. **Do not modify production code** of the system under test, `pom.xml` dependency versions or CI
    files unless the task explicitly says so.
11. **Readable tests:** `@DisplayName` in business language, Arrange / Act / Assert, one behaviour per test.

## 5. Definition of done for a test change

- [ ] Plan item it covers is referenced in the PR (link to `docs/test-plans/...`).
- [ ] `mvn -B verify -Dgroups="architecture,component,contract"` passes, Spotless is clean.
- [ ] New/changed tests pass 3 runs in a row locally (`for i in 1 2 3; do mvn -B test -Dtest=<Class>; done`), no flakiness.
- [ ] Checklist `docs/review-checklist.md` completed by the reviewer agent **and** a human.
- [ ] PR description states which parts were AI-generated and what the human changed.

## 6. Agent workflow

```
Issue / Jira ticket
  -> planner        -> docs/test-plans/<ticket>.md          -> human approves the plan
  -> e2e-generator / api-generator -> code on a branch
  -> fixer          -> mvn test, max 3 attempts, never weakens assertions
  -> reviewer       -> review against docs/review-checklist.md (prefer a different model than the generator)
  -> Pull Request   -> human review -> human merge
  -> CI nightly + Allure
  -> failure? -> flaky-triage -> diagnosis + fix PR -> human
```

| Agent | File | Can write code | Can merge |
| --- | --- | --- | --- |
| planner | `.claude/agents/planner.md` | no (plan only) | no |
| e2e-generator | `.claude/agents/e2e-generator.md` | tests, Page Objects | no |
| api-generator | `.claude/agents/api-generator.md` | API tests, schemas, builders | no |
| fixer | `.claude/agents/fixer.md` | test code only | no |
| reviewer | `.claude/agents/reviewer.md` | no (comments only) | no |
| flaky-triage | `.claude/agents/flaky-triage.md` | fix branch + PR | **never** |

Exploring a live application: use Playwright MCP (`npx @playwright/mcp@latest`) to navigate, read the
accessibility tree and collect test ids, then write the Java code. Do not commit MCP output.

## 7. Data protection and client confidentiality

- Which AI tools may be used is defined per client contract. Default: cloud model on a plan without
  training on our data. Clients who forbid cloud AI: local model only (see `docs/ai-workflow.md`).
- Never paste client source code, logs with personal data or credentials into a tool the contract does not allow.
