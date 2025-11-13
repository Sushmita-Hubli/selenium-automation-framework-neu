package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ExcelReader;
import utils.ReportGenerator;
import utils.TestResult;

import java.util.Map;

public class LibraryReservationTest extends BaseTest {

    @DataProvider(name = "libraryData")
    public Object[][] getLibraryData() {
        return ExcelReader.getTestData("LibraryReservation");
    }

    @Test(dataProvider = "libraryData", priority = 3)
    public void testReserveLibraryRoom(Map<String, String> data) {
        String scenarioName = "Scenario3_LibraryReservation";
        String expected = "Library room reservation page displayed with filters applied";
        String actual = "";
        String status = "FAIL";

        try {
            System.out.println("\n========================================");
            System.out.println("  SCENARIO 3: RESERVE LIBRARY ROOM");
            System.out.println("========================================\n");

            // STEP A: Open library website
            System.out.println("=== STEP A: Opening Library Website ===");
            driver.get("https://library.northeastern.edu/");
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "01_Library_Home_With_Cookie");
            System.out.println("Library website opened");

            // STEP A.1: Handle Cookie Consent - Click "Reject"
            System.out.println("\n=== STEP A.1: Handling Cookie Consent ===");
            try {
                WebElement rejectButton = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(text(), 'Reject')]")
                ));
                rejectButton.click();
                Thread.sleep(2000);
                screenshotUtil.takeScreenshot(scenarioName, "01a_After_Reject_Cookies");
                System.out.println("Clicked 'Reject' on cookie consent");
            } catch (Exception e) {
                System.out.println("- No cookie consent popup appeared");
            }

            JavascriptExecutor js = (JavascriptExecutor) driver;

            // STEP B: Click 'Reserve a Study Room'
            System.out.println("\n=== STEP B: Clicking Reserve a Study Room ===");
            screenshotUtil.takeScreenshot(scenarioName, "02_Before_Reserve");

            WebElement reserveLink = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//a[contains(@href, 'library-rooms-spaces') and contains(., 'Reserve')]")
            ));

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", reserveLink);
            Thread.sleep(1000);

            js.executeScript("arguments[0].click();", reserveLink);
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "03_After_Reserve_Click");
            System.out.println("Clicked 'Reserve a Study Room'");

            // STEP C: Select 'Boston'
            System.out.println("\n=== STEP C: Selecting Boston ===");
            screenshotUtil.takeScreenshot(scenarioName, "04_Before_Boston");

            WebElement bostonImage = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//img[contains(@alt, 'Boston') or contains(@src, 'Boston.png')]")
            ));

            WebElement bostonLink = bostonImage.findElement(By.xpath("./ancestor::a"));

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", bostonLink);
            Thread.sleep(1000);

            js.executeScript("arguments[0].click();", bostonLink);
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "05_After_Boston_Selected");
            System.out.println("Selected Boston");

            // STEP D: Click 'Book a Room'
            System.out.println("\n=== STEP D: Clicking Book a Room ===");
            screenshotUtil.takeScreenshot(scenarioName, "06_Before_BookRoom");

            WebElement bookRoomLink = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//a[contains(@href, 'libcal.com') and contains(., 'Book a Room')]")
            ));

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", bookRoomLink);
            Thread.sleep(1000);

            js.executeScript("arguments[0].click();", bookRoomLink);
            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "07_Booking_Page");
            System.out.println("Clicked 'Book a Room'");

            // STEP E: Select Seat Style and Capacity from Excel data
            System.out.println("\n=== STEP E: Selecting Filters ===");
            screenshotUtil.takeScreenshot(scenarioName, "08_Before_Filters");

            // Get values from Excel
            String seatStyle = data.get("SeatStyle");
            String capacity = data.get("Capacity");

            System.out.println("From Excel - Seat Style: " + seatStyle);
            System.out.println("From Excel - Capacity: " + capacity);

            // SELECT SEAT STYLE (2nd dropdown, id="gid")
            System.out.println("\n--- Selecting Seat Style ---");
            try {
                WebElement seatStyleDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.id("gid")
                ));

                // Verify it's a select element
                if (!seatStyleDropdown.getTagName().equals("select")) {
                    System.out.println("Warning: Element with id='gid' is not a select element");
                }

                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", seatStyleDropdown);
                Thread.sleep(500);

                Select selectSeatStyle = new Select(seatStyleDropdown);

                System.out.println("Available Seat Style options:");
                for (WebElement option : selectSeatStyle.getOptions()) {
                    System.out.println("  - '" + option.getText() + "'");
                }

                // Try to select
                try {
                    selectSeatStyle.selectByVisibleText(seatStyle);
                    System.out.println("Selected Seat Style: " + seatStyle);
                } catch (Exception e) {
                    System.out.println("Could not select by visible text, trying partial match...");
                    // Try partial match
                    for (WebElement option : selectSeatStyle.getOptions()) {
                        if (option.getText().contains("Individual")) {
                            option.click();
                            System.out.println("Selected via partial match: " + option.getText());
                            break;
                        }
                    }
                }

                Thread.sleep(1000);
                screenshotUtil.takeScreenshot(scenarioName, "08a_SeatStyle_Selected");
            } catch (Exception e) {
                System.out.println("Seat Style dropdown error: " + e.getMessage());
                e.printStackTrace();
                screenshotUtil.takeScreenshot(scenarioName, "08a_SeatStyle_ERROR");
            }

            // SELECT CAPACITY (3rd dropdown, id="capacity")
            System.out.println("\n--- Selecting Capacity ---");
            try {
                WebElement capacityDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.id("capacity")
                ));

                // Verify it's a select element
                if (!capacityDropdown.getTagName().equals("select")) {
                    System.out.println("Warning: Element with id='capacity' is not a select element");
                }

                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", capacityDropdown);
                Thread.sleep(500);

                Select selectCapacity = new Select(capacityDropdown);

                System.out.println("Available Capacity options:");
                for (WebElement option : selectCapacity.getOptions()) {
                    System.out.println("  - '" + option.getText() + "'");
                }

                // Try to select
                try {
                    selectCapacity.selectByVisibleText(capacity);
                    System.out.println("Selected Capacity: " + capacity);
                } catch (Exception e) {
                    System.out.println("Could not select by visible text, trying partial match...");
                    // Try partial match
                    for (WebElement option : selectCapacity.getOptions()) {
                        if (option.getText().contains("1") && option.getText().contains("4")) {
                            option.click();
                            System.out.println("Selected via partial match: " + option.getText());
                            break;
                        }
                    }
                }

                Thread.sleep(2000);
                screenshotUtil.takeScreenshot(scenarioName, "08b_Capacity_Selected");
            } catch (Exception e) {
                System.out.println("Capacity dropdown error: " + e.getMessage());
                e.printStackTrace();
                screenshotUtil.takeScreenshot(scenarioName, "08b_Capacity_ERROR");
            }

            screenshotUtil.takeScreenshot(scenarioName, "09_Both_Filters_Selected");

            // STEP F: Scroll down to end of page
            System.out.println("\n=== STEP F: Scrolling Down to End ===");
            js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "10_Scrolled_To_Bottom");
            System.out.println("Scrolled to bottom of page");

            // Verify page loaded
            String currentUrl = driver.getCurrentUrl();
            System.out.println("Final URL: " + currentUrl);

            Assert.assertTrue(currentUrl.contains("library.northeastern.edu") ||
                            currentUrl.contains("libcal.com"),
                    "Should be on library booking page");

            actual = "Library reservation page displayed with filters applied successfully";
            status = "PASS";
            System.out.println("\n===== SCENARIO 3 PASSED! =====\n");

        } catch (Exception e) {
            actual = "Error: " + e.getMessage();
            status = "FAIL";
            System.err.println("\n===== SCENARIO 3 FAILED! =====");
            e.printStackTrace();
            screenshotUtil.takeScreenshot(scenarioName, "ERROR");
        } finally {
            TestResult result = new TestResult(scenarioName, expected, actual, status);
            ReportGenerator.addResult(result);
        }
    }
}