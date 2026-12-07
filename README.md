# Проєкт «ФінКит» — Спринти 4–5: Автоматизація, регресія та звіт про якість

Репозиторій досьє якості та автотестів (JUnit 5 + Selenium WebDriver) для модуля бізнес-логіки `ua.kpi.tzyapz.finkit` (`v1.0.0` → `v2.0.0`) і вебінтерфейсу ParaBank.
- **Трекер дефектів команди (Спринти 3–5):** [GitHub Issues — `lapinskyivadym/bank_official/issues`](https://github.com/lapinskyivadym/bank_official/issues)

## 1. Вимоги до середовища
- **JDK:** 17 або 21 (Temurin / OpenJDK)
- **Збірка:** Apache Maven 3.9+
- **Браузер для UI-тестів:** Google Chrome або Firefox (драйвер завантажується автоматично через Selenium Manager)

## 2. Збірка та запуск тестів
Усі команди виконуються з кореня репозиторію (де лежить `pom.xml`):

- **Запуск лише модульних (юніт-) тестів** (тег `ui` виключено за замовчуванням):
  ```bash
  mvn clean test
  ```
- **Запуск повного набору (юніт-тести + UI-тести WebDriver):**
  ```bash
  mvn test -DexcludedGroups=none
  ```
- **Запуск окремого тест-класу:**
  ```bash
  mvn test -Dtest=AccountLedgerTest
  ```

## 3. Звіти про виконання та досьє якості (Спринти 4–5)
- **Досьє якості v5 — Спринт 5 «Регресія і звіт про якість»:** [`docs/sprint5/README.md`](docs/sprint5/README.md)
  - План регресії та наперед зафіксовані критерії `go / no-go`: [`docs/sprint5/regression-plan.md`](docs/sprint5/regression-plan.md)
  - Збережені звіти Surefire на версії `v1.0.0` («до»): [`docs/sprint5/surefire-v1/`](docs/sprint5/surefire-v1/)
  - Зведений «Звіт про якість продукту» (каркас і розділи 1–9): [`docs/sprint5/quality-report.md`](docs/sprint5/quality-report.md)
  - Структура презентації до захисту (10 слайдів): [`docs/sprint5/presentation-structure.md`](docs/sprint5/presentation-structure.md)
  - Таблиця розподілу задач Спринту 5: [`docs/sprint5/tasks.md`](docs/sprint5/tasks.md)
- **Досьє якості v4 — розділ «Автоматизація»** (норматив план/факт, реєстр дефектів із severity, висновок щодо стану модуля `v1.0.0`): [`docs/sprint4/README.md`](docs/sprint4/README.md).
- **Протокол запуску тестів Maven Surefire** та перелік «червоних» тестів: [`docs/sprint4/surefire-summary.md`](docs/sprint4/surefire-summary.md).
- **Матриця покриття вимог BL та UI-сценаріїв** (звірена із `SRS-1.1.md`): [`docs/sprint4/coverage-matrix.md`](docs/sprint4/coverage-matrix.md).
- **Протокол code review за чек-листом §5.3:** [`docs/sprint4/review.md`](docs/sprint4/review.md).
- **Трекер дефектів модуля `v1`:** [GitHub Issues (`label:module`)](https://github.com/lapinskyivadym/bank_official/issues?q=is%3Aissue+label%3Amodule).
- Детальні файли звітів Maven Surefire генеруються після запуску у папці `target/surefire-reports/` (`*.txt` та `TEST-*.xml`).

## 4. Структура репозиторію
```text
├── pom.xml                                      # Конфігурація Maven, JUnit 5.10.2, Selenium 4.21.0
├── docs/sprint4/
│   ├── README.md                                # Досьє якості v4: розділ «Автоматизація»
│   ├── authors.md                               # Ролі учасників у Спринті 4
│   ├── tasks.md                                 # Таблиця розподілу задач
│   ├── coverage-matrix.md                       # Матриця покриття вимог BL тестами
│   ├── ui-scenarios.md                          # Перелік UI-сценаріїв та локаторів
│   ├── surefire-summary.md                      # Протокол запуску тестів
│   ├── review.md                                # Протокол code review за чек-листом §5.3
│   └── retro.md                                 # Протокол ретроспективи
├── docs/sprint5/                                # Спринт 5: регресія v2 та звіт про якість продукту
│   ├── README.md                                # Навігація артефактів Спринту 5
│   ├── regression-plan.md                       # План регресії та критерії go/no-go (до прогону)
│   ├── surefire-v1/                             # Збережені звіти Surefire базової версії v1.0.0
│   ├── quality-report.md                        # Звіт про якість продукту (титул, резюме, розд. 1–9)
│   ├── presentation-structure.md                # Структура презентації захисту (10 слайдів)
│   └── tasks.md                                 # Таблиця розподілу задач Спринту 5
├── selenium-ide/                                # Записані сценарії Selenium IDE (*.side) та Java-експорт
└── src/
    ├── main/java/ua/kpi/tzyapz/finkit/          # Модуль бізнес-логіки v1 (LoanCalculator, AccountLedger, TransferValidator)
    └── test/java/ua/kpi/tzyapz/finkit/
        ├── AccountLedgerTest.java               # Юніт-тести BL-70, BL-80
        ├── LoanCalculatorTest.java              # Юніт-тести BL-10, BL-20, BL-30
        ├── TransferValidatorTest.java           # Юніт-тести BL-40, BL-50
        └── ui/                                  # Selenium WebDriver UI-тести (@Tag("ui"), 7 сценаріїв)
            ├── ParaBankTransfersUiTest.java     # Сценарії 1–4 (TC-005, TC-035, TC-017, TC-019)
            └── AdditionalCabinetUiTests.java    # Сценарії 5–7 (TC-012/013, TC-017-SAV, TC-021)
```

## 5. Команда та автори тестів (Спринт 4)
- **Фризюк Денис** (Керівник тестування) — `AccountLedgerTest.java` (BL-70/80, 7 методів), план покриття BL, інфраструктура репозиторію, `README.md`, розділ «Автоматизація» досьє (`docs/sprint4/README.md`), `surefire-summary.md`, code review (`docs/sprint4/review.md`).
- **Обозюк Олександр** (Тест-аналітик) — матриця покриття BL, `LoanCalculatorTest.java` (BL-10/20/30), UI-сценарії та WebDriver-тести.
- **Мельниченко Артемій** (Інженер з тестування) — `TransferValidatorTest.java` (BL-40), запис та експорт Selenium IDE, WebDriver-тести.
- **Лапінський Вадим** (Скрам-майстер / Рецензент) — `TransferValidatorTest.java` (BL-50), таблиця задач, code review тестів та баг-репортів, протокол ретро.
