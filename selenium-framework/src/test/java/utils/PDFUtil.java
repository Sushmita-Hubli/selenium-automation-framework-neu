package utils;

import org.openqa.selenium.Pdf;
import org.openqa.selenium.PrintsPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.print.PrintOptions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Comparator;
import java.util.Date;
import java.util.Optional;

/**
 * Utility class for PDF operations
 */
public class PDFUtil {
    /**
     * Prints current page to PDF using Selenium 4's PrintsPage interface
     * @param driver WebDriver instance
     * @param scenarioName Name of scenario (for file naming)
     * @param downloadPath Directory to save PDF
     * @return Path to saved PDF file
     */
    public static String printPageToPDF(WebDriver driver, String scenarioName, String downloadPath) {
        try {
            System.out.println("Generating PDF using Selenium PrintsPage...");
            // Create download directory if it doesn't exist
            File downloadDir = new File(downloadPath);
            if (!downloadDir.exists()) {
                downloadDir.mkdirs();
                System.out.println("Created download directory: " + downloadPath);
            }
            // Create filename with timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = scenarioName + "_Transcript_" + timestamp + ".pdf";
            String filePath = downloadPath + File.separator + fileName;
            System.out.println("  Target file: " + fileName);
            // Use Selenium 4's PrintsPage to generate PDF
            PrintsPage printer = (PrintsPage) driver;
            PrintOptions printOptions = new PrintOptions();
            // Get PDF as Base64 encoded string
            Pdf pdf = printer.print(printOptions);
            String pdfBase64 = pdf.getContent();
            // Decode Base64 and write to file
            byte[] decodedBytes = Base64.getDecoder().decode(pdfBase64);
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                fos.write(decodedBytes);
            }
            File pdfFile = new File(filePath);
            if (pdfFile.exists() && pdfFile.length() > 0) {
                System.out.println("  PDF generated successfully");
                System.out.println("  File: " + fileName);
                System.out.println("  Location: " + pdfFile.getAbsolutePath());
                System.out.println("  Size: " + (pdfFile.length() / 1024) + " KB");
                return filePath;
            } else {
                System.err.println("PDF file was not created properly");
                return null;
            }
        } catch (Exception e) {
            System.err.println("Failed to generate PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    /**
     * Waits for a file to be downloaded in the specified directory
     * @param downloadPath Download directory path
     * @param timeout Timeout in seconds
     * @return true if file downloaded, false otherwise
     */
    public static boolean waitForFileDownload(String downloadPath, int timeout) {
        File downloadDir = new File(downloadPath);
        int waitTime = 0;
        System.out.println("Verifying PDF file...");
        while (waitTime < timeout) {
            try {
                Thread.sleep(1000);
                waitTime++;
                // Check if any PDF file exists
                File[] files = downloadDir.listFiles((dir, name) -> name.endsWith(".pdf"));
                if (files != null && files.length > 0) {
                    // Check if file is fully written (size is stable)
                    long initialSize = files[0].length();
                    Thread.sleep(500);
                    long finalSize = files[0].length();
                    if (initialSize == finalSize && finalSize > 0) {
                        System.out.println("PDF file verified");
                        System.out.println("  File: " + files[0].getName());
                        return true;
                    }
                }
                if (waitTime % 5 == 0 && waitTime < 10) {
                    System.out.println("  Checking... (" + waitTime + "s)");
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        // Final check
        File[] files = downloadDir.listFiles((dir, name) -> name.endsWith(".pdf"));
        if (files != null && files.length > 0) {
            System.out.println("PDF file found after timeout");
            return true;
        }
        System.err.println("PDF verification timeout after " + timeout + " seconds");
        return false;
    }
    /**
     * Gets the most recently downloaded PDF file
     * @param downloadPath Download directory path
     * @return File object of the most recent PDF, or null if none found
     */
    public static File getLatestDownloadedPDF(String downloadPath) {
        try {
            Optional<File> latestFile = Files.list(Paths.get(downloadPath))
                    .map(Path::toFile)
                    .filter(file -> file.getName().endsWith(".pdf"))
                    .max(Comparator.comparingLong(File::lastModified));
            return latestFile.orElse(null);
        } catch (IOException e) {
            System.err.println("Error getting latest PDF: " + e.getMessage());
            return null;
        }
    }
    /**
     * Cleans up old PDF files from download directory
     * @param downloadPath Download directory path
     */
    public static void cleanupDownloads(String downloadPath) {
        try {
            File downloadDir = new File(downloadPath);
            File[] files = downloadDir.listFiles((dir, name) -> name.endsWith(".pdf"));
            if (files != null && files.length > 0) {
                for (File file : files) {
                    if (file.delete()) {
                        System.out.println("  Deleted: " + file.getName());
                    }
                }
                System.out.println(" Cleaned up " + files.length + " PDF file(s)");
            }
        } catch (Exception e) {
            System.err.println("Error cleaning downloads: " + e.getMessage());
        }
    }
    /**
     * Verifies if a PDF file exists and is not empty
     * @param filePath Path to PDF file
     * @return true if valid PDF exists
     */
    public static boolean isPDFValid(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.err.println(" PDF file does not exist: " + filePath);
            return false;
        }
        if (file.length() == 0) {
            System.err.println(" PDF file is empty: " + filePath);
            return false;
        }
        if (file.length() < 100) {
            System.out.println(" PDF file is suspiciously small (" + file.length() + " bytes)");
        }
        System.out.println(" PDF file is valid");
        System.out.println("  Size: " + (file.length() / 1024) + " KB");
        return true;
    }
}