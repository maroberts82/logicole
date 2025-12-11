package logicole.servers.abi.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.enterprise.context.ApplicationScoped;
import java.io.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Objects;

@ApplicationScoped
public class SpreadsheetManager extends BaseManager {

    public static class CellStyleIndex {
        public CellStyle cellStyle;
        public int workbookStyleIndex;
    }

    public static final short TWIPS_MULTIPLIER = 20;

    public Workbook openWorkbook(String absoluteFilename) throws IOException {
        Workbook workbook = null;

        try (FileInputStream inputStream = new FileInputStream(new File(absoluteFilename))) {
            // This is used to avoid a zip bomb error
            ZipSecureFile.setMinInflateRatio(0);
            workbook = new XSSFWorkbook(inputStream);
        } finally {
        }
        return workbook;
    }

    public Workbook createWorkbook() {
        Workbook workbook = new XSSFWorkbook();
        return workbook;
    }

    public void writeWorkbookToFile(Workbook workbook, String cobieFileExportId, String exportFileName) throws IOException {
        try (OutputStream fileOut = new FileOutputStream(exportFileName)) {
            workbook.write(fileOut);
        } finally {
        }
    }

    public HashMap<Integer, String> buildColumnNameLookup(Sheet sheet) {
        HashMap<Integer, String> lookup = new HashMap<>();
        Row row = sheet.getRow(0);
        Iterator<Cell> cellIterator = row.cellIterator();
        while (cellIterator.hasNext()) {
            Cell cell = cellIterator.next();
            if (cell.getCellType() != CellType.BLANK) {
                lookup.put(cell.getColumnIndex(), cell.getStringCellValue());
            }
        }
        return lookup;
    }

    public HashMap<String, Object> buildCellDataLookup(HashMap<Integer, String> columnNameLookup, Row row) {
        Iterator<Cell> cellIterator = row.cellIterator();
        HashMap<String, Object> cellLookup = new HashMap<>();
        while (cellIterator.hasNext()) {
            Cell nextCell = cellIterator.next();
            int columnIndex = nextCell.getColumnIndex();
            if (!columnNameLookup.containsKey(columnIndex)) {
                continue;
            }
            Object val = "";
            CellType ct = nextCell.getCellType();
            boolean addValueToLookup = true;
            if (ct == CellType.NUMERIC) {
                if (DateUtil.isCellDateFormatted(nextCell)) {
                    val = nextCell.getDateCellValue();
                } else {
                    val = nextCell.getNumericCellValue();
                }
            } else if (ct == CellType.STRING) {
                val = nextCell.getStringCellValue();
            } else if (ct == CellType.BOOLEAN) {
                val = nextCell.getBooleanCellValue();
            } else {
                addValueToLookup = false;
            }
            if (addValueToLookup) {
                cellLookup.put(columnNameLookup.get(columnIndex), val);
            }
        }
        return cellLookup;
    }

