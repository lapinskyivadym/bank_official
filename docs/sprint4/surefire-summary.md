# Протокол запуску тестів (Surefire Summary) — Спринт 4

**Продукт / модуль:** П2 «ФінКит» (`ua.kpi.tzyapz.finkit`, версія модуля `v1.0.0`)
- **Дата контрольного запуску:** 04.12.2026
- **Відповідальний (Керівник тестування):** Фризюк Денис
- **Середовище:** Windows 11, JDK 21 (Eclipse Temurin `21.0.13`, цільовий реліз компіляції `Java 17` за `pom.xml`), Apache Maven `3.9.9`, JUnit Jupiter `5.10.2`, Selenium WebDriver `4.21.0`, Maven Surefire Plugin `3.2.5`
- **Повні звіти Surefire:** генеруються у `target/surefire-reports/*.txt` та `target/surefire-reports/TEST-*.xml`

---

## 1. Запуск модульних (юніт-) тестів

**Команда (з кореня репозиторію):**
```bash
mvn clean test
```
*(За замовчуванням у `pom.xml` групу `@Tag("ui")` виключено через `<excludedGroups>ui</excludedGroups>`, тому виконуються виключно швидкі автономні юніт-тести модуля).*

### 1.1. Зведений підсумок Surefire по класах

| Тест-клас | Тест-методів | Tests run | Failures | Errors | Skipped | Час, с |
|---|---:|---:|---:|---:|---:|---:|
| `ua.kpi.tzyapz.finkit.AccountLedgerTest` | 7 | 10 | 2 | 0 | 0 | 0.123 |
| `ua.kpi.tzyapz.finkit.LoanCalculatorTest` | 6 | 18 | 3 | 1 | 0 | 0.068 |
| `ua.kpi.tzyapz.finkit.TransferValidatorTest` | 7 | 24 | 3 | 0 | 0 | 0.061 |
| `ua.kpi.tzyapz.finkit.ExampleTest` *(зразки з пакета `v1`)* | 2 | 2 | 0 | 0 | 0 | 0.006 |
| **Разом (`mvn clean test`)** | **22** *(20 командних + 2 зразкові)* | **54** | **8** | **1** | **0** | **~0.26** |

**Підсумковий рядок Maven Surefire:**
```text
Tests run: 54, Failures: 8, Errors: 1, Skipped: 0
```

### 1.2. Перелік усіх «червоних» запусків та простежуваність до дефектів модуля `v1`

Усі **9 падінь** (`8 Failures` + `1 Error`) підтверджені звітами про закладені дефекти модуля `v1.0.0` у GitHub Issues (мітки `module`, `sprint:4`) і покривають **усі 6 із 6 закладених дефектів** модуля:

