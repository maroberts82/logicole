package logicole.servers.spacemanagement.business.cobie;

import logicole.common.datamodels.asset.management.EEnvironmentalHazard;
import logicole.common.datamodels.asset.management.Specification;
import logicole.common.datamodels.product.Capacity;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.RoomAttribute;
import logicole.common.datamodels.space.RoomDataDrop;
import logicole.common.datamodels.space.RoomHazard;
import logicole.common.datamodels.space.RoomPhone;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportDetails;
import logicole.common.datamodels.space.cobie.export.SpaceCOBieExportData;
import logicole.common.datamodels.space.cobie.staging.COBieAttributeImport;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.common.general.util.ListUtil;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.dao.cobie.COBieAttributeImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class COBieAttributeSheetProcessor implements ICOBieSheetProcessor {

    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String SHEET_NAME_COLUMN = "SheetName";
    public static final String ROW_NAME_COLUMN = "RowName";
    public static final String VALUE_COLUMN = "Value";
    public static final String UNIT_COLUMN = "Unit";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String LOGICOLE_ATTRIBUTE_TYPE_COLUMN = "LogiColeAttributeType";
    public static final String LOGICOLE_ATTRIBUTE_TYPE_ALT_COLUMN = "DMLSSAttributeType";

    public static final String SPACE = "SPACE";
    public static final String COMPONENT = "COMPONENT";
    public static final String SPACE_RECORDS = " space records.";
    public static final String ASSET_RECORDS = " asset records.";
    public static final String PROCESSING = "   Processing ";
    public static final String PROCESSING_SHEET = "   Processing sheet '";
    public static final String RECORD = "' record ";

    @Inject
    private COBieAttributeImportDao cobieAttributeImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;
    @Inject
    private COBieExportManager cobieExportManager;

    @Override
    public String getSheetName() {
        return "Attribute";
    }

    @Override
    public Integer getSheetIndex() {
        return 14;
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
        COBieAttributeImport cai = new COBieAttributeImport();
        cai.cobieFileImportId = cobieFileImportId;
        cai.selectIndicator = false;
        cai.statusCode = COBieStatusCode.NOT_PROCESSED;

        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case NAME_COLUMN:
                    cai.attributeName = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    cai.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    cai.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case CATEGORY_COLUMN:
                    break;
                case SHEET_NAME_COLUMN:
                    cai.cobieWorksheetName = SheetProcessorUtility.getStringValue(val);
                    break;
                case ROW_NAME_COLUMN:
                    cai.cobieWorksheetRowNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case VALUE_COLUMN:
                    cai.attributeValue = SheetProcessorUtility.getStringValue(val);
                    break;
                case UNIT_COLUMN:
                    cai.attributeUnitCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SYSTEM_COLUMN:
                    cai.externalSystemName = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_OBJECT_COLUMN:
                    cai.externalObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_IDENTIFIER_COLUMN:
                    cai.externalObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case DESCRIPTION_COLUMN:
                    cai.attributeDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                case LOGICOLE_ATTRIBUTE_TYPE_COLUMN:
                case LOGICOLE_ATTRIBUTE_TYPE_ALT_COLUMN:
                    cai.attributeCategoryName = SheetProcessorUtility.getStringValue(val);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Attribute' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieAttributeImportDao.insert(cai);
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                SHEET_NAME_COLUMN, ROW_NAME_COLUMN, VALUE_COLUMN, UNIT_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN,
                EXT_IDENTIFIER_COLUMN, DESCRIPTION_COLUMN, LOGICOLE_ATTRIBUTE_TYPE_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute feature rows.");
        writeFeatureRows(cobieFileExportId, cobieExportManager, exportData, sheet);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute room hazard rows.");
        writeRoomHazardRows(cobieFileExportId, cobieExportManager, exportData, sheet);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute phone rows.");
        writePhoneRows(cobieFileExportId, cobieExportManager, exportData, sheet);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute data rows.");
        writeDataRows(cobieFileExportId, cobieExportManager, exportData, sheet);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute spec rows.");
        writeSpecRows(cobieFileExportId, cobieExportManager, exportData, sheet);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute capacity rows.");
        writeCapacityRows(cobieFileExportId, cobieExportManager, exportData, sheet);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute RPIE hazard rows.");
        writeRpieHazardRows(cobieFileExportId, cobieExportManager, exportData, sheet);
        cobieExportManager.addInformationMessage(cobieFileExportId, "   Processing Attribute space rows.");
        writeSpaceRows(cobieFileExportId, cobieExportManager, exportData, sheet);
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        int numRows = sheet.getLastRowNum();
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Attribute sheet column 1.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 0, 0,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Attribute sheet column 2.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 1, 1,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Attribute sheet columns 3 and 4.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 2, 2,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED_DATE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 3,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Attribute sheet columns 5 and 6.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 4, 5,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Attribute sheet columns 7 and 8.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 6, 7,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Attribute sheet columns 9 through 11.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 8, 10,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Attribute sheet column 12.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 11, 11,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Attribute sheet column 13.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 12, 12,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
    }

    protected void writeFeatureRows(String cobieFileExportId, COBieExportManager cobieExportManager,
            COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.spaceDataList.size() + SPACE_RECORDS);
        ProgressChecker progressChecker = new ProgressChecker();
        for (SpaceCOBieExportData spaceCOBieExportData : exportData.spaceDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            if (ListUtil.isEmpty(spaceCOBieExportData.attributes)) {
                continue;
            }
            for (RoomAttribute roomAttribute : spaceCOBieExportData.attributes) {
                Row newRow = sheet.createRow(lastRow++);
                SheetProcessorUtility.setRowData(newRow, 0, "ROOM FEATURE " + groupIndex++);
                SheetProcessorUtility.setRowData(newRow, 1,
                        SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
                SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
                SheetProcessorUtility.setRowData(newRow, 4, SPACE);
                SheetProcessorUtility.setRowData(newRow, 5,
                        SheetProcessorUtility.getStringValue(spaceCOBieExportData.spaceName, ""));
                if (roomAttribute.attributeTypeRef != null) {
                    SheetProcessorUtility.setRowData(newRow, 6,
                            SheetProcessorUtility.getStringValue(roomAttribute.attributeTypeRef.name, ""));
                }
                SheetProcessorUtility.setRowData(newRow, 7,
                        SheetProcessorUtility.getStringValue(roomAttribute.value, ""));
                SheetProcessorUtility.setRowData(newRow, 11,
                        SheetProcessorUtility.getStringValue(roomAttribute.attributeTypeRef.type, ""));
                SheetProcessorUtility.setRowData(newRow, 12, "FEATURE");
            }
        }
    }

    protected void writeRoomHazardRows(String cobieFileExportId, COBieExportManager cobieExportManager,
            COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.spaceDataList.size() + SPACE_RECORDS);
        ProgressChecker progressChecker = new ProgressChecker();
        for (SpaceCOBieExportData spaceCOBieExportData : exportData.spaceDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            if (ListUtil.isEmpty(spaceCOBieExportData.hazards)) {
                continue;
            }
            for (RoomHazard roomHazard : spaceCOBieExportData.hazards) {
                Row newRow = sheet.createRow(lastRow++);
                SheetProcessorUtility.setRowData(newRow, 0, "ROOM HAZARD " + groupIndex++);
                SheetProcessorUtility.setRowData(newRow, 1,
                        SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
                SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
                SheetProcessorUtility.setRowData(newRow, 4, SPACE);
                SheetProcessorUtility.setRowData(newRow, 5,
                        SheetProcessorUtility.getStringValue(spaceCOBieExportData.spaceName, ""));
                SheetProcessorUtility.setRowData(newRow, 6,
                        SheetProcessorUtility.getStringValue(roomHazard.hazardTypeRef.name, ""));
                SheetProcessorUtility.setRowData(newRow, 7, "n/a");
                SheetProcessorUtility.setRowData(newRow, 12, "HAZARD");
            }
        }
    }

    protected void writePhoneRows(String cobieFileExportId, COBieExportManager cobieExportManager,
            COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.spaceDataList.size() + SPACE_RECORDS);
        ProgressChecker progressChecker = new ProgressChecker();
        for (SpaceCOBieExportData spaceCOBieExportData : exportData.spaceDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            if (ListUtil.isEmpty(spaceCOBieExportData.phones)) {
                continue;
            }
            for (RoomPhone roomPhone : spaceCOBieExportData.phones) {
                Row newRow = sheet.createRow(lastRow++);
                SheetProcessorUtility.setRowData(newRow, 0, "ROOM PHONE " + groupIndex++);
                SheetProcessorUtility.setRowData(newRow, 1,
                        SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
                SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
                SheetProcessorUtility.setRowData(newRow, 4, SPACE);
                SheetProcessorUtility.setRowData(newRow, 5,
                        SheetProcessorUtility.getStringValue(spaceCOBieExportData.spaceName, ""));
                SheetProcessorUtility.setRowData(newRow, 6,
                        SheetProcessorUtility.getStringValue(roomPhone.phoneExtension, ""));
                if (roomPhone.phoneClass != null) {
                    SheetProcessorUtility.setRowData(newRow, 7,
                            SheetProcessorUtility.getStringValue(roomPhone.phoneClass.getJsonValue(), ""));
                }
                SheetProcessorUtility.setRowData(newRow, 11,
                        SheetProcessorUtility.getStringValue(roomPhone.jackId, ""));
                SheetProcessorUtility.setRowData(newRow, 12, "PHONE");
            }
        }
    }

    protected void writeDataRows(String cobieFileExportId, COBieExportManager cobieExportManager,
            COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.spaceDataList.size() + SPACE_RECORDS);
        ProgressChecker progressChecker = new ProgressChecker();
        for (SpaceCOBieExportData spaceCOBieExportData : exportData.spaceDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            if (ListUtil.isEmpty(spaceCOBieExportData.dataDrops)) {
                continue;
            }
            for (RoomDataDrop roomDataDrop : spaceCOBieExportData.dataDrops) {
                Row newRow = sheet.createRow(lastRow++);
                SheetProcessorUtility.setRowData(newRow, 0, "ROOM DATA ID " + groupIndex++);
                SheetProcessorUtility.setRowData(newRow, 1,
                        SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
                SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
                SheetProcessorUtility.setRowData(newRow, 4, SPACE);
                SheetProcessorUtility.setRowData(newRow, 5,
                        SheetProcessorUtility.getStringValue(spaceCOBieExportData.spaceName, ""));
                SheetProcessorUtility.setRowData(newRow, 6,
                        SheetProcessorUtility.getStringValue(roomDataDrop.dataDropId, ""));
                SheetProcessorUtility.setRowData(newRow, 7, "n/a");
                SheetProcessorUtility.setRowData(newRow, 12, "DATA");
            }
        }
    }

    protected void writeSpecRows(String cobieFileExportId, COBieExportManager cobieExportManager,
            COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        ProgressChecker progressChecker = new ProgressChecker();
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.assetData.assetList.size() + ASSET_RECORDS);
        for (AssetCOBieExportDetails assetCOBieExportDetails : exportData.assetData.assetList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            if ((assetCOBieExportDetails.features == null)
                    || (ListUtil.isEmpty(assetCOBieExportDetails.features.specifications))) {
                continue;
            }
            for (Specification specification : assetCOBieExportDetails.features.specifications) {
                Row newRow = sheet.createRow(lastRow++);
                SheetProcessorUtility.setRowData(newRow, 0, "RPIE Specification " + groupIndex++);
                SheetProcessorUtility.setRowData(newRow, 1,
                        SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
                SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
                SheetProcessorUtility.setRowData(newRow, 4, COMPONENT);
                SheetProcessorUtility.setRowData(newRow, 5,
                        SheetProcessorUtility.getStringValue(assetCOBieExportDetails.assetIdentifier, ""));
                SheetProcessorUtility.setRowData(newRow, 6,
                        SheetProcessorUtility.getStringValue(specification.specificationValue, ""));
                SheetProcessorUtility.setRowData(newRow, 7,
                        SheetProcessorUtility.getStringValue(specification.specificationUnit, ""));
                SheetProcessorUtility.setRowData(newRow, 12, "SPEC");
            }
        }
    }

    protected void writeCapacityRows(String cobieFileExportId, COBieExportManager cobieExportManager,
            COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.assetData.assetList.size() + ASSET_RECORDS);
        ProgressChecker progressChecker = new ProgressChecker();
        for (AssetCOBieExportDetails assetCOBieExportDetails : exportData.assetData.assetList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            if ((assetCOBieExportDetails.features == null) || (ListUtil.isEmpty(assetCOBieExportDetails.features.capacity))) {
                continue;
            }
            for (Capacity capacity : assetCOBieExportDetails.features.capacity) {
                Row newRow = sheet.createRow(lastRow++);
                SheetProcessorUtility.setRowData(newRow, 0, "RPIE Capacity " + groupIndex++);
                SheetProcessorUtility.setRowData(newRow, 1,
                        SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
                SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
                SheetProcessorUtility.setRowData(newRow, 4, COMPONENT);
                SheetProcessorUtility.setRowData(newRow, 5,
                        SheetProcessorUtility.getStringValue(assetCOBieExportDetails.assetIdentifier, ""));
                SheetProcessorUtility.setRowData(newRow, 6,
                        SheetProcessorUtility.getStringValue(capacity.capacityValue, ""));
                SheetProcessorUtility.setRowData(newRow, 7,
                        SheetProcessorUtility.getStringValue(capacity.capacityUnit, ""));
                SheetProcessorUtility.setRowData(newRow, 12, "CAPACITY");
            }
        }
    }

    protected void writeRpieHazardRows(String cobieFileExportId, COBieExportManager cobieExportManager,
                                       COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.assetData.assetList.size() + ASSET_RECORDS);
        ProgressChecker progressChecker = new ProgressChecker();
        for (AssetCOBieExportDetails assetCOBieExportDetails : exportData.assetData.assetList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            if ((assetCOBieExportDetails.features == null) || (assetCOBieExportDetails.features.hazards == null)
                    || (assetCOBieExportDetails.features.hazards.isEmpty())) {
                continue;
            }
            for (EEnvironmentalHazard environmentalHazard : assetCOBieExportDetails.features.hazards) {
                Row newRow = sheet.createRow(lastRow++);
                SheetProcessorUtility.setRowData(newRow, 0, "RPIE Hazard " + groupIndex++);
                SheetProcessorUtility.setRowData(newRow, 1,
                        SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
                SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
                SheetProcessorUtility.setRowData(newRow, 4, COMPONENT);
                SheetProcessorUtility.setRowData(newRow, 5,
                        SheetProcessorUtility.getStringValue(assetCOBieExportDetails.assetIdentifier, ""));
                SheetProcessorUtility.setRowData(newRow, 6,
                        SheetProcessorUtility.getStringValue(environmentalHazard.toString(), ""));
                SheetProcessorUtility.setRowData(newRow, 7, "n/a");
                SheetProcessorUtility.setRowData(newRow, 12, "HAZARD");
            }
        }
    }

    protected void writeSpaceRows(String cobieFileExportId, COBieExportManager cobieExportManager,
            COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        int groupIndex = 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                PROCESSING + exportData.spaceDataList.size() + SPACE_RECORDS);
        ProgressChecker progressChecker = new ProgressChecker();
        for (SpaceCOBieExportData spaceCOBieExportData : exportData.spaceDataList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                        PROCESSING_SHEET + sheet.getSheetName() + RECORD + progressChecker.getCount() + ".");
            }
            Row newRow = sheet.createRow(lastRow++);
            SheetProcessorUtility.setRowData(newRow, 0, "DESIGN ROOM CODE " + groupIndex++);
            SheetProcessorUtility.setRowData(newRow, 1,
                    SheetProcessorUtility.getStringValue(exportData.exportedByEmail, ""));
            SheetProcessorUtility.setRowData(newRow, 2, SheetProcessorUtility.getDateValue(exportData.exportDate));
            SheetProcessorUtility.setRowData(newRow, 4, SPACE);
            SheetProcessorUtility.setRowData(newRow, 5,
                    SheetProcessorUtility.getStringValue(spaceCOBieExportData.spaceName, ""));
            SheetProcessorUtility.setRowData(newRow, 6,
                    SheetProcessorUtility.getStringValue(spaceCOBieExportData.designCode, ""));
            SheetProcessorUtility.setRowData(newRow, 11,
                    SheetProcessorUtility.getStringValue(spaceCOBieExportData.designCodeDescription, ""));
            SheetProcessorUtility.setRowData(newRow, 12, SPACE);
        }
    }
}
