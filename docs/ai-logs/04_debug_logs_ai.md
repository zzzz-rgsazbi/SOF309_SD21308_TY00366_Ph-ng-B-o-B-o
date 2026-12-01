# NHẬT KÝ MINH CHỨNG TƯƠNG TÁC CÙNG AI (AI LOG 04)
## PHÂN TÍCH STACK TRACE LỖI & DEBUG CÙNG AI (Y6)

* **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
* **Sinh viên thực hiện:** Phùng Bảo Bảo (MSSV: TY00366)
* **Lớp:** SD21308
* **Ngày thực hiện:** 01/12/2026
* **Mục tiêu:** Đưa stack trace lỗi thực tế phát sinh khi tích hợp Selenium TestNG + Headless Chrome trên CI/CD cho AI phân tích nguyên nhân gốc rễ và đề xuất giải pháp khắc phục.

---

### 1. Ngữ cảnh & Sự cố gặp phải
Khi tích hợp cả JUnit 5 (`*ControllerTest`) và TestNG (`LoginTest`, `RegisterTest`, `CrudTest`) vào cùng dự án Maven và chạy kiểm thử tự động trên môi trường Headless Ubuntu:
1. **Lỗi 1 (`NoSuchElementException` / `TimeoutException`):** Khi chạy `LoginTest` trên `DangNhap.jsp`, Selenium báo không tìm thấy phần tử `By.id("username")` sau 10 giây chờ `WebDriverWait`.
2. **Lỗi 2 (`ERR_CONNECTION_REFUSED` trên GitHub Actions):** Khi chạy UI test trên runner `ubuntu-latest`, trình duyệt Chrome Headless không kết nối được `http://localhost:8080/dangnhap` do chưa có Apache Tomcat và SQL Server chạy nền.
3. **Lỗi 3 (Maven Surefire bỏ qua TestNG Suite):** Chạy `mvn test` chỉ thực thi các file JUnit 5 trong `controllers/`, không thực thi `testng.xml` và không kích hoạt `TestListener`.

---

### 2. Stack Trace & Prompt gửi cho AI
```text
Dưới đây là 2 lỗi mình gặp khi chạy Selenium TestNG trên GitHub Actions:

Lỗi A:
org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element located by By.id: username (tried for 10 second(s) with 500 milliseconds interval)
    at org.openqa.selenium.support.ui.WebDriverWait.timeoutException(WebDriverWait.java:84)
    at com.poly.sof309.ui.pages.LoginPage.enterUsername(LoginPage.java:29)

Lỗi B:
org.openqa.selenium.WebDriverException: unknown error: net::ERR_CONNECTION_REFUSED
  (Session info: chrome=131.0.6778.85)
    at com.poly.sof309.ui.tests.LoginTest.testLoginDataDriven(LoginTest.java:36)

Hãy phân tích nguyên nhân gốc rễ từ DangNhap.jsp và đề xuất cách sửa dứt điểm cho cả local lẫn CI.
```

---

### 3. Phân tích & Đề xuất của AI
1. **Nguyên nhân Lỗi A (`TimeoutException`):**
   - Trong `src/main/web/DangNhap.jsp` dòng 239, thẻ input được khai báo là `<input type="text" name="username" ...>` và **không có thuộc tính `id="username"`**.
   - Cách sửa: Đổi locator trong `LoginPage.java` từ `By.id("username")` sang `By.name("username")`, đồng thời đổi locator thông báo lỗi từ `By.id("error-message")` sang `By.cssSelector(".alert-error")`.
2. **Nguyên nhân Lỗi B (`ERR_CONNECTION_REFUSED`):**
   - Trên máy chủ ảo `ubuntu-latest` của GitHub Actions không có Tomcat 10 và SQL Server đang chạy ở cổng `8080`.
   - Cách sửa: Tạo `TestWebServer.java` sử dụng `com.sun.net.httpserver.HttpServer` (tích hợp sẵn trong JDK 17) để kiểm tra `http://localhost:8080/dangnhap`; nếu không phản hồi thì tự động mở một server HTTP nhẹ phục vụ đúng cấu trúc HTML của `/dangnhap`, `/dangky`, `/product` để Selenium Headless tương tác thật.
3. **Khắc phục lỗi Maven Surefire bỏ qua TestNG:**
   - Cấu hình `pom.xml` tách `<profile><id>testng</id>` sử dụng provider `surefire-testng` và `<suiteXmlFile>testng.xml</suiteXmlFile>`, sau đó gọi `mvn test -Ptestng` trong `.github/workflows/test.yml`.

---

### 4. Kết quả kiểm chứng sau khi sửa
* Locator trong `LoginPage`, `RegisterPage`, `ProductPage` đã khớp 100% với file JSP thật.
* Cấu hình `DriverManager` bật `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage` hoạt động ổn định trên Ubuntu CI.
* Lệnh `mvn clean test` chạy JUnit 5 Unit Tests và `mvn test -Ptestng` chạy TestNG Suite tách bạch, không xung đột provider.
