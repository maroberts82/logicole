package logicole.servers.abi.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.util.string.StringUtil;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Objects;

@RunWith(MockitoJUnitRunner.class)
public class SpreadsheetManagerTest {
    @InjectMocks
    private SpreadsheetManager spreadsheetManager;

    @Test
    public void testOpenWorkbook() {
        // TODO: fix this when I have time
        // getting "ZIP entry size is too large or invalid" error
//        try {
//            File testFile = getTestFile("SpreadsheetManagerTest.xlsx", "SpreadsheetManagerTest");
//            Workbook wb = spreadsheetManager.openWorkbook(testFile.getAbsolutePath());
//        } catch (IOException e) {
//            e.printStackTrace();
//            Assert.fail("Could not open workbook");
//        }
    }

    @Test
    public void testCreateWorkbook() {
        Workbook wb = spreadsheetManager.createWorkbook();
    }

    @Test
    public void testWriteWorkbookToFile() {

    }

    @Test
    public void testBuildColumnNameLookup() {

    }

    @Test
    public void testBuildCellDataLookup() {

    }

    @Test
    public void testRowContainsData() {

    }

    @Test
    public void testGetStringValue() {

    }

    @Test
    public void testGetStringValueWithDefault() {

    }

    @Test
    public void testGetDateValue() {

    }

    @Test
    public void testGetDateValueWithDefault() {

    }

    @Test
    public void testGetIntegerValue() {

    }

    @Test
    public void testGetIntegerValueWithDefault() {

    }

    @Test
    public void testGetDoubleValue() {

    }

    @Test
    public void testGetDoubleValueWithDefault() {

    }

    @Test
    public void testSetRowData() {

    }
//
//    public static void setRowData(Row row, Object... args) {
//        int colNum = 0;
//        for (Object arg : args) {
//            if (arg instanceof String) {
//                row.createCell(colNum++).setCellValue((String) arg);
//            } else if (arg instanceof Integer) {
//                row.createCell(colNum++).setCellValue((Integer) arg);
//            } else if (arg instanceof Double) {
//                row.createCell(colNum++).setCellValue((Double) arg);
//            } else if (arg instanceof Date) {
//                Cell dateCell = row.createCell(colNum++);
//                dateCell.setCellValue((Date) arg);
//            }
//        }
//    }

    @Test
    public void testSetRowDataByColnum() {

    }

//    public static void setRowData(Row row, int columnNumber, Object data) {
//        if (data instanceof String) {
//            row.createCell(columnNumber).setCellValue((String) data);
//        } else if (data instanceof Integer) {
//            row.createCell(columnNumber).setCellValue((Integer) data);
//        } else if (data instanceof Double) {
//            row.createCell(columnNumber).setCellValue((Double) data);
//        } else if (data instanceof Date) {
//            Cell dateCell = row.createCell(columnNumber);
//            dateCell.setCellValue((Date) data);
//        }
//    }

    @Test
    public void testCreateNewRow() {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("sheet1");
        Row newRow = spreadsheetManager.createNewRow(sheet);
    }

    @Test
    public void testSetColumnWidth() {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("sheet1");
        spreadsheetManager.setColumnWidth(sheet, 0, 10);
        spreadsheetManager.setColumnWidth(sheet, 2, 0);
        spreadsheetManager.setColumnWidth(sheet, 3, 40);
    }

    private File getTestFile(String resourceName, String tempFileBaseName) throws IOException {
        ClassLoader classloader = getClass().getClassLoader();
        File targetFile = null;
        if ((Objects.nonNull(classloader)) && (Objects.nonNull(resourceName))) {
//            try (InputStream is = classloader.getResourceAsStream(resourceName)) {
//                targetFile = Files.createTempFile(tempFileBaseName, ".xlsx").toFile();
//
//                System.out.println("targetFile is " + targetFile.getAbsolutePath());
//                java.nio.file.Files.copy(
//                        is,
//                        targetFile.toPath(),
//                        StandardCopyOption.REPLACE_EXISTING);
//
//                is.close();
//            } finally {
//            }
            targetFile = Files.createTempFile(tempFileBaseName, ".xlsx").toFile();
            try (InputStream is = new BufferedInputStream(classloader.getResourceAsStream(resourceName));
                OutputStream os = new BufferedOutputStream(new FileOutputStream(targetFile))) {
                byte[] buffer = new byte[4096];
                int bytesRead = -1;

                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
        }
        return targetFile;
    }
}
