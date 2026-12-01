package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG QUẢN LÝ SẢN PHẨM (/product - taoProduct.jsp)
 * =========================================================================
 */
public class ProductPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locator khớp với taoProduct.jsp
    private final By txtProductName = By.id("productname");
    private final By txtShopId = By.id("shopid");
    private final By txtCategoryId = By.id("categoryid");
    private final By txtPrice = By.id("price");
    private final By txtStockQuantity = By.id("stock_quantity");
    private final By ddlStatus = By.id("status");
    private final By txtDescription = By.id("description");
    private final By btnSave = By.xpath("//button[@type='submit' and (contains(@class,'btn-primary') or @id='btnSubmitProduct')]");
    private final By btnDelete = By.id("btnDeleteProduct");
    private final By alertSuccess = By.cssSelector(".alert-success");
    private final By alertDanger = By.cssSelector(".alert-danger");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void createProduct(String name, String shopId, String categoryId,
                              String price, String stockQuantity, String status, String description) {
        WebElement nameEl = wait.until(ExpectedConditions.visibilityOfElementLocated(txtProductName));
        nameEl.clear();
        nameEl.sendKeys(name);

        WebElement shopEl = driver.findElement(txtShopId);
        shopEl.clear();
        shopEl.sendKeys(shopId);

        WebElement catEl = driver.findElement(txtCategoryId);
        catEl.clear();
        catEl.sendKeys(categoryId);

        WebElement priceEl = driver.findElement(txtPrice);
        priceEl.clear();
        priceEl.sendKeys(price);

        WebElement stockEl = driver.findElement(txtStockQuantity);
        stockEl.clear();
        stockEl.sendKeys(stockQuantity);

        new Select(driver.findElement(ddlStatus)).selectByValue(status);

        WebElement descEl = driver.findElement(txtDescription);
        descEl.clear();
        descEl.sendKeys(description);

        wait.until(ExpectedConditions.elementToBeClickable(btnSave)).click();
    }

    public void clickDeleteProduct() {
        wait.until(ExpectedConditions.elementToBeClickable(btnDelete)).click();
    }

    public boolean isSuccessMessageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(alertSuccess));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(alertSuccess)).getText().trim();
    }

    public boolean isErrorMessageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(alertDanger));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(alertDanger)).getText().trim();
    }
}
