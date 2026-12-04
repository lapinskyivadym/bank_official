# UI-сценарії для автоматизації WebDriver (Спринт 4)

> Сценарії 5–7 (автор: Обозюк Олександр, `@oboziuk`).
> Посилання на вимоги SRS: `F-40`, `F-50`, `F-60`, `F-70`, `GUI-40`, `GUI-50` (розділ 2.3 SRS: англійський інтерфейс, `$` відповідає `грн` 1:1).

---

## Сценарій 5 (`TC-006` / `TC-007` за С3): Перегляд «Огляд рахунків» та «Деталі рахунку» з фільтрацією операцій
- **ID кейсу (С3):** `TC-006` (SRS: `F-40`, `F-50`, `GUI-40`)
- **Тест-метод (WebDriver):** `accountsOverviewAndAccountDetailsFilter`
- **Локатори:**
  - Меню лівої панелі: `By.id("leftPanel")`
  - Таблиця рахунків: `By.id("accountTable")`, посилання на рахунок: `By.cssSelector("#accountTable tbody tr td a")`
  - Панель деталей рахунку: `By.id("rightPanel")`
  - Фільтр місяця: `By.id("month")`, фільтр типу операції: `By.id("transactionType")`, кнопка `Go`: `By.cssSelector("input[type='submit'][value='Go']")`
  - Таблиця операцій: `By.id("transactionTable")`
- **Кроки:**
  1. Увійти в кабінет та перевірити наявність пунктів меню у `By.id("leftPanel")`.
  2. Перевірити у `By.id("accountTable")` наявність `Balance`, `Available Amount` та `Total`.
  3. Клікнути на перший номер рахунку в `By.id("accountTable")`, відкрити `By.id("rightPanel")`, обрати фільтри в `By.id("month")` та `By.id("transactionType")`, натиснути `Go` і перевірити `By.id("transactionTable")`.
- **Очікуваний результат:** Відображаються таблиця рахунків із `Total`, сторінка деталей рахунку та відфільтрована таблиця операцій.

---

## Сценарій 6 (`TC-017` за С3): Відкриття нового рахунку (поточний / ощадний)
- **ID кейсу (С3):** `TC-017` (SRS: `F-60`, `GUI-40`)
- **Тест-метод (WebDriver):** `openNewAccountSuccessfully`
- **Локатори:**
  - Пункт меню: `By.linkText("Open New Account")`
  - Тип рахунку: `By.id("type")`
  - Рахунок-джерело: `By.id("fromAccountId")`
  - Кнопка відкриття: `By.cssSelector("input[type='button'][value='Open New Account']")`
  - Блок результату: `By.id("openAccountResult")`, номер нового рахунку: `By.id("newAccountId")`
- **Кроки:**
  1. Перейти за `By.linkText("Open New Account")`.
  2. Обрати тип рахунку в `By.id("type")` та рахунок списання у `By.id("fromAccountId")`.
  3. Натиснути кнопку відкриття рахунку та перевірити `By.id("openAccountResult")` і `By.id("newAccountId")`.
- **Очікуваний результат:** З'являється повідомлення `Account Opened!` та номер нового рахунку.

---

## Сценарій 7 (`TC-019` за С3): Переказ коштів між власними рахунками та перевірка некоректної суми
- **ID кейсу (С3):** `TC-019` (SRS: `F-70`, `GUI-50`)
- **Тест-метод (WebDriver):** `transferFundsBetweenOwnAccountsAndValidateInput`
- **Локатори:**
  - Пункт меню: `By.linkText("Transfer Funds")`
  - Поле суми: `By.id("amount")`
  - Рахунки: `By.id("fromAccountId")`, `By.id("toAccountId")`
  - Кнопка переказу: `By.cssSelector("input[type='submit'][value='Transfer']")`
  - Повідомлення про помилку суми: `By.id("amount.errors")`
  - Блок успішного переказу: `By.id("showResult")`
- **Кроки:**
  1. Відкрити `By.linkText("Transfer Funds")`, ввести некоректне значення в `By.id("amount")` та натиснути `Transfer` — перевірити `By.id("amount.errors")`.
  2. Ввести коректну суму в `By.id("amount")`, обрати рахунки `By.id("fromAccountId")` та `By.id("toAccountId")`, натиснути `Transfer` і перевірити `By.id("showResult")`.
- **Очікуваний результат:** При некоректній сумі показується помилка валідації, при коректній — `Transfer Complete!`.
