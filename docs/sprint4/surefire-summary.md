# Протокол запуску тестів (Surefire Summary) — Спринт 4

**Продукт / модуль:** П2 «ФінКит» (`ua.kpi.tzyapz.finkit`, версія модуля `v1.0.0`, demo: `parabank.parasoft.com`)
- **Дата контрольного запуску:** 05.12.2026
- **Відповідальний (Керівник тестування):** Фризюк Денис
- **Середовище:** Windows 11, JDK 21 (Eclipse Temurin `21.0.13`, цільовий реліз компіляції `Java 17` за `pom.xml`), Apache Maven `3.9.9`, JUnit Jupiter `5.10.2`, Selenium WebDriver `4.21.0` (Google Chrome `158` headless), Maven Surefire Plugin `3.2.5`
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
| `ua.kpi.tzyapz.finkit.AccountLedgerTest` | 7 | 10 | 2 | 0 | 0 | 0.105 |
| `ua.kpi.tzyapz.finkit.LoanCalculatorTest` | 6 | 18 | 4 | 1 | 0 | 0.079 |
| `ua.kpi.tzyapz.finkit.TransferValidatorTest` | 7 | 24 | 3 | 0 | 0 | 0.061 |
| `ua.kpi.tzyapz.finkit.ExampleTest` *(зразки з пакета `v1`)* | 2 | 2 | 0 | 0 | 0 | 0.005 |
| **Разом (`mvn clean test`)** | **22** *(20 командних + 2 зразкові)* | **54** | **9** | **1** | **0** | **~0.25** |

**Підсумковий рядок Maven Surefire:**
```text
Tests run: 54, Failures: 9, Errors: 1, Skipped: 0
```

### 1.2. Перелік усіх «червоних» запусків та простежуваність до дефектів модуля `v1`

Усі **10 падінь** модульного набору (`9 Failures` + `1 Error`) підтверджені відкритими звітами про закладені дефекти модуля `v1.0.0` у GitHub Issues (мітка `module`) і покривають **усі 6 із 6 закладених дефектів** модуля:

