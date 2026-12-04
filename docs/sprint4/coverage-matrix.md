# Матриця покриття вимог автотестами — Спринт 4 («ФінКит», модуль `v1.0.0`)

- **Продукт:** П2 «ФінКит» (`ua.kpi.tzyapz.finkit`, версія модуля `v1.0.0`, demo: ParaBank)
- **Джерела вимог:** виправлена специфікація [`docs/sprint2/SRS-1.1.md`](../sprint2/SRS-1.1.md) (розділ 5: `BL-10` … `BL-80`), тест-кейси Спринту 3 [`docs/sprint3/test-cases.xlsx`](../sprint3/test-cases.xlsx) та контракт публічного API модуля `v1.0.0`
- **План покриття та розподіл (КТ):** Фризюк Денис · **Аналіз меж (ТА):** Обозюк Олександр · **Рецензування:** Лапінський Вадим, Фризюк Денис ([`docs/sprint4/review.md`](review.md))

Позначки: 🔴 — закладений дефект модуля `v1.0.0` (тест обґрунтовано падає на `v1`, зареєстровано звіт у GitHub Issues з міткою `module`).

---

## 1. Звірка правил бізнес-логіки у `SRS-1.1.md` та API модуля `v1.0.0`

Перед фінальним зведенням матриці кожну вимогу розділу 5 [`SRS-1.1.md`](../sprint2/SRS-1.1.md) звірено з поставленим кодом модуля `v1.0.0`:

