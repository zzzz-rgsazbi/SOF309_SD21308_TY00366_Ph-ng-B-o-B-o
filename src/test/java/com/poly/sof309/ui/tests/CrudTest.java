package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.ProductPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - P2] KỊCH BẢN TESTNG CHO CHỨC NĂNG CRUD SẢN PHẨM
 * Áp dụng Test Groups ("smoke", "regression") và dependsOnMethods.
 * =========================================================================
 */
public class CrudTest extends BaseUiTest {

    private ProductPage productPage;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        productPage = new ProductPage(driver);
    }

    @Test(groups = {"smoke"})
    public void testCreateProductSuccess() {
        driver.get(baseUrl + "/product");
        productPage.createProduct(
                "Cơm tấm sườn bì chả",
                "1",
                "1",
                "45000",
                "50",
                "ACTIVE",
                "Món đặc sản truyền thống"
        );
        Assert.assertTrue(productPage.isSuccessMessageDisplayed(),
                "Thêm món ăn hợp lệ phải hiển thị thông báo thành công");
    }

    @Test(groups = {"regression"})
    public void testCreateProductInvalidPrice() {
        driver.get(baseUrl + "/product");
        productPage.createProduct(
                "Trà sữa trân châu",
                "1",
                "1",
                "-10000",
                "20",
                "ACTIVE",
                "Giá âm không hợp lệ"
        );
        Assert.assertTrue(productPage.isErrorMessageDisplayed(),
                "Nhập giá âm phải hiển thị thông báo lỗi");
    }

    @Test(groups = {"regression"}, dependsOnMethods = {"testCreateProductSuccess"})
    public void testDeleteProduct() {
        driver.get(baseUrl + "/product");
        productPage.clickDeleteProduct();
        Assert.assertTrue(productPage.isSuccessMessageDisplayed(),
                "Xóa sản phẩm phải hiển thị thông báo thành công");
    }
}
