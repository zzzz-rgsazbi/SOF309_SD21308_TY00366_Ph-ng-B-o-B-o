# NHẬT KÝ MINH CHỨNG TƯƠNG TÁC CÙNG AI (AI LOG 06)
## AI CODE REVIEW & TỐI ƯU MÃ NGUỒN KIỂM THỬ (Y6)

* **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
* **Sinh viên thực hiện:** Phùng Bảo Bảo (MSSV: TY00366)
* **Lớp:** SD21308
* **Ngày thực hiện:** 02/12/2026
* **Mục tiêu:** Đưa toàn bộ mã nguồn kiểm thử (JUnit 5 Unit Test & Selenium TestNG POM) cho AI review, phát hiện các điểm chưa tối ưu (anti-pattern, trùng lặp code, selector, quản lý tài nguyên) và đề xuất hướng refactor để hoàn thiện hồ sơ Y6.

---

### 1. Ngữ cảnh & Mục tiêu
* Kiểm tra toàn bộ hệ thống kiểm thử tự động trong `src/test/java/com/poly/sof309/`:
  * Unit Test JUnit 5: `AuthControllerTest.java`, `CategoryControllerTest.java`, `ProductControllerTest.java`, `SampleControllerTest.java`
  * Selenium Page Object Model (POM) & TestNG: `DriverManager.java`, `TestWebServer.java`, `TestListener.java`, `BaseUiTest.java`, `LoginPage.java`, `RegisterPage.java`, `ProductPage.java`, `LoginTest.java`, `RegisterTest.java`, `CrudTest.java`

---

### 2. Câu lệnh Prompt đã gửi cho AI
```text
Bạn là Senior QA Automation Engineer. Hãy review toàn bộ mã nguồn kiểm thử tự động (JUnit 5 và Selenium TestNG POM) trong dự án SOF309 của tôi và chỉ ra:
1. Các vấn đề về Wait / Synchronization trong Selenium (có bị trộn Implicit Wait và Explicit Wait không?).
2. Sự trùng lặp code trong các Page Object (LoginPage, RegisterPage, ProductPage) và đề xuất refactor.
3. Các điểm cần cải thiện về Selector, Test Data, và khả năng bảo trì của TestNG Suite / Listener.
```

---

### 3. Kết quả phân tích & Đề xuất tối ưu từ AI (Raw Output)

#### A. Quản lý Wait trong `DriverManager.java` và các Page Classes
* **Phát hiện:** Trong `DriverManager.initDriver()`, đang thiết lập `driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3))` trong khi các Page Class (`LoginPage`, `RegisterPage`, `ProductPage`) đều sử dụng `WebDriverWait` (Explicit Wait 10 giây).
* **Tác động:** Theo khuyến cáo của Selenium, việc trộn lẫn **Implicit Wait** và **Explicit Wait** có thể gây cộng dồn hoặc trễ bất thường (ví dụ: khi gọi `driver.findElements(locator).isEmpty()` trong `LoginPage.isErrorDisplayed()`, trình duyệt sẽ phải chờ hết 3 giây implicit wait dù phần tử không tồn tại).
* **Đề xuất:** Bỏ `implicitlyWait(Duration.ofSeconds(3))` hoặc đặt về `Duration.ZERO`, chỉ sử dụng `WebDriverWait` nhất quán ở tầng Page Object.

#### B. Trùng lặp thao tác ở các Page Object (`LoginPage`, `RegisterPage`, `ProductPage`)
* **Phát hiện:** Các phương thức nhập liệu (`enterUsername`, `enterPassword`, ...) và click nút (`clickLogin`, ...) đều lặp lại cùng một khối lệnh:
  ```java
  WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
  el.clear();
  el.sendKeys(text);
  ```
* **Đề xuất:** Tạo lớp cha `BasePage` (hoặc helper dùng chung) chứa các phương thức `type(By locator, String value)`, `click(By locator)`, `isElementVisible(By locator)` để giảm lặp code và dễ bảo trì.

#### C. Selector & Kiểm tra hiển thị lỗi trong `LoginPage.java`
* **Phát hiện:**
  * `btnLogin = By.xpath("//button[@type='submit']")` dùng XPath tương đối ổn định, nhưng các form phức tạp hơn nên ưu tiên `By.id()` hoặc `By.cssSelector()` nếu phần tử có `id` cố định.
  * Trong `LoginPage.isErrorDisplayed()`, khi kiểm tra `alertError` đang dùng `!driver.findElements(alertError).isEmpty()` (chỉ kiểm tra tồn tại trong DOM) thay vì kiểm tra phần tử thực sự đang hiển thị (`isDisplayed()`).
* **Đề xuất:** Kiểm tra thêm `isDisplayed()` hoặc tái sử dụng hàm `isElementVisible(By)` từ `BasePage`.

#### D. Quản lý tên file ảnh chụp lỗi trong `TestListener.java`
* **Phát hiện:** Tên file screenshot dùng `yyyyMMdd_HHmmss` (độ phân giải theo giây). Nếu 2 test fail liên tiếp trong cùng 1 giây (hoặc khi chạy song song), file sau có thể ghi đè file trước.
* **Đề xuất:** Thêm mili-giây (`yyyyMMdd_HHmmss_SSS`) hoặc `System.currentTimeMillis()` vào tên file ảnh.

#### E. Điểm mạnh đã đạt chuẩn trong mã nguồn hiện tại
* **Tuân thủ POM rõ ràng:** Tách biệt hoàn toàn Locator/Action trong `pages/` và Assertion/Test Data trong `tests/`.
* **JUnit 5 nâng cao (`AuthControllerTest`, `ProductControllerTest`, `CategoryControllerTest`):** Áp dụng tốt `@ParameterizedTest` + `@CsvSource` cho Phân tích giá trị biên (BVA) và Phân vùng tương đương (EP), kết hợp `assertThrows()` và `@Timeout`.
* **CI/CD Ready:** `DriverManager` hỗ trợ tự động chuyển sang `--headless=new` khi có biến môi trường `CI=true`, đồng bộ tốt với `.github/workflows/test.yml`.

---

### 4. Chỉnh sửa của Sinh viên & Kết luận
* **Các tối ưu đã trực tiếp áp dụng vào mã nguồn:**
  * Tạo lớp cơ sở `BasePage.java` (`type`, `click`, `selectByValue`, `waitForVisible`, `isDisplayedNow`, `hasNonBlankText`, `getVisibleText`) và cho `LoginPage`, `RegisterPage`, `ProductPage` kế thừa để loại bỏ code lặp.
  * Cập nhật `DriverManager.java` đặt `implicitlyWait(Duration.ZERO)` để không trộn Implicit Wait với Explicit Wait (`WebDriverWait`).
  * Cập nhật `LoginPage.java` và `RegisterPage.java` kiểm tra hiển thị thực tế (`isDisplayed()`) qua `isDisplayedNow(...)` thay vì chỉ kiểm tra tồn tại trong DOM.
  * Cập nhật `TestListener.java` dùng định dạng `yyyyMMdd_HHmmss_SSS` (có mili-giây) để tránh trùng tên file ảnh chụp lỗi.
* **Trạng thái hồ sơ AI Logs (Y6):** Đã hoàn thiện đủ **6/6 file** minh chứng trong thư mục `docs/ai-logs/`:
  1. `01_test_design_ai.md`
  2. `02_junit_script_ai.md`
  3. `03_selenium_pom_ai.md`
  4. `04_debug_logs_ai.md`
  5. `05_github_actions_ai.md`
  6. `06_code_review_ai.md`
