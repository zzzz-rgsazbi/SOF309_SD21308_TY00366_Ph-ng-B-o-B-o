# NHẬT KÝ MINH CHỨNG TƯƠNG TÁC CÙNG AI (AI LOG 05)
## CẤU HÌNH CI/CD VỚI GITHUB ACTIONS (Y5)

* **Môn học:** SOF309 - Kiểm thử nâng cao cùng AI
* **Sinh viên thực hiện:** Phùng Bảo Bảo (MSSV: TY00366)
* **Lớp:** SD21308
* **Ngày thực hiện:** 01/12/2026
* **Mục tiêu:** Tự động hóa quy trình kiểm thử (Unit Test JUnit 5 + Selenium TestNG Headless Chrome) mỗi khi `push` hoặc `pull_request` lên GitHub và xuất báo cáo + ảnh chụp lỗi lên tab Artifacts.

---

### 1. Câu lệnh Prompt đã gửi cho AI
```text
Hãy viết file .github/workflows/test.yml cho dự án Maven Java 17 (có cả JUnit 5 và TestNG Selenium) chạy trên ubuntu-latest:
1. Trigger khi push hoặc pull_request vào nhánh main, master, Bao (và hỗ trợ workflow_dispatch).
2. Cài đặt JDK 17 (temurin) và cache Maven.
3. Chạy Unit Test JUnit 5 (mvn clean test).
4. Chạy Selenium TestNG UI Test ở chế độ Headless Chrome (biến môi trường CI=true, lệnh mvn test -Ptestng).
5. Luôn luôn (if: always()) upload thư mục target/surefire-reports/ và screenshots/ lên Artifact tên test-execution-results.
```

---

### 2. Kết quả AI sinh ra & Tinh chỉnh của Sinh viên
* **Kết quả AI sinh:** File `.github/workflows/test.yml` sử dụng `actions/checkout@v4`, `actions/setup-java@v4` và `actions/upload-artifact@v4`.
* **Tinh chỉnh của sinh viên:**
  - Đặt `if: always()` ở bước `Upload Test Reports & Screenshots` để kể cả khi có test fail, giảng viên và sinh viên vẫn tải được file zip `test-execution-results` chứa XML/HTML report và ảnh chụp màn hình lỗi trong `screenshots/`.
  - Bổ sung `.gitkeep` trong thư mục `screenshots/` để bước `upload-artifact` không gặp cảnh báo thiếu thư mục khi tất cả test đều Pass.
