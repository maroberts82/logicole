package logicole.servers.spacemanagement.business.cobie;

import java.util.HashMap;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import logicole.common.datamodels.asset.management.ECalendarType;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.export.AssetCOBieExportDetails;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.common.datamodels.space.cobie.staging.COBieTypeImport;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieTypeImportDao;

@ApplicationScoped
public class COBieTypeSheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String ASSET_TYPE_COLUMN = "AssetType";
    public static final String MANUFACTURER_COLUMN = "Manufacturer";
    public static final String MODEL_NUMBER_COLUMN = "ModelNumber";
    public static final String WARRANTY_GUARANTOR_PARTS_COLUMN = "WarrantyGuarantorParts";
    public static final String WARRANTY_DURATION_PARTS_COLUMN = "WarrantyDurationParts";
    public static final String WARRANTY_GUARANTOR_LABOR_COLUMN = "WarrantyGuarantorLabor";
    public static final String WARRANTY_DURATION_LABOR_COLUMN = "WarrantyDurationLabor";
    public static final String WARRANTY_DURATION_UNIT_COLUMN = "WarrantyDurationUnit";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String REPLACEMENT_COST_COLUMN = "ReplacementCost";
    public static final String EXPECTED_LIFE_COLUMN = "ExpectedLife";
    public static final String DURATION_UNIT_COLUMN = "DurationUnit";
    public static final String WARRANTY_DESCRIPTION_COLUMN = "WarrantyDescription";

    @Inject
    private COBieTypeImportDao cobieTypeImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;
    @Inject
    private COBieExportManager cobieExportManager;

    @Override
    public String getSheetName() {
        return "Type";
    }

    @Override
    public Integer getSheetIndex() {
        return 7;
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
        COBieTypeImport cti = new COBieTypeImport();
        cti.cobieFileImportId = cobieFileImportId;
        cti.selectIndicator = false;
        cti.statusCode = COBieStatusCode.NOT_PROCESSED;
        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case NAME_COLUMN:
                    cti.rpieIndexNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    cti.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    cti.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case CATEGORY_COLUMN:
                    cti.cobieCategoryNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case DESCRIPTION_COLUMN:
                    cti.rpieDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                case ASSET_TYPE_COLUMN:
                    cti.assetTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case MANUFACTURER_COLUMN:
                    cti.manufacturerName = SheetProcessorUtility.getStringValue(val);
                    break;
                case MODEL_NUMBER_COLUMN:
                    cti.modelNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case WARRANTY_GUARANTOR_PARTS_COLUMN:
                    cti.partsWarrantyVendorName = SheetProcessorUtility.getStringValue(val);
                    break;
                case WARRANTY_DURATION_PARTS_COLUMN:
                    cti.partsWarrantyDuration = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case WARRANTY_GUARANTOR_LABOR_COLUMN:
                    cti.laborWarrantyVendorName = SheetProcessorUtility.getStringValue(val);
                    break;
                case WARRANTY_DURATION_LABOR_COLUMN:
                    cti.laborWarrantyDuration = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case WARRANTY_DURATION_UNIT_COLUMN:
                    cti.warrantyDurationUnit = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SYSTEM_COLUMN:
                    cti.externalSystemName = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_OBJECT_COLUMN:
                    cti.externalObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_IDENTIFIER_COLUMN:
                    cti.externalObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case REPLACEMENT_COST_COLUMN:
                    cti.rpieReplacementCost = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case EXPECTED_LIFE_COLUMN:
                    cti.rpieLifeExpectancy = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case DURATION_UNIT_COLUMN:
                    cti.durationUnitCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case WARRANTY_DESCRIPTION_COLUMN:
                    cti.warrantyDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Type' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieTypeImportDao.insert(cti);
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                DESCRIPTION_COLUMN, ASSET_TYPE_COLUMN, MANUFACTURER_COLUMN, MODEL_NUMBER_COLUMN,
                WARRANTY_GUARANTOR_PARTS_COLUMN, WARRANTY_DURATION_PARTS_COLUMN, WARRANTY_GUARANTOR_LABOR_COLUMN,
                WARRANTY_DURATION_LABOR_COLUMN, WARRANTY_DURATION_UNIT_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN,
                EXT_IDENTIFIER_COLUMN, REPLACEMENT_COST_COLUMN, EXPECTED_LIFE_COLUMN, DURATION_UNIT_COLUMN,
                WARRANTY_DESCRIPTION_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                "   Processing " + exportData.assetData.assetList.size() + " asset records.");
        ProgressChecker progressChecker = new ProgressChecker();
        if ((exportData.assetData == null) || (exportData.assetData.assetList.isEmpty())) {
            SheetProcessorUtility.createNewRow(sheet);
            return;
        }
        for (AssetCOBieExportDetails assetData : exportData.assetData.assetList) {
            if (progressChecker.needToReportProgress()) {
                cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Processing sheet '"
                        + sheet.getSheetName() + "' record " + progressChecker.getCount() + ".");
            }
            Row newRow = sheet.createRow(lastRow++);
            SheetProcessorUtility.setRowData(newRow, 0,
                    SheetProcessorUtility.getStringValue(assetData.assetIdentifier, ""));
            SheetProcessorUtility.setRowData(newRow, 1, exportData.exportedByEmail);
            SheetProcessorUtility.setRowData(newRow, 2, exportData.exportDate);
            SheetProcessorUtility.setRowData(newRow, 6,
                    SheetProcessorUtility.getStringValue(assetData.manufacturerName, ""));
            SheetProcessorUtility.setRowData(newRow, 7,
                    SheetProcessorUtility.getStringValue(assetData.modelNumber, ""));
            SheetProcessorUtility.setRowData(newRow, 8,
                    SheetProcessorUtility.getStringValue(assetData.warrantyVendor, ""));
            SheetProcessorUtility.setRowData(newRow, 9,
                    SheetProcessorUtility.getIntegerValue(assetData.warrantyPartsDuration));
            SheetProcessorUtility.setRowData(newRow, 10,
                    SheetProcessorUtility.getStringValue(assetData.warrantyVendor, ""));
            SheetProcessorUtility.setRowData(newRow, 11,
                    SheetProcessorUtility.getIntegerValue(assetData.warrantyLaborDuration));
            if (assetData.warrantyLaborCalendarType != null) {
                SheetProcessorUtility.setRowData(newRow, 12,
                        SheetProcessorUtility.getStringValue(assetData.warrantyLaborCalendarType.displayText, ""));
            }
            SheetProcessorUtility.setRowData(newRow, 16,
                    SheetProcessorUtility.getDoubleValue(assetData.acquisitionCost));
            SheetProcessorUtility.setRowData(newRow, 17,
                    SheetProcessorUtility.getIntegerValue(assetData.lifeExpectancyInYears));
            SheetProcessorUtility.setRowData(newRow, 18, ECalendarType.YEARS.displayText);
        }
    }

    @Override
    public void applyStyles(String cobieFileExportId, Sheet sheet, COBieCellStyleLookup cellStyleLookup) {
        int numRows = sheet.getLastRowNum();
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Type sheet column 1.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 0, 0,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Type sheet column 2.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 1, 1,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Type sheet columns 3 through 6.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 2, 2,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED_DATE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 5,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Type sheet column 7.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 6, 6,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Type sheet column 8.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 7, 7,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Type sheet column 9.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 8, 8,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Type sheet column 10.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 9, 9,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying styles to Type sheet column 11.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 10, 10,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.FOREIGN_KEY));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Type sheet columns 12 and 13.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 11, 12,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Type sheet columns 14 through 16.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 13, 15,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        cobieExportManager.addDiagnosticMessage(cobieFileExportId,
                "   Applying styles to Type sheet columns 17 through 20.");
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 16, 19,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));

        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Applying borders to Type sheet.");
    }
}
