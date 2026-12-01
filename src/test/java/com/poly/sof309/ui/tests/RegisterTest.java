package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * =========================================================================
 * [Y4 - P2] KỊCH BẢN TESTNG DATA-DRIVEN CHO CHỨC NĂNG ĐĂNG KÝ
 * =========================================================================
 */
public class RegisterTest extends BaseUiTest {

    private RegisterPage registerPage;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        registerPage = new RegisterPage(driver);
    }

    @DataProvider(name = "registerData")
    public Object[][] getRegisterData() {
        return new Object[][] {
                {"Nguyen Van A", "0901234567", "khachhang_01", "khachhang01@gmail.com", "Pass@1234", "Pass@1234", true},
                {"Nguyen Van B", "0901234568", "ab", "khachhang02@gmail.com", "Pass@1234", "Pass@1234", false},
                {"Nguyen Van C", "0901234569", "admin", "admin@gmail.com", "Pass@1234", "Pass@1234", false},
                {"Nguyen Van D", "0901234570", "khachhang_03", "khachhang03@gmail.com", "Pass@1234", "Mismatch@1", false}
        };
    }

    @Test(dataProvider = "registerData", groups = {"regression"})
    public void testRegisterValidationUI(String fullname, String phone, String username,
                                         String email, String password, String confirmPassword,
                                         boolean expectedSuccess) {
        driver.get(baseUrl + "/dangky");
        registerPage.register(fullname, phone, username, email, password, confirmPassword);

        if (expectedSuccess) {
            Assert.assertTrue(registerPage.isSuccessDisplayed(),
                    "Đăng ký hợp lệ phải hiển thị thông báo gửi OTP thành công");
        } else {
            Assert.assertTrue(registerPage.isErrorDisplayed(),
                    "Đăng ký không hợp lệ phải hiển thị cảnh báo lỗi");
        }
    }
}
