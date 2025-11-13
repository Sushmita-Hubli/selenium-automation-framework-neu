package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ExcelReader;
import utils.ReportGenerator;
import utils.TestResult;

import java.time.Duration;
import java.util.Set;
import java.util.List;
import java.util.Map;

public class AcademicCalendarTest extends BaseTest {

    @DataProvider(name = "calendarData")
    public Object[][] getCalendarData() {
        return ExcelReader.getTestData("Scenario5");
    }

    @Test(dataProvider = "calendarData", priority = 5)
    public void testUpdateAcademicCalendar(Map<String, String> data) {
        String scenarioName = "Scenario5_AcademicCalendar";
        String expected = "Calendar checkbox unchecked and Add to Calendar button displayed";
        String actual = "";
        String status = "FAIL";

        String mainWindow = null;

        try {
            System.out.println("\n========================================");
            System.out.println("  SCENARIO 5: UPDATE ACADEMIC CALENDAR");
            System.out.println("========================================\n");

            // Get login credentials
            Object[][] loginDataArray = ExcelReader.getTestData("LoginData");
            Map<String, String> loginData = (Map<String, String>) loginDataArray[0][0];

            String username = loginData.get("username");
            String password = loginData.get("password");

            // STEP A: Login to NEU
            System.out.println("=== STEP A: Logging into NEU ===");
            driver.get("https://me.northeastern.edu");
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "01_NEU_Login_Page");

            WebElement emailField = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("loginfmt")
            ));
            emailField.clear();
            emailField.sendKeys(username);
            screenshotUtil.takeScreenshot(scenarioName, "02_Email_Entered");
            System.out.println("Email entered");

            WebElement nextButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("idSIButton9")
            ));
            nextButton.click();
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "03_After_Next");

            WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("passwd")
            ));
            passwordField.clear();
            passwordField.sendKeys(password);
            screenshotUtil.takeScreenshot(scenarioName, "04_Password_Entered");
            System.out.println("Password entered");

            WebElement signInButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("idSIButton9")
            ));
            signInButton.click();
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "05_After_SignIn");

            WebElement yesButton = driver.findElement(
                    By.xpath("//button[contains(text(),'Yes') and contains(text(),'device')]"));
            if (yesButton != null && yesButton.isDisplayed()) {
                yesButton.click();
                Thread.sleep(2000);
            }

            try {
                WebElement staySignedButton = wait.until(ExpectedConditions.elementToBeClickable(
                        By.id("idSIButton9")
                ));
                screenshotUtil.takeScreenshot(scenarioName, "06_StaySignedIn_Prompt");
                staySignedButton.click();
                Thread.sleep(2000);
                System.out.println("Clicked 'Yes' on Stay Signed In");
            } catch (Exception e) {
                System.out.println("- No 'Stay signed in' prompt");
            }

            screenshotUtil.takeScreenshot(scenarioName, "07_Before_2FA");

            System.out.println("\n=== Handling Duo 2FA ===");

            System.out.println("║   DUO 2-FACTOR AUTHENTICATION         ║");

            System.out.println("Approve on your phone");
            System.out.println("Waiting 15 seconds...\n");

            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "08_After_2FA");
            System.out.println("2FA completed");

            Thread.sleep(5000);
            mainWindow = driver.getWindowHandle();

            System.out.println("\n=== STEP B: Opening Student Hub ===");
            driver.get("https://student.me.northeastern.edu/");
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "10_Student_Hub");

            JavascriptExecutor js = (JavascriptExecutor) driver;

            System.out.println("\n=== STEP C: Clicking Resources ===");
            screenshotUtil.takeScreenshot(scenarioName, "11_Before_Resources");

            WebElement resourcesTab = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[@href='/resources/' or @data-testid='link-resources' or contains(., 'Resources')]")
            ));
            resourcesTab.click();
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "12_Resources_Page");
            System.out.println("Resources clicked");

            System.out.println("\n=== STEP D: Clicking Academics ===");
            screenshotUtil.takeScreenshot(scenarioName, "13_Before_Academics");

            WebElement academicsButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@id, 'resource-tab-Academics') or contains(., 'Academics, Classes & Registration')]")
            ));

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", academicsButton);
            Thread.sleep(500);

            academicsButton.click();
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "14_Academics_Section");
            System.out.println("Academics section expanded");

            System.out.println("\n=== STEP E: Clicking Academic Calendar ===");
            screenshotUtil.takeScreenshot(scenarioName, "15_Before_Calendar_Link");

            WebElement calendarLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, 'registrar.northeastern.edu/group/calendar') and contains(., 'Academic Calendar')]")
            ));

            calendarLink.click();
            Thread.sleep(3000);

            Set<String> allWindows = driver.getWindowHandles();
            if (allWindows.size() > 1) {
                for (String window : allWindows) {
                    if (!window.equals(mainWindow)) {
                        driver.switchTo().window(window);
                        System.out.println("Switched to new tab");
                        break;
                    }
                }
            }

            screenshotUtil.takeScreenshot(scenarioName, "16_Calendar_Links_Page");

            System.out.println("\n=== STEP F: Opening Academic Calendar (Registrar) ===");
            screenshotUtil.takeScreenshot(scenarioName, "17_Before_Registrar_Calendar");

            WebElement registrarCalendarLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, 'registrar.northeastern.edu/article/academic-calendar')]")
            ));

            registrarCalendarLink.click();
            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "18_Registrar_Calendar_Page");
            System.out.println("Registrar Academic Calendar opened");

            // STEP G: Uncheck calendar checkbox (FULLY AUTOMATED - SEARCHES ALL IFRAMES)
            System.out.println("\n=== STEP G: Unchecking Calendar Checkbox ===");
            String calendarToUncheck = data.get("CalendarName");
            System.out.println("Calendar to uncheck from Excel: " + calendarToUncheck);

            try {
                WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(10));

                js.executeScript("window.scrollBy(0, 1000);");
                Thread.sleep(2000);
                screenshotUtil.takeScreenshot(scenarioName, "19_Scrolled_To_Calendar");

                // Get ALL iframes on the page
                driver.switchTo().defaultContent();
                List<WebElement> allIframes = driver.findElements(By.tagName("iframe"));
                System.out.println("Total iframes on page: " + allIframes.size());

                boolean checkboxFound = false;
                WebElement targetCheckbox = null;
                String foundInIframe = "";

                // Loop through EACH iframe and search for the checkbox
                for (int i = 0; i < allIframes.size(); i++) {
                    driver.switchTo().defaultContent();
                    driver.switchTo().frame(i);

                    String frameId = "";
                    try {
                        frameId = allIframes.get(i).getAttribute("id");
                    } catch (Exception e) {
                        frameId = "iframe #" + i;
                    }

                    System.out.println("Searching for checkbox in: " + frameId);

                    try {
                        // Look for checkbox with calendar name from Excel
                        By checkboxLocator = By.xpath(
                                "//input[@type='checkbox' and contains(@aria-label, '" + calendarToUncheck + "')]"
                        );

                        targetCheckbox = longWait.until(ExpectedConditions.presenceOfElementLocated(checkboxLocator));

                        // Verify it's actually visible
                        if (targetCheckbox.isDisplayed()) {
                            checkboxFound = true;
                            foundInIframe = frameId;
                            System.out.println(" Found checkbox in iframe: " + foundInIframe);
                            break;
                        }

                    } catch (Exception e) {
                        // Checkbox not in this iframe, try next
                        continue;
                    }
                }

                if (!checkboxFound) {
                    driver.switchTo().defaultContent();
                    screenshotUtil.takeScreenshot(scenarioName, "20_Checkbox_Not_Found_In_Any_Iframe");
                    throw new Exception("Checkbox '" + calendarToUncheck + "' not found in any iframe");
                }

                // Uncheck the checkbox
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", targetCheckbox);
                Thread.sleep(1000);
                screenshotUtil.takeScreenshot(scenarioName, "20_Checkbox_Found");

                System.out.println("\nCheckbox details:");
                System.out.println("  ID: " + targetCheckbox.getAttribute("id"));
                System.out.println("  aria-label: " + targetCheckbox.getAttribute("aria-label"));
                System.out.println("  Found in: " + foundInIframe);

                Boolean isChecked = (Boolean) js.executeScript("return arguments[0].checked;", targetCheckbox);
                System.out.println("  Is checked: " + isChecked);

                if (Boolean.TRUE.equals(isChecked)) {
                    js.executeScript("arguments[0].click();", targetCheckbox);
                    Thread.sleep(2000);
                    screenshotUtil.takeScreenshot(scenarioName, "21_Checkbox_Unchecked");
                    System.out.println("Successfully unchecked: " + calendarToUncheck);
                } else {
                    System.out.println("- Checkbox already unchecked");
                    screenshotUtil.takeScreenshot(scenarioName, "21_Already_Unchecked");
                }

                driver.switchTo().defaultContent();
                System.out.println("Switched back to main content");

            } catch (Exception e) {
                driver.switchTo().defaultContent();
                screenshotUtil.takeScreenshot(scenarioName, "ERROR_StepG");
                System.err.println("Failed in Step G: " + e.getMessage());
                throw e;
            }

            // STEP H: Verify "Add to My Calendar" button (FULLY AUTOMATED)
            System.out.println("\n=== STEP H: Verify 'Add to My Calendar' Button ===");

            try {
                String btnLabel = data.get("addToMyCalendarBtnText");
                if (btnLabel == null || btnLabel.isEmpty()) {
                    btnLabel = "Add to My Calendar";
                }
                System.out.println("Button text from Excel: " + btnLabel);

                js.executeScript("window.scrollBy(0, 1500);");
                Thread.sleep(1500);
                screenshotUtil.takeScreenshot(scenarioName, "22_Scrolled_For_Button");

                // Search ALL iframes for the button
                driver.switchTo().defaultContent();
                List<WebElement> allIframes = driver.findElements(By.tagName("iframe"));
                System.out.println("Searching for button in " + allIframes.size() + " iframe(s)...");

                boolean buttonFound = false;
                WebElement addToCalButton = null;
                String foundInFrame = "";

                for (int i = 0; i < allIframes.size(); i++) {
                    driver.switchTo().defaultContent();
                    driver.switchTo().frame(i);

                    String frameId = "";
                    try {
                        frameId = allIframes.get(i).getAttribute("id");
                    } catch (Exception e) {
                        frameId = "iframe #" + i;
                    }

                    System.out.println("Searching for button in: " + frameId);

                    try {
                        By buttonLocator = By.xpath(
                                "//button[contains(normalize-space(), '" + btnLabel + "')] " +
                                        "| //a[contains(normalize-space(), '" + btnLabel + "')] " +
                                        "| //span[contains(normalize-space(), '" + btnLabel + "')]/parent::button " +
                                        "| //button[contains(@id, 'buttonAtmc')]"
                        );

                        addToCalButton = new WebDriverWait(driver, Duration.ofSeconds(3))
                                .until(ExpectedConditions.visibilityOfElementLocated(buttonLocator));

                        buttonFound = true;
                        foundInFrame = frameId;
                        System.out.println("Found '" + btnLabel + "' button in: " + foundInFrame);
                        break;

                    } catch (Exception ignore) {
                        // Not in this iframe
                    }
                }

                // If not in iframes, try main content
                if (!buttonFound) {
                    driver.switchTo().defaultContent();
                    System.out.println("Searching in main content...");

                    try {
                        By buttonLocator = By.xpath(
                                "//button[contains(normalize-space(), '" + btnLabel + "')] " +
                                        "| //a[contains(normalize-space(), '" + btnLabel + "')]"
                        );
                        addToCalButton = wait.until(ExpectedConditions.visibilityOfElementLocated(buttonLocator));
                        buttonFound = true;
                        foundInFrame = "main content";
                        System.out.println("Found '" + btnLabel + "' in main content");
                    } catch (Exception e) {
                        // Not found
                    }
                }

                Assert.assertTrue(buttonFound, "'" + btnLabel + "' button not found anywhere!");

                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", addToCalButton);
                Thread.sleep(1000);
                screenshotUtil.takeScreenshot(scenarioName, "23_Button_Visible");

                Assert.assertTrue(addToCalButton.isDisplayed(),
                        "'" + btnLabel + "' button should be visible!");

                System.out.println( btnLabel + "' verified in: " + foundInFrame);

                driver.switchTo().defaultContent();
                screenshotUtil.takeScreenshot(scenarioName, "24_Test_Completed");

                actual = "Calendar checkbox unchecked and Add to Calendar button verified";
                status = "PASS";
                System.out.println("\n ===== SCENARIO 5 PASSED! ===== \n");

            } catch (Exception e) {
                driver.switchTo().defaultContent();
                screenshotUtil.takeScreenshot(scenarioName, "ERROR_Button_Verification");
                System.err.println("Failed verifying button: " + e.getMessage());
                throw e;
            }

        } catch (Exception e) {
            actual = "Error: " + e.getMessage();
            status = "FAIL";
            System.err.println("\n ===== SCENARIO 5 FAILED! ===== ");
            e.printStackTrace();
            screenshotUtil.takeScreenshot(scenarioName, "ERROR");
        } finally {
            try {
                driver.switchTo().defaultContent();
            } catch (Exception ignored) {}

            TestResult result = new TestResult(scenarioName, expected, actual, status);
            ReportGenerator.addResult(result);

            try {
                if (mainWindow != null && driver.getWindowHandles().size() > 1) {
                    driver.switchTo().window(mainWindow);
                    System.out.println("Switched back to main window");
                }
            } catch (Exception e) {
                System.out.println("- Could not switch back to main window");
            }
        }
    }
}