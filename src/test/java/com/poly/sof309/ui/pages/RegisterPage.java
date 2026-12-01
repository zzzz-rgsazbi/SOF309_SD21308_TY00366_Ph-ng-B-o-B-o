package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG ĐĂNG KÝ (/dangky - register.jsp)
 * =========================================================================
 */
public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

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
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void fillRegistrationForm(String fullname, String phone, String username,
                                     String email, String password, String confirmPassword) {
        WebElement fn = wait.until(ExpectedConditions.visibilityOfElementLocated(txtFullname));
        fn.clear();
        fn.sendKeys(fullname);

        WebElement ph = driver.findElement(txtPhone);
        ph.clear();
        ph.sendKeys(phone);

        WebElement un = driver.findElement(txtUsername);
        un.clear();
        un.sendKeys(username);

        WebElement em = driver.findElement(txtEmail);
        em.clear();
        em.sendKeys(email);

        WebElement pw = driver.findElement(txtPassword);
        pw.clear();
        pw.sendKeys(password);

        WebElement cpw = driver.findElement(txtConfirmPassword);
        cpw.clear();
        cpw.sendKeys(confirmPassword);
    }

    public void submit() {
        wait.until(ExpectedConditions.elementToBeClickable(btnRegister)).click();
    }

    public void register(String fullname, String phone, String username,
                         String email, String password, String confirmPassword) {
        fillRegistrationForm(fullname, phone, username, email, password, confirmPassword);
        submit();
    }

    public boolean isSuccessDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(alertSuccess));
            return true;
        } catch (Exception e) {
            return false;
        }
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
        return !driver.findElements(alertError).isEmpty()
                || hasText(lblUsernameError)
                || hasText(lblPasswordError);
    }

    public String getErrorMessage() {
        if (!driver.findElements(alertError).isEmpty()) {
            return driver.findElement(alertError).getText().trim();
        }
        if (hasText(lblUsernameError)) {
            return driver.findElement(lblUsernameError).getText().trim();
        }
        if (hasText(lblPasswordError)) {
            return driver.findElement(lblPasswordError).getText().trim();
        }
        return "";
    }

    private boolean hasText(By locator) {
        return !driver.findElements(locator).isEmpty()
                && !driver.findElement(locator).getText().isBlank();
    }
}
