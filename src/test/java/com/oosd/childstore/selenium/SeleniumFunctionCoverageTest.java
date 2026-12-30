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
 * Kiểm thử Selenium theo từng chức năng UI còn lại.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SeleniumFunctionCoverageTest {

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
     * Tạo account test, Chrome và delay visible.
     */
    @BeforeEach
    void setUp() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        staffUsername = "selenium-staff-" + suffix;
        managerUsername = "selenium-manager-" + suffix;
        createAccount(staffUsername, "STAFF");
        createAccount(managerUsername, "MANAGER");

        boolean headless = Boolean.parseBoolean(
                System.getProperty("selenium.headless", "true"));
        stepDelayMillis = Long.parseLong(System.getProperty(
                "selenium.step.delay",
                headless ? "0" : "700"));
        ChromeOptions options = new ChromeOptions();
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
     * Kiểm thử bộ lọc catalog theo keyword.
     */
    @Test
    void catalogKeywordFilterWorks() {
        login(staffUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/catalog");
        pause();
        WebElement keyword = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("keyword")));
        keyword.clear();
        keyword.sendKeys("ASM-001");
        pause();
        driver.findElement(By.cssSelector(
                        "form.filter-panel button[type='submit']"))
                .click();
        pause();
        assertTrue(driver.getPageSource().contains("ASM-001"));
    }

    /**
     * Kiểm thử mở chi tiết sản phẩm từ catalog.
     */
    @Test
    void catalogDetailWorks() {
        login(staffUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/catalog");
        pause();
        WebElement detailLink = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("article.product-card a.product-thumb")));
        detailLink.click();
        pause();
        assertTrue(wait.until(ExpectedConditions.urlContains("/catalog/")));
        assertTrue(driver.getPageSource().contains("Chi tiết sản phẩm"));
    }

    /**
     * Kiểm thử cập nhật số lượng và xóa dòng giỏ.
     */
    @Test
    void cartUpdateAndRemoveWork() {
        login(staffUsername, TEST_PASSWORD);
        addAsm001ToCart();
        WebElement quantity = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("input[name='quantity'][type='number']")));
        quantity.clear();
        quantity.sendKeys("2");
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Cập nhật')]"))
                .click();
        wait.until(ExpectedConditions.urlContains("/pos/cart"));
        wait.until(ExpectedConditions.attributeToBe(
                By.cssSelector("input[name='quantity'][type='number']"),
                "value",
                "2"));

        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Xóa')]"))
                .click();
        wait.until(ExpectedConditions.urlContains("/pos/cart"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("p.alert.alert-info"),
                "Giỏ hàng đang trống"));
    }

    /**
     * Kiểm thử lịch sử đơn hàng của staff.
     */
    @Test
    void staffOrderHistoryWorks() {
        login(staffUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/orders");
        pause();
        assertTrue(wait.until(ExpectedConditions.urlToBe(baseUrl + "/orders")));
        assertTrue(driver.getPageSource().contains("Lịch sử đơn hàng"));
    }

    /**
     * Kiểm thử staff xem tồn kho.
     */
    @Test
    void staffInventoryViewWorks() {
        login(staffUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/inventory");
        pause();
        assertTrue(driver.getPageSource().contains("Tồn kho"));
        assertTrue(driver.getPageSource().contains("ASM-001"));
    }

    /**
     * Kiểm thử manager xem lịch sử nhập kho.
     */
    @Test
    void managerImportHistoryWorks() {
        login(managerUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/inventory/imports");
        pause();
        assertTrue(driver.getPageSource().contains("Lịch sử nhập kho"));
    }

    /**
     * Kiểm thử manager xem cảnh báo tồn kho.
     */
    @Test
    void managerAlertsWorks() {
        login(managerUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/inventory/alerts");
        pause();
        assertTrue(driver.getPageSource().contains("Cảnh báo sắp hết hàng"));
    }

    /**
     * Kiểm thử manager sửa sản phẩm và đổi trạng thái.
     */
    @Test
    void managerEditDiscontinueAndReactivateWork() {
        login(managerUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/products");
        pause();
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[td[contains(normalize-space(.),'ASM-001')]]")));
        row.findElement(By.xpath(".//a[contains(normalize-space(.),'Sửa')]"))
                .click();
        pause();
        WebElement name = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("name")));
        name.clear();
        name.sendKeys("ASM-001 Selenium Edited");
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Lưu sản phẩm')]"))
                .click();
        wait.until(ExpectedConditions.urlToBe(baseUrl + "/products"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("tbody"),
                "ASM-001 Selenium Edited"));

        driver.get(baseUrl + "/products");
        pause();
        row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[td[contains(normalize-space(.),'ASM-001')]]")));
        row.findElement(By.xpath(
                        ".//button[contains(normalize-space(.),'Ngừng kinh doanh')]"))
                .click();
        wait.until(ExpectedConditions.urlToBe(baseUrl + "/products"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("tbody"),
                "DISCONTINUED"));

        row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[td[contains(normalize-space(.),'ASM-001')]]")));
        row.findElement(By.xpath(
                        ".//button[contains(normalize-space(.),'Kích hoạt lại')]"))
                .click();
        wait.until(ExpectedConditions.urlToBe(baseUrl + "/products"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("tbody"),
                "ACTIVE"));
    }

    /**
     * Kiểm thử staff bị chặn route manager.
     */
    @Test
    void staffCannotOpenManagerProducts() {
        login(staffUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/products");
        pause();
        assertTrue(driver.getPageSource().contains("403"));
    }

    /**
     * Kiểm thử manager mở trang quản lý sản phẩm.
     */
    @Test
    void managerCanOpenProductManagement() {
        login(managerUsername, TEST_PASSWORD);
        driver.get(baseUrl + "/products");
        pause();
        assertTrue(driver.getPageSource().contains("Quản lý sản phẩm"));
    }

    /**
     * Kiểm thử checkout CARD_TRANSFER bằng UI.
     */
    @Test
    void cardTransferCheckoutWorks() {
        login(staffUsername, TEST_PASSWORD);
        addAsm001ToCart();
        new Select(wait.until(ExpectedConditions.elementToBeClickable(
                        By.id("paymentType"))))
                .selectByValue("CARD_TRANSFER");
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Thanh toán')]"))
                .click();
        pause();
        wait.until(ExpectedConditions.urlContains("/orders/"));
        assertTrue(driver.getPageSource().contains("COMPLETED"));
    }

    /**
     * Kiểm thử simulateFail giữ giỏ và hiện lỗi thanh toán.
     */
    @Test
    void failedPaymentKeepsCart() {
        login(staffUsername, TEST_PASSWORD);
        addAsm001ToCart();
        new Select(wait.until(ExpectedConditions.elementToBeClickable(
                        By.id("paymentType"))))
                .selectByValue("CARD_TRANSFER");
        pause();
        driver.findElement(By.cssSelector(
                        "input[name='simulateFail'][type='checkbox']"))
                .click();
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Thanh toán')]"))
                .click();
        wait.until(webDriver -> webDriver.getPageSource()
                .contains("Yêu cầu không hợp lệ")
                || webDriver.getPageSource()
                        .contains("Thanh toán thẻ/chuyển khoản mô phỏng thất bại"));
        String page = driver.getPageSource();
        assertTrue(
                page.contains("Thanh toán mô phỏng thất bại")
                        || page.contains(
                                "Thanh toán thẻ/chuyển khoản mô phỏng thất bại"),
                "URL=" + driver.getCurrentUrl()
                        + "\nPAGE=" + page);
        driver.get(baseUrl + "/pos/cart");
        pause();
        assertTrue(driver.getPageSource().contains("ASM-001"));
    }

    private void addAsm001ToCart() {
        driver.get(baseUrl + "/catalog");
        pause();
        WebElement keyword = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("keyword")));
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
    }

    private void createAccount(String username, String role) {
        userAccountManagement.create(
                username,
                Password.UnencryptedPassword.of(TEST_PASSWORD),
                Role.of(role));
    }

    private void login(String username, String password) {
        driver.get(baseUrl + "/login");
        pause();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("username")))
                .sendKeys(username);
        pause();
        WebElement passwordField = driver.findElement(By.id("password"));
        passwordField.clear();
        passwordField.sendKeys(password);
        pause();
        driver.findElement(By.xpath(
                        "//button[contains(normalize-space(.),'Đăng nhập')]"))
                .click();
        pause();
        wait.until(ExpectedConditions.urlToBe(baseUrl + "/"));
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
