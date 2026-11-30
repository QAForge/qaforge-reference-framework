# QAForge Reference Framework

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

**EN** · Reference test automation framework by [QAForge](https://qaforge.tech): E2E and API tests in Java,
ready to be installed in a client's repository and CI. **PL** · [wersja polska poniżej](#pl)

---

## EN

### What you get
- **E2E**: Playwright for Java, Page Objects, test-id/role selectors, isolated browser context per test,
  screenshot + Playwright trace attached to the report on failure.
- **API**: REST Assured on a client **generated from the OpenAPI spec**, JSON Schema validation,
  assertions on business data.
- **Deterministic edge cases**: WireMock (server errors, contract drift) and Pact consumer contracts.
- **Hermetic environments**: Testcontainers (the same API tests against a throw-away instance).
- **Synthetic data**: Datafaker with a reported seed for reproducible runs.
- **Conventions as code**: ArchUnit rules (no `Thread.sleep`, no assertions in Page Objects, every test
  tagged, no console output) and Spotless formatting.
- **Reporting & CI**: Allure, GitHub Actions (PR + nightly), variants for GitLab CI and Jenkins in `ci/`.
- **AI workflow**: [`AGENTS.md`](AGENTS.md) and six sub-agents in [`.claude/agents/`](.claude/agents)
  (planner, e2e-generator, api-generator, fixer, reviewer, flaky-triage). *AI accelerates, a human is accountable.*

Demo targets: [Sauce Demo](https://www.saucedemo.com) (UI) and [Swagger Petstore v3](https://petstore3.swagger.io) (API).

### Quick start
Requirements: JDK 21, Maven 3.9+, Docker (optional, for Testcontainers).

```bash
mvn -B verify -Dgroups="architecture,component,contract"   # offline, ~1 min
mvn -B test -Dgroups=api                                    # API against the public demo (+ Docker test)
mvn -B test -Dgroups=e2e                                    # E2E (Playwright downloads browsers on first run)
mvn -B test -Dgroups=e2e -Dheadless=false -Dtrace=always    # watch and record a UI run
mvn allure:serve                                            # open the Allure report
```

Configuration lives in `src/test/resources/env/<env>.properties` (`-Denv=staging`); every key can be
overridden by a system property or an environment variable (`UI_BASEURL`, `API_BASEURL`, ...).

### Test categories
| Tag | Annotation | Runs against | Network |
| --- | --- | --- | --- |
| `architecture` | `@ArchTag` | compiled code | no |
| `component` | `@ComponentTest` | WireMock | no |
| `contract` | `@ContractTest` | Pact mock server | no |
| `api` | `@ApiTest` | configured API / Testcontainers | yes |
| `e2e` | `@E2ETest` | configured web app | yes |

### Principles
Tests live in the client's repository and belong to the client; only open-source dependencies, no lock-in.
Production and personal data never enter tests or AI prompts.

---

## PL

### Co zawiera
- **E2E**: Playwright for Java, Page Objects, selektory `data-testid`/role, osobny kontekst przeglądarki
  na test, zrzut ekranu i trace Playwrighta w raporcie przy błędzie.
- **API**: REST Assured na kliencie **generowanym ze specyfikacji OpenAPI**, walidacja JSON Schema,
  asercje na danych biznesowych.
- **Przypadki brzegowe bez zależności od środowiska**: WireMock (błędy serwera, zmiana kontraktu) i Pact.
- **Izolowane środowiska**: Testcontainers (te same testy API na jednorazowej instancji).
- **Dane syntetyczne**: Datafaker z ziarnem (seed) zapisanym w raporcie, więc przebieg da się odtworzyć.
- **Konwencje jako kod**: reguły ArchUnit (zakaz `Thread.sleep`, zakaz asercji w Page Objects, każdy test
  otagowany, zakaz `System.out`) i formatowanie Spotless.
- **Raporty i CI**: Allure, GitHub Actions (PR + przebieg nocny), warianty GitLab CI i Jenkins w `ci/`.
- **Praca z AI**: [`AGENTS.md`](AGENTS.md) i sześciu pod-agentów w [`.claude/agents/`](.claude/agents).
  Zasada: *AI przyspiesza, człowiek odpowiada* — plan zatwierdza i PR scala zawsze człowiek.

### Szybki start
Wymagania: JDK 21, Maven 3.9+, Docker (opcjonalnie). Polecenia jak w sekcji EN powyżej.

### Zasady
Testy żyją w repozytorium klienta i należą do niego; tylko zależności open source, bez uzależnienia od
naszych narzędzi. Dane produkcyjne i osobowe nigdy nie trafiają do testów ani do promptów AI.

Dokumentacja: [`docs/ai-workflow.md`](docs/ai-workflow.md) · [`docs/review-checklist.md`](docs/review-checklist.md)
· pomiar AI vs ręcznie: [`docs/metrics.csv`](docs/metrics.csv)
