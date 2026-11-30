# Проєкт «ФінКит» — Спринт 4: Автоматизація (JUnit 5 та Selenium WebDriver)

Репозиторій автотестів для модуля бізнес-логіки `ua.kpi.tzyapz.finkit` (v1) та веб-інтерфейсу ParaBank.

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

## 3. Звіти про виконання
- Детальні звіти Maven Surefire генеруються після запуску у папці `target/surefire-reports/` (`*.txt` та `TEST-*.xml`).
- Зведений протокол запуску та перелік знайдених дефектів модуля: [`docs/sprint4/surefire-summary.md`](docs/sprint4/surefire-summary.md).

## 4. Структура репозиторію
```text
├── pom.xml                                      # Конфігурація Maven, JUnit 5.10.2, Selenium 4.21.0
├── docs/sprint4/
│   ├── authors.md                               # Ролі учасників у Спринті 4
│   ├── tasks.md                                 # Таблиця розподілу задач
│   ├── coverage-matrix.md                       # Матриця покриття вимог BL тестами
│   ├── ui-scenarios.md                          # Перелік UI-сценаріїв та локаторів
│   ├── surefire-summary.md                      # Протокол запуску тестів
│   └── retro.md                                 # Протокол ретроспективи
├── selenium-ide/                                # Записані сценарії Selenium IDE (*.side) та Java-експорт
└── src/
    ├── main/java/ua/kpi/tzyapz/finkit/          # Модуль бізнес-логіки v1 (LoanCalculator, AccountLedger, TransferValidator)
    └── test/java/ua/kpi/tzyapz/finkit/
        ├── AccountLedgerTest.java               # Юніт-тести BL-70, BL-80
        ├── LoanCalculatorTest.java              # Юніт-тести BL-10, BL-20, BL-30
        ├── TransferValidatorTest.java           # Юніт-тести BL-40, BL-50
        └── ui/                                  # Selenium WebDriver UI-тести (@Tag("ui"))
```

## 5. Команда та автори тестів (Спринт 4)
- **Фризюк Денис** (Керівник тестування) — `AccountLedgerTest.java` (BL-70/80), інфраструктура репозиторію, `README.md`, `surefire-summary.md`.
- **Обозюк Олександр** (Тест-аналітик) — матриця покриття BL, `LoanCalculatorTest.java` (BL-10/20/30), UI-сценарії та WebDriver-тести.
- **Мельниченко Артемій** (Інженер з тестування) — `TransferValidatorTest.java` (BL-40), запис та експорт Selenium IDE, WebDriver-тести.
- **Лапінський Вадим** (Скрам-майстер / Рецензент) — `TransferValidatorTest.java` (BL-50), таблиця задач, code review тестів та баг-репортів, протокол ретро.
