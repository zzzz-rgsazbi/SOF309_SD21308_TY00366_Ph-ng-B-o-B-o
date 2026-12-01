package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - P2] KỊCH BẢN TESTNG DATA-DRIVEN CHO CHỨC NĂNG ĐĂNG NHẬP
 * Áp dụng @DataProvider kiểm thử lặp nhiều tài khoản & gắn nhãn groups = "smoke".
 * =========================================================================
 */
public class LoginTest extends BaseUiTest {

    private LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        loginPage = new LoginPage(driver);
    }

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][] {
                {"admin", "Admin@123", true, "/tong-quan", "Admin đăng nhập thành công phải chuyển về /tong-quan"},
                {"shop01", "Shop@1234", true, "/shop", "Shop Owner đăng nhập thành công phải chuyển về /shop"},
                {"customer01", "User@1234", true, "/user/home", "Khách hàng đăng nhập thành công phải chuyển về /user/home"},
                {"admin", "wrongPass", false, "/dangnhap", "Sai mật khẩu phải giữ ở trang đăng nhập và báo lỗi"},
                {"lockedUser", "12345678", false, "/dangnhap", "Tài khoản bị khóa không được phép đăng nhập"}
        };
    }

    @Test(dataProvider = "loginAccounts", groups = {"smoke"})
    public void testLoginDataDriven(String username, String password, boolean expectedSuccess,
                                    String expectedUrlPart, String message) {
        driver.get(baseUrl + "/dangnhap");
        loginPage.login(username, password);

        if (expectedSuccess) {
            Assert.assertTrue(driver.getCurrentUrl().contains(expectedUrlPart),
                    message + " | Actual URL: " + driver.getCurrentUrl());
        } else {
            Assert.assertTrue(loginPage.isErrorDisplayed(),
                    message + " | Không thấy thông báo lỗi trên giao diện");
        }
    }
}
