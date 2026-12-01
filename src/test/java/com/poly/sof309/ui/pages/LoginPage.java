package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG NHẬP (/dangnhap - DangNhap.jsp)
 * Chỉ quản lý Locator và hành động tương tác UI, sử dụng WebDriverWait.
 * =========================================================================
 */
public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locator khớp với DangNhap.jsp
    private final By txtUsername = By.name("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.xpath("//button[@type='submit']");
    private final By alertError = By.cssSelector(".alert-error");
    private final By lblPasswordError = By.id("passwordError");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void enterUsername(String username) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername));
        el.clear();
        el.sendKeys(username);
    }

    public void enterPassword(String password) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPassword));
        el.clear();
        el.sendKeys(password);
    }

    public void clickLogin() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnLogin));
        btn.click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public boolean waitForUrlContains(String urlPart) {
        try {
            return wait.until(ExpectedConditions.urlContains(urlPart));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(alertError),
                    ExpectedConditions.visibilityOfElementLocated(lblPasswordError)
            ));
        } catch (Exception ignored) {
            // Fall through to element check
        }
        return !driver.findElements(alertError).isEmpty()
                || (!driver.findElements(lblPasswordError).isEmpty()
                && !driver.findElement(lblPasswordError).getText().isBlank());
    }

    public String getErrorMessage() {
        if (!driver.findElements(alertError).isEmpty()) {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(alertError)).getText().trim();
        }
        if (!driver.findElements(lblPasswordError).isEmpty()) {
            return driver.findElement(lblPasswordError).getText().trim();
        }
        return "";
    }
}
