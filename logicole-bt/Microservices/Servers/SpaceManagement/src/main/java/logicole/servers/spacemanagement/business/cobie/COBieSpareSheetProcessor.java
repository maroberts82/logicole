package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.servers.spacemanagement.business.COBieExportManager;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class COBieSpareSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String TYPE_NAME_COLUMN = "TypeName";
    public static final String SUPPLIERS_COLUMN = "Suppliers";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String SET_NUMBER_COLUMN = "SetNumber";
    public static final String PART_NUMBER_COLUMN = "PartNumber";

    @Override
    public String getSheetName() {
        return "Spare";
    }

    @Override
    public Integer getSheetIndex() {
        return 10;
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
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                TYPE_NAME_COLUMN, SUPPLIERS_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN,
                DESCRIPTION_COLUMN, SET_NUMBER_COLUMN, PART_NUMBER_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        // export not supported
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        int numRows = sheet.getLastRowNum();
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 0, 0,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 1, 1,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 2, 2,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED_DATE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 3,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 4,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 5, 5,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 6, 8,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 9, 11,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));

        SheetProcessorUtility.setTabInactive(sheet);
    }
}