    public boolean rowContainsData(Row row) {
        if (row == null) {
            return false;
        }
        if (row.getLastCellNum() <= 0) {
            return false;
        }
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum);
            if (cell != null && cell.getCellType() != CellType.BLANK && !StringUtil.isBlankOrNull(cell.toString())) {
                return true;
            }
        }
        return false;
    }

    public boolean isStringValue(Object val) {
        return ((val instanceof String) && (!StringUtil.isEmptyOrNull(val.toString())));
    }

    public String getStringValue(Object val) {
        return getStringValue(val, null);
    }

    public String getStringValue(Object val, String defaultVal) {
        String result = defaultVal;
        if (isStringValue(val)) {
            result = (String) val;
        }
        return result;
    }

    public boolean isDateValue(Object val) {
        return ((val instanceof Date) && (!StringUtil.isEmptyOrNull(val.toString())));
    }

    public Date getDateValue(Object val) {
        return getDateValue(val, null);
    }

    public Date getDateValue(Object val, Date defaultVal) {
        Date result = defaultVal;
        if (isDateValue(val)) {
            result = (Date) val;
        }
        return result;
    }


    public boolean isIntegerValue(Object val) {
        return ((val instanceof Integer) && (!StringUtil.isEmptyOrNull(val.toString())));
    }

    public Integer getIntegerValue(Object val) {
        return getIntegerValue(val, null);
    }

    public Integer getIntegerValue(Object val, Integer defaultVal) {
        Integer result = defaultVal;
        if (isIntegerValue(val)) {
            result = (Integer) val;
        }
        return result;
    }

    public boolean isDoubleValue(Object val) {
        return ((val != null) && (!StringUtil.isEmptyOrNull(val.toString())) && (val instanceof Double));
    }

    public Double getDoubleValue(Object val) {
        return getDoubleValue(val, null);
    }

    public Double getDoubleValue(Object val, Double defaultVal) {
        Double result = defaultVal;
        if ((val != null) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            if (val instanceof Double) {
                result = (Double) val;
            } else if (val instanceof MonetaryValue) {
                MonetaryValue mv = (MonetaryValue) val;
                result = mv.getDoubleVal();
            }
        }
        return result;
    }

    public boolean isMonetaryValue(Object val) {
        return ((val != null) && (!StringUtil.isEmptyOrNull(val.toString())) && (val instanceof Double));
    }

    public MonetaryValue getMonetaryValue(Object val) {
        return getMonetaryValue(val, null);
    }

    public MonetaryValue getMonetaryValue(Object val, MonetaryValue defaultVal) {
        MonetaryValue result = defaultVal;
        if ((val != null) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            if (val instanceof MonetaryValue) {
                result = (MonetaryValue) val;
            }
        }
        return result;
    }

    public void setRowData(Row row, Object... args) {
        int colNum = 0;
        for (Object arg : args) {
            if (arg instanceof String) {
                row.createCell(colNum++).setCellValue((String) arg);
            } else if (arg instanceof Integer) {
                row.createCell(colNum++).setCellValue((Integer) arg);
            } else if (arg instanceof Double) {
                row.createCell(colNum++).setCellValue((Double) arg);
            } else if (arg instanceof Date) {
                Cell dateCell = row.createCell(colNum++);
                dateCell.setCellValue((Date) arg);
            }
        }
    }

    public void setRowData(Row row, int columnNumber, Object data) {
        if (data instanceof String) {
            row.createCell(columnNumber).setCellValue((String) data);
        } else if (data instanceof Integer) {
            row.createCell(columnNumber).setCellValue((Integer) data);
        } else if (data instanceof Double) {
            row.createCell(columnNumber).setCellValue((Double) data);
        } else if (data instanceof Date) {
            Cell dateCell = row.createCell(columnNumber);
            dateCell.setCellValue((Date) data);
        }
    }

    public Row createNewRow(Sheet sheet) {
        int rowNum = sheet.getLastRowNum() + 1;
        if (rowNum < 0) {
            rowNum = 0;
        }
        return sheet.createRow(rowNum);
    }

    public void setColumnWidth(Sheet sheet, int colNum, int numChars) {
        sheet.setColumnWidth(colNum, numChars * 256);
    }


    public CellStyleIndex createHeaderCellStyle(Workbook workbook, IndexedColors backgroundFill) {
        CellStyleIndex cellStyleIndex = new CellStyleIndex();
        CellStyle headerCellStyle = workbook.createCellStyle();
//        headerCellStyle.setRotation((short) 90);
        headerCellStyle.setFillForegroundColor(backgroundFill.getIndex());
        headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
        applyBorderStyle(headerCellStyle);
        cellStyleIndex.cellStyle = headerCellStyle;
        cellStyleIndex.workbookStyleIndex = workbook.getNumCellStyles() - 1;
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerCellStyle.setFont(headerFont);
        return cellStyleIndex;
    }

    public CellStyleIndex createFillColorStyle(Workbook workbook, IndexedColors fillColor) {
        CellStyleIndex cobieCellStyle = new CellStyleIndex();
        cobieCellStyle.cellStyle = workbook.createCellStyle();
        cobieCellStyle.workbookStyleIndex = workbook.getNumCellStyles() - 1;
        cobieCellStyle.cellStyle.setFillForegroundColor(fillColor.getIndex());
        cobieCellStyle.cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        applyBorderStyle(cobieCellStyle.cellStyle);

        return cobieCellStyle;
    }

    public short convertHeightToTwips(int excelHeight) {
        return (short) (excelHeight * TWIPS_MULTIPLIER);
    }

    public void applyStyleToRange(Sheet sheet, int startRow, int endRow, int startCol, int endCol,
                                         CellStyle cellStyle) {
        for (int rowNum = startRow; rowNum <= endRow; rowNum++) {
            Row row = sheet.getRow(rowNum);
            if (row == null) {
                row = sheet.createRow(rowNum);
            }
            for (int colNum = startCol; colNum <= endCol; colNum++) {
                Cell cell = row.getCell(colNum, Row.MissingCellPolicy.RETURN_NULL_AND_BLANK);
                if (cell == null) {
                    cell = row.createCell(colNum);
                    cell.setCellValue("");
                }
                cell.setCellStyle(cellStyle);
            }
        }
    }

    public static void autoSizeColumn(Sheet sheet, int startCol, int endCol) {
        for (int colNum = startCol; colNum <= endCol; colNum++) {
            sheet.autoSizeColumn(colNum);
        }
    }

    public static void setTabInactive(Sheet sheet) {
        if (sheet instanceof XSSFSheet) {
            XSSFSheet xssfSheet = (XSSFSheet) sheet;
            xssfSheet.setTabColor(new XSSFColor(java.awt.Color.BLACK));
        }
    }

    public static void applyBorderStyle(CellStyle cellStyle) {
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        short blackIndex = IndexedColors.BLACK.getIndex();
        cellStyle.setTopBorderColor(blackIndex);
        cellStyle.setBottomBorderColor(blackIndex);
        cellStyle.setLeftBorderColor(blackIndex);
        cellStyle.setRightBorderColor(blackIndex);
    }

}
