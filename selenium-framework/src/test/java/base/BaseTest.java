package base;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;

import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.annotations.AfterClass;

import org.testng.annotations.BeforeClass;

import utils.ScreenshotUtil;

import utils.ReportGenerator;

import java.io.File;

import java.time.Duration;

import java.util.HashMap;

import java.util.Map;

public class BaseTest {

    protected WebDriver driver;

    protected WebDriverWait wait;

    protected ScreenshotUtil screenshotUtil;

    protected String downloadPath;

    @BeforeClass

    public void setUp() {

        // Set download path

        downloadPath = System.getProperty("user.dir") + File.separator + "downloads";

        // Create downloads directory if it doesn't exist

        File downloadDir = new File(downloadPath);

        if (!downloadDir.exists()) {

            downloadDir.mkdirs();

            System.out.println("Created downloads directory: " + downloadPath);

        }

        // Configure Chrome options for downloads

        ChromeOptions options = new ChromeOptions();

        Map<String, Object> prefs = new HashMap<>();

        prefs.put("download.default_directory", downloadPath);

        prefs.put("download.prompt_for_download", false);

        prefs.put("plugins.always_open_pdf_externally", true);

        prefs.put("profile.default_content_settings.popups", 0);

        prefs.put("safebrowsing.enabled", "false");

        options.setExperimentalOption("prefs", prefs);

        // Additional Chrome options

        options.addArguments("--disable-extensions");

        options.addArguments("--disable-popup-blocking");

        WebDriverManager.chromedriver().setup();

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        screenshotUtil = new ScreenshotUtil(driver);



        System.out.println("║   TEST ENVIRONMENT INITIALIZED        ║");



        System.out.println("Download Path: " + downloadPath);

        System.out.println();

    }

    @AfterClass

    public void tearDown() {

        if (driver != null) {

            driver.quit();

        }

        ReportGenerator.generateHTMLReport();

    }

    // Enhanced 2FA handling

    protected void handle2FA(String authenticationType) {



        System.out.println("║   DUO 2-FACTOR AUTHENTICATION         ║");



        System.out.println(authenticationType);

        System.out.println("Waiting 15 seconds for approval...\n");

        try {

            Thread.sleep(15000);

        } catch (InterruptedException e) {

            e.printStackTrace();

        }

    }

    /**

     * Get the download path

     * @return download directory path

     */

    public String getDownloadPath() {

        return downloadPath;

    }

}

