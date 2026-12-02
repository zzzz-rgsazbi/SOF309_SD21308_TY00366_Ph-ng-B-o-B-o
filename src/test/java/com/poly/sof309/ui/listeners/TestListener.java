package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.utils.DriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * =========================================================================
 * [Y4 - P2] TESTNG LISTENER TỰ ĐỘNG CHỤP ẢNH MÀN HÌNH KHI TEST THẤT BẠI
 * Lưu ảnh vào thư mục screenshots/ phục vụ nghiệm thu và debug AI (Y6).
 * =========================================================================
 */
public class TestListener implements ITestListener {

    private static final String SCREENSHOT_DIR = "screenshots";

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            System.err.println("[TestListener] Không thể chụp ảnh vì WebDriver đang null: " + result.getName());
            return;
        }

        try {
            File dir = new File(SCREENSHOT_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String fileName = result.getName() + "_" + timestamp + ".png";
            File dest = new File(dir, fileName);
            FileUtils.copyFile(src, dest);
            System.out.println("[TestListener] Đã lưu ảnh chụp lỗi tại: " + dest.getPath());
        } catch (IOException e) {
            System.err.println("[TestListener] Lỗi khi lưu ảnh chụp màn hình: " + e.getMessage());
        }
    }
}
