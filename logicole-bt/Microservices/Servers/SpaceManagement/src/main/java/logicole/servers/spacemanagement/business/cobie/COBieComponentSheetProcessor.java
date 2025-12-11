package logicole.servers.spacemanagement.business.cobie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportDetails;
import logicole.common.datamodels.space.cobie.staging.COBieComponentImport;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.servers.spacemanagement.dao.cobie.COBieComponentImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;

@ApplicationScoped
public class COBieComponentSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String TYPE_NAME_COLUMN = "TypeName";
    public static final String SPACE_COLUMN = "Space";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String SERIAL_NUMBER_COLUMN = "SerialNumber";
    public static final String INSTALLATION_DATE_COLUMN = "InstallationDate";
    public static final String WARRANTY_START_DATE_COLUMN = "WarrantyStartDate";
    public static final String TAG_NUMBER_COLUMN = "TagNumber";
    public static final String BAR_CODE_COLUMN = "BarCode";
    public static final String ASSET_IDENTIFIER_COLUMN = "AssetIdentifier";
    public static final String AQUISITION_COST_COLUMN = "AquisitionCost";
    public static final String RPSS_HIERARCHY_COLUMN = "RPSSHeirarchy";
    public static final String RPSS_HIERARCHY_ALT_COLUMN = "DMLSSHierarchy";

    @Inject
    private COBieComponentImportDao cobieComponentImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;
    @Inject
    private COBieExportManager cobieExportManager;

    @Override
    public String getSheetName() {
        return "Component";
    }

    @Override
    public Integer getSheetIndex() {
        return 8;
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
        COBieComponentImport cci = new COBieComponentImport();
        cci.cobieFileImportId = cobieFileImportId;
        cci.selectIndicator = false;
        cci.statusCode = COBieStatusCode.NOT_PROCESSED;
        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case NAME_COLUMN:
                    cci.rpieIndexNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    cci.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    cci.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case TYPE_NAME_COLUMN:
                    cci.cobieComponentTypeName = SheetProcessorUtility.getStringValue(val);
                    break;
                case SPACE_COLUMN:
                    cci.localRoomNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case DESCRIPTION_COLUMN:
                    cci.componentDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SYSTEM_COLUMN:
                    cci.externalSystemName = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_OBJECT_COLUMN:
                    cci.externalObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_IDENTIFIER_COLUMN:
                    cci.externalObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case SERIAL_NUMBER_COLUMN:
                    cci.manufacturerSerialNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case INSTALLATION_DATE_COLUMN:
                    cci.installationDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case WARRANTY_START_DATE_COLUMN:
                    cci.warrantyStartDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case TAG_NUMBER_COLUMN:
                    cci.catalogNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case BAR_CODE_COLUMN:
                    cci.barCodeNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case ASSET_IDENTIFIER_COLUMN:
                    cci.purchaseOrderNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case AQUISITION_COST_COLUMN:
                    cci.acquisitionCost = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case RPSS_HIERARCHY_COLUMN:
                case RPSS_HIERARCHY_ALT_COLUMN:
                    cci.fmSystemName = SheetProcessorUtility.getStringValue(val);
                    populateHierarchySubfields(cci.fmSystemName, cci);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Component' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieComponentImportDao.insert(cci);
    }

    protected void populateHierarchySubfields(String fmSystemName, COBieComponentImport cci) {
        if (!StringUtil.isBlankOrNull(fmSystemName)) {
            String[] parts = fmSystemName.split("\\|");
            if (parts.length > 0) {
                String[] codeDesc = getCodeAndDescription(parts[0].trim());
                cci.facilitySystemCode = codeDesc[0];
                cci.facilitySystemDescription = codeDesc[1];
            }
            if (parts.length > 1) {
                String[] codeDesc = getCodeAndDescription(parts[1].trim());
                cci.facilitySubsystemCode = codeDesc[0];
                cci.facilitySubsystemDescription = codeDesc[1];
            }
            if (parts.length > 2) {
                String[] codeDesc = getCodeAndDescription(parts[2].trim());
                cci.assemblyCategoryCode = codeDesc[0];
                cci.assemblyCategoryDescription = codeDesc[1];
            }
            if (parts.length > 3) {
                String[] codeDesc = getCodeAndDescription(parts[3].trim());
                cci.nomenclatureCode = codeDesc[0];
                cci.nomenclatureText = codeDesc[1];
            }
        }
    }

    protected String[] getCodeAndDescription(String str) {
        String[] codeAndDescription = new String[2];
        if (!StringUtil.isBlankOrNull(str)) {
            if (str.contains("-")) {
                String[] parts = str.split("-");
                codeAndDescription[0] = parts[0].trim();
                codeAndDescription[1] = parts[1].trim();
            } else {
                // This will parse hierarchy fields exported by DMLSS
                int index = str.indexOf(" ");
                if (index >= 0) {
                    codeAndDescription[0] = str.substring(0, index).trim();
                    codeAndDescription[1] = str.substring(index + 1).trim();
                }
            }
        }
        return codeAndDescription;
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, TYPE_NAME_COLUMN,
                SPACE_COLUMN, DESCRIPTION_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN,
                SERIAL_NUMBER_COLUMN, INSTALLATION_DATE_COLUMN, WARRANTY_START_DATE_COLUMN, TAG_NUMBER_COLUMN,
                BAR_CODE_COLUMN, ASSET_IDENTIFIER_COLUMN, AQUISITION_COST_COLUMN, RPSS_HIERARCHY_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                "   Processing " + exportData.assetData.assetList.size() + " asset Component records.");
        ProgressChecker progressChecker = new ProgressChecker();
        if ((exportData.assetData == null) || (exportData.assetData.assetList.isEmpty())) {
            SheetProcessorUtility.createNewRow(sheet);
            return;
        }
        for (AssetCOBieExportDetails assetDetails : exportData.assetData.assetList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Processing sheet '"
                        + sheet.getSheetName() + "' record " + progressChecker.getCount() + ".");
            }
            Row newRow = sheet.createRow(lastRow++);
            SheetProcessorUtility.setRowData(newRow, 0,
                    SheetProcessorUtility.getStringValue(assetDetails.assetIdentifier, ""));
            SheetProcessorUtility.setRowData(newRow, 1, exportData.exportedByEmail);
            SheetProcessorUtility.setRowData(newRow, 2, exportData.exportDate);
            SheetProcessorUtility.setRowData(newRow, 3,
                    SheetProcessorUtility.getStringValue(assetDetails.assetIdentifier, ""));
            SheetProcessorUtility.setRowData(newRow, 4, getRoomList(assetDetails.spaceRefList));
            SheetProcessorUtility.setRowData(newRow, 9,
                    SheetProcessorUtility.getStringValue(assetDetails.serialNumber, ""));
            SheetProcessorUtility.setRowData(newRow, 10, SheetProcessorUtility.getDateValue(assetDetails.installDate));
            SheetProcessorUtility.setRowData(newRow, 11,
                    SheetProcessorUtility.getStringValue(assetDetails.warrantyBeginDate, ""));
            SheetProcessorUtility.setRowData(newRow, 12,
                    SheetProcessorUtility.getStringValue(assetDetails.catalogNumber, ""));
            SheetProcessorUtility.setRowData(newRow, 13,
                    SheetProcessorUtility.getStringValue(assetDetails.barCode, ""));
            SheetProcessorUtility.setRowData(newRow, 14,
                    SheetProcessorUtility.getStringValue(assetDetails.purchaseOrderNumber, ""));
            SheetProcessorUtility.setRowData(newRow, 15,
                    SheetProcessorUtility.getDoubleValue(assetDetails.acquisitionCost));
            SheetProcessorUtility.setRowData(newRow, 16, getHierarchy(assetDetails));
        }
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        int numRows = sheet.getLastRowNum();
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Component sheet column 1.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 0, 0,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Component sheet column 2.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 1, 1,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Component sheet column 3.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 2, 2,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED_DATE));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Component sheet columns 4 and 5.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 4,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Component sheet column 6.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 5, 5,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Component sheet columns 7 through 9.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 6, 8,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Component sheet columns 10 through 15.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 9, 9,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 10, 10,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED_DATE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 11, 14,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Component sheet columns 16 and 17.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 15, 16,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.DMLSS_DATA));

        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying borders to Component sheet.");
    }

    protected String getRoomList(List<SpaceRef> roomData) {
        List<String> roomNames = new ArrayList<>();
        roomData.forEach(room -> roomNames.add(room.identifier));
        return String.join(" | ", roomNames);
    }

    protected String getHierarchy(AssetCOBieExportDetails assetData) {
        return SheetProcessorUtility.formatHierarchyString(assetData);
    }
}
