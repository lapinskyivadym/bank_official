# UI-сценарії для автоматизації WebDriver (Спринт 4)

> Усі реалізовані UI-тести позначені анотацією `@Tag("ui")` та запускаються командою `mvn test -DexcludedGroups=none` (або `-Dgroups=ui`).
> Примітка щодо середовища (розділ 2.3 SRS): інтерфейс демо-стенду англомовний, символ `$` відповідає `грн` 1:1.

---

## Сценарій 1 (`TC-005` за С3): Реєстрація клієнта, вхід у кабінет та перегляд рахунків
- **ID кейсу (С3):** `TC-005` (SRS: `F-10`, `F-20`, `F-40`, `GUI-10`, `GUI-30`)
- **Клас / метод:** `ParaBankTransfersUiTest` → `validLoginOpensAccountOverview`
- **Передумови:** Відвідувач перебуває на публічній сторінці застосунку, логін нового користувача унікальний.
- **Локатори:**
  - Посилання реєстрації: `By.linkText("Register")`
  - Поля форми реєстрації: `By.id("customer.firstName")`, `By.id("customer.lastName")`, `By.id("customer.address.street")`, `By.id("customer.address.city")`, `By.id("customer.address.state")`, `By.id("customer.address.zipCode")`, `By.id("customer.phoneNumber")`, `By.id("customer.ssn")`, `By.id("customer.username")`, `By.id("customer.password")`, `By.id("repeatedPassword")`
  - Кнопка підтвердження реєстрації: `By.cssSelector("input[type='submit'][value='Register']")`
  - Повідомлення привітання / успіху: `By.id("rightPanel")`, ліве меню: `By.id("leftPanel")`
- **Кроки:**
  1. Натиснути `By.linkText("Register")`, заповнити всі обов'язкові поля реєстрації та натиснути `Register`.
  2. Перевірити повідомлення про створення облікового запису та автоматичний вхід у `By.id("rightPanel")`.
  3. Перейти до `By.linkText("Accounts Overview")` і перевірити наявність таблиці `By.id("accountTable")`.
- **Очікуваний результат:** Обліковий запис створено, вхід виконано автоматично, на сторінці `Accounts Overview` відображається таблиця рахунків клієнта.

---

## Сценарій 2 (`TC-035` за С3): Вихід із кабінету та недоступність захищених сторінок без повторного входу
- **ID кейсу (С3):** `TC-035` (SRS: `F-120`, `GUI-10`, `GUI-40`)
- **Клас / метод:** `ParaBankTransfersUiTest` → `logoutProtectsOverview`
- **Передумови:** Клієнт авторизований у кабінеті.
- **Локатори:**
  - Пункт меню виходу: `By.linkText("Log Out")`
  - Блок входу клієнта на публічній сторінці: `By.id("loginPanel")`, поля `By.name("username")`, `By.name("password")`, кнопка `By.cssSelector("input[type='submit'][value='Log In']")`
- **Кроки:**
  1. Натиснути `By.linkText("Log Out")` у лівому меню кабінету.
  2. Переконатися, що відображається форма `By.id("loginPanel")`.
  3. Спробувати відкрити захищену сторінку кабінету (`overview.htm` або `transfer.htm`) за прямим URL.
- **Очікуваний результат:** Сеанс завершено, при прямому переході на сторінку кабінету система не відкриває дані рахунків і вимагає повторної автентифікації.

---

## Сценарій 3 (`TC-017` за С3): Відкриття нового рахунку з початковим внеском
- **ID кейсу (С3):** `TC-017` (SRS: `F-60`, `GUI-40`)
- **Клас / метод:** `ParaBankTransfersUiTest` → `savingsAccountReceivesOpeningDeposit`
- **Передумови:** Клієнт авторизований і має активний рахунок-джерело з достатнім балансом для початкового внеску.
- **Локатори:**
  - Пункт меню: `By.linkText("Open New Account")`
  - Вибір типу рахунку: `By.id("type")`
  - Вибір рахунку-джерела: `By.id("fromAccountId")`
  - Кнопка відкриття: `By.cssSelector("input[type='button'][value='Open New Account']")`
  - Результат відкриття: `By.id("openAccountResult")`, посилання на новий рахунок: `By.id("newAccountId")`
- **Кроки:**
  1. Перейти до `By.linkText("Open New Account")`, обрати тип рахунку та рахунок списання.
  2. Натиснути `Open New Account` і дочекатися відображення `By.id("openAccountResult")`.
  3. Перевірити номер нового рахунку у `By.id("newAccountId")` та оновлені баланси на `Accounts Overview`.
- **Очікуваний результат:** Відображається підтвердження `Account Opened!`, присвоєно номер нового рахунку.

---

