package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelReader {

    public static Object[][] getTestData(String sheetName) {
        String filePath = "src/test/resources/testdata.xlsx";
        List<Object[]> testDataList = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                throw new RuntimeException("Sheet '" + sheetName + "' not found");
            }

            int rowCount = sheet.getLastRowNum();
            int colCount = sheet.getRow(0).getLastCellNum();

            System.out.println("Reading sheet: " + sheetName);
            System.out.println("Rows: " + rowCount + ", Columns: " + colCount);

            for (int i = 1; i <= rowCount; i++) {
                Row row = sheet.getRow(i);

                if (row == null) continue;

                Map<String, String> dataMap = new HashMap<>();

                for (int j = 0; j < colCount; j++) {
                    String key = sheet.getRow(0).getCell(j).getStringCellValue().trim();
                    Cell cell = row.getCell(j);
                    String value = "";

                    if (cell != null) {
                        // ALWAYS READ AS STRING FIRST
                        DataFormatter formatter = new DataFormatter();
                        value = formatter.formatCellValue(cell);

                        // If it's a date column and looks like a date, format it properly
                        if (key.equalsIgnoreCase("Date") && cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                            SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d, yyyy");
                            value = dateFormat.format(cell.getDateCellValue());
                        }
                    }

                    dataMap.put(key, value.trim());
                    System.out.println("  " + key + ": '" + value + "'");
                }

                if (!dataMap.isEmpty()) {
                    testDataList.add(new Object[]{dataMap});
                }
            }

        } catch (Exception e) {
            System.err.println("Error reading Excel: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to read test data", e);
        }

        if (testDataList.isEmpty()) {
            throw new RuntimeException("No data in sheet: " + sheetName);
        }

        System.out.println("Loaded " + testDataList.size() + " rows\n");
        return testDataList.toArray(new Object[0][]);
    }
}