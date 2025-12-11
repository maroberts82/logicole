package logicole.servers.spacemanagement.business.cobie;

import java.util.Date;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFSheet;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportDetails;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportNomenclature;
import logicole.common.general.util.string.StringUtil;

public abstract class SheetProcessorUtility {

    public static final short TWIPS_MULIPLIER = 20;
    public static final IndexedColors HEADER_COLOR = IndexedColors.GREY_25_PERCENT;
    public static final IndexedColors REQUIRED_COLOR = IndexedColors.LIGHT_YELLOW;
    public static final IndexedColors FOREIGN_KEY_COLOR = IndexedColors.CORAL;
    public static final IndexedColors EXTERNAL_REFERENCE_COLOR = IndexedColors.LAVENDER;
    public static final IndexedColors SPECIFIED_AS_REQUIRED_COLOR = IndexedColors.LIGHT_GREEN;
    public static final IndexedColors NOT_USED_COLOR = IndexedColors.BLACK;
    public static final IndexedColors LOCAL_IMPLEMENTERS_AGREEMENTS_COLOR = IndexedColors.CORNFLOWER_BLUE;
    public static final IndexedColors DMLSS_DATA_COLOR = IndexedColors.BRIGHT_GREEN;

    private SheetProcessorUtility() {
    }

    public static String getStringValue(Object val) {
        return getStringValue(val, null);
    }

    public static String getStringValue(Object val, String defaultVal) {
        String result = defaultVal;
        if ((val instanceof String) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            result = (String) val;
        }
        return result;
    }

    public static Date getDateValue(Object val) {
        return getDateValue(val, null);
    }

    public static Date getDateValue(Object val, Date defaultVal) {
        Date result = defaultVal;
        if ((val instanceof Date) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            result = (Date) val;
        }
        return result;
    }

    public static Integer getIntegerValue(Object val) {
        return getIntegerValue(val, null);
    }

    public static Integer getIntegerValue(Object val, Integer defaultVal) {
        Integer result = defaultVal;
        if ((val instanceof Integer) && (!StringUtil.isEmptyOrNull(val.toString()))) {
            result = (Integer) val;
        }
        return result;
    }

    public static Double getDoubleValue(Object val) {
        return getDoubleValue(val, null);
    }

    public static Double getDoubleValue(Object val, Double defaultVal) {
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

    public static void setRowData(Row row, Object... args) {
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

    public static void setRowData(Row row, int columnNumber, Object data) {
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

    public static Row createNewRow(Sheet sheet) {
        int rowNum = sheet.getLastRowNum() + 1;
        if (rowNum < 0) {
            rowNum = 0;
        }
        return sheet.createRow(rowNum);
    }

    public static void setColumnWidth(Sheet sheet, int colNum, int numChars) {
        sheet.setColumnWidth(colNum, numChars * 256);
    }

    public static void applyStyleToRow(Row headerRow, COBieCellStyle headerCellStyle) {
        for (int i = headerRow.getFirstCellNum(); i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            cell.setCellStyle(headerCellStyle.cellStyle);
        }
    }

    public static COBieCellStyle createHeaderCellStyle(Workbook workbook) {
        COBieCellStyle cobieCellStyle = new COBieCellStyle();
        CellStyle headerCellStyle = workbook.createCellStyle();
        headerCellStyle.setRotation((short) 90);
        headerCellStyle.setFillForegroundColor(SheetProcessorUtility.HEADER_COLOR.getIndex());
        headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
        applyBorderStyle(headerCellStyle);
        cobieCellStyle.cellStyle = headerCellStyle;
        cobieCellStyle.workbookStyleIndex = workbook.getNumCellStyles() - 1;
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerCellStyle.setFont(headerFont);
        return cobieCellStyle;
    }

    public static COBieCellStyle createFillColorStyle(Workbook workbook, IndexedColors fillColor) {
        COBieCellStyle cobieCellStyle = new COBieCellStyle();
        cobieCellStyle.cellStyle = workbook.createCellStyle();
        cobieCellStyle.workbookStyleIndex = workbook.getNumCellStyles() - 1;
        cobieCellStyle.cellStyle.setFillForegroundColor(fillColor.getIndex());
        cobieCellStyle.cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        applyBorderStyle(cobieCellStyle.cellStyle);

        return cobieCellStyle;
    }

    public static short convertHeightToTwips(int excelHeight) {
        return (short) (excelHeight * TWIPS_MULIPLIER);
    }

    public static void applyStyleToRange(Sheet sheet, int startRow, int endRow, int startCol, int endCol,
            COBieCellStyle cellStyle) {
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

                CellStyle style = sheet.getWorkbook().getCellStyleAt(cellStyle.workbookStyleIndex);
                cell.setCellStyle(style);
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

    protected static void applyBorderStyle(CellStyle cellStyle) {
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

    public static String formatHierarchyString(AssetCOBieExportNomenclature assetData) {
        StringBuilder sb = new StringBuilder();
        sb.append(assetData.facilitySystemCode);
        sb.append(" - ");
        sb.append(assetData.facilitySystemDescription);
        sb.append(" | ");
        sb.append(assetData.facilitySubsystemCode);
        sb.append(" - ");
        sb.append(assetData.facilitySubsystemDescription);
        sb.append(" | ");
        sb.append(assetData.assemblyCategoryCode);
        sb.append(" - ");
        sb.append(assetData.assemblyCategoryDescription);
        sb.append(" | ");
        sb.append(assetData.nomenclatureCode);
        sb.append(" - ");
        sb.append(assetData.nomenclatureText);
        return sb.toString();
    }

}
