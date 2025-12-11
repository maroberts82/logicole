package logicole.servers.spacemanagement.business.cobie;

import java.util.HashMap;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieSpaceImport;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieSpaceImportDao;

@ApplicationScoped
public class COBieSpaceSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String FLOOR_NAME_COLUMN = "FloorName";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String SPACE_TAG_COLUMN = "SpaceTag";
    public static final String SPACE_TAG_ALT_COLUMN = "RoomTag";
    public static final String USABLE_HEIGHT_COLUMN = "UsableHeight";
    public static final String GROSS_AREA_COLUMN = "GrossArea";
    public static final String NET_AREA_COLUMN = "NetArea";
    public static final String PERIMETER_COLUMN = "Perimeter";
    public static final String SPACE_NAME_COLUMN = "SpaceName";
    public static final String SPACE_NAME_ALT_COLUMN = "RoomName";
    public static final String SPACE_NAME_ALT2_COLUMN = "Room Name";
    public static final String DEPARTMENT_NAME_COLUMN = "DepartmentName";
    public static final String DEPARTMENT_NAME_ALT_COLUMN = "Department Name";
    public static final String SERVICE_NAME_COLUMN = "ServiceName";
    public static final String SERVICE_NAME_ALT_COLUMN = "Service Name";
    public static final String MEPRS_CODE_COLUMN = "MEPRSCode";
    public static final String MEPRS_CODE_ALT_COLUMN = "MEPRS Code";
    public static final String SPACE_CODE_COLUMN = "SpaceCode";
    public static final String SPACE_CODE_ALT_COLUMN = "RoomCode";
    public static final String SPACE_CODE_ALT2_COLUMN = "Room Code";

    @Inject
    private COBieSpaceImportDao cobieSpaceImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;
    @Inject
    private COBieExportManager coBieExportManager;

    @Override
    public String getSheetName() {
        return "Space";
    }

    @Override
    public Integer getSheetIndex() {
        return 5;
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
        COBieSpaceImport csi = new COBieSpaceImport();
        csi.cobieFileImportId = cobieFileImportId;
        csi.selectIndicator = false;
        csi.statusCode = COBieStatusCode.NOT_PROCESSED;
        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case NAME_COLUMN:
                    csi.localRoomNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    csi.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    csi.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case CATEGORY_COLUMN:
                    csi.cobieSpaceCategoryNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case FLOOR_NAME_COLUMN:
                    csi.roomFloorNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case DESCRIPTION_COLUMN:
                    csi.roomDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SYSTEM_COLUMN:
                    csi.externalSystemName = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_OBJECT_COLUMN:
                    csi.externalObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_IDENTIFIER_COLUMN:
                    csi.externalObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case SPACE_TAG_COLUMN:
                case SPACE_TAG_ALT_COLUMN:
                    csi.signageName = SheetProcessorUtility.getStringValue(val);
                    break;
                case USABLE_HEIGHT_COLUMN:
                    csi.usableHeight = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case GROSS_AREA_COLUMN:
                    csi.grossArea = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case NET_AREA_COLUMN:
                    csi.roomSize = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case PERIMETER_COLUMN:
                    csi.roomPerimeter = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case SPACE_NAME_COLUMN:
                case SPACE_NAME_ALT_COLUMN:
                case SPACE_NAME_ALT2_COLUMN:
                    csi.architectRoomName = SheetProcessorUtility.getStringValue(val);
                    break;
                case DEPARTMENT_NAME_COLUMN:
                case DEPARTMENT_NAME_ALT_COLUMN:
                    csi.departmentName = SheetProcessorUtility.getStringValue(val);
                    break;
                case SERVICE_NAME_COLUMN:
                case SERVICE_NAME_ALT_COLUMN:
                    csi.serviceName = SheetProcessorUtility.getStringValue(val);
                    break;
                case MEPRS_CODE_COLUMN:
                case MEPRS_CODE_ALT_COLUMN:
                    csi.meprsCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case SPACE_CODE_COLUMN:
                case SPACE_CODE_ALT_COLUMN:
                case SPACE_CODE_ALT2_COLUMN:
                    csi.roomCode = SheetProcessorUtility.getStringValue(val);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Space' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieSpaceImportDao.insert(csi);
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                FLOOR_NAME_COLUMN, DESCRIPTION_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN,
                SPACE_TAG_COLUMN, USABLE_HEIGHT_COLUMN, GROSS_AREA_COLUMN, NET_AREA_COLUMN, PERIMETER_COLUMN,
                SPACE_NAME_COLUMN, DEPARTMENT_NAME_COLUMN, SERVICE_NAME_COLUMN, MEPRS_CODE_COLUMN, SPACE_CODE_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        int rowIdx = sheet.getLastRowNum() + 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                "   Processing " + exportData.spaceDataList.size() + " space records.");
        ProgressChecker progressChecker = new ProgressChecker();
        if ((exportData.spaceDataList == null) || (exportData.spaceDataList.isEmpty())) {
            SheetProcessorUtility.createNewRow(sheet);
            return;
        }
        for (SpaceCOBieExportData spaceData : exportData.spaceDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Processing sheet '"
                        + sheet.getSheetName() + "' record " + progressChecker.getCount() + ".");
            }
            Row newRow = sheet.createRow(rowIdx++);
            SheetProcessorUtility.setRowData(newRow, 0, spaceData.spaceName);
            SheetProcessorUtility.setRowData(newRow, 1, exportData.exportedByEmail);
            SheetProcessorUtility.setRowData(newRow, 2, exportData.exportDate);
            SheetProcessorUtility.setRowData(newRow, 4, spaceData.floorName);
            SheetProcessorUtility.setRowData(newRow, 12, spaceData.spaceSize);
            SheetProcessorUtility.setRowData(newRow, 13, spaceData.spacePerimeter);
            SheetProcessorUtility.setRowData(newRow, 14, spaceData.currentSpaceTypeName);
            SheetProcessorUtility.setRowData(newRow, 15, spaceData.departmentName);
            SheetProcessorUtility.setRowData(newRow, 16, spaceData.serviceName);
            SheetProcessorUtility.setRowData(newRow, 17, spaceData.meprsCode);
            SheetProcessorUtility.setRowData(newRow, 18, spaceData.roomCode);
        }
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        int numRows = sheet.getLastRowNum();
        coBieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Space sheet column 1.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 0, 0,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        coBieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Space sheet column 2.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 1, 1,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        coBieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Space sheet columns 3 and 4.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 2, 2,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED_DATE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 3,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        coBieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Space sheet column 5.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 4, 4,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        coBieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Space sheet column 6.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 5, 5,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        coBieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Space sheet columns 7 through 9.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 6, 8,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        coBieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Space sheet columns 10 through 12.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 9, 12,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
        coBieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Space sheet columns 14 through 19.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 13, 18,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.DMLSS_DATA));

        coBieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying borders to Space sheet.");
    }
}
