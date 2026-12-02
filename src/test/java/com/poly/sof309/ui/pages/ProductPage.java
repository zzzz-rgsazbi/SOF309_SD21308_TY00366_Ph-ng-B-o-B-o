package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * =========================================================================
 * [Y4] PAGE OBJECT MODEL (POM) CHO TRANG QUẢN LÝ SẢN PHẨM (/product - taoProduct.jsp)
 * =========================================================================
 */
public class ProductPage extends BasePage {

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
        super(driver);
    }

    public void createProduct(String name, String shopId, String categoryId,
                              String price, String stockQuantity, String status, String description) {
        type(txtProductName, name);
        type(txtShopId, shopId);
        type(txtCategoryId, categoryId);
        type(txtPrice, price);
        type(txtStockQuantity, stockQuantity);
        selectByValue(ddlStatus, status);
        type(txtDescription, description);
        click(btnSave);
    }

    public void clickDeleteProduct() {
        click(btnDelete);
    }

    public boolean isSuccessMessageDisplayed() {
        return waitForVisible(alertSuccess);
    }

    public String getSuccessMessage() {
        return getVisibleText(alertSuccess);
    }

    public boolean isErrorMessageDisplayed() {
        return waitForVisible(alertDanger);
    }

    public String getErrorMessage() {
        return getVisibleText(alertDanger);
    }
}
