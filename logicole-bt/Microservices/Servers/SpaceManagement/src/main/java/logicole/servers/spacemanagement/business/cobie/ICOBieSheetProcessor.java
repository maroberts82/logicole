package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.servers.spacemanagement.business.COBieExportManager;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import java.util.HashMap;

public interface ICOBieSheetProcessor {
    String getSheetName();

    Integer getSheetIndex();

    boolean supportsImport();

    boolean supportsExport();

    void processImportRow(String cobieFileImportId, HashMap<String, Object> columns);

    Row writeColumnHeaderRow(Sheet sheet);

    void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager, FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet);

    void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup);
}
