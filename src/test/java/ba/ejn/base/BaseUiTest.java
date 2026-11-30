package ba.ejn.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.Map;

public abstract class BaseUiTest {

    protected WebDriver driver;

    @BeforeEach
    void startBrowser() {
        boolean headless = Boolean.parseBoolean(Config.get("headless"));

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900");

        ChromeDriver chrome = new ChromeDriver(options);
        if (headless) {
            // the portal doesn't load the table for "HeadlessChrome", so we send the normal user agent
            String userAgent = (String) chrome.executeScript("return navigator.userAgent");
            chrome.executeCdpCommand("Emulation.setUserAgentOverride",
                    Map.of("userAgent", userAgent.replace("HeadlessChrome", "Chrome")));
        }
        driver = chrome;
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
