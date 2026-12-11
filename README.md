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
  - Журнал регресії «до/після» (67 кейсів + аркуш «Підсумок»): [`docs/sprint5/regression-log.xlsx`](docs/sprint5/regression-log.xlsx)
  - Матриця простежуваності (41 вимога `SRS-1.1.md` + «Непокриті»): [`docs/sprint5/traceability-matrix.xlsx`](docs/sprint5/traceability-matrix.xlsx)
  - Збережені звіти Surefire `v1.0.0` та `v2.0.0`: [`docs/sprint5/surefire-v1/`](docs/sprint5/surefire-v1/), [`docs/sprint5/surefire-v2/`](docs/sprint5/surefire-v2/)
  - Новий регресійний дефект `BUG-015` ([#20](https://github.com/lapinskyivadym/bank_official/issues/20)): [`docs/sprint5/defects-regression.md`](docs/sprint5/defects-regression.md)
  - Зведений «Звіт про якість продукту» (`NO-GO`): [`docs/sprint5/quality-report.md`](docs/sprint5/quality-report.md) · [`.docx`](docs/sprint5/quality-report.docx) · [`.pdf`](docs/sprint5/quality-report.pdf)
  - Презентація до захисту (10 слайдів): [`docs/sprint5/presentation.pptx`](docs/sprint5/presentation.pptx) · [`docs/sprint5/presentation.pdf`](docs/sprint5/presentation.pdf) ([структура](docs/sprint5/presentation-structure.md))
  - Чекліст внутрішньої рецензії, ретроспектива семестру, задачі: [`docs/sprint5/review-checklist.md`](docs/sprint5/review-checklist.md), [`docs/sprint5/retro-semester.md`](docs/sprint5/retro-semester.md), [`docs/sprint5/tasks.md`](docs/sprint5/tasks.md)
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
├── docs/sprint5/                                # Спринт 5: регресія v2.0.0 та звіт про якість продукту
│   ├── README.md                                # Навігація артефактів Спринту 5 (§7)
│   ├── regression-plan.md                       # План регресії та критерії go/no-go (до прогону)
│   ├── regression-log.xlsx                      # Журнал регресії «до/після» (67 кейсів + «Підсумок»)
│   ├── traceability-matrix.xlsx                 # Матриця простежуваності (41 вимога + «Непокриті»)
│   ├── surefire-v1/                             # Збережені звіти Surefire базової версії v1.0.0
│   ├── surefire-v2/                             # Збережені звіти Surefire релізної версії v2.0.0
│   ├── defects-regression.md                    # Звіт про регресійний дефект BUG-015 (Issue #20)
│   ├── quality-report.md (.docx, .pdf)          # Звіт про якість продукту (титул, резюме, розд. 1–9)
│   ├── presentation.pptx (.pdf)                 # Фінальна презентація захисту (10 слайдів, 15 хв)
│   ├── presentation-structure.md                # Послайдова структура та ротація доповідачів
│   ├── review-checklist.md                      # Чекліст внутрішньої рецензії Скрам-майстра
│   ├── retro-semester.md                        # Протокол ретроспективи семестру (Спринти 1–5)
│   └── tasks.md                                 # Таблиця розподілу задач Спринту 5
├── selenium-ide/                                # Записані сценарії Selenium IDE (*.side) та Java-експорт
└── src/
    ├── main/java/ua/kpi/tzyapz/finkit/          # Модуль бізнес-логіки v2.0.0 (LoanCalculator, AccountLedger, TransferValidator)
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