## Сценарій 4 (`TC-019` за С3): Переказ коштів між власними рахунками
- **ID кейсу (С3):** `TC-019` (SRS: `F-70`, `GUI-50`)
- **Клас / метод:** `ParaBankTransfersUiTest` → `transfersOneCentBetweenOwnAccounts`
- **Передумови:** Клієнт авторизований і має щонайменше два рахунки з додатним балансом.
- **Локатори:**
  - Пункт меню: `By.linkText("Transfer Funds")`
  - Поле суми: `By.id("amount")`
  - Списки рахунків: `By.id("fromAccountId")`, `By.id("toAccountId")`
  - Кнопка підтвердження: `By.cssSelector("input[type='submit'][value='Transfer']")`
  - Блок результату переказу: `By.id("showResult")`, таблиця балансів: `By.id("accountTable")`
- **Кроки:**
  1. Перейти до `By.linkText("Transfer Funds")`, ввести коректну суму у `By.id("amount")`.
  2. Обрати різні рахунки у `By.id("fromAccountId")` та `By.id("toAccountId")` і натиснути `Transfer`.
  3. Перевірити повідомлення у `By.id("showResult")` та зміну балансів у `By.id("accountTable")`.
- **Очікуваний результат:** Відображається повідомлення `Transfer Complete!`, суму списано з рахунку-джерела та зараховано на рахунок-одержувач.

---

## Сценарій 5 (`TC-012 / TC-013` за С3): Перегляд «Огляд рахунків» та «Деталі рахунку» з фільтрацією операцій
- **ID кейсу (С3):** `TC-012`, `TC-013` (SRS: `F-40`, `F-50`, `GUI-40`)
- **Клас / метод:** `AdditionalCabinetUiTests` → `accountsOverviewAndAccountDetailsFilter`
- **Передумови:** Клієнт увійшов у кабінет і має щонайменше один активний рахунок.
- **Локатори:**
  - Таблиця рахунків: `By.id("accountTable")`
  - Посилання на перший рахунок: `By.cssSelector("#accountTable tbody tr td a")`
  - Панель деталей рахунку: `By.id("rightPanel")`
  - Фільтр місяця: `By.id("month")`, фільтр типу: `By.id("transactionType")`, кнопка `Go`: `By.cssSelector("input[type='submit'][value='Go']")`
  - Таблиця операцій: `By.id("transactionTable")`
- **Кроки:**
  1. Перевірити наявність у `By.id("accountTable")` колонок `Balance`, `Available Amount` та підсумкового рядка `Total`.
  2. Натиснути на перший номер рахунку в `By.id("accountTable")`, перевірити відображення `Account Details` у `By.id("rightPanel")`.
  3. Обрати `All` у `By.id("month")` та `By.id("transactionType")`, натиснути `Go` і перевірити блок операцій.
- **Очікуваний результат:** Таблиця рахунків містить підсумок `Total`, відкривається сторінка деталей рахунку та таблиця операцій.

---

## Сценарій 6 (`TC-017-SAV` за С3): Відкриття нового ощадного рахунку
- **ID кейсу (С3):** `TC-017-SAV` (SRS: `F-60`, `GUI-40`)
- **Клас / метод:** `AdditionalCabinetUiTests` → `openNewAccountSuccessfully`
- **Передумови:** Клієнт авторизований у системі та має рахунок-джерело з достатнім балансом.
- **Локатори:**
  - Пункт меню: `By.linkText("Open New Account")`
  - Тип рахунку: `By.id("type")`
  - Рахунок-джерело: `By.id("fromAccountId")`
  - Кнопка відкриття: `By.cssSelector("input[type='button'][value='Open New Account']")`
  - Блок результату: `By.id("openAccountResult")`, номер нового рахунку: `By.id("newAccountId")`
- **Кроки:**
  1. Перейти за посиланням `By.linkText("Open New Account")`.
  2. Обрати тип `SAVINGS` у `By.id("type")` та перший доступний рахунок у `By.id("fromAccountId")`.
  3. Натиснути `Open New Account` і перевірити `By.id("openAccountResult")` та `By.id("newAccountId")`.
- **Очікуваний результат:** З'являється повідомлення `Account Opened!` та непорожній номер нового ощадного рахунку.

---

## Сценарій 7 (`TC-021` за С3): Валідація некоректної суми при переказі коштів
- **ID кейсу (С3):** `TC-021` (SRS: `F-70`, `GUI-50`)
- **Клас / метод:** `AdditionalCabinetUiTests` → `invalidTransferAmountShowsValidationError`
- **Передумови:** Клієнт авторизований у кабінеті.
- **Локатори:**
  - Пункт меню: `By.linkText("Transfer Funds")`
  - Поле суми: `By.id("amount")`
  - Кнопка переказу: `By.cssSelector("input[type='submit'][value='Transfer']")`
  - Повідомлення про помилку суми: `By.id("amount.errors")`
- **Кроки:**
  1. Перейти за посиланням `By.linkText("Transfer Funds")`.
  2. Ввести некоректне нечислове значення (`abc`) у поле `By.id("amount")`.
  3. Натиснути кнопку `Transfer` і перевірити відображення помилки у `By.id("amount.errors")`.
- **Очікуваний результат:** Переказ не виконується, система показує повідомлення про некоректну суму.
