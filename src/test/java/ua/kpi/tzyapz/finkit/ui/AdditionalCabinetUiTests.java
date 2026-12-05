package ua.kpi.tzyapz.finkit.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("ui")
@DisplayName("UI-сценарії 5–7: Кабінет клієнта ФінКит")
class AdditionalCabinetUiTests {

    private static final String BASE = "https://parabank.parasoft.com/parabank/";
    private static final String BASE_URL = System.getProperty("finkit.base.url", BASE + "index.htm");
    private static final String USERNAME = "fk_cab_" + (System.currentTimeMillis() % 1000000);
    private static final String PASSWORD = System.getProperty("finkit.password", "Test2026!");

    private WebDriver driver;
    private WebDriverWait wait;

    private static WebDriver newBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900");
        return new ChromeDriver(options);
    }

    @BeforeAll
    static void initDemoAndRegisterUser() {
        WebDriver setup = newBrowser();
        try {
            WebDriverWait ready = new WebDriverWait(setup, Duration.ofSeconds(20));
            setup.get(BASE + "admin.htm");
            WebElement jdbcRadio = ready.until(ExpectedConditions.elementToBeClickable(By.id("accessMode4")));
            jdbcRadio.click();
            WebElement initBal = setup.findElement(By.id("initialBalance"));
            initBal.clear();
            initBal.sendKeys("1500");
            WebElement minBal = setup.findElement(By.id("minimumBalance"));
            minBal.clear();
            minBal.sendKeys("100");
            setup.findElement(By.cssSelector("#adminForm input[type='submit']")).click();
            ready.until(ExpectedConditions.visibilityOfElementLocated(By.id("accessMode4")));
            setup.findElement(By.cssSelector("button[value='INIT']")).click();
            ready.until(ExpectedConditions.textToBePresentInElementLocated(By.id("rightPanel"), "Database Initialized"));

            setup.manage().deleteAllCookies();
            setup.get(BASE + "register.htm");
            ready.until(ExpectedConditions.visibilityOfElementLocated(By.id("customer.firstName")));
            String[][] fields = {
                    {"customer.firstName", "Test"}, {"customer.lastName", "Cabinet"},
                    {"customer.address.street", "QA Street 5"}, {"customer.address.city", "Kyiv"},
                    {"customer.address.state", "Kyivska"}, {"customer.address.zipCode", "03056"},
                    {"customer.phoneNumber", "0440000005"}, {"customer.ssn", "999000005"},
                    {"customer.username", USERNAME}, {"customer.password", PASSWORD},
                    {"repeatedPassword", PASSWORD}
            };
            for (String[] field : fields) {
                setup.findElement(By.id(field[0])).sendKeys(field[1]);
            }
            setup.findElement(By.cssSelector("#customerForm input[type='submit']")).click();
            ready.until(ExpectedConditions.textToBe(By.cssSelector("#rightPanel h1"), "Welcome " + USERNAME));
        } finally {
            setup.quit();
        }
    }

    @BeforeEach
    void setUp() {
        driver = newBrowser();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.get(BASE_URL);
        WebElement userInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        userInput.clear();
        userInput.sendKeys(USERNAME);

        WebElement passInput = driver.findElement(By.name("password"));
        passInput.clear();
        passInput.sendKeys(PASSWORD);

        driver.findElement(By.cssSelector("input[type='submit'][value='Log In']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountTable")));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC-012 / TC-013 (F-40, F-50, GUI-40): Огляд рахунків та фільтрація у деталях рахунку")
    void accountsOverviewAndAccountDetailsFilter() {
        WebElement firstAccountLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("#accountTable tbody tr td a"))
        );
        String tableText = driver.findElement(By.id("accountTable")).getText().toLowerCase();
        assertTrue(tableText.contains("balance"));
        assertTrue(tableText.contains("available amount"));
        assertTrue(tableText.contains("total"));

        firstAccountLink.click();

        WebElement rightPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightPanel")));
        assertTrue(rightPanel.getText().contains("Account Details"));

        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("month")))).selectByVisibleText("All");
        new Select(driver.findElement(By.id("transactionType"))).selectByVisibleText("All");
        driver.findElement(By.cssSelector("input[type='submit'][value='Go']")).click();

        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.id("transactionTable")),
                ExpectedConditions.visibilityOfElementLocated(By.id("noTransactions"))
        ));
    }

    @Test
    @DisplayName("TC-017-SAV (F-60, GUI-40): Відкриття нового ощадного рахунку")
    void openNewAccountSuccessfully() {
        driver.findElement(By.linkText("Open New Account")).click();

        Select typeSelect = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("type"))));
        typeSelect.selectByVisibleText("SAVINGS");

        WebElement fromAccountEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("fromAccountId")));
        wait.until(d -> new Select(fromAccountEl).getOptions().size() > 0);
        new Select(fromAccountEl).selectByIndex(0);

        WebElement submitBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("input[type='button'][value='Open New Account']"))
        );
        submitBtn.click();

        WebElement resultPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("openAccountResult")));
        assertTrue(resultPanel.getText().contains("Account Opened!"));
        assertFalse(driver.findElement(By.id("newAccountId")).getText().isBlank());
    }

    @Test
    @DisplayName("TC-021 (F-70, GUI-50): Помилка при введенні некоректної суми переказу")
    void invalidTransferAmountShowsValidationError() {
        driver.findElement(By.linkText("Transfer Funds")).click();

        WebElement amountInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
        amountInput.clear();
        amountInput.sendKeys("abc");

        driver.findElement(By.cssSelector("input[type='submit'][value='Transfer']")).click();

        WebElement errorEl = wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.id("amount.errors")),
                ExpectedConditions.visibilityOfElementLocated(By.id("showError"))
        )) != null ? driver.findElements(By.id("amount.errors")).stream().filter(WebElement::isDisplayed).findFirst()
                .orElseGet(() -> driver.findElement(By.id("showError"))) : driver.findElement(By.id("showError"));
        assertFalse(errorEl.getText().isBlank());
    }
}
