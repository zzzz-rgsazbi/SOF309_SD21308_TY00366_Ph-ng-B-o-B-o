package com.poly.sof309.ui.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Quản lý vòng đời WebDriver theo ThreadLocal cho Selenium TestNG.
 * Tự động bật chế độ Headless Chrome khi chạy trên môi trường CI/CD (GitHub Actions)
 * hoặc khi truyền tham số -Dheadless=true.
 */
public class DriverManager {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {
    }

    /**
     * Khởi tạo ChromeDriver mới nếu thread hiện tại chưa có driver.
     */
    public static WebDriver initDriver() {
        if (driverThreadLocal.get() == null) {
            ChromeOptions options = new ChromeOptions();
            boolean isCi = Boolean.parseBoolean(System.getenv("CI"));
            boolean isHeadlessProp = Boolean.parseBoolean(System.getProperty("headless", "false"));

            if (isCi || isHeadlessProp) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--disable-gpu");
                options.addArguments("--remote-allow-origins=*");
                options.addArguments("--window-size=1920,1080");
            } else {
                options.addArguments("--start-maximized");
            }

            WebDriver driver = new ChromeDriver(options);
            // Chỉ dùng Explicit Wait (WebDriverWait) trong BasePage, không trộn Implicit Wait
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
            driverThreadLocal.set(driver);
        }
        return driverThreadLocal.get();
    }

    /**
     * Trả về WebDriver hiện tại của thread.
     */
    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    /**
     * Đóng trình duyệt và giải phóng ThreadLocal.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
