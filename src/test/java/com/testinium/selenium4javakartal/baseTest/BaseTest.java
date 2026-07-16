package com.testinium.selenium4javakartal.baseTest;

import com.testinium.driver.TestiniumSeleniumDriver;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public abstract class BaseTest {

    protected static WebDriver driver;

    private static final String DEFAULT_REMOTE_URL = "http://172.25.1.110:4444/wd/hub";

    @BeforeAll
    static void setUp() {
        try {

            String remoteUrl = getEnvOrDefault("SELENIUM_REMOTE_URL", DEFAULT_REMOTE_URL);
            String testiniumKey = getEnvOrDefault("TESTINIUM_KEY", "varsayilan_deger");

            ChromeOptions options = new ChromeOptions();
            enableLogging(options);
            options.setCapability("testinium:key", testiniumKey);
            driver = new TestiniumSeleniumDriver(new URL(remoteUrl), options);

            System.out.println("========== JUnit BeforeAll: WebDriver initialized ==========");
            System.out.println("Remote URL: " + remoteUrl);

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Testinium WebDriver", e);
        }
    }

    @AfterAll
    static void tearDown() {
        System.out.println("========== JUnit AfterAll: Quitting WebDriver ==========");
        try {
            if (driver != null) driver.quit();
        } finally {
            driver = null;
        }
    }

    private static ChromeOptions buildChromeOptions(String testiniumKey) {
        ChromeOptions options = new ChromeOptions();

        // Gauge ile hizalı ayarlar
        options.addArguments("disable-translate");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-web-security");
        options.addArguments("--allow-running-insecure-content");
        options.addArguments("--allow-cross-origin-auth-prompt");

        // Grid/Docker tarafında sık gerekenler
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        Map<String, Object> prefs = new HashMap<>();
        options.setExperimentalOption("prefs", prefs);

        options.setCapability("testinium:key", testiniumKey);
        return options;
    }

    private static String getEnvOrDefault(String name, String defaultValue) {
        String v = System.getenv(name);
        if (v == null || v.trim().isEmpty()) {
            System.out.println("WARN: Env '" + name + "' is not set. Using default: " + defaultValue);
            return defaultValue;
        }
        return v.trim();
    }
    private static void enableLogging(ChromeOptions options) {
        LoggingPreferences prefs = new LoggingPreferences();
        prefs.enable(LogType.BROWSER, Level.ALL);
        prefs.enable(LogType.DRIVER, Level.ALL);
        prefs.enable(LogType.PERFORMANCE, Level.ALL);
        options.setCapability("goog:loggingPrefs", prefs);
    }
}
