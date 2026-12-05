# Досьє якості v4 — Розділ «Автоматизація» (Спринт 4)

- **Команда:** «ФінКит» (`lapinskyivadym/bank_official`, 4 учасники)
- **Продукт:** П2 «ФінКит» — система онлайн-банкінгу для фізичних осіб (модуль бізнес-логіки `ua.kpi.tzyapz.finkit` `v1.0.0`, demo: `parabank.parasoft.com`)
- **Відповідальний за зведення інкременту (Керівник тестування):** Фризюк Денис
- **Дата контрольної ревізії:** 05.12.2026
- **Посилання:**
  - Репозиторій автотестів: [https://github.com/lapinskyivadym/bank_official](https://github.com/lapinskyivadym/bank_official)
  - Відкриті дефекти модуля `v1` (мітка `module`): [GitHub Issues — label:module](https://github.com/lapinskyivadym/bank_official/issues?q=is%3Aissue+is%3Aopen+label%3Amodule)
  - Усі записи Спринту 4: [GitHub Issues — module (all)](https://github.com/lapinskyivadym/bank_official/issues?q=is%3Aissue+label%3Amodule)

---

## 1. Склад інкременту (навігація по артефактах Спринту 4)

| Артефакт | Розташування | Відповідальний | Опис |
|---|---|---|---|
| README репозиторію | [`../../README.md`](../../README.md) | Фризюк Д. (КТ) | Вимоги до середовища, команди збірки та запуску юніт-/UI-тестів, структура, автори |
| Розділ «Автоматизація» досьє v4 | [`README.md`](README.md) *(цей файл)* | Фризюк Д. (КТ) | Виконання нормативу (план/факт), зведення покриття, реєстр дефектів із severity/priority, висновок щодо `v1` |
| Матриця покриття вимог | [`coverage-matrix.md`](coverage-matrix.md) | Фризюк Д. (КТ), Обозюк О. (ТА) | Звірка `BL-10`…`BL-80` із `SRS-1.1.md`, простежуваність усіх 20 юніт- та 7 UI-тестів |
| Протокол запуску Surefire | [`surefire-summary.md`](surefire-summary.md) | Фризюк Д. (КТ) | Фактичні результати `mvn clean test` (`54` запуски) і `mvn clean test -DexcludedGroups=none` (`61` запуск) |
| Опис UI-сценаріїв | [`ui-scenarios.md`](ui-scenarios.md) | Обозюк О. (ТА) | Кроки, локатори, очікувані результати та ID кейсів для сценаріїв 1–7 |
| Проєкт та експорт Selenium IDE | [`../../selenium-ide/finkit.side`](../../selenium-ide/finkit.side), [`TC005LoginTest.java`](../../selenium-ide/export/TC005LoginTest.java) | Мельниченко А. (ІТ) | Записаний сценарій `TC005_Login` із перевірками й очікуваннями та Java-чернетка |
| Протокол рецензування (Code Review) | [`review.md`](review.md) | Фризюк Д. (КТ) | Перевірка тестів та артефактів за 8-пунктовим чек-листом (§5.3) і підтвердження виправлень |
| Таблиця розподілу задач | [`tasks.md`](tasks.md) | Лапінський В. (СМ), Фризюк Д. (КТ) | Декомпозиція робіт Спринту 4, оцінки, фактичні трудовитрати, статуси та рецензенти |
| Авторство та перші коміти | [`authors.md`](authors.md) | Усі учасники | Закріплення класів юніт-тестів і перших комітів учасників команди |
| Протокол ретроспективи | [`retro.md`](retro.md) | Лапінський В. (СМ) | Підсумки Спринту 4 за форматом Start / Stop / Continue та план дій на Спринт 5 |

---

## 2. Виконання нормативу Спринту 4 (план / факт для команди з 4 осіб, §6)

| Показник нормативу (§6) | Норматив (4 особи) | План команди | Факт у репозиторії | Статус |
|---|---:|---:|---:|---|
| **Юніт-тестів JUnit 5** *(кожен параметризований метод = 1 тест)* | `≥ 16` | `20` | **`20`** *(+ 2 зразкові у `ExampleTest`; усього `54` запуски JUnit)* | ✅ Виконано (125 %) |
| **Індивідуальний внесок у юніт-тести** *(методів на учасника)* | `≥ 3` | `≥ 3` | Фризюк Д. — **7**, Обозюк О. — **6**, Мельниченко А. — **4**, Лапінський В. — **3** | ✅ Виконано усіма |
| **Знайдених закладених дефектів модуля `v1`** *(із 6 можливих, звіт + червоний тест)* | `≥ 4` | `≥ 4` | **`6 із 6`** закладених дефектів модуля (`BUG-008`…`BUG-011`, `BUG-013`, `BUG-014`) | ✅ Виконано (100 % дефектів) |
| **Сценаріїв у Selenium IDE** *(файл `*.side` + Java-експорт)* | `1–2` | `1` | **`1`** (`selenium-ide/finkit.side` — `TC005_Login` + `export/TC005LoginTest.java`) | ✅ Виконано |
| **UI-сценаріїв Selenium WebDriver** *(`@Tag("ui")`, за кейсами Спринту 3)* | `≥ 6` | `6 (+1 запас)` | **`7`** (`4` у `ParaBankTransfersUiTest` + `3` у `AdditionalCabinetUiTests`, **7/7 Passed**) | ✅ Виконано (117 %) |

---

## 3. Зведення покриття вимог BL та UI-сценаріїв

### 3.1. Покриття модуля бізнес-логіки (`BL-10` … `BL-80`)

Повна матриця «BL-вимога → правило → метод → тест → межі → автор → рецензент» зі звіркою проти [`docs/sprint2/SRS-1.1.md`](../sprint2/SRS-1.1.md) наведена у [`coverage-matrix.md`](coverage-matrix.md).

| Клас модуля `v1.0.0` | Вимоги SRS 1.1 | Тест-клас | К-сть тест-методів | К-сть запусків JUnit | Результат на `v1.0.0` |
|---|---|---|---:|---:|---|
| `LoanCalculator` | `BL-10`, `BL-20`, `BL-30` | `LoanCalculatorTest` | 6 | 18 | 13 Passed, **4 Failures** (`BUG-011`), **1 Error** (`BUG-010`) |
| `TransferValidator` | `BL-40`, `BL-50` *(та аналіз `BL-60`)* | `TransferValidatorTest` | 7 | 24 | 21 Passed, **3 Failures** (`BUG-013`, `BUG-014`); `BL-60` (MOD-97) не реалізовано у `v1` |
| `AccountLedger` | `BL-70`, `BL-80` | `AccountLedgerTest` | 7 | 10 | 8 Passed, **2 Failures** (`BUG-008`, `BUG-009`); потокобезпечність не реалізовано у `v1` |
| *(Еталонні приклади)* | `BL-10`, `BL-40` | `ExampleTest` | 2 | 2 | 2 Passed |
| **Усього** | **`BL-10` … `BL-80`** | **4 класи** | **22** *(20 командних)* | **54** | **44 Passed, 9 Failures, 1 Error** |

### 3.2. Автоматизовані UI-сценарії (7 тест-методів WebDriver + 1 проєкт Selenium IDE)

Детальні кроки та локатори описано у [`ui-scenarios.md`](ui-scenarios.md):

1. **`TC-005` (`F-20`)** — `ParaBankTransfersUiTest.validLoginOpensAccountOverview` (+ запис `TC005_Login` у `finkit.side`): успішний вхід клієнта та відкриття `Accounts Overview` — **✅ Passed**.
2. **`TC-035` (`F-120`)** — `ParaBankTransfersUiTest.logoutProtectsOverview`: завершення сеансу `Log Out` та блокування прямого доступу до захищеного URL — **✅ Passed**.
3. **`TC-017` (`F-60`)** — `ParaBankTransfersUiTest.savingsAccountReceivesOpeningDeposit`: відкриття ощадного рахунку з перерахунком балансу джерела (`-100.00`) і нового рахунку (`100.00`) — **✅ Passed**.
4. **`TC-019` (`BL-40`, `F-70`)** — `ParaBankTransfersUiTest.transfersOneCentBetweenOwnAccounts`: переказ мінімальної суми `0.01` між власними рахунками з перевіркою обох балансів — **✅ Passed**.
5. **`TC-012 / TC-013` (`F-40`, `F-50`, `GUI-40`)** — `AdditionalCabinetUiTests.accountsOverviewAndAccountDetailsFilter`: таблиця огляду рахунків (`Balance`, `Available Amount`, `Total`), перехід у `Account Details` та фільтрація транзакцій — **✅ Passed**.
6. **`TC-017-SAV` (`F-60`, `GUI-40`)** — `AdditionalCabinetUiTests.openNewAccountSuccessfully`: оформлення нового рахунку типу `SAVINGS` у кабінеті клієнта з перевіркою номера рахунку — **✅ Passed**.
7. **`TC-021` (`F-70`, `GUI-50`)** — `AdditionalCabinetUiTests.invalidTransferAmountShowsValidationError`: валідація помилки при введенні нечислової суми (`"abc"`) у формі `Transfer Funds` — **✅ Passed**.

---

## 4. Підсумок протоколу запуску Surefire

Повний протокол із покласовим розбиттям міститься у [`surefire-summary.md`](surefire-summary.md):

- **Модульний набір (`mvn clean test`):**
  `Tests run: 54, Failures: 9, Errors: 1, Skipped: 0` (~0.25 с).
  Усі 44 коректні перевірки стабільно проходять; усі **10 падінь** (`9 Failures` + `1 Error`) зумовлені виключно 6 закладеними дефектами модуля `v1.0.0` і залишені «червоними» відповідно до §4.9 методичних вказівок.
- **Повний набір (`mvn clean test -DexcludedGroups=none`):**
  `Tests run: 61, Failures: 9, Errors: 1, Skipped: 0` (~54 с; усі **7 із 7 WebDriver UI-тестів проходять без жодної помилки**).

---

## 5. Перелік виявлених дефектів модуля `v1.0.0` (узгоджено з GitHub Issues)

Класифікацію `Severity` та `Priority` наведено **у точній відповідності до відкритих звітів у GitHub Issues** команди (мітка `module`):

| ID дефекту | GitHub Issue | Вимога SRS 1.1 | Тест-клас і метод, що фіксує дефект | Severity (в Issue) | Priority (мітка / поле Issue) | Суть дефекту в коді `v1.0.0` | Автор звіту |
|---|---|---|---|---|---|---|---|
| **BUG-008** | [#9](https://github.com/lapinskyivadym/bank_official/issues/9) | `BL-70` | `AccountLedgerTest.withdrawExactlyWholeBalanceIsAllowed` | **Normal** | **P3** | У `AccountLedger.withdraw` умова `value.compareTo(balance) >= 0` замість `> 0` відхиляє списання суми, що рівно дорівнює балансу (`IllegalStateException`). | Фризюк Д. |
| **BUG-009** | [#10](https://github.com/lapinskyivadym/bank_official/issues/10) | `BL-80` | `AccountLedgerTest.historyKeepsOperationOrder` | **Minor** | **P3** | У `AccountLedger.history()` виклик `Collections.reverse(copy)` повертає операції у зворотному порядку замість порядку виконання. | Фризюк Д. |
| **BUG-010** | [#16](https://github.com/lapinskyivadym/bank_official/issues/16) | `BL-30` | `LoanCalculatorTest.monthsBoundaries[2]` (`months = 3`) | **Major** | **P3** *(у тексті: `High`)* | У `LoanCalculator.validate` умова `months <= MIN_MONTHS` замість `< MIN_MONTHS` відхиляє мінімально допустимий строк кредиту `3` місяці (`IllegalArgumentException`). | Обозюк О. |
| **BUG-011** | [#17](https://github.com/lapinskyivadym/bank_official/issues/17) | `BL-10`, `BL-30` | `LoanCalculatorTest.monthlyPaymentMatchesFormula[2],[4]`, `rateBoundaries[2],[3]` | **Major** | **P2** *(у тексті: `High`)* | У `LoanCalculator.monthlyPayment` місячна ставка проміжно округлюється до 4 знаків (`divide(..., 4, HALF_UP)`) і переводиться у `double`, що дає похибку щомісячного платежу на ставках `5 %`, `7 %`, `40 %`. | Обозюк О. |
| **BUG-013** | [#12](https://github.com/lapinskyivadym/bank_official/issues/12) | `BL-40` | `TransferValidatorTest.dailyLimitBoundaries[2],[5]` | **Major** | **P2** | У `TransferValidator.validate` умова `todaySpent.add(amount).compareTo(DAILY_LIMIT) >= 0` замість `> 0` блокує переказ при точному досягненні денного ліміту `50 000.00` грн. | Мельниченко А. |
| **BUG-014** | [#15](https://github.com/lapinskyivadym/bank_official/issues/15) | `BL-50` | `TransferValidatorTest.invalidRecipientIban` | **Major** | **P2** | У `TransferValidator.validate` відсутня перевірка `isValidIban(toIban)`: переказ із невалідним IBAN одержувача повертає `[]` замість `[INVALID_TO_IBAN]`. | Лапінський В. |

*Примітка щодо закритого запису [#18](https://github.com/lapinskyivadym/bank_official/issues/18) (`BL-20`, `Severity: Minor`, `Priority: P2 / Medium`):* закритий у трекері (`closed`), оскільки окремого дефекту у формулі `LoanCalculator.totalInterest` немає (тест на `100 000 / 12 % / 12` повертає очікувані `6618.56`), а залежність від точності `monthlyPayment` покривається звітом `BUG-011` (`#17`).

### Статистика 6 відкритих дефектів модуля `v1.0.0` (за GitHub Issues):
- **За критичністю (`Severity`):**
  - `Critical`: **0**
  - `Major`: **4** (`BUG-010` #16, `BUG-011` #17, `BUG-013` #12, `BUG-014` #15)
  - `Normal`: **1** (`BUG-008` #9)
  - `Minor`: **1** (`BUG-009` #10)
- **За пріоритетом (`Priority`):**
  - `P2`: **3** (`BUG-011` #17, `BUG-013` #12, `BUG-014` #15)
  - `P3`: **3** (`BUG-008` #9, `BUG-009` #10, `BUG-010` #16)

---

## 6. Висновок про стан модуля `ua.kpi.tzyapz.finkit` версії `v1.0.0`

За результатами контрольного прогону автотестів у Спринті 4 встановлено, що **модуль бізнес-логіки «ФінКит» версії `v1.0.0` НЕ ГОТОВИЙ до промислового випуску** і потребує доопрацювання до версії `v2.0.0`:

1. **Суттєві функціональні та розрахункові дефекти (`Major` — 4 дефекти):**
   - відсутність валідації IBAN рахунку-одержувача у `TransferValidator.validate` (**BUG-014**, #15) дозволяє провести переказ із некоректними реквізитами;
   - проміжне округлення місячної ставки до 4 знаків і обчислення у `double` в `LoanCalculator.monthlyPayment` (**BUG-011**, #17) спотворює розрахунок ануїтетного платежу на граничних і некратних ставках (`5 %`, `7 %`, `40 %`);
   - помилки граничних умов строгих/нестрогих нерівностей блокують переказ рівно на межі денного ліміту `50 000.00` грн (**BUG-013**, #12) та оформлення кредиту на мінімальний строк `3` місяці (**BUG-010**, #16).
2. **Обмеження операцій за рахунком та представлення історії (`Normal` — 1, `Minor` — 1):**
   - клієнт не може списати весь доступний залишок однією операцією через `>=` у `AccountLedger.withdraw` (**BUG-008**, #9, `Normal`);
   - `AccountLedger.history()` повертає записи у зворотному порядку (**BUG-009**, #10, `Minor`);
   - уточнені у `SRS-1.1.md` вимоги `BL-60` (контрольні розряди IBAN за `MOD-97`) та потокобезпечності `AccountLedger` (`BL-80`) у коді `v1.0.0` ще не реалізовані.

**Готовність до Спринту 5 (Регресія):** сформований регресійний пакет із **20 командних юніт-тестів** (54 запуски JUnit) та **7 стабільних UI-тестів WebDriver** повністю готовий до автоматичної перевірки виправлень у модулі `v2.0.0`.
