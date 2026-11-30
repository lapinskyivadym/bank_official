# Протокол запуску тестів (Surefire Summary) — Спринт 4

**Продукт / модуль:** «ФінКит» (`ua.kpi.tzyapz.finkit`, версія `v1.0.0`)
- **Дата запуску:** 30.11.2026
- **Середовище:** JDK 21 (Temurin 21.0.13), Apache Maven 3.9.9, JUnit 5.10.2, Selenium WebDriver 4.21.0
- **Повні звіти Surefire:** `target/surefire-reports/*.txt` та `target/surefire-reports/TEST-*.xml`

---

## 1. Запуск модульних (юніт-) тестів

**Команда:**
```bash
mvn clean test
```

**Підсумок Surefire:**
`Tests run: 54, Failures: 8, Errors: 1, Skipped: 0`

Усі «червоні» тести (8 `Failures` та 1 `Error` через непередбачений `IllegalArgumentException` на граничному значенні `months = 3`) підтверджені звітами про дефекти модуля `v1` у GitHub Issues (мітки `module`, `sprint:4`):

| ID дефекту | Issue | Клас / тестовий метод | Вимога | Короткий опис розбіжності |
|---|---|---|---|---|
| **BUG-008** | #9 | `AccountLedgerTest.withdrawExactlyWholeBalanceIsAllowed` | BL-70 | Відхиляє списання суми, що рівно дорівнює балансу, як овердрафт |
| **BUG-009** | #10 | `AccountLedgerTest.historyKeepsOperationOrder` | BL-80 | `history()` повертає операції у зворотному порядку |
| **BUG-010** | #16 | `LoanCalculatorTest.monthsBoundaries[2]` | BL-30 | Відхиляє мінімальний граничний строк кредиту `months = 3` (`IllegalArgumentException`) |
| **BUG-011** | #17 | `LoanCalculatorTest.monthlyPaymentMatchesFormula`, `rateBoundaries` | BL-10, BL-30 | Неточний розрахунок щомісячного платежу через проміжне округлення |
| **BUG-012** | #18 | `LoanCalculatorTest` (`totalInterest`) | BL-20 | Похибка розрахунку переплати через накопичення похибки платежу |
| **BUG-013** | #12 | `TransferValidatorTest.dailyLimitBoundaries[2],[5]` | BL-40 | Відхиляє переказ при досягненні денного ліміту рівно `50 000` грн |
| **BUG-014** | #15 | `TransferValidatorTest.invalidRecipientIban` | BL-50 | Не відхиляє некоректний IBAN одержувача |

---

## 2. Запуск повного набору (юніт-тести + UI-тести WebDriver)

**Команда:**
```bash
mvn test -DexcludedGroups=none
```

**Підсумок Surefire:**
`Tests run: 58, Failures: 10, Errors: 1, Skipped: 0`

* Примітка щодо `ParaBankTransfersUiTest` (4 тести): 2 тести пройшли успішно; 2 тести (`savingsAccountReceivesOpeningDeposit`, `transfersOneCentBetweenOwnAccounts`) зафіксували зміну початкового балансу на публічному стенді ParaBank (`expected: <$1500.00> but was: <$515.50>`).