| № падіння | Тип у Surefire | Клас і тестовий метод (індекс набору) | Вимога SRS | Очікуваний результат (за SRS 1.1) | Фактичний результат (модуль `v1`) | ID дефекту / Issue |
|---:|---|---|---|---|---|---|
| 1 | `FAILURE` | `AccountLedgerTest.withdrawExactlyWholeBalanceIsAllowed` | `BL-70` | Списання `100.00` при балансі `100.00` проходить без винятку, баланс `0.00` | Кидає `IllegalStateException` (`value.compareTo(balance) >= 0`) | **BUG-008** ([#9](https://github.com/lapinskyivadym/bank_official/issues/9)) |
| 2 | `FAILURE` | `AccountLedgerTest.historyKeepsOperationOrder` | `BL-80` | Операції `+10`, `+20`, `-5` повертаються у хронологічному порядку виконання | Список розвернуто у зворотному порядку (`Collections.reverse`), перший елемент `-5.00` | **BUG-009** ([#10](https://github.com/lapinskyivadym/bank_official/issues/10)) |
| 3 | `ERROR` | `LoanCalculatorTest.monthsBoundaries[2]` (`10000, 12%, 3`) | `BL-30` | Мінімальна межа строку `months = 3` дозволена, платіж `3400.22` | Неочікуваний `IllegalArgumentException` (`months <= MIN_MONTHS`) | **BUG-010** ([#16](https://github.com/lapinskyivadym/bank_official/issues/16)) |
| 4 | `FAILURE` | `LoanCalculatorTest.monthlyPaymentMatchesFormula[2]` (`100000, 7%, 12`) | `BL-10` | Щомісячний платіж `8652.67` | `8650.83` (проміжне округлення `monthlyRate` до 4 знаків) | **BUG-011** ([#17](https://github.com/lapinskyivadym/bank_official/issues/17)) |
| 5 | `FAILURE` | `LoanCalculatorTest.monthlyPaymentMatchesFormula[4]` (`1000000, 40%, 60`) | `BL-10` | Щомісячний платіж `38751.64` | `38725.09` (проміжне округлення `monthlyRate` до 4 знаків) | **BUG-011** ([#17](https://github.com/lapinskyivadym/bank_official/issues/17)) |
| 6 | `FAILURE` | `LoanCalculatorTest.rateBoundaries[2]` (`100000, 5%, 12`) | `BL-10`, `BL-30` | На нижній межі ставки `5 %` платіж `8560.75` | `8562.58` (проміжне округлення `monthlyRate` до 4 знаків) | **BUG-011** ([#17](https://github.com/lapinskyivadym/bank_official/issues/17)) |
| 7 | `FAILURE` | `TransferValidatorTest.dailyLimitBoundaries[2]` (`spent=0, amount=50000.00`) | `BL-40` | Порожній список порушень `[]` (межа ліміту `50 000` включно) | `[DAILY_LIMIT_EXCEEDED]` (`compareTo(DAILY_LIMIT) >= 0`) | **BUG-013** ([#12](https://github.com/lapinskyivadym/bank_official/issues/12)) |
| 8 | `FAILURE` | `TransferValidatorTest.dailyLimitBoundaries[5]` (`spent=30000, amount=20000.00`) | `BL-40` | Порожній список порушень `[]` (`30000 + 20000 = 50000`) | `[DAILY_LIMIT_EXCEEDED]` (`compareTo(DAILY_LIMIT) >= 0`) | **BUG-013** ([#12](https://github.com/lapinskyivadym/bank_official/issues/12)) |
| 9 | `FAILURE` | `TransferValidatorTest.invalidRecipientIban` (`to = "UA123"`) | `BL-50` | Список порушень `[INVALID_TO_IBAN]` | Порожній список `[]` (`toIban` взагалі не перевіряється) | **BUG-014** ([#15](https://github.com/lapinskyivadym/bank_official/issues/15)) |

> **Примітка щодо узгодженості з матрицею покриття та звіту `BUG-012` ([#18](https://github.com/lapinskyivadym/bank_official/issues/18)):**
> Тест `LoanCalculatorTest.totalInterestEqualsPaymentTimesMonthsMinusPrincipal` (вимога `BL-20`, вхідні дані `100 000 грн / 12 % / 12 міс.`) у прогоні Surefire **проходить успішно (`✅ Passed`)**, оскільки для ставки `12 %` місячна частка `12 / 1200 = 0.01` має точне представлення з двома знаками після коми і не спотворюється дефектом `BUG-011`. Тому серед червоних тестів Surefire його немає; зареєстрований раніше Issue #18 (`BUG-012`) є похідним проявом кореневого дефекту `BUG-011` (`monthlyPayment`) на ставках, відмінних від кратних `1.2 %`.

---

## 2. Запуск повного набору (юніт-тести + UI-тести WebDriver)

**Команда:**
```bash
mvn test -DexcludedGroups=none
```

**Підсумок Surefire (разом із `ParaBankTransfersUiTest`):**
```text
Tests run: 58, Failures: 10, Errors: 1, Skipped: 0
```

**Деталізація по класу `ua.kpi.tzyapz.finkit.ui.ParaBankTransfersUiTest` (4 UI-тести):**
- `validLoginOpensAccountOverview` (`TC-005`) — **✅ Passed**
- `logoutProtectsOverview` (`TC-035`) — **✅ Passed**
- `savingsAccountReceivesOpeningDeposit` (`TC-017`) — **❌ Failed** (`expected: <$1500.00> but was: <$515.50>`)
- `transfersOneCentBetweenOwnAccounts` (`TC-019`) — **❌ Failed** (`expected: <$1500.00> but was: <$515.50>`)

- ## UI-сценарії (WebDriver) — повний перелік у `docs/sprint4/ui-scenarios.md`

| TC (спринт 3) | Тест-метод | Клас | Автор | Рецензент | Статус |
|---|---|---|---|---|---|
| TC-005 (F-10, F-20, F-40) | `validLoginOpensAccountOverview` | `ParaBankTransfersUiTest` | Фризюк Денис (@someoq) / команда | Лапінський Вадим (@lapinskyivadym) | ✅ Passed |
| TC-035 (F-120) | `logoutProtectsOverview` | `ParaBankTransfersUiTest` | Фризюк Денис (@someoq) / команда | Лапінський Вадим (@lapinskyivadym) | ✅ Passed |
| TC-017 (F-60) | `savingsAccountReceivesOpeningDeposit` | `ParaBankTransfersUiTest` | Мельниченко Артемій / команда | Лапінський Вадим (@lapinskyivadym) | ❌ Failed *(зміна балансу на стенді з $1500.00 на $515.50)* |
| TC-019 (F-70) | `transfersOneCentBetweenOwnAccounts` | `ParaBankTransfersUiTest` | Мельниченко Артемій / команда | Лапінський Вадим (@lapinskyivadym) | ❌ Failed *(зміна балансу на стенді з $1500.00 на $515.50)* |
| TC-006 (F-40, F-50) | `accountsOverviewAndAccountDetailsFilter` | `AdditionalCabinetUiTests` | Обозюк Олександр (@oboziuk) | Лапінський Вадим (@lapinskyivadym) | ✅ Passed *(очікує контрольний прогін)* |
| TC-017-SAV (F-60) | `openNewAccountSuccessfully` | `AdditionalCabinetUiTests` | Обозюк Олександр (@oboziuk) | Лапінський Вадим (@lapinskyivadym) | ✅ Passed *(очікує контрольний прогін)* |
| TC-019-ERR (F-70, GUI-50) | `invalidTransferAmountShowsValidationError` | `AdditionalCabinetUiTests` | Обозюк Олександр (@oboziuk) | Лапінський Вадим (@lapinskyivadym) | ✅ Passed *(очікує контрольний прогін)* |

*Пояснення до падінь UI-тестів `TC-017` і `TC-019`:* причина полягає не в дефекті логіки переказу чи відкриття рахунку, а в зміні конфігурації зовнішнього публічного стенду `parabank.parasoft.com` (початковий баланс автоматично створеного рахунку після реєстрації змінився на стенді з `$1500.00` на `$515.50`, тоді як допоміжний метод `initialAccount()` перевіряє фіксоване значення `$1500.00`). Рекомендація з усунення зафіксована у протоколі рев'ю [`docs/sprint4/review.md`](review.md).  
