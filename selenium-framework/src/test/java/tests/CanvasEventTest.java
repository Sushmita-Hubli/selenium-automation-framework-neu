package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.ExcelReader;
import utils.ReportGenerator;
import utils.TestResult;

import java.time.Duration;
import java.util.Map;

public class CanvasEventTest extends BaseTest {

    @Test(priority = 2)
    public void testAddCanvasEvents() {
        String scenarioName = "Scenario2_AddCanvasEvents";
        String expected = "Two events created successfully in Canvas calendar";
        String actual = "";
        String status = "FAIL";

        try {
            System.out.println("\n========================================");
            System.out.println("  SCENARIO 2: ADD CANVAS EVENTS");
            System.out.println("========================================\n");

            Object[][] loginDataArray = ExcelReader.getTestData("LoginData");
            Map<String, String> loginData = (Map<String, String>) loginDataArray[0][0];

            String username = loginData.get("username");
            String password = loginData.get("password");

            Object[][] canvasDataArray = ExcelReader.getTestData("CanvasEvents");
            Map<String, String> event1Data = (Map<String, String>) canvasDataArray[0][0];
            Map<String, String> event2Data = canvasDataArray.length > 1 ?
                    (Map<String, String>) canvasDataArray[1][0] : event1Data;

            System.out.println("Event 1: " + event1Data.get("Title"));
            System.out.println("Event 2: " + event2Data.get("Title"));

            System.out.println("\n=== STEP A: Logging into NEU ===");
            driver.get("https://northeastern.instructure.com");
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "01_Login");

            // Email
            WebElement emailField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("loginfmt")));
            emailField.clear();
            emailField.sendKeys(username);
            screenshotUtil.takeScreenshot(scenarioName, "02_Email");
            System.out.println("Email entered");

            // Next
            WebElement nextButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9")));
            nextButton.click();
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "03_After_Next");

            // Password
            WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("passwd")));
            passwordField.clear();
            passwordField.sendKeys(password);
            screenshotUtil.takeScreenshot(scenarioName, "04_Password");
            System.out.println("Password entered");

            // Sign In
            WebElement signInButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9")));
            signInButton.click();
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "05_After_SignIn");

            WebElement yesButton = driver.findElement(
                    By.xpath("//button[contains(text(),'Yes') and contains(text(),'device')]"));
            if (yesButton != null && yesButton.isDisplayed()) {
                yesButton.click();
                Thread.sleep(2000);
            }

            // CRITICAL FIX: Handle "Stay signed in?" with LONGER wait
            System.out.println("\n=== Waiting for 'Stay signed in?' prompt ===");
            try {
                // Use a LONGER wait specifically for this button (30 seconds)
                WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(30));

                WebElement staySignedButton = longWait.until(
                        ExpectedConditions.elementToBeClickable(By.id("idSIButton9"))
                );

                screenshotUtil.takeScreenshot(scenarioName, "06_StaySignedIn_Prompt");
                System.out.println("Found 'Stay signed in?' prompt");

                staySignedButton.click();
                Thread.sleep(2000);
                System.out.println("Clicked 'Yes' button");
                screenshotUtil.takeScreenshot(scenarioName, "06a_After_StaySignedIn_Click");

            } catch (Exception e) {
                System.out.println("'Stay signed in?' prompt did not appear within 30 seconds");
                System.out.println("Current URL: " + driver.getCurrentUrl());
                screenshotUtil.takeScreenshot(scenarioName, "06_No_StaySignedIn_Prompt");
                Assert.fail("SCENARIO 4 FAILED!");
            }

            screenshotUtil.takeScreenshot(scenarioName, "07_Before_2FA");

            // Duo 2FA
            System.out.println("\n=== STEP B: Handling Duo 2FA ===");

            System.out.println("║   DUO 2-FACTOR AUTHENTICATION         ║");

            System.out.println("Approve on your phone");
            System.out.println("Waiting 15 seconds...\n");

            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "08_After_2FA");
            System.out.println("2FA completed");

            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "09_Canvas_Dashboard");
            System.out.println("Canvas loaded");

            // Navigate to Calendar
            System.out.println("\n=== STEP C: Navigating to Calendar ===");

            // Wait longer for Canvas to fully load
            Thread.sleep(3000);

            WebElement calendarLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[@href='/calendar']")
            ));
            calendarLink.click();
            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "10_Calendar");
            System.out.println("Calendar opened");

            // Create events
            System.out.println("\n=== STEP D: Creating First Event ===");
            createEvent(scenarioName, event1Data, "Event 1", "11");

            System.out.println("\n=== STEP E: Creating Second Event ===");
            Thread.sleep(2000);
            createEvent(scenarioName, event2Data, "Event 2", "16");

            // Verify
            System.out.println("\n=== STEP F: Verifying Both Events ===");
            Thread.sleep(3000);
            driver.navigate().refresh();
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "19_Verification");

            boolean event1Created = driver.getPageSource().contains(event1Data.get("Title"));
            boolean event2Created = driver.getPageSource().contains(event2Data.get("Title"));

            System.out.println("Event 1: " + event1Created);
            System.out.println("Event 2: " + event2Created);

            Assert.assertTrue(event1Created && event2Created, "Both events should be created");

            actual = "Two events created successfully";
            status = "PASS";
            System.out.println("\n SCENARIO 2 PASSED!\n");

        } catch (Exception e) {
            actual = "Error: " + e.getMessage();
            status = "FAIL";
            System.err.println("\n FAILED: " + e.getMessage());
            e.printStackTrace();
            screenshotUtil.takeScreenshot(scenarioName, "ERROR");
        } finally {
            ReportGenerator.addResult(new TestResult(scenarioName, expected, actual, status));
        }
    }

    private void clickCreateEventButton() throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        WebElement createButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.id("create_new_event_link")
        ));

        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", createButton);
        Thread.sleep(200);
        actions.moveToElement(createButton).perform();
        Thread.sleep(200);

        try {
            createButton.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", createButton);
        }
    }

    private void fillEventDetails(Map<String, String> data) throws Exception {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Title
        WebElement titleField = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@placeholder='Input Event Title...']")
        ));
        titleField.clear();
        titleField.sendKeys(data.get("Title"));
        Thread.sleep(500);
        System.out.println("Title: " + data.get("Title"));

        // Date - with improved handling
        WebElement dateField = driver.findElement(
                By.xpath("//input[@data-testid='edit-calendar-event-form-date']")
        );
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", dateField);
        dateField.click();
        dateField.sendKeys(Keys.CONTROL + "a");
        dateField.sendKeys(Keys.DELETE);
        dateField.sendKeys(data.get("Date"));
        // Click on title field to close date picker if any
        titleField.click();
        Thread.sleep(500);
        System.out.println("Date: " + data.get("Date"));

        // Start Time
        WebElement startField = driver.findElement(
                By.xpath("//input[contains(@placeholder, 'Start Time')]")
        );
        startField.click();
        startField.sendKeys(Keys.CONTROL + "a");
        startField.sendKeys(Keys.DELETE);
        startField.sendKeys(data.get("StartTime"));
        Thread.sleep(500);
        System.out.println("Start Time: " + data.get("StartTime"));

        // End Time
        WebElement endField = driver.findElement(
                By.xpath("//input[contains(@placeholder, 'End Time')]")
        );
        endField.click();
        endField.sendKeys(Keys.CONTROL + "a");
        endField.sendKeys(Keys.DELETE);
        endField.sendKeys(data.get("EndTime"));
        Thread.sleep(500);
        System.out.println("End Time: " + data.get("EndTime"));

        // Location
        WebElement locationField = driver.findElement(
                By.xpath("//input[contains(@placeholder, 'Location')]")
        );
        locationField.clear();
        locationField.sendKeys(data.get("Location"));
        Thread.sleep(500);
        System.out.println("Location: " + data.get("Location"));

        // Wait for form validation (if any)
        Thread.sleep(1000);
    }

    private void createEvent(String scenarioName, Map<String, String> data,
                             String eventName, String screenshotNum) throws Exception {
        System.out.println("=== Creating " + eventName + " ===");

        clickCreateEventButton();
        Thread.sleep(2000);
        screenshotUtil.takeScreenshot(scenarioName, screenshotNum + "a_Dialog");

        // Fill event details
        fillEventDetails(data);
        Thread.sleep(1000);
        screenshotUtil.takeScreenshot(scenarioName, screenshotNum + "b_Filled");

        // IMPROVED SUBMIT BUTTON HANDLING
        System.out.println("=== Attempting to click Submit button ===");

        // Multiple strategies for finding and clicking the submit button
        WebElement submitButton = null;

        try {
            // Strategy 1: Try the original XPath with longer wait
            WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(20));
            submitButton = longWait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Submit')]")
            ));
            System.out.println("Found Submit button with text 'Submit'");
        } catch (Exception e1) {
            try {
                // Strategy 2: Try by type='submit'
                submitButton = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[@type='submit']")
                ));
                System.out.println("Found Submit button by type");
            } catch (Exception e2) {
                try {
                    // Strategy 3: Try any button containing 'Submit' (case insensitive)
                    submitButton = wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[contains(translate(text(), 'SUB', 'sub'), 'submit')]")
                    ));
                    System.out.println("Found Submit button with case-insensitive search");
                } catch (Exception e3) {
                    // Strategy 4: Try data-testid attribute
                    submitButton = wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[@data-testid='edit-calendar-event-submit-button']")
                    ));
                    System.out.println("Found Submit button by data-testid");
                }
            }
        }

        if (submitButton != null) {
            // Scroll to button
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", submitButton);
            Thread.sleep(500);

            // Take screenshot before clicking
            screenshotUtil.takeScreenshot(scenarioName, screenshotNum + "c_Before_Submit");

            // Debug button state
            System.out.println("Button enabled: " + submitButton.isEnabled());
            System.out.println("Button displayed: " + submitButton.isDisplayed());
            System.out.println("Button text: " + submitButton.getText());

            // Multiple click strategies
            try {
                // Strategy 1: Regular click
                submitButton.click();
                System.out.println("Regular click successful");
            } catch (Exception e) {
                try {
                    // Strategy 2: JavaScript click
                    js.executeScript("arguments[0].click();", submitButton);
                    System.out.println("JavaScript click successful");
                } catch (Exception e2) {
                    // Strategy 3: Actions click
                    Actions actions = new Actions(driver);
                    actions.moveToElement(submitButton).click().perform();
                    System.out.println("Actions click successful");
                }
            }

            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, screenshotNum + "d_After_Submit");
            System.out.println(eventName + " created\n");
        } else {
            // Debug: Print all buttons on page
            debugSubmitButton();
            throw new Exception("Could not find or click Submit button after multiple attempts");
        }
    }

    private void debugSubmitButton() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Check all possible submit buttons
        String[] buttonSelectors = {
                "//button[contains(text(), 'Submit')]",
                "//button[@type='submit']",
                "//button[contains(translate(text(), 'SUB', 'sub'), 'submit')]",
                "//button[@data-testid='edit-calendar-event-submit-button']"
        };

        System.out.println("=== DEBUG: Checking all submit buttons ===");
        for (String selector : buttonSelectors) {
            try {
                WebElement button = driver.findElement(By.xpath(selector));
                System.out.println("Button found: " + selector);
                System.out.println("Text: " + button.getText());
                System.out.println("Enabled: " + button.isEnabled());
                System.out.println("Displayed: " + button.isDisplayed());
                System.out.println("HTML: " + button.getAttribute("outerHTML"));
                System.out.println("---");
            } catch (Exception e) {
                System.out.println("Button not found: " + selector);
            }
        }
    }
}