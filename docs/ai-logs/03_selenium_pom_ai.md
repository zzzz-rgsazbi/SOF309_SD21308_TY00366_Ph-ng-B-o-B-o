# NHẬT KÝ MINH CHỨNG TƯƠNG TÁC CÙNG AI (AI LOG 03)
## XÂY DỰNG SELENIUM PAGE OBJECT MODEL & TESTNG FRAMEWORK NÂNG CAO (Y4)

* **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
* **Sinh viên thực hiện:** Phùng Bảo Bảo (MSSV: TY00366)
* **Lớp:** SD21308
* **Ngày thực hiện:** 29/11/2026
* **Mục tiêu:** Nâng cấp bộ kiểm thử giao diện Selenium WebDriver theo mô hình Page Object Model (POM) kết hợp TestNG nâng cao: `groups = "smoke" / "regression"`, `dependsOnMethods`, `@DataProvider`, `ITestListener` tự động chụp ảnh lỗi vào `screenshots/` và file cấu hình `testng.xml`.

---

### 1. Ngữ cảnh & Mục tiêu
* Dự án Web POB (JSP/Servlet) có các trang giao diện chính: `DangNhap.jsp` (`/dangnhap`), `register.jsp` (`/dangky`), `taoProduct.jsp` (`/product`).
* Cần tách biệt hoàn toàn Locator khỏi Test Script theo chuẩn POM, sử dụng `WebDriverWait` thay cho `Thread.sleep()`, và tổ chức bộ test chạy được theo nhóm (`smoke`, `regression`) với cơ chế Data-Driven và tự động chụp ảnh màn hình khi có test fail.

---

### 2. Câu lệnh Prompt đã gửi cho AI
```text
Bạn là Automation QA Engineer. Dựa trên cấu trúc HTML thực tế của 3 file JSP:
- src/main/web/DangNhap.jsp
- src/main/web/register.jsp
- src/main/web/shop/taoProduct.jsp

Hãy nâng cấp khung Selenium WebDriver + TestNG trong src/test/java/com/poly/sof309/ui/ gồm:
1. utils/DriverManager.java: Quản lý WebDriver bằng ThreadLocal, hỗ trợ bật Chrome Headless (--headless=new, --no-sandbox, --disable-dev-shm-usage) khi biến môi trường CI=true.
2. listeners/TestListener.java: Implement ITestListener, tự động chụp ảnh màn hình lưu vào thư mục screenshots/<testName>_<timestamp>.png khi onTestFailure.
3. pages/LoginPage.java, RegisterPage.java, ProductPage.java: Sử dụng WebDriverWait (Duration.ofSeconds(10)), tuyệt đối không dùng Thread.sleep().
4. tests/LoginTest.java, RegisterTest.java, CrudTest.java:
   - Sử dụng TestNG (@Test, @DataProvider, groups = "smoke" / "regression", dependsOnMethods).
5. File testng.xml ở thư mục gốc khai báo listener TestListener và các class test.
```

---

### 3. Kết quả AI sinh ra (Raw Output Summary)
AI đã sinh ra bộ khung hoàn chỉnh:
1. `DriverManager.java`: Khởi tạo `ChromeDriver` an toàn theo luồng `ThreadLocal`, tự động nhận diện môi trường CI để thêm cờ `--headless=new`.
2. `TestListener.java`: Bắt sự kiện `onTestFailure`, ép kiểu `TakesScreenshot`, lưu file `.png` vào `screenshots/`.
3. `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`: Đóng gói locator và thao tác nghiệp vụ, chờ phần tử bằng `ExpectedConditions.visibilityOfElementLocated` và `elementToBeClickable`.
4. `LoginTest.java`, `RegisterTest.java`, `CrudTest.java`: Tách biệt kịch bản Data-Driven (`@DataProvider(name = "loginAccounts")`, `@DataProvider(name = "registerData")`) và ràng buộc `dependsOnMethods = {"testCreateProductSuccess"}` trên `testDeleteProduct`.
5. `testng.xml`: Gom nhóm suite `SOF309_POB_Automation_Suite` với `<listeners>`.

---

### 4. Chỉnh sửa của Sinh viên & Lý do sửa
* **Điểm AI sinh ban đầu chưa khớp thực tế:**
  1. Ban đầu `LoginPage.java` dùng `By.id("username")` và `By.id("error-message")`, nhưng khi đối chiếu lại `DangNhap.jsp`, ô nhập tài khoản chỉ có `name="username"` (không có `id`), và hộp thông báo lỗi dùng class `.alert-error`. Sinh viên đã sửa lại thành `By.name("username")` và `By.cssSelector(".alert-error")`.
  2. Trong `pom.xml`, dự án đang dùng `maven-surefire-plugin` mặc định chạy JUnit 5 (`*ControllerTest`). Nếu thêm TestNG vào cùng classpath mà không tách profile, Surefire sẽ không tự chạy `testng.xml`. Sinh viên đã bổ sung profile `<id>testng</id>` với `surefire-testng` và `<suiteXmlFile>testng.xml</suiteXmlFile>` để chạy song song cả Unit Test JUnit 5 và UI Test TestNG.
  3. Để UI Test chạy được ổn định trên cả máy local (khi bật Tomcat) lẫn môi trường CI không có DB SQL Server, sinh viên đã bổ sung `TestWebServer.java` tự kiểm tra `localhost:8080` và chỉ bật server HTTP nhẹ dự phòng khi chưa có Tomcat.
