mkdir -p src/test/java/ua/kpi/tzyapz/finkit/ui
cat << 'EOF' > src/test/java/ua/kpi/tzyapz/finkit/ui/AdditionalCabinetUiTests.java
package ua.kpi.tzyapz.finkit.ui;

import org.junit.jupiter.api.AfterEach;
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

    private static final String BASE_URL = System.getProperty(
            "finkit.base.url",
            "https://parabank.parasoft.com/parabank/index.htm"
    );
    private static final String USERNAME = System.getProperty("finkit.user", "john");
    private static final String PASSWORD = System.getProperty("finkit.password", "demo");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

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
    @DisplayName("TC-006 (F-40, F-50, GUI-40): Огляд рахунків та фільтрація у деталях рахунку")
    void accountsOverviewAndAccountDetailsFilter() {
        WebElement table = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountTable")));
        String tableText = table.getText();
        assertTrue(tableText.contains("Balance"));
        assertTrue(tableText.contains("Available Amount"));
        assertTrue(tableText.contains("Total"));

        WebElement firstAccountLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("#accountTable tbody tr td a"))
        );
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
    @DisplayName("TC-019-ERR (F-70, GUI-50): Помилка при введенні некоректної суми переказу")
    void invalidTransferAmountShowsValidationError() {
        driver.findElement(By.linkText("Transfer Funds")).click();

        WebElement amountInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
        amountInput.clear();
        amountInput.sendKeys("abc");

        driver.findElement(By.cssSelector("input[type='submit'][value='Transfer']")).click();

        WebElement errorEl = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount.errors")));
        assertFalse(errorEl.getText().isBlank());
    }
}
EOF
ls -la src/test/java/ua/kpi/tzyapz/finkit/ui/AdditionalCabinetUiTests.java
