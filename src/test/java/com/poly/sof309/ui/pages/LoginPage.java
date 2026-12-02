package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG NHẬP (/dangnhap - DangNhap.jsp)
 * Chỉ quản lý Locator và hành động tương tác UI, kế thừa BasePage.
 * =========================================================================
 */
public class LoginPage extends BasePage {

    // Locator khớp với DangNhap.jsp
    private final By txtUsername = By.name("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.xpath("//button[@type='submit']");
    private final By alertError = By.cssSelector(".alert-error");
    private final By lblPasswordError = By.id("passwordError");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void enterUsername(String username) {
        type(txtUsername, username);
    }

    public void enterPassword(String password) {
        type(txtPassword, password);
    }

    public void clickLogin() {
        click(btnLogin);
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
        return isDisplayedNow(alertError) || hasNonBlankText(lblPasswordError);
    }

    public String getErrorMessage() {
        if (isDisplayedNow(alertError)) {
            return getVisibleText(alertError);
        }
        if (hasNonBlankText(lblPasswordError)) {
            return driver.findElement(lblPasswordError).getText().trim();
        }
        return "";
    }
}
