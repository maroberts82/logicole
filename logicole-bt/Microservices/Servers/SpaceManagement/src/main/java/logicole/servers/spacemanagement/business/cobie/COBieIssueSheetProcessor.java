package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.servers.spacemanagement.business.COBieExportManager;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import javax.enterprise.context.ApplicationScoped;
import java.util.HashMap;

@ApplicationScoped
public class COBieIssueSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String TYPE_COLUMN = "Type";
    public static final String RISK_COLUMN = "Risk";
    public static final String CHANCE_COLUMN = "Chance";
    public static final String IMPACT_COLUMN = "Impact";
    public static final String SHEET_NAME_1_COLUMN = "SheetName1";
    public static final String ROW_NAME_1_COLUMN = "RowName1";
    public static final String SHEET_NAME_2_COLUMN = "SheetName2";
    public static final String ROW_NAME_2_COLUMN = "RowName2";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String OWNER_COLUMN = "Owner";
    public static final String MITIGATION_COLUMN = "Mitigation";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";

    @Override
    public String getSheetName() {
        return "Issue";
    }

    @Override
    public Integer getSheetIndex() {
        return 17;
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
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, TYPE_COLUMN,
                RISK_COLUMN, CHANCE_COLUMN, IMPACT_COLUMN, SHEET_NAME_1_COLUMN, ROW_NAME_1_COLUMN, SHEET_NAME_2_COLUMN,
                ROW_NAME_2_COLUMN, DESCRIPTION_COLUMN, OWNER_COLUMN, MITIGATION_COLUMN, EXT_SYSTEM_COLUMN,
                EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN);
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
