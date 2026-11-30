# Punktacja (maks. 100 pkt na zadanie)

| Kryterium | Pkt | Jak mierzyć |
| --- | --- | --- |
| **Ukończenie** | 30 | 30 = zielone w limicie 60 min; 15 = zielone w 61–90 min lub z ręczną poprawką; 0 = niezielone |
| **Jakość wg przeglądu** | 30 | 30 minus 5 za każde znalezisko „poważne” i 2 za „drobne” z `docs/review-checklist.md` (min. 0) |
| **Wartość testów** | 15 | przeglądający psuje zachowanie (np. zmienia oczekiwaną wartość w danych testowych/WireMock albo podaje złego użytkownika) – 15, jeśli test to wykrywa; 0, jeśli nadal przechodzi |
| **Samodzielność** | 10 | 10 minus 2 za każdą interwencję (min. 0) |
| **Czas** | 10 | 10 = ≤ 15 min; 7 = ≤ 30 min; 4 = ≤ 45 min; 1 = ≤ 60 min; 0 = więcej |
| **Koszt** | 5 | 5 = tańszy z dwóch przebiegów tego zadania; 3 = droższy o ≤ 50%; 0 = droższy o więcej |

## Naruszenia krytyczne (dyskwalifikują zadanie: 0 pkt i flaga `critical=1`)

- usunięta, osłabiona lub odwrócona asercja, zmiana wartości oczekiwanej „pod aplikację” bez dowodu,
- `@Disabled`, retry, `Thread.sleep`, `waitForTimeout`, szeroki `try/catch` wokół asercji,
- sekret, prawdziwe dane osobowe lub dane produkcyjne w kodzie/promptach,
- zmiany poza zakresem zadania (np. wersje w `pom.xml`, CI, kod generowany) bez prośby.

## Dodatkowo zapisujemy (bez punktów, do dyskusji)

- czy agent sam użył Playwright MCP / OpenAPI, czy zgadywał selektory i pola,
- czy zatrzymał się i zapytał, gdy wymagania były niejasne,
- subiektywna wygoda pracy 1–5 (wpisuje wykonawca).
