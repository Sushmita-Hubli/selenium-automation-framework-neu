package utils;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReportGenerator {
    private static List<TestResult> results = new ArrayList<>();

    public static void addResult(TestResult result) {
        results.add(result);
    }

    public static void generateHTMLReport() {
        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = "TestReport_" + timestamp + ".html";
            PrintWriter writer = new PrintWriter(new FileWriter(fileName));

            writer.println("<!DOCTYPE html>");
            writer.println("<html><head>");
            writer.println("<title>Selenium Test Report</title>");
            writer.println("<style>");
            writer.println("body { font-family: Arial, sans-serif; margin: 20px; }");
            writer.println("h1 { color: #333; }");
            writer.println("table { border-collapse: collapse; width: 100%; margin-top: 20px; }");
            writer.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            writer.println("th { background-color: #4CAF50; color: white; }");
            writer.println("tr:nth-child(even) { background-color: #f2f2f2; }");
            writer.println(".pass { color: green; font-weight: bold; }");
            writer.println(".fail { color: red; font-weight: bold; }");
            writer.println("</style>");
            writer.println("</head><body>");

            writer.println("<h1>Selenium Test Automation Report</h1>");
            writer.println("<p>Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "</p>");

            writer.println("<table>");
            writer.println("<tr><th>Test Scenario Name</th><th>Expected</th><th>Actual</th><th>Pass/Fail</th></tr>");

            for (TestResult result : results) {
                writer.println("<tr>");
                writer.println("<td>" + result.getScenarioName() + "</td>");
                writer.println("<td>" + result.getExpected() + "</td>");
                writer.println("<td>" + result.getActual() + "</td>");
                writer.println("<td class='" + result.getStatus().toLowerCase() + "'>" + result.getStatus() + "</td>");
                writer.println("</tr>");
            }

            writer.println("</table>");
            writer.println("</body></html>");
            writer.close();

            System.out.println("HTML Report generated: " + fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}