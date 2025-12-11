package logicole.servers.spacemanagement.business.cobie;

import java.util.HashMap;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.export.FloorCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFloorImport;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFloorImportDao;

@ApplicationScoped
public class COBieFloorSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String ELEVATION_COLUMN = "Elevation";
    public static final String HEIGHT_COLUMN = "Height";

    @Inject
    private COBieFloorImportDao cobieFloorImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;

    @Override
    public String getSheetName() {
        return "Floor";
    }

    @Override
    public Integer getSheetIndex() {
        return 4;
    }

    @Override
    public boolean supportsImport() {
        return true;
    }

    @Override
    public boolean supportsExport() {
        return true;
    }

    @Override
    public void processImportRow(String cobieFileImportId, HashMap<String, Object> columns) {
        COBieFloorImport cfi = new COBieFloorImport();
        cfi.cobieFileImportId = cobieFileImportId;
        cfi.selectIndicator = false;
        cfi.statusCode = COBieStatusCode.NOT_PROCESSED;

        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case NAME_COLUMN:
                    cfi.cobieFloorName = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    cfi.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    cfi.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case CATEGORY_COLUMN:
                    cfi.floorCategory = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SYSTEM_COLUMN:
                    cfi.externalSystemName = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_OBJECT_COLUMN:
                    cfi.externalObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_IDENTIFIER_COLUMN:
                    cfi.externalObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case DESCRIPTION_COLUMN:
                    cfi.floorDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                case ELEVATION_COLUMN:
                    cfi.floorElevation = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case HEIGHT_COLUMN:
                    cfi.floorHeight = SheetProcessorUtility.getDoubleValue(val);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Floor' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieFloorImportDao.insert(cfi);

    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN, DESCRIPTION_COLUMN, ELEVATION_COLUMN,
                HEIGHT_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        int rowIdx = sheet.getLastRowNum() + 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                "   Processing " + exportData.floorDataList.size() + " floor records.");
        ProgressChecker progressChecker = new ProgressChecker();
        if ((exportData.floorDataList == null) || (exportData.floorDataList.isEmpty())) {
            SheetProcessorUtility.createNewRow(sheet);
            return;
        }
        for (FloorCOBieExportData floorData : exportData.floorDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Processing sheet '"
                        + sheet.getSheetName() + "' record " + progressChecker.getCount() + ".");
            }
            Row newRow = sheet.createRow(rowIdx++);
            SheetProcessorUtility.setRowData(newRow, 0, floorData.floorName);
            SheetProcessorUtility.setRowData(newRow, 1, exportData.exportedByEmail);
            SheetProcessorUtility.setRowData(newRow, 2, exportData.exportDate);
            SheetProcessorUtility.setRowData(newRow, 7, floorData.floorDescription);
            SheetProcessorUtility.setRowData(newRow, 8,
                    SheetProcessorUtility.getDoubleValue(floorData.floorElevation, 0.0));
            SheetProcessorUtility.setRowData(newRow, 9,
                    SheetProcessorUtility.getDoubleValue(floorData.floorHeight, 0.0));
        }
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
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 4, 6,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 7, 9,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
    }
}
