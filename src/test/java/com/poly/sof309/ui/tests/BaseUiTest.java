package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.utils.DriverManager;
import com.poly.sof309.ui.utils.TestWebServer;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Lớp cơ sở cho toàn bộ Selenium TestNG UI Tests.
 * Tự động khởi động TestWebServer dự phòng nếu localhost:8080 chưa bật
 * và quản lý vòng đời WebDriver qua DriverManager.
 */
public abstract class BaseUiTest {

    protected static String baseUrl;
    protected WebDriver driver;

    @BeforeSuite(alwaysRun = true)
    public void startServerIfNeeded() {
        baseUrl = TestWebServer.ensureStarted();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver() {
        if (baseUrl == null) {
            baseUrl = TestWebServer.ensureStarted();
        }
        driver = DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        DriverManager.quitDriver();
    }

    @AfterSuite(alwaysRun = true)
    public void stopServerIfStarted() {
        TestWebServer.stop();
    }
}
