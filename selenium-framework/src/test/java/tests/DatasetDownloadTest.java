package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ExcelReader;
import utils.ReportGenerator;
import utils.TestResult;

import java.util.Set;
import java.util.Map;

public class DatasetDownloadTest extends BaseTest {

    @DataProvider(name = "datasetData")
    public Object[][] getDatasetData() {
        return ExcelReader.getTestData("Dataset");
    }

    @Test(dataProvider = "datasetData", priority = 4)
    public void testDownloadDataset(Map<String, String> data) {
        String scenarioName = "Scenario4_DownloadDataset";
        String expected = "Dataset download should fail";
        String actual = "";
        String status = "FAIL";

        String mainWindow = driver.getWindowHandle();

        try {
            System.out.println("\n========================================");
            System.out.println("  SCENARIO 4: DOWNLOAD DATASET (NEGATIVE)");
            System.out.println("========================================\n");

            // STEP A: Open Digital Repository Service
            System.out.println("=== STEP A: Opening Scholar OneSearch ===");
            driver.get("https://onesearch.library.northeastern.edu/discovery/search?vid=01NEU_INST:NU&lang=en");
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "01_Scholar_Search_Home");
            System.out.println("Scholar OneSearch page opened");

            // Click on Digital Repository Service
            System.out.println("\n=== Clicking Digital Repository Service ===");
            screenshotUtil.takeScreenshot(scenarioName, "02_Before_DRS_Click");

            WebElement drsLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, 'repository.library.northeastern.edu') or contains(@aria-label, 'digital repository')]")
            ));

            System.out.println("Found Digital Repository link");
            drsLink.click();
            Thread.sleep(3000);

            // Handle new window/tab
            System.out.println("Checking for new window...");
            Set<String> allWindows = driver.getWindowHandles();
            System.out.println("Total windows open: " + allWindows.size());

            if (allWindows.size() > 1) {
                for (String window : allWindows) {
                    if (!window.equals(mainWindow)) {
                        driver.switchTo().window(window);
                        System.out.println("Switched to new window");
                        break;
                    }
                }
            }

            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "03_DRS_Page");
            System.out.println("Digital Repository Service page opened");
            System.out.println("Current URL: " + driver.getCurrentUrl());

            // STEP B: Click on Datasets
            System.out.println("\n=== STEP B: Clicking on Datasets ===");
            screenshotUtil.takeScreenshot(scenarioName, "04_Before_Datasets");

            WebElement datasetsButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[@href='/datasets' or contains(., 'Datasets')]")
            ));
            datasetsButton.click();
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "05_Datasets_Page");
            System.out.println("Clicked on Datasets");

            // STEP C: Open first dataset - USING WRONG XPATH TO CAUSE NATURAL FAILURE
            System.out.println("\n=== Opening First Dataset ===");
            screenshotUtil.takeScreenshot(scenarioName, "06_Before_Opening_Dataset");

            // INTENTIONALLY WRONG XPATH - Will cause TimeoutException
            WebElement firstDataset = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("(//a[contains(@href, '/NONEXISTENT_datasets/') or contains(@class, 'WRONG_dataset_class')])[1]")
            ));

            System.out.println("Found first dataset");
            firstDataset.click();
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "07_Dataset_Opened");
            System.out.println("Opened first dataset");

            // STEP D: Try to download Zip File (Won't reach here)
            System.out.println("\n=== STEP D: Attempting to Download Zip File ===");
            screenshotUtil.takeScreenshot(scenarioName, "08_Before_Download_Attempt");

            WebElement zipFileLink = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//a[contains(@href, '/downloads/') and contains(., 'Zip File')]")
            ));

            System.out.println("Found Zip File link: " + zipFileLink.getAttribute("href"));
            screenshotUtil.takeScreenshot(scenarioName, "09_Zip_File_Found");

            zipFileLink.click();
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "10_After_Zip_Click");
            System.out.println("Clicked Zip File link");

            // This shouldn't be reached
            actual = "Dataset download succeeded (UNEXPECTED)";
            status = "PASS";

        } catch (Exception e) {
            // This is the EXPECTED path - Natural failure from wrong XPath
            actual = "Dataset download failed: " + e.getMessage();
            status = "FAIL";

            System.err.println("\n===== SCENARIO 4 FAILED! =====");
            System.out.println("This is EXPECTED - Negative test scenario");
            System.out.println("Failure reason: " + e.getClass().getSimpleName());
            System.out.println("Error: " + e.getMessage());

            screenshotUtil.takeScreenshot(scenarioName, "ERROR_Expected_Failure");

            Assert.fail("SCENARIO 4 FAILED!");

        } finally {
            // Switch back to main window
            try {
                if (driver.getWindowHandles().size() > 1) {
                    driver.switchTo().window(mainWindow);
                    System.out.println("Switched back to main window");
                }
            } catch (Exception e) {
                System.out.println("- Could not switch back to main window");
            }

            TestResult result = new TestResult(scenarioName, expected, actual, status);
            ReportGenerator.addResult(result);


        }
    }
}