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
        options.addArguments("--headless=new");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get(BASE_URL);
        driver.findElement(By.name("username")).clear();
        driver.findElement(By.name("username")).sendKeys(USERNAME);
        driver.findElement(By.name("password")).clear();
        driver.findElement(By.name("password")).sendKeys(PASSWORD);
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
        WebElement table = driver.findElement(By.id("accountTable"));
        assertTrue(table.getText().contains("Total"));

        table.findElement(By.cssSelector("tbody tr td a")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightPanel")));

        new Select(driver.findElement(By.id("month"))).selectByVisibleText("All");
        new Select(driver.findElement(By.id("transactionType"))).selectByVisibleText("All");
        driver.findElement(By.cssSelector("input[type='submit'][value='Go']")).click();

        WebElement txTable = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("transactionTable")));
        assertTrue(txTable.isDisplayed());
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
