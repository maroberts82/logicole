package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.export.RoomCOBieExportData;
import logicole.common.datamodels.space.cobie.export.ZoneCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieZoneImport;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieZoneImportDao;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class COBieZoneSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String SPACE_NAMES_COLUMN = "SpaceNames";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String DESCRIPTION_COLUMN = "Description";

    @Inject
    private COBieZoneImportDao cobieZoneImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;

    @Override
    public String getSheetName() {
        return "Zone";
    }

    @Override
    public Integer getSheetIndex() {
        return 6;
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
        COBieZoneImport czi = new COBieZoneImport();
        czi.cobieFileImportId = cobieFileImportId;
        czi.selectIndicator = false;
        czi.statusCode = COBieStatusCode.NOT_PROCESSED;

        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case NAME_COLUMN:
                    czi.zoneName = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    czi.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    czi.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case CATEGORY_COLUMN:
                    czi.zoneCategory = SheetProcessorUtility.getStringValue(val);
                    break;
                case SPACE_NAMES_COLUMN:
                    czi.spaceNames = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SYSTEM_COLUMN:
                    czi.externalSystemName = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_OBJECT_COLUMN:
                    czi.externalObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_IDENTIFIER_COLUMN:
                    czi.externalObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case DESCRIPTION_COLUMN:
                    czi.zoneDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Zone' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieZoneImportDao.insert(czi);

    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                SPACE_NAMES_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN, DESCRIPTION_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        int rowIdx = sheet.getLastRowNum() + 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                "   Processing " + exportData.zoneDataList.size() + " zone records.");
        ProgressChecker progressChecker = new ProgressChecker();
        if ((exportData.zoneDataList == null) || (exportData.zoneDataList.isEmpty())) {
            SheetProcessorUtility.createNewRow(sheet);
            return;
        }
        for (ZoneCOBieExportData zoneData : exportData.zoneDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Processing sheet '"
                        + sheet.getSheetName() + "' record " + progressChecker.getCount() + ".");
            }
            Row newRow = sheet.createRow(rowIdx++);
            SheetProcessorUtility.setRowData(newRow, 0, SheetProcessorUtility.getStringValue(zoneData.zoneName, ""));
            SheetProcessorUtility.setRowData(newRow, 1,
                    SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
            SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
            SheetProcessorUtility.setRowData(newRow, 3,
                    SheetProcessorUtility.getStringValue(zoneData.zoneTypeName, ""));
            SheetProcessorUtility.setRowData(newRow, 4, getRoomList(zoneData.roomData));
            SheetProcessorUtility.setRowData(newRow, 8,
                    SheetProcessorUtility.getStringValue(zoneData.zoneDescription, ""));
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
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 4, 4,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 5, 7,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 8, 8,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
    }

    protected Object getRoomList(List<RoomCOBieExportData> roomData) {
        List<String> roomNames = new ArrayList<>();
        roomData.forEach((room) -> {
            roomNames.add(room.spaceIdentifier);
        });
        return String.join(";", roomNames);
    }
}