| № падіння | Тип у Surefire | Клас і тестовий метод (індекс набору) | Вимога SRS | Очікуваний результат (за SRS 1.1) | Фактичний результат (модуль `v1`) | ID дефекту / Issue |
|---:|---|---|---|---|---|---|
| 1 | `FAILURE` | `AccountLedgerTest.withdrawExactlyWholeBalanceIsAllowed` | `BL-70` | Списання `100.00` при балансі `100.00` проходить без винятку, баланс `0.00` | Кидає `IllegalStateException` (`value.compareTo(balance) >= 0`) | **BUG-008** ([#9](https://github.com/lapinskyivadym/bank_official/issues/9)) |
| 2 | `FAILURE` | `AccountLedgerTest.historyKeepsOperationOrder` | `BL-80` | Операції `+10`, `+20`, `-5` повертаються у хронологічному порядку виконання | Список розвернуто у зворотному порядку (`Collections.reverse`), перший елемент `-5.00` | **BUG-009** ([#10](https://github.com/lapinskyivadym/bank_official/issues/10)) |
| 3 | `ERROR` | `LoanCalculatorTest.monthsBoundaries[2]` (`10000, 12%, 3`) | `BL-30` | Мінімальна межа строку `months = 3` дозволена, платіж `3400.22` | Неочікуваний `IllegalArgumentException` (`months <= MIN_MONTHS`) | **BUG-010** ([#16](https://github.com/lapinskyivadym/bank_official/issues/16)) |
| 4 | `FAILURE` | `LoanCalculatorTest.monthlyPaymentMatchesFormula[2]` (`100000, 7%, 12`) | `BL-10` | Щомісячний платіж `8652.67` | `8650.83` (проміжне округлення `monthlyRate` до 4 знаків) | **BUG-011** ([#17](https://github.com/lapinskyivadym/bank_official/issues/17)) |
| 5 | `FAILURE` | `LoanCalculatorTest.monthlyPaymentMatchesFormula[4]` (`1000000, 40%, 60`) | `BL-10` | Щомісячний платіж `38751.64` | `38725.09` (проміжне округлення `monthlyRate` до 4 знаків) | **BUG-011** ([#17](https://github.com/lapinskyivadym/bank_official/issues/17)) |
| 6 | `FAILURE` | `LoanCalculatorTest.rateBoundaries[2]` (`100000, 5%, 12`) | `BL-10`, `BL-30` | На нижній межі ставки `5 %` платіж `8560.75` | `8562.58` (проміжне округлення `monthlyRate` до 4 знаків) | **BUG-011** ([#17](https://github.com/lapinskyivadym/bank_official/issues/17)) |
| 7 | `FAILURE` | `LoanCalculatorTest.rateBoundaries[3]` (`100000, 40%, 12`) | `BL-10`, `BL-30` | На верхній межі ставки `40 %` точний платіж `10247.08` | `10245.13` (проміжне округлення `40/1200` до `0.0333`) | **BUG-011** ([#17](https://github.com/lapinskyivadym/bank_official/issues/17)) |
| 8 | `FAILURE` | `TransferValidatorTest.dailyLimitBoundaries[2]` (`spent=0, amount=50000.00`) | `BL-40` | Порожній список порушень `[]` (межа ліміту `50 000` включно) | `[DAILY_LIMIT_EXCEEDED]` (`compareTo(DAILY_LIMIT) >= 0`) | **BUG-013** ([#12](https://github.com/lapinskyivadym/bank_official/issues/12)) |
| 9 | `FAILURE` | `TransferValidatorTest.dailyLimitBoundaries[5]` (`spent=30000, amount=20000.00`) | `BL-40` | Порожній список порушень `[]` (`30000 + 20000 = 50000`) | `[DAILY_LIMIT_EXCEEDED]` (`compareTo(DAILY_LIMIT) >= 0`) | **BUG-013** ([#12](https://github.com/lapinskyivadym/bank_official/issues/12)) |
| 10 | `FAILURE` | `TransferValidatorTest.invalidRecipientIban` (`to = "UA123"`) | `BL-50` | Список порушень `[INVALID_TO_IBAN]` | Порожній список `[]` (`toIban` не валідується) | **BUG-014** ([#15](https://github.com/lapinskyivadym/bank_official/issues/15)) |

> **Примітка щодо `BL-20` та закритого запису [#18](https://github.com/lapinskyivadym/bank_official/issues/18):**
> Тест `LoanCalculatorTest.totalInterestEqualsPaymentTimesMonthsMinusPrincipal` (`100 000 грн / 12 % / 12 міс.`) у прогоні Surefire стабільно проходить (**`✅ Passed`**, `6618.56`), тому Issue `#18` закрито в трекері без статусу окремого дефекту модуля `v1`.

---

## 2. Запуск повного набору (юніт-тести + UI-тести Selenium WebDriver)

**Команда:**
```bash
mvn clean test -DexcludedGroups=none
```

### 2.1. Зведений підсумок по UI-класах (`@Tag("ui")`)

| UI тест-клас | Сценарії (кейси С3) | Tests run | Failures | Errors | Skipped | Час, с |
|---|---|---:|---:|---:|---:|---:|
| `ua.kpi.tzyapz.finkit.ui.AdditionalCabinetUiTests` | `TC-012/013`, `TC-017-SAV`, `TC-021` (сценарії 5–7) | 3 | 0 | 0 | 0 | 17.82 |
| `ua.kpi.tzyapz.finkit.ui.ParaBankTransfersUiTest` | `TC-005`, `TC-035`, `TC-017`, `TC-019` (сценарії 1–4) | 4 | 0 | 0 | 0 | 33.42 |
| **Разом WebDriver UI-тестів** | **7 сценаріїв** *(норматив для 4 осіб: ≥ 6)* | **7** | **0** | **0** | **0** | **51.24** |

**Підсумковий рядок Maven Surefire для повного прогону (`54` юніт-запуски + `7` UI-запусків):**
```text
Tests run: 61, Failures: 9, Errors: 1, Skipped: 0
```
*(Усі **7 із 7** автоматизованих UI-сценаріїв проходять **100 % успішно (`✅ Passed`)**; єдині падіння у повному прогоні — це ті самі 10 очікуваних «червоних» юніт-перевірок із таблиці 1.2).*
