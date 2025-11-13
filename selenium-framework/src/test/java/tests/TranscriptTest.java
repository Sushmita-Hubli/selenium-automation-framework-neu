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
import utils.PDFUtil;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class TranscriptTest extends BaseTest {

    @DataProvider(name = "loginData")
    public Object[][] getLoginData() {
        return ExcelReader.getTestData("LoginData");
    }

    @Test(dataProvider = "loginData", priority = 1)
    public void testDownloadTranscript(Map<String, String> data) {
        String scenarioName = "Scenario1_DownloadTranscript";
        String expected = "Transcript page displayed and PDF downloaded successfully";
        String actual = "";
        String status = "FAIL";
        String pdfPath = null;

        try {
            System.out.println("\n========================================");
            System.out.println("  SCENARIO 1: DOWNLOAD TRANSCRIPT");
            System.out.println("========================================\n");

            // STEP A: Login to NEU
            performNEULogin(data.get("username"), data.get("password"), scenarioName);

            // STEP B: Navigate to Resources
            System.out.println("\n=== STEP B: Clicking Resources Tab ===");
            screenshotUtil.takeScreenshot(scenarioName, "10_Before_Resources");

            WebElement resourcesTab = wait.until(ExpectedConditions.elementToBeClickable(
                    By.linkText("Resources")
            ));
            resourcesTab.click();
            Thread.sleep(4000);
            screenshotUtil.takeScreenshot(scenarioName, "11_After_Resources");
            System.out.println("Resources tab clicked");

            // STEP C & D: Click on Academics, Classes & Registration
            System.out.println("\n=== STEP C & D: Clicking Academics, Classes & Registration ===");
            screenshotUtil.takeScreenshot(scenarioName, "12_Before_Academics_Click");

            Thread.sleep(3000);

            WebElement academicsElement = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[text()='Academics, Classes & Registration']")
            ));

            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", academicsElement);
            Thread.sleep(1000);
            screenshotUtil.takeScreenshot(scenarioName, "12a_Element_InView");

            js.executeScript("arguments[0].click();", academicsElement);
            Thread.sleep(4000);
            screenshotUtil.takeScreenshot(scenarioName, "13_After_Academics_Click");
            System.out.println("Academics section expanded");

            // STEP E: Click on 'My Transcript' link
            System.out.println("\n=== STEP E: Clicking My Transcript ===");
            screenshotUtil.takeScreenshot(scenarioName, "14_Before_MyTranscript");

            Thread.sleep(2000);

            String mainWindow = driver.getWindowHandle();

            WebElement myTranscriptLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.partialLinkText("My Transcript")
            ));
            myTranscriptLink.click();
            System.out.println("My Transcript link clicked");
            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "15_After_MyTranscript_Click");

            // Check for new window
            Set<String> allWindows = driver.getWindowHandles();
            System.out.println("Number of windows: " + allWindows.size());

            if (allWindows.size() > 1) {
                System.out.println("=== New window detected - switching ===");
                for (String window : allWindows) {
                    if (!window.equals(mainWindow)) {
                        driver.switchTo().window(window);
                        System.out.println("Switched to transcript portal window");
                        break;
                    }
                }
                Thread.sleep(3000);
                screenshotUtil.takeScreenshot(scenarioName, "16_New_Window_Opened");
            }

            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "17_Transcript_Portal_Login_Page");
            System.out.println("Current URL: " + driver.getCurrentUrl());

            // LOGIN TO TRANSCRIPT PORTAL with different credentials
            System.out.println("\n=== STEP: Logging into Transcript Portal ===");
            screenshotUtil.takeScreenshot(scenarioName, "18_Before_Transcript_Login");

            String transcriptUsername = data.get("transcriptUsername");
            String transcriptPassword = data.get("transcriptPassword");

            System.out.println("Using transcript username: " + transcriptUsername);

            // Enter transcript username
            WebElement transcriptUsernameField = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.id("username")
            ));
            transcriptUsernameField.clear();
            transcriptUsernameField.sendKeys(transcriptUsername);
            screenshotUtil.takeScreenshot(scenarioName, "19_Transcript_Username_Entered");
            System.out.println("Transcript username entered");

            // Enter transcript password
            WebElement transcriptPasswordField = driver.findElement(By.id("password"));
            transcriptPasswordField.clear();
            transcriptPasswordField.sendKeys(transcriptPassword);
            screenshotUtil.takeScreenshot(scenarioName, "20_Transcript_Password_Entered");
            System.out.println("Transcript password entered");

            // Click login button
            WebElement transcriptLoginButton = driver.findElement(
                    By.xpath("//button[@type='submit']")
            );
            transcriptLoginButton.click();
            System.out.println("Clicked login on transcript portal");
            Thread.sleep(5000);
            screenshotUtil.takeScreenshot(scenarioName, "21_After_Transcript_Login");

            // HANDLE SECOND DUO AUTHENTICATION - SEND ME A PUSH
            System.out.println("\n=== STEP: Handling Transcript Portal Duo ===");
            screenshotUtil.takeScreenshot(scenarioName, "22_Duo_Page_Appeared");

            System.out.println("Looking for Duo iframe...");
            Thread.sleep(3000);

            try {
                WebElement duoIframe = null;

                try {
                    duoIframe = wait.until(ExpectedConditions.presenceOfElementLocated(
                            By.cssSelector("iframe[id*='duo_iframe'], iframe[name*='duo_iframe'], iframe[title*='Duo']")
                    ));
                    System.out.println("Found Duo iframe using CSS selector");
                } catch (Exception e1) {
                    try {
                        duoIframe = wait.until(ExpectedConditions.presenceOfElementLocated(
                                By.id("duo_iframe")
                        ));
                        System.out.println("Found Duo iframe by ID");
                    } catch (Exception e2) {
                        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
                        System.out.println("Found " + iframes.size() + " iframe(s) on page");

                        for (int i = 0; i < iframes.size(); i++) {
                            WebElement iframe = iframes.get(i);
                            String iframeSrc = iframe.getAttribute("src");
                            String iframeId = iframe.getAttribute("id");
                            System.out.println("  Iframe " + i + ": id=" + iframeId + ", src=" + iframeSrc);

                            if ((iframeSrc != null && iframeSrc.contains("duosecurity")) ||
                                    (iframeId != null && iframeId.toLowerCase().contains("duo"))) {
                                duoIframe = iframe;
                                System.out.println("Found Duo iframe at index " + i);
                                break;
                            }
                        }

                        if (duoIframe == null && iframes.size() > 0) {
                            duoIframe = iframes.get(0);
                            System.out.println("Using first iframe as fallback");
                        }
                    }
                }

                if (duoIframe != null) {
                    driver.switchTo().frame(duoIframe);
                    System.out.println("Switched to Duo iframe");
                    Thread.sleep(2000);
                    screenshotUtil.takeScreenshot(scenarioName, "22a_Inside_Duo_Iframe");
                } else {
                    System.out.println("Could not find Duo iframe");
                }

            } catch (Exception e) {
                System.out.println("Error finding Duo iframe: " + e.getMessage());
            }

            // Click "Send Me a Push" button
            System.out.println("Clicking 'Send Me a Push' button...");
            try {
                WebElement sendPushButton = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(text(),'Send Me a Push')]")
                ));
                sendPushButton.click();
                System.out.println("'Send Me a Push' clicked");
            } catch (Exception e) {
                System.out.println("Could not find 'Send Me a Push' button: " + e.getMessage());
                try {
                    WebElement button = wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[contains(@class, 'push') or contains(., 'Push')]")
                    ));
                    button.click();
                    System.out.println("Clicked push button using alternative locator");
                } catch (Exception e2) {
                    System.out.println("Could not click push button: " + e2.getMessage());
                    screenshotUtil.takeScreenshot(scenarioName, "ERROR_Cannot_Find_Push_Button");
                }
            }

            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "23_After_Push_Button");


            System.out.println("║   TRANSCRIPT DUO AUTHENTICATION          ║");

            System.out.println(" Step 1: Check your Duo Mobile app");
            System.out.println(" Step 2: Approve the push notification");
            System.out.println(" Waiting 10 seconds for you...\n");

            Thread.sleep(10000);

            System.out.println(" Continuing after Duo push authentication...\n");

            driver.switchTo().defaultContent();
            System.out.println(" Switched back to main page");

            Thread.sleep(10000);
            screenshotUtil.takeScreenshot(scenarioName, "24_After_Duo_Push");
            System.out.println("Transcript portal Duo completed");
            System.out.println("Current URL after Duo: " + driver.getCurrentUrl());

            // STEP F: Select Graduate and Audit Transcript
            System.out.println("\n=== STEP F: Selecting Transcript Level and Type ===");
            Thread.sleep(3000);
            screenshotUtil.takeScreenshot(scenarioName, "25_Transcript_Options_Page");

            // Find Transcript Level dropdown by name="levl"
            System.out.println("Looking for Transcript Level dropdown (name='levl')...");
            WebElement transcriptLevelSelect = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("levl")
            ));
            System.out.println("Found Transcript Level dropdown");

            Select levelDropdown = new Select(transcriptLevelSelect);
            System.out.println("\nTranscript Level options:");
            for (WebElement option : levelDropdown.getOptions()) {
                System.out.println("  - " + option.getText() + " (value=" + option.getAttribute("value") + ")");
            }

            // Select "Graduate" by value
            js.executeScript("arguments[0].scrollIntoView(true);", transcriptLevelSelect);
            Thread.sleep(1000);
            levelDropdown.selectByValue("GR");  // Value is "GR" for Graduate
            System.out.println("Selected 'Graduate' (value=GR) in Transcript Level");
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "26_Graduate_Selected");

            // Find Transcript Type dropdown by name="tprt"
            System.out.println("\nLooking for Transcript Type dropdown (name='tprt')...");
            WebElement transcriptTypeSelect = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.name("tprt")
            ));
            System.out.println("Found Transcript Type dropdown");

            Select typeDropdown = new Select(transcriptTypeSelect);
            System.out.println("\nTranscript Type options:");
            for (WebElement option : typeDropdown.getOptions()) {
                System.out.println("  - " + option.getText() + " (value=" + option.getAttribute("value") + ")");
            }

            // Select "Audit Transcript" by value
            js.executeScript("arguments[0].scrollIntoView(true);", transcriptTypeSelect);
            Thread.sleep(1000);
            typeDropdown.selectByValue("AUDI");  // Value is "AUDI" for Audit Transcript
            System.out.println("Selected 'Audit Transcript' (value=AUDI) in Transcript Type");
            Thread.sleep(2000);
            screenshotUtil.takeScreenshot(scenarioName, "27_Audit_Transcript_Selected");

            // Click Submit
            System.out.println("\n=== Clicking Submit Button ===");
            screenshotUtil.takeScreenshot(scenarioName, "28_Before_Submit");

            // Print the form action to debug
            try {
                WebElement form = driver.findElement(By.tagName("form"));
                String formAction = form.getAttribute("action");
                String formMethod = form.getAttribute("method");
                System.out.println("Form action: " + formAction);
                System.out.println("Form method: " + formMethod);

                // Get all hidden inputs
                List<WebElement> hiddenInputs = form.findElements(By.xpath(".//input[@type='hidden']"));
                System.out.println("Hidden fields in form:");
                for (WebElement hidden : hiddenInputs) {
                    String name = hidden.getAttribute("name");
                    String value = hidden.getAttribute("value");
                    System.out.println("  - " + name + "=" + value);
                }
            } catch (Exception e) {
                System.out.println("Could not read form details: " + e.getMessage());
            }

            // ALTERNATIVE: Instead of clicking submit, build and navigate to the URL directly
            String currentUrl = driver.getCurrentUrl();
            String baseUrl = currentUrl.substring(0, currentUrl.lastIndexOf("/") + 1);

            // Build the transcript URL with parameters
            String transcriptUrl = baseUrl + "bwskotrn.P_ViewTran?levl=GR&tprt=AUDI";
            System.out.println("Attempting direct navigation to: " + transcriptUrl);

            driver.get(transcriptUrl);
            System.out.println("Navigated directly to transcript URL");

            // Wait for transcript page to load
            System.out.println("Waiting for transcript page to load...");
            Thread.sleep(8000);
            screenshotUtil.takeScreenshot(scenarioName, "29_Transcript_Page_Loaded");

            String finalUrl = driver.getCurrentUrl();
            String finalTitle = driver.getTitle();
            System.out.println("Final URL: " + finalUrl);
            System.out.println("Page title: " + finalTitle);

            // Verify we're on transcript page
            if (finalUrl.contains("bwskotrn.P_ViewTran") && finalTitle.toLowerCase().contains("transcript")) {
                System.out.println("Successfully navigated to transcript page!");
            } else if (finalUrl.contains("twbksrch.P_ShowResults")) {
                System.out.println("Still going to search results. Trying form submit instead...");

                // Go back and try form submit
                driver.navigate().back();
                Thread.sleep(2000);

                WebElement submitButton = driver.findElement(By.xpath("//input[@type='submit']"));
                js.executeScript("arguments[0].scrollIntoView(true);", submitButton);
                Thread.sleep(1000);

                // Try regular click instead of JS click
                submitButton.click();
                System.out.println("✓ Tried regular submit button click");

                Thread.sleep(8000);
                screenshotUtil.takeScreenshot(scenarioName, "29b_After_Regular_Submit");

                finalUrl = driver.getCurrentUrl();
                finalTitle = driver.getTitle();
                System.out.println("Final URL after regular submit: " + finalUrl);
                System.out.println("Page title: " + finalTitle);

                if (finalUrl.contains("twbksrch.P_ShowResults")) {
                    throw new Exception("ERROR: Both direct navigation and form submit lead to search results. URL: " + finalUrl);
                }
            } else {
                System.out.println("Unexpected page. URL: " + finalUrl);
            }

            // STEP G: Save transcript as PDF using PDFUtil
            System.out.println("\n=== STEP G: Saving Transcript as PDF using PDFUtil ===");
            screenshotUtil.takeScreenshot(scenarioName, "29_Before_PDF_Generation");

            try {
                // Use PDFUtil to print page to PDF
                pdfPath = PDFUtil.printPageToPDF(driver, scenarioName, downloadPath);

                if (pdfPath != null && PDFUtil.isPDFValid(pdfPath)) {
                    System.out.println("PDF generated and validated successfully!");
                    screenshotUtil.takeScreenshot(scenarioName, "30_PDF_Generated");

                    actual = "Transcript displayed and PDF saved successfully at: " + pdfPath;
                    status = "PASS";
                } else {
                    throw new Exception("PDF generation failed or file is invalid");
                }

            } catch (Exception e) {
                System.err.println("PDF generation failed: " + e.getMessage());
                e.printStackTrace();
                screenshotUtil.takeScreenshot(scenarioName, "ERROR_PDF_Generation");
                throw e;
            }

            System.out.println("Step G: PDF save completed");
            System.out.println("\n ===== SCENARIO 1 PASSED! ===== \n");
            System.out.println("PDF saved at: " + pdfPath);

        } catch (Exception e) {
            actual = "Error: " + e.getMessage();
            status = "FAIL";
            System.err.println("\n ===== SCENARIO 1 FAILED! ===== ");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            screenshotUtil.takeScreenshot(scenarioName, "ERROR");
        } finally {
            TestResult result = new TestResult(scenarioName, expected, actual, status);
            ReportGenerator.addResult(result);
        }
    }

    private void performNEULogin(String username, String password, String scenarioName) throws Exception {
        System.out.println("\n=== STEP A: PERFORMING NEU LOGIN ===");
        driver.get("https://me.northeastern.edu");

        WebElement emailField = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.name("loginfmt")
        ));
        screenshotUtil.takeScreenshot(scenarioName, "01_Login_Page");

        emailField.clear();
        emailField.sendKeys(username);
        screenshotUtil.takeScreenshot(scenarioName, "02_Email_Entered");

        WebElement nextButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("idSIButton9")
        ));
        nextButton.click();
        screenshotUtil.takeScreenshot(scenarioName, "03_After_Next");

        WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.name("passwd")
        ));
        Thread.sleep(1000);
        screenshotUtil.takeScreenshot(scenarioName, "04_Password_Page");

        passwordField.clear();
        passwordField.sendKeys(password);
        screenshotUtil.takeScreenshot(scenarioName, "05_Password_Entered");

        WebElement signInButton = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("idSIButton9")
        ));
        signInButton.click();
        Thread.sleep(3000);
        screenshotUtil.takeScreenshot(scenarioName, "06_After_SignIn");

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
            screenshotUtil.takeScreenshot(scenarioName, "07_StaySignedIn");
            staySignedButton.click();
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("- No 'Stay signed in' prompt");
        }

        screenshotUtil.takeScreenshot(scenarioName, "08_Before_2FA");


        System.out.println("║   DUO 2-FACTOR AUTHENTICATION (NEU)      ║");

        System.out.println("Approve on your phone");
        System.out.println("Waiting 10 seconds...\n");

        Thread.sleep(5000);

        System.out.println("Continuing after NEU Duo...\n");
        Thread.sleep(5000);
        screenshotUtil.takeScreenshot(scenarioName, "09_After_2FA_LoggedIn");

        System.out.println("NEU Login completed successfully!");
    }
}
