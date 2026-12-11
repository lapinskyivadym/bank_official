# Регресія v2: TransferValidator відхиляє переказ усього доступного залишку

| Поле | Значення |
|---|---|
| ID / дата | BUG-015 ([#20](https://github.com/lapinskyivadym/bank_official/issues/20)) / 10.12.2026 |
| Компонент | ФінКит 2.0.0, TransferValidator |
| Вимога / тест | BL-40 · `TransferValidatorTest.amountAboveBalanceIsRejected`, набір [2] |
| Severity / Priority | Major / P2. Дозволену операцію заблоковано; менша сума проходить. |
| Стан | New. Зареєстровано в GitHub Issues #20 |
| Середовище | Linux, Temurin 17, Maven 3.9.9, JUnit Jupiter 5.10.2 |
| Відтворюваність | Відтворено у JUnit Console та Maven Surefire |

### Description

Клієнт із достатнім балансом втрачає можливість переказати весь залишок за одну операцію. Major — заблоковано штатну фінансову операцію. P2 — помилка виникає на дозволеній межі, переказ меншої суми доступний.

### Steps to reproduce

**Передумови.** Два різні валідні IBAN із тесту. Баланс відправника 1000 грн, сума попередніх переказів за день 0 грн.

1. У корені проєкту з класами модуля v2 виконати `mvn "-Dtest=TransferValidatorTest#amountAboveBalanceIsRejected" test`.
2. Переглянути другий із трьох наборів. Він викликає валідатор із сумою 1000 грн і балансом 1000 грн.

### Actual result

| Сума, грн | Очікувано за BL-40 | v1 | v2 |
|---:|---|---|---|
| 999.99 | [] | [] | [] |
| 1000.00 | [] | [] | [INSUFFICIENT_FUNDS] |
| 1000.01 | [INSUFFICIENT_FUNDS] | [INSUFFICIENT_FUNDS] | [INSUFFICIENT_FUNDS] |

### Expected result

Умова BL-40 дозволяє рівність `amount ≤ balance`. Відхилено лише граничний дозволений набір. У цьому сценарії денний ліміт 50000 грн не досягнуто. Обидва сусідні набори зберегли результат v1.

### Environment

Модуль v2 з архіву Спринту 5; параметризований тест С4, JVM 17 (Temurin), Linux.

### Attachments

 [Тест](../../src/test/java/ua/kpi/tzyapz/finkit/TransferValidatorTest.java) · [Surefire v1](surefire-v1/TEST-ua.kpi.tzyapz.finkit.TransferValidatorTest.xml) · [Surefire v2](surefire-v2/TEST-ua.kpi.tzyapz.finkit.TransferValidatorTest.xml).

### Reviewer

Фризюк Денис (КТ), 11.12.2026 — регресійний дефект підтверджено (`Major / P2`, перехід `Passed (v1) → Failed (v2)` за вимогою `BL-40`).
