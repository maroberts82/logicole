package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.servers.spacemanagement.business.COBieExportManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.PropertyTemplate;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class COBieInstructionSheetProcessor implements ICOBieSheetProcessor {

    public static final String SHEET = "Sheet";
    public static final String CONTENTS = "Contents";

    @Override
    public String getSheetName() {
        return "Instruction";
    }

    @Override
    public Integer getSheetIndex() {
        return 1;
    }

    @Override
    public boolean supportsImport() {
        return false;
    }

    @Override
    public boolean supportsExport() {
        return false;
    }

    @Override
    public void processImportRow(String cobieFileImportId, HashMap<String, Object> columns) {
        // import not supported
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        SheetProcessorUtility.setColumnWidth(sheet, 0, 38);
        SheetProcessorUtility.setColumnWidth(sheet, 1, 31);
        SheetProcessorUtility.setColumnWidth(sheet, 2, 41);

        createHeader(sheet);
        createAllPhasesSection1(sheet);
        createEarlyDesignWorksheetsSection(sheet);
        createDetailedDesignWorksheetsSection(sheet);
        createConstructionWorksheetsSection(sheet);
        createAllPhasesSection2(sheet);
        createLegendSection(sheet);
        createNotes(sheet);
        createCopyright(sheet);
        return null;
    }

    protected void createHeader(Sheet sheet) {
        Row row = SheetProcessorUtility.createNewRow(sheet);
        createHeaderRow(row, "Title", "COBIE");
        row = SheetProcessorUtility.createNewRow(sheet);
        createHeaderRow(row, "Version", "2");
        row = SheetProcessorUtility.createNewRow(sheet);
        createHeaderRow(row, "Release", "26");
        row = SheetProcessorUtility.createNewRow(sheet);
        createHeaderRow(row, "Status", "draft");
        row = SheetProcessorUtility.createNewRow(sheet);
        createHeaderRow(row, "Region", "en-US");
        row = SheetProcessorUtility.createNewRow(sheet);
        createHeaderRow(row, "Purpose",
                "This spreadsheet supports the exchange of building information through the life of the project.");
        row = SheetProcessorUtility.createNewRow(sheet);
        createHeaderRow(row, "Outline", "Individual worksheets are organized by project phase as shown below");
        createBlankRow(sheet);
    }

    protected void createAllPhasesSection1(Sheet sheet) {
        createSectionHeaderRow(sheet, "All Phases");
        createSectionSubHeaderRow(sheet, SHEET, CONTENTS);
        createSectionDetailRow(sheet, "Contact", "People and Companies");
        createBlankRow(sheet);
    }

    protected void createEarlyDesignWorksheetsSection(Sheet sheet) {
        createSectionHeaderRow(sheet, "Early Design Worksheets");
        createSectionSubHeaderRow(sheet, SHEET, CONTENTS);
        createSectionDetailRow(sheet, "Facility", "Project, Site, and Facility");
        createSectionDetailRow(sheet, "Floor", "Vertical levels and exterior areas");
        createSectionDetailRow(sheet, "Space", "Spaces");
        createSectionDetailRow(sheet, "Zone", "Sets of spaces sharing a specific attribute", IndexedColors.LIGHT_GREEN);
        createSectionDetailRow(sheet, "Type", "Types of equipment, products, and materials");
        createBlankRow(sheet);
    }

    protected void createDetailedDesignWorksheetsSection(Sheet sheet) {
        createSectionHeaderRow(sheet, "Detailed Design Worksheets");
        createSectionSubHeaderRow(sheet, SHEET, CONTENTS);
        createSectionDetailRow(sheet, "Component", "Individually named or schedule items");
        createSectionDetailRow(sheet, "System", "Sets of components providing a service", IndexedColors.LIGHT_GREEN);
        createBlankRow(sheet);
    }

    protected void createConstructionWorksheetsSection(Sheet sheet) {
        createSectionHeaderRow(sheet, "Construction Worksheets");
        createSectionSubHeaderRow(sheet, SHEET, CONTENTS);
        Row row = SheetProcessorUtility.createNewRow(sheet);
        SheetProcessorUtility.setRowData(row, 1, "Note: all approved submittals added under Documents");
        row = SheetProcessorUtility.createNewRow(sheet);
        SheetProcessorUtility.setRowData(row, 1, "Note: manufacturer, model, serial, and tag on Component");
        createBlankRow(sheet);
    }

    protected void createAllPhasesSection2(Sheet sheet) {
        createSectionHeaderRow(sheet, "All Phases");
        createSectionSubHeaderRow(sheet, SHEET, CONTENTS);
        createSectionDetailRow(sheet, "Document", "All applicable document references");
        createSectionDetailRow(sheet, "Attribute", "Property sets of referenced item", IndexedColors.LIGHT_GREEN);
        createSectionDetailRow(sheet, "Connection", "Logical connections between components",
                IndexedColors.LIGHT_GREEN);
        createSectionDetailRow(sheet, "Coordinate", "Spatial locations in box, line, or point format",
                IndexedColors.LIGHT_GREEN);
        createSectionDetailRow(sheet, "Issue", "Other required handover issues", IndexedColors.LIGHT_GREEN);
        createBlankRow(sheet);
    }

    protected void createLegendSection(Sheet sheet) {
        createSectionHeaderRow(sheet, "Legend");
        createBlankRow(sheet);
        createLegendRow(sheet, SheetProcessorUtility.REQUIRED_COLOR, "required");
        createBlankRow(sheet);
        createLegendRow(sheet, SheetProcessorUtility.FOREIGN_KEY_COLOR, "foreign key");
        createBlankRow(sheet);
        createLegendRow(sheet, SheetProcessorUtility.EXTERNAL_REFERENCE_COLOR, "external reference");
        createBlankRow(sheet);
        createLegendRow(sheet, SheetProcessorUtility.SPECIFIED_AS_REQUIRED_COLOR, "if specified as required");
        createBlankRow(sheet);
        createLegendRow(sheet, SheetProcessorUtility.NOT_USED_COLOR, "not used");
        createBlankRow(sheet);
        createLegendRow(sheet, SheetProcessorUtility.LOCAL_IMPLEMENTERS_AGREEMENTS_COLOR,
                "local implementers agreements");
        createBlankRow(sheet);
    }

    protected void createNotes(Sheet sheet) {
        Row row = SheetProcessorUtility.createNewRow(sheet);
        SheetProcessorUtility.setRowData(row, 0, "NOTES:");
        row = SheetProcessorUtility.createNewRow(sheet);
        SheetProcessorUtility.setRowData(row, 0,
                "(1) Regional, owner, or product specific data may be added as new columns to the right of standard template columns.");
        row = SheetProcessorUtility.createNewRow(sheet);
        SheetProcessorUtility.setRowData(row, 0,
                "(2) Regional classification schema may be substituted for OmniClass pick lists, used in the United States.");
        createBlankRow(sheet);
    }

    protected void createCopyright(Sheet sheet) {
        Row row = SheetProcessorUtility.createNewRow(sheet);
        SheetProcessorUtility.setRowData(row, 0, "Copyright ERDC@2006,2007,2008, 2009");
    }

    protected void createBlankRow(Sheet sheet) {
        SheetProcessorUtility.createNewRow(sheet);
    }

    protected void createSectionHeaderRow(Sheet sheet, String sectionHeaderText) {
        Row row = SheetProcessorUtility.createNewRow(sheet);
        Cell cell = row.createCell(0);
        cell.setCellValue(sectionHeaderText);
        CellStyle cellStyle = createStyle(sheet.getWorkbook(), SheetProcessorUtility.HEADER_COLOR,
                FillPatternType.SOLID_FOREGROUND);
        cell.setCellStyle(cellStyle);
        createBorder(sheet, cell.getRowIndex(), 0, 0);
    }

    protected void createSectionSubHeaderRow(Sheet sheet, String title1, String title2) {
        Row row = SheetProcessorUtility.createNewRow(sheet);
        Cell cell = row.createCell(1);
        cell.setCellValue(title1);
        CellStyle cellStyle = createStyle(sheet.getWorkbook(), SheetProcessorUtility.HEADER_COLOR,
                FillPatternType.SOLID_FOREGROUND);
        cell.setCellStyle(cellStyle);

        cell = row.createCell(2);
        cell.setCellValue(title2);
        cellStyle = createStyle(sheet.getWorkbook(), SheetProcessorUtility.HEADER_COLOR,
                FillPatternType.SOLID_FOREGROUND);
        cell.setCellStyle(cellStyle);
        createBorder(sheet, cell.getRowIndex(), 1, 2);
    }

    protected void createSectionDetailRow(Sheet sheet, String detail1, String detail2) {
        createSectionDetailRow(sheet, detail1, detail2, SheetProcessorUtility.REQUIRED_COLOR);
    }

    private void createSectionDetailRow(Sheet sheet, String detail1, String detail2, IndexedColors fillColor) {
        Row row = SheetProcessorUtility.createNewRow(sheet);
        Cell cell = row.createCell(1);
        cell.setCellValue(detail1);
        CellStyle cellStyle = createStyle(sheet.getWorkbook(), fillColor, FillPatternType.SOLID_FOREGROUND);
        cell.setCellStyle(cellStyle);

        cell = row.createCell(2);
        cell.setCellValue(detail2);
        cellStyle = createStyle(sheet.getWorkbook(), fillColor, FillPatternType.SOLID_FOREGROUND);
        cell.setCellStyle(cellStyle);
        createBorder(sheet, cell.getRowIndex(), 1, 2);
    }

    protected void createHeaderRow(Row row, String headerText, String valueText) {
        Sheet sheet = row.getSheet();
        Workbook workbook = sheet.getWorkbook();
        CellStyle cellStyle = createStyle(workbook, SheetProcessorUtility.HEADER_COLOR,
                FillPatternType.SOLID_FOREGROUND);
        Cell cell = row.createCell(0);
        cell.setCellValue(headerText);
        cell.setCellStyle(cellStyle);

        cellStyle = createStyle(workbook, SheetProcessorUtility.REQUIRED_COLOR, FillPatternType.SOLID_FOREGROUND);
        cell = row.createCell(1);
        cell.setCellValue(valueText);
        cell.setCellStyle(cellStyle);
        int rowNum = row.getRowNum();
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 1, 2));

        createBorder(sheet, rowNum, 0, 2);
    }

    protected void createLegendRow(Sheet sheet, IndexedColors fillColor, String legendText) {
        Row row = SheetProcessorUtility.createNewRow(sheet);
        CellStyle cellStyle = createStyle(sheet.getWorkbook(), fillColor, FillPatternType.SOLID_FOREGROUND);
        Cell cell = row.createCell(1);
        cell.setCellValue("text");
        if (fillColor == IndexedColors.BLACK) {
            Font font = sheet.getWorkbook().createFont();
            font.setColor(IndexedColors.WHITE.getIndex());
            cellStyle.setFont(font);
        }
        cell.setCellStyle(cellStyle);
        createBorder(sheet, row.getRowNum(), 1, 1);
        SheetProcessorUtility.setRowData(row, 2, legendText);
    }

    protected void createBorder(Sheet sheet, int rowNum, int firstCol, int lastCol) {
        PropertyTemplate pt = new PropertyTemplate();
        pt.drawBorders(new CellRangeAddress(rowNum, rowNum, firstCol, lastCol), BorderStyle.THIN,
                IndexedColors.BLACK.getIndex(), BorderExtent.ALL);
        pt.applyBorders(sheet);
    }

    protected CellStyle createStyle(Workbook workbook, IndexedColors backgroundColor, FillPatternType fillPattern) {
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setFillForegroundColor(backgroundColor.getIndex());
        cellStyle.setFillPattern(fillPattern);
        return cellStyle;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        // Export not supported
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        // No additional styles need set
    }
}