1. **`BL-10` та `BL-20` (ануїтетний платіж і переплата):** у `SRS-1.1.md` переплата визначається як $A \cdot n - P$, де $A$ — **округлений** результат `BL-10` (`HALF_UP` до копійок), а проміжні обчислення у `BL-10` не округлюються. У `LoanCalculator.totalInterest` формулу $A \cdot n - P$ реалізовано коректно. На еталонному наборі `100 000 грн / 12 % / 12 міс.` місячна ставка $i = 0.01$ точна, тому $A = 8884.88$ і `totalInterestEqualsPaymentTimesMonthsMinusPrincipal` (`6618.56`) проходить (`✅ Passed`). Розбіжності переплати на інших ставках (зафіксовані в Issue #18 / `BUG-012`) є прямим наслідком проміжного округлення місячної ставки до 4 знаків у `monthlyPayment` (**BUG-011**, Issue #17).
2. **`BL-60` (контрольні розряди IBAN за алгоритмом MOD-97):** у Спринті 2 (дефект вимог №7) нетестовану вимогу про онлайн-перевірку рахунку в реєстрі НБУ без мережі замінено у `SRS-1.1.md` на локальну перевірку контрольної суми IBAN за алгоритмом `MOD-97`. У поставленому модулі `v1.0.0` перевірка `MOD-97` ще не реалізована — метод `TransferValidator.isValidIban` перевіряє лише структурний формат `"UA" + 27 цифр` (`BL-50`). Це зафіксовано окремим рядком матриці нижче.
3. **`BL-70` (виняток при овердрафті у `AccountLedger.withdraw`):** у `SRS-1.1.md` (виправлення №8 Спринту 2, виконане до отримання коду модуля) очікуваний виняток овердрафту названо `InsufficientFundsException`. У поставленому пакеті `ua.kpi.tzyapz.finkit` (`v1.0.0`) такого класу не існує (звернення до нього унеможливило б компіляцію тестів), а Javadoc-контракт `AccountLedger.withdraw` визначає стандартний `IllegalStateException` зі збереженням балансу. Тест `withdrawAboveBalanceIsRejected` перевіряє саме контрактний `IllegalStateException` і незмінність балансу.
4. **`BL-80` (історія операцій та потокобезпечність `AccountLedger`):** у `SRS-1.1.md` (виправлення №12 Спринту 2) розмиту вимогу безвідмовності конкретизовано як потокобезпечність (`thread-safe`) паралельних викликів `deposit`/`withdraw`. Натомість у поставленому модулі `v1.0.0` (README і Javadoc `AccountLedger`) за `BL-80` закріплено збереження хронологічного порядку записів `LedgerEntry` у `history()` та незмінюваність повернутого списку (де тест `historyKeepsOperationOrder` виявляє закладений дефект **BUG-009**, Issue #10). Обидва аспекти `BL-80` відображено в матриці.

---

## 2. Матриця покриття юніт-тестами JUnit 5

### 2.1. `LoanCalculator` (`src/test/java/ua/kpi/tzyapz/finkit/LoanCalculatorTest.java`)

| ID вимоги | Правило специфікації | Метод модуля | Тест-метод у класі | Тестові дані та граничні значення | Тип перевірки | Автор | Рецензент | Статус на `v1` |
|---|---|---|---|---|---|---|---|---|
| **BL-10** | $A = P \cdot i / (1 - (1+i)^{-n})$, $i = r/12/100$, без проміжного округлення, результат `HALF_UP` (2 знаки) | `monthlyPayment` | `monthlyPaymentMatchesFormula` (`@ParameterizedTest`, 4 набори) | `100000/12%/12 → 8884.88` ✔; 🔴 `100000/7%/12 → 8652.67` (факт `8650.83`); `50000/15%/24 → 2424.33` ✔; 🔴 `1000000/40%/60 → 38751.64` (факт `38725.09`) | норм. / точність | Обозюк О. | Лапінський В., Фризюк Д. ([рев'ю](review.md)) | ❌ Failed (**BUG-011**, #17) |
| **BL-20** | Переплата $= A \cdot n - P$, де $A$ — округлений платіж BL-10 (`HALF_UP`, 2 знаки) | `totalInterest` | `totalInterestEqualsPaymentTimesMonthsMinusPrincipal` (`@Test`) | `100000/12%/12`: $8884.88 \times 12 - 100000 = 6618.56$ | норм. | Обозюк О. | Лапінський В. | ✅ Passed *(див. примітку про BUG-012 #18)* |
| **BL-30** | Сума кредиту $P \in [1\,000;\; 1\,000\,000]$ грн включно, інакше `IllegalArgumentException` | `monthlyPayment` | `principalBoundaries` (`@ParameterizedTest`, 4 набори) | `999.99 → IAE`; `1000 → 88.85` ✔; `1000000 → 88848.79` ✔; `1000000.01 → IAE` | межі (з обох боків) | Обозюк О. | Лапінський В. | ✅ Passed |
| **BL-30** | Строк кредиту $n \in [3;\; 60]$ міс. включно, інакше `IllegalArgumentException` | `monthlyPayment` | `monthsBoundaries` (`@ParameterizedTest`, 4 набори) | `2 → IAE`; 🔴 `3 → 3400.22` (кидає `IAE`); `60 → 222.44` ✔; `61 → IAE` | межі (з обох боків) | Обозюк О. | Лапінський В., Фризюк Д. ([рев'ю](review.md)) | ❌ Error (**BUG-010**, #16) |
| **BL-30** | Річна ставка $r \in [5;\; 40]\,\%$ включно, інакше `IllegalArgumentException` | `monthlyPayment` | `rateBoundaries` (`@ParameterizedTest`, 4 набори) | `4.99 → IAE`; 🔴 `5 → 8560.75` (факт `8562.58`); `40 → перевірка межі` *(див. зауваження у [`review.md`](review.md))*; `40.01 → IAE` | межі (з обох боків) | Обозюк О. | Лапінський В., Фризюк Д. ([рев'ю](review.md)) | ❌ Failed (**BUG-011**, #17) |
| **BL-30** | Заборонений вхід `null` для суми або ставки → `IllegalArgumentException` | `monthlyPayment`, `totalInterest` | `nullArgumentsThrow` (`@Test`) | `(null, 12, 12)` та `(100000, null, 12)` для обох методів → `IAE` | негат. / винятки | Обозюк О. | Лапінський В. | ✅ Passed |

### 2.2. `TransferValidator` (`src/test/java/ua/kpi/tzyapz/finkit/TransferValidatorTest.java`)

| ID вимоги | Правило специфікації | Метод модуля | Тест-метод у класі | Тестові дані та граничні значення | Тип перевірки | Автор | Рецензент | Статус на `v1` |
|---|---|---|---|---|---|---|---|---|
| **BL-40** | Сума переказу `amount > 0`, інакше `AMOUNT_NOT_POSITIVE` | `validate` | `nonPositiveAmountIsRejected` (`@ParameterizedTest`, 4 набори) | `-1`, `-0.01`, `0` → `[AMOUNT_NOT_POSITIVE]`; `0.01` → `[]` ✔ | межі (з обох боків) | Мельниченко А. | Лапінський В. | ✅ Passed |
| **BL-40** | Достатність коштів `amount ≤ balance`, інакше `INSUFFICIENT_FUNDS` | `validate` | `amountAboveBalanceIsRejected` (`@ParameterizedTest`, 3 набори) | при `balance = 1000`: `999.99` → `[]` ✔; `1000` → `[]` ✔; `1000.01` → `[INSUFFICIENT_FUNDS]` | межі (з обох боків) | Мельниченко А. | Лапінський В. | ✅ Passed |
| **BL-40** | Денний ліміт `todaySpent + amount ≤ 50 000` грн включно, інакше `DAILY_LIMIT_EXCEEDED` | `validate` | `dailyLimitBoundaries` (`@ParameterizedTest`, 6 наборів) | `spent=0`: `49999.99` ✔, 🔴 `50000.00` ✔ (факт `DAILY_LIMIT_EXCEEDED`), `50000.01` ✗; `spent=30000`: `19999.99` ✔, 🔴 `20000.00` ✔ (факт `DAILY_LIMIT_EXCEEDED`), `20000.01` ✗ | межі (з обох боків) | Мельниченко А. | Лапінський В., Фризюк Д. ([рев'ю](review.md)) | ❌ Failed (**BUG-013**, #12) |
| **BL-40** | Рахунки різні (`fromIban ≠ toIban`), інакше `SAME_ACCOUNT` | `validate` | `sameAccountIsRejected` (`@ParameterizedTest`, 2 набори) | `to == from` → `[SAME_ACCOUNT]`; `to != from` → `[]` ✔ | негат. / норм. | Мельниченко А. | Лапінський В. | ✅ Passed |
| **BL-50** | Формат українського IBAN: `"UA"` + 27 цифр (рівно 29 символів) | `isValidIban` | `ibanFormat` (`@ParameterizedTest`, 7 наборів) | 29 симв. (`UA`+27 цифр) → `true`; 28 і 30 симв., малі `ua`, літера в цифрах, `""`, `null` → `false` | межі довжини / формат | Лапінський В. | Фризюк Д. ([рев'ю](review.md)) | ✅ Passed |
| **BL-50** | Невалідний IBAN відправника повертає `INVALID_FROM_IBAN` | `validate` | `invalidSenderIban` (`@Test`) | `from = "UA123"`, валідний `to` → `[INVALID_FROM_IBAN]` | негат. | Лапінський В. | Фризюк Д. ([рев'ю](review.md)) | ✅ Passed |
| **BL-50** | 🔴 Невалідний IBAN одержувача повертає `INVALID_TO_IBAN` | `validate` | `invalidRecipientIban` (`@Test`) | валідний `from`, `to = "UA123"` → очікувано `[INVALID_TO_IBAN]`, фактично `[]` | негат. | Лапінський В. | Фризюк Д. ([рев'ю](review.md)) | ❌ Failed (**BUG-014**, #15) |
| **BL-60** | Локальна перевірка контрольних розрядів IBAN за алгоритмом `MOD-97` (`SRS-1.1.md`) | *(відсутній у `v1`)* | — *(покрито структурно через `ibanFormat` за BL-50)* | У модулі `v1.0.0` перевірка `MOD-97` не реалізована (`isValidIban` перевіряє лише шаблон `UA[0-9]{27}`) | пробіл реалізації `v1` | — | Фризюк Д. | ➖ Не реалізовано в API `v1` |

### 2.3. `AccountLedger` (`src/test/java/ua/kpi/tzyapz/finkit/AccountLedgerTest.java`)

| ID вимоги | Правило специфікації | Метод модуля | Тест-метод у класі | Тестові дані та граничні значення | Тип перевірки | Автор | Рецензент | Статус на `v1` |
|---|---|---|---|---|---|---|---|---|
| **BL-70** | Початковий стан рахунку: баланс `0.00` грн, історія операцій порожня | `balance`, `history` | `newLedgerIsEmpty` (`@Test`, `assertAll`) | новий `AccountLedger()` → `balance = 0.00`, `history().isEmpty() == true` | норм. | Фризюк Д. | Лапінський В. | ✅ Passed |
| **BL-70** | Послідовні поповнення і часткове списання коректно оновлюють баланс | `deposit`, `withdraw`, `balance` | `depositThenPartialWithdrawChangesBalance` (`@Test`) | `+500.00`, `-120.50` → `balance = 379.50` | норм. | Фризюк Д. | Лапінський В. | ✅ Passed |
| **BL-70** | Сума операції має бути строго додатною (`> 0`), інакше `IllegalArgumentException` | `deposit`, `withdraw` | `nonPositiveAmountsAreRejected` (`@ParameterizedTest`, 4 набори, `assertAll`) | `0`, `0.00`, `-0.01`, `-100` → `IllegalArgumentException` для обох методів | межі / негат. | Фризюк Д. | Лапінський В. | ✅ Passed |
| **BL-70** | Списання понад баланс (`amount > balance`) заборонено, баланс не змінюється *(див. п. 1.3 щодо типу винятку)* | `withdraw`, `balance` | `withdrawAboveBalanceIsRejected` (`@Test`) | баланс `100.00`, списання `100.01` → `IllegalStateException`, баланс лишається `100.00` | межі (`+0.01`) / негат. | Фризюк Д. | Лапінський В. | ✅ Passed |
| **BL-70** | 🔴 Списання рівно всього залишку (`amount == balance`) дозволено, баланс стає `0.00` | `withdraw`, `balance` | `withdrawExactlyWholeBalanceIsAllowed` (`@Test`) | баланс `100.00`, списання `100.00` → очікувано `0.00`, фактично кидає `IllegalStateException` | межа (`== balance`) | Фризюк Д. | Лапінський В. | ❌ Failed (**BUG-008**, #9) |
| **BL-80** | 🔴 Історія операцій `history()` зберігає хронологічний порядок виконання та баланс після кожної дії (контракт `v1`) | `history` | `historyKeepsOperationOrder` (`@Test`) | `+10`, `+20`, `-5` → очікувано `[+10 (10.00), +20 (30.00), -5 (25.00)]`, фактично зворотний порядок | норм. / порядок | Фризюк Д. | Лапінський В. | ❌ Failed (**BUG-009**, #10) |
| **BL-80** | Повернений список `history()` захищений від зовнішньої модифікації (контракт `v1`) | `history` | `historyIsUnmodifiable` (`@Test`) | `ledger.history().add(...)` → `UnsupportedOperationException` | негат. / інкапсуляція | Фризюк Д. | Лапінський В. | ✅ Passed |
| **BL-80** | Потокобезпечність (`thread-safe`) при паралельних `deposit`/`withdraw` (`SRS-1.1.md`) | `deposit`, `withdraw` | — *(аналіз коду `v1`)* | У класі `AccountLedger` (`v1.0.0`) відсутня синхронізація доступу до `balance` та `ArrayList entries` | звірка із SRS 1.1 | — | Фризюк Д. | ➖ Не реалізовано в `v1` |

---

## 3. Підсумок покриття юніт-тестами (норматив для 4 осіб: ≥ 16 тест-методів, ≥ 3 на учасника)

| Тест-клас | Автори | Тест-методів (за нормативом §6) | Запусків JUnit (Surefire) | Із них червоних (на `v1`) | Пов'язані звіти про дефекти |
|---|---|---:|---:|---:|---|
| `LoanCalculatorTest` | Обозюк О. (6) | 6 | 18 | 4 (3 Failures, 1 Error) | **BUG-010** (#16), **BUG-011** (#17) |
| `TransferValidatorTest` | Мельниченко А. (4), Лапінський В. (3) | 7 | 24 | 3 (3 Failures) | **BUG-013** (#12), **BUG-014** (#15) |
| `AccountLedgerTest` | Фризюк Д. (7) | 7 | 10 | 2 (2 Failures) | **BUG-008** (#9), **BUG-009** (#10) |
| **Разом (командні тести)** | **Усі 4 учасники (по 3–7 методів)** | **20** *(норматив ≥ 16)* | **52** | **9** | **6 із 6 закладених дефектів `v1`** |
| `ExampleTest` *(зразки з пакета `v1`)* | Стартовий модуль `v1` | 2 | 2 | 0 | — (`BL-10`, `BL-40` smoke) |
| **Усього в `mvn clean test`** | — | **22** | **54** | **9 (8 Failures, 1 Error)** | Відповідає [`surefire-summary.md`](surefire-summary.md) |

---

## 4. Покриття UI-сценаріїв (Selenium IDE та Selenium WebDriver)

Детальні описи сценаріїв наведено у [`docs/sprint4/ui-scenarios.md`](ui-scenarios.md), тест-кейси Спринту 3 — у [`docs/sprint3/test-cases.xlsx`](../sprint3/test-cases.xlsx).

| ID кейсу (Спринт 3) | Вимога SRS 1.1 | Сценарій | Інструмент / Клас | Тест-метод / проєкт | Автор | Рецензент | Статус |
|---|---|---|---|---|---|---|---|
| **TC-005** | `F-20`, `F-10` | Реєстрація, успішний вхід клієнта, перехід до `Accounts Overview` та вихід | Selenium IDE (`selenium-ide/finkit.side`) + експорт `TC005LoginTest.java` | `TC005_Login` | Мельниченко А. | Обозюк О. | ✅ Passed |
| **TC-005** | `F-20` | Успішний вхід зареєстрованого клієнта відкриває `Accounts Overview` | WebDriver (`ParaBankTransfersUiTest`) | `validLoginOpensAccountOverview` | Мельниченко А. | Лапінський В. | ✅ Passed |
| **TC-035** | `F-120` | Після `Log Out` пряме посилання на кабінет не відкриває рахунки | WebDriver (`ParaBankTransfersUiTest`) | `logoutProtectsOverview` | Мельниченко А. | Лапінський В. | ✅ Passed |
| **TC-017** | `F-60` | Відкриття ощадного рахунку (`SAVINGS`) із початковим внеском `100.00` | WebDriver (`ParaBankTransfersUiTest`) | `savingsAccountReceivesOpeningDeposit` | Мельниченко А. | Лапінський В. | ⚠️ Падає на стенді (`$515.50` замість `$1500.00` у `initialAccount`) |
| **TC-019** | `BL-40`, `F-70` | Переказ мінімальної додатної суми `0.01` між власними рахунками | WebDriver (`ParaBankTransfersUiTest`) | `transfersOneCentBetweenOwnAccounts` | Мельниченко А. | Лапінський В. | ⚠️ Падає на стенді (`$515.50` замість `$1500.00` у `initialAccount`) |
| **TC-012 / TC-014** | `F-40`, `F-50`, `GUI-40` | Огляд рахунків, деталі рахунку та фільтрація операцій (Сценарій 5 у `ui-scenarios.md`) | WebDriver *(заплановано за ТА)* | `accountsOverviewAndAccountDetailsFilter` | Обозюк О. | Фризюк Д. ([рев'ю](review.md)) | ⏳ Описано в `ui-scenarios.md`, очікує реалізації в `ui/` |
| **TC-021 / TC-022** | `F-70`, `GUI-50` | Переказ коштів між рахунками та валідація некоректної суми (Сценарій 7 у `ui-scenarios.md`) | WebDriver *(заплановано за ТА)* | `transferFundsBetweenOwnAccountsAndValidateInput` | Обозюк О. | Фризюк Д. ([рев'ю](review.md)) | ⏳ Описано в `ui-scenarios.md`, очікує реалізації в `ui/` |
