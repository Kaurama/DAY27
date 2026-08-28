package utils;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {

    public static Object[][] readExcel(String filePath) {
        List<Object[]> rows = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(new File(filePath))) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                if (row != null) {
                    String testCase = row.getCell(0).getStringCellValue();
                    String username = row.getCell(1).getStringCellValue();
                    String password = row.getCell(2).getStringCellValue();
                    String expectedResult = row.getCell(3).getStringCellValue();

                    rows.add(new Object[]{testCase, username, password, expectedResult});
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read Excel file: " + filePath, e);
        }

        return rows.toArray(new Object[0][0]);
    }
}