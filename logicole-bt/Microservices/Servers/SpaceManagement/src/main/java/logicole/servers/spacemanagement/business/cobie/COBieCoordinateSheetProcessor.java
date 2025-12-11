package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.servers.spacemanagement.business.COBieExportManager;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class COBieCoordinateSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String COORDINATE_TYPE_COLUMN = "CoordinateType";
    public static final String SHEET_NAME_COLUMN = "SheetName";
    public static final String ROW_NAME_COLUMN = "RowName";
    public static final String COORDINATE_X_AXIS_COLUMN = "CoordinateXAxis";
    public static final String COORDINATE_Y_AXIS_COLUMN = "CoordinateYAxis";
    public static final String COORDINATE_Z_AXIS_COLUMN = "CoordinateZAxis";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";

    @Override
    public String getSheetName() {
        return "Coordinate";
    }

    @Override
    public Integer getSheetIndex() {
        return 15;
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
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, COORDINATE_TYPE_COLUMN,
                SHEET_NAME_COLUMN, ROW_NAME_COLUMN, COORDINATE_X_AXIS_COLUMN, COORDINATE_Y_AXIS_COLUMN,
                COORDINATE_Z_AXIS_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        // export not supported
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        SheetProcessorUtility.setTabInactive(sheet);
    }
}
