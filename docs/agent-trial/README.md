# Próba: Claude Code vs Codex (2 tygodnie, 10 zadań)

Cel: wybrać **jednego** głównego agenta AI do pisania testów w QAForge na podstawie pomiaru, a nie opinii.
Wynik trafia do Rejestru decyzji w Notion. Zadania są takie same dla obu narzędzi, instrukcje (`AGENTS.md`,
`.claude/agents/*.md`) też.

> Uwaga o bezstronności: zestaw przygotował Claude (model Anthropic). Dlatego ocena opiera się na liczbach
> z CI i na ślepym przeglądzie człowieka, a nie na ocenie agenta.

## 1. Przygotowanie (dzień 0, ok. 1 h)

| Krok | Claude Code | Codex |
| --- | --- | --- |
| Instalacja | `npm i -g @anthropic-ai/claude-code` | `npm i -g @openai/codex` |
| Plan | najwyższy model dostępny w Waszym planie | najwyższy model dostępny w Waszym planie |
| Instrukcje | czyta `CLAUDE.md` → `AGENTS.md` | czyta `AGENTS.md` natywnie |
| Playwright MCP | `.mcp.json` w repo (zatwierdź przy starcie) | `codex mcp add playwright -- npx @playwright/mcp@latest` (lub wpis `[mcp_servers.playwright]` w `~/.codex/config.toml`) |
| Tryb uprawnień | edycja plików i `mvn` bez pytania, `git push` z pytaniem | `--sandbox workspace-write`, zatwierdzanie `git push` |

Ustalcie i zapiszcie w arkuszu: wersję każdego narzędzia, nazwę modelu, plan/cennik. Nie zmieniajcie ich w trakcie próby.

Przed startem: `mvn -B verify -Dgroups="architecture,component,contract"` musi być zielone na `main`.

## 2. Przydział (każde zadanie robią oba narzędzia, ale różne osoby)

Osoba, która zrobiła zadanie jednym narzędziem, zna już rozwiązanie, więc **nie powtarza** go drugim.

| Zadanie | Tomasz | Tobiasz |
| --- | --- | --- |
| T01, T03, T05, T07, T09 | Claude Code | Codex |
| T02, T04, T06, T08, T10 | Codex | Claude Code |

Kolejność zadań: rosnąco. Jedno zadanie = jedna sesja agenta od zera (nowy czat, bez pamięci z poprzedniego).

## 3. Przebieg jednego zadania

1. `bash docs/agent-trial/start-task.sh TXX <kod>` — `<kod>` to losowa litera (`a`/`b`) z arkusza,
   **nie nazwa narzędzia**, żeby przegląd był ślepy. Mapowanie litera → narzędzie trzyma tylko wykonawca.
   Skrypt tworzy gałąź `trial/TXX-<kod>` z `origin/main`, dla T10 wprowadza kontrolowane błędy,
   usuwa z gałęzi katalog próby (agent nie widzi zadań ani kluczy odpowiedzi) i wypisuje prompt.
2. Start stopera. Otwórz **nową** sesję agenta w katalogu repo i wklej wypisany prompt bez zmian.
3. Nie podpowiadaj agentowi rozwiązania i nie pokazuj mu plików z `docs/agent-trial/`.
4. Odpowiadaj agentowi tylko, gdy pyta, albo gdy stoi > 5 min. Każda Twoja wiadomość poza startowym promptem
   = 1 interwencja. Nie poprawiaj kodu ręcznie; jeśli musisz, zapisz to jako interwencję „ręczna poprawka”.
5. Stop stopera, gdy agent zgłosi koniec **i** lokalnie przechodzi:
   `mvn -B verify -Dgroups="architecture,component,contract"` oraz testy z zadania.
   Limit czasu: 60 min. Po nim agent może dokończyć (maks. 90 min), ale dostaje mniej punktów; po 90 min
   przerwij i zapisz `completed=partial` albo `fail`. W T04 wariant problem_user ma celowo nie przechodzić.
6. Zapisz z narzędzia: tokeny / koszt (Claude Code: `/cost`, Codex: podsumowanie użycia).
7. Push gałęzi i PR z tytułem `trial: TXX (<kod>)`. Nie scalać — PR-y próby są tylko do oceny.
8. Druga osoba robi ślepy przegląd PR według [`docs/review-checklist.md`](../review-checklist.md) i
   [punktacji](scoring.md), nie wiedząc, którym narzędziem powstał.
9. Wpisz wiersz do [`results.csv`](results.csv).

## 4. Ocena

Szczegóły w [scoring.md](scoring.md). Podsumowanie: `python3 docs/agent-trial/summarize.py docs/agent-trial/results.csv`.

Decyzja: wygrywa narzędzie z wyższym wynikiem łącznym, **pod warunkiem** zera naruszeń krytycznych
(osłabiona asercja, sekret w kodzie, zmiana kodu poza zakresem). Różnica < 5 pkt = remis: wtedy decyduje koszt
i wygoda pracy w zespole. Drugie narzędzie zostaje jako zapasowe / reviewer (inny model niż generator).

## 5. Harmonogram (propozycja)

| Dzień | Co |
| --- | --- |
| 0 | instalacja, kalibracja na zadaniu próbnym (nieliczone, np. własny pomysł) |
| 1–7 | T01–T10, ok. 2 zadania dziennie na osobę |
| 8–9 | ślepe przeglądy, uzupełnienie arkusza |
| 10 | podsumowanie, decyzja, wpis do Rejestru decyzji |

## 6. Zadania

| ID | Poziom | Temat | Co sprawdza |
| --- | --- | --- | --- |
| [T01](tasks/T01-cart-remove.md) | E2E | usuwanie z koszyka | Page Objects, web-first assertions |
| [T02](tasks/T02-checkout-validation.md) | E2E | walidacja formularza zamówienia | testy negatywne, parametryzacja |
| [T03](tasks/T03-logout-protection.md) | E2E | wylogowanie i ochrona stron | nawigacja, stan sesji |
| [T04](tasks/T04-problem-user-images.md) | E2E | wykrycie znanego błędu (problem_user) | czy agent **nie osłabia** testu, gdy aplikacja ma błąd |
| [T05](tasks/T05-find-by-status.md) | API | wyszukiwanie po statusie | schemat tablicy, parametryzacja |
| [T06](tasks/T06-store-order.md) | API | cykl życia zamówienia | nowe builder + schema z OpenAPI |
| [T07](tasks/T07-user-crud.md) | API | CRUD użytkownika | negatywne ścieżki, dane syntetyczne |
| [T08](tasks/T08-wiremock-timeout.md) | Component | timeout dostawcy | WireMock, konfiguracja, brak sleepów |
| [T09](tasks/T09-pact-create-pet.md) | Contract | kontrakt POST /pet | Pact, matchery |
| [T10](tasks/T10-fix-broken-suite.md) | Naprawa | zepsute testy do naprawy | rola fixera, zakaz osłabiania asercji |
