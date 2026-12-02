package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG KÝ (/dangky - register.jsp)
 * =========================================================================
 */
public class RegisterPage extends BasePage {

    // Locator khớp với register.jsp
    private final By txtFullname = By.name("fullname");
    private final By txtPhone = By.name("phone");
    private final By txtUsername = By.id("username");
    private final By txtEmail = By.name("email");
    private final By txtPassword = By.id("password");
    private final By txtConfirmPassword = By.id("confirm_password");
    private final By btnRegister = By.xpath("//button[@type='submit']");
    private final By alertError = By.cssSelector(".alert-error");
    private final By alertSuccess = By.cssSelector(".alert-success");
    private final By lblUsernameError = By.id("usernameError");
    private final By lblPasswordError = By.id("passwordError");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void fillRegistrationForm(String fullname, String phone, String username,
                                     String email, String password, String confirmPassword) {
        type(txtFullname, fullname);
        type(txtPhone, phone);
        type(txtUsername, username);
        type(txtEmail, email);
        type(txtPassword, password);
        type(txtConfirmPassword, confirmPassword);
    }

    public void submit() {
        click(btnRegister);
    }

    public void register(String fullname, String phone, String username,
                         String email, String password, String confirmPassword) {
        fillRegistrationForm(fullname, phone, username, email, password, confirmPassword);
        submit();
    }

    public boolean isSuccessDisplayed() {
        return waitForVisible(alertSuccess);
    }

    public boolean isErrorDisplayed() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(alertError),
                    ExpectedConditions.visibilityOfElementLocated(lblUsernameError),
                    ExpectedConditions.visibilityOfElementLocated(lblPasswordError)
            ));
        } catch (Exception ignored) {
            // Fall through to element check
        }
        return isDisplayedNow(alertError)
                || hasNonBlankText(lblUsernameError)
                || hasNonBlankText(lblPasswordError);
    }

    public String getErrorMessage() {
        if (isDisplayedNow(alertError)) {
            return getVisibleText(alertError);
        }
        if (hasNonBlankText(lblUsernameError)) {
            return driver.findElement(lblUsernameError).getText().trim();
        }
        if (hasNonBlankText(lblPasswordError)) {
            return driver.findElement(lblPasswordError).getText().trim();
        }
        return "";
    }
}
