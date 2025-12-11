package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.servers.spacemanagement.business.COBieExportManager;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class COBieConnectionSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String COMPONENT_NAME_1_COLUMN = "ComponentName1";
    public static final String COMPONENT_NAME_2_COLUMN = "ComponentName2";
    public static final String CONNECTION_TYPE_COLUMN = "ConnectionType";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String DESCRIPTION_COLUMN = "Description";

    @Override
    public String getSheetName() {
        return "Connection";
    }

    @Override
    public Integer getSheetIndex() {
        return 16;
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
        // Import not supported
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN,
                COMPONENT_NAME_1_COLUMN, COMPONENT_NAME_2_COLUMN, CONNECTION_TYPE_COLUMN, EXT_SYSTEM_COLUMN,
                EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN, DESCRIPTION_COLUMN);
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
