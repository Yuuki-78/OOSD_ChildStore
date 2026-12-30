package com.oosd.childstore.selenium;

import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử E2E Selenium trên trình duyệt Chrome thật.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SeleniumEndToEndTest {

    private static final String TEST_PASSWORD = "test-secret";
    private static final Duration WAIT_SECONDS = Duration.ofSeconds(15);

    @LocalServerPort
    private int port;

    @Autowired
    private UserAccountManagement userAccountManagement;

    private WebDriver driver;
    private WebDriverWait wait;
    private String staffUsername;
    private String managerUsername;
    private String baseUrl;
    private long stepDelayMillis;

    /**
     * Tạo account STAFF/MANAGER test và ChromeDriver.
     */
    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        staffUsername = "selenium-staff-" + suffix;
        managerUsername = "selenium-manager-" + suffix;
        createAccount(staffUsername, "STAFF");
        createAccount(managerUsername, "MANAGER");

        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(
                System.getProperty("selenium.headless", "true"));
        stepDelayMillis = Long.parseLong(System.getProperty(
                "selenium.step.delay",
                headless ? "0" : "700"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1920,1080",
                "--no-sandbox",
                "--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, WAIT_SECONDS);
        baseUrl = "http://localhost:" + port;
    }

    /**
     * Đóng Chrome sau mỗi test.
     */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Sai mật khẩu hiện thông báo chung, login staff đúng và logout.
     */
    @Test
    void loginFailureAndLogoutWork() {
        login(staffUsername, "wrong");
        pause();
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'Tên đăng nhập hoặc mật khẩu không đúng.')]")))
                .isDisplayed());

        login(staffUsername, TEST_PASSWORD);
        pause();
        assertTrue(wait.until(ExpectedConditions.urlToBe(baseUrl + "/")));
        logout();
        pause();
        assertTrue(wait.until(ExpectedConditions.urlContains("/login?logout")));
    }

    /**
     * Staff tìm ASM-001, thêm giỏ, checkout CASH và xem hóa đơn.
     */
    @Test
    void staffFullSalesCycleWorks() {
        login(staffUsername, TEST_PASSWORD);
        pause();
        driver.get(baseUrl + "/catalog");
        WebElement keyword = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("keyword")));
        keyword.clear();
        keyword.sendKeys("ASM-001");
        pause();
        driver.findElement(By.cssSelector(
                        "form.filter-panel button[type='submit']"))
                .click();
        pause();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form.product-cart-form")));
        driver.findElement(By.cssSelector(
                        "form.product-cart-form button[type='submit']"))
                .click();
        pause();
        wait.until(ExpectedConditions.urlContains("/pos/cart"));

        WebElement paymentType = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("paymentType")));
        new Select(paymentType).selectByValue("CASH");
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Thanh toán')]"))
                .click();
        pause();
        wait.until(ExpectedConditions.urlContains("/orders/"));
        assertTrue(driver.getPageSource().contains("Hóa đơn bán hàng"));
        assertTrue(driver.getPageSource().contains("COMPLETED"));
    }

    /**
     * Manager tạo sản phẩm mới bằng UI và nhập thêm tồn kho.
     */
    @Test
    void managerCreatesProductAndImportsStock() {
        login(managerUsername, TEST_PASSWORD);
        pause();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String sku = ("SEL-" + suffix).toUpperCase();
        String name = "Selenium Product " + suffix;

        driver.get(baseUrl + "/products/new");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("sku")))
                .sendKeys(sku);
        pause();
        driver.findElement(By.id("name")).sendKeys(name);
        pause();
        driver.findElement(By.id("priceVnd")).sendKeys("150000");
        pause();
        new Select(driver.findElement(By.id("category")))
                .selectByValue("EDUCATIONAL");
        pause();
        driver.findElement(By.id("brand")).sendKeys("Selenium");
        pause();
        driver.findElement(By.id("minAge")).sendKeys("3");
        pause();
        driver.findElement(By.id("maxAge")).sendKeys("12");
        pause();
        driver.findElement(By.id("lowStockThreshold")).sendKeys("2");
        pause();
        driver.findElement(By.id("initialStock")).sendKeys("5");
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Lưu sản phẩm')]"))
                .click();
        pause();
        wait.until(ExpectedConditions.urlToBe(baseUrl + "/products"));
        assertTrue(
                driver.getPageSource().contains(sku),
                "URL=" + driver.getCurrentUrl()
                        + "\nPAGE=" + driver.getPageSource());

        driver.get(baseUrl + "/inventory/import");
        Select productSelect = new Select(wait.until(
                ExpectedConditions.elementToBeClickable(By.id("productId"))));
        String productValue = productSelect.getOptions().stream()
                .filter(option -> option.getText().contains(sku))
                .findFirst()
                .orElseThrow()
                .getAttribute("value");
        productSelect.selectByValue(productValue);
        pause();
        driver.findElement(By.id("quantity")).sendKeys("3");
        pause();
        driver.findElement(By.id("note")).sendKeys("Selenium import");
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Lưu phiếu nhập')]"))
                .click();
        pause();
        wait.until(ExpectedConditions.urlToBe(baseUrl + "/inventory"));
        assertTrue(driver.getPageSource().contains(sku));
    }

    private void createAccount(String username, String role) {
        userAccountManagement.create(
                username,
                Password.UnencryptedPassword.of(TEST_PASSWORD),
                Role.of(role));
    }

    private void login(String username, String password) {
        driver.get(baseUrl + "/login");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("username")))
                .sendKeys(username);
        WebElement passwordField = driver.findElement(By.id("password"));
        passwordField.clear();
        passwordField.sendKeys(password);
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Đăng nhập')]"))
                .click();
        pause();
        if ("wrong".equals(password)) {
            wait.until(ExpectedConditions.urlContains("/login?error"));
        } else {
            wait.until(ExpectedConditions.urlToBe(baseUrl + "/"));
        }
    }

    private void logout() {
        driver.findElement(By.cssSelector("details.account-menu summary"))
                .click();
        wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(normalize-space(.),'Đăng xuất')]")))
                .click();
        pause();
    }

    private void pause() {
        if (stepDelayMillis > 0) {
            try {
                Thread.sleep(stepDelayMillis);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(
                        "Selenium step delay bị gián đoạn.", exception);
            }
        }
    }
}
