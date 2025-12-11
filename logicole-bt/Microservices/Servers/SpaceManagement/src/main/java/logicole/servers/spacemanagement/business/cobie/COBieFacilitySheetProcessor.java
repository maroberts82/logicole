package logicole.servers.spacemanagement.business.cobie;

import java.util.HashMap;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieFacilityImport;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.dao.cobie.COBieFacilityImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;

@ApplicationScoped
public class COBieFacilitySheetProcessor implements ICOBieSheetProcessor {
    public static final String NAME_COLUMN = "Name";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String PROJECT_NAME_COLUMN = "ProjectName";
    public static final String SITE_NAME_COLUMN = "SiteName";
    public static final String LINEAR_UNITS_COLUMN = "LinearUnits";
    public static final String AREA_UNITS_COLUMN = "AreaUnits";
    public static final String VOLUME_UNITS_COLUMN = "VolumeUnits";
    public static final String CURRENCY_UNITS_COLUMN = "CurrencyUnits";
    public static final String AREA_MEASUREMENT_COLUMN = "AreaMeasurement";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String EXT_SITE_OBJECT_COLUMN = "ExtSiteObject";
    public static final String EXT_SITE_IDENTIFIER_COLUMN = "ExtSiteIdentifier";
    public static final String EXT_FACILITY_OBJECT_COLUMN = "ExtFacilityObject";
    public static final String EXT_FACILITY_IDENTIFIER_COLUMN = "ExtFacilityIdentifier";
    public static final String DESCRIPTION_COLUMN = "Description";
    public static final String PROJECT_DESCRIPTION_COLUMN = "ProjectDescription";
    public static final String SITE_DESCRIPTION_COLUMN = "SiteDescription";
    public static final String PHASE_COLUMN = "Phase";

    @Inject
    private COBieFacilityImportDao cobieFacilityImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;

    @Override
    public String getSheetName() {
        return "Facility";
    }

    @Override
    public Integer getSheetIndex() {
        return 3;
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
        COBieFacilityImport cfi = new COBieFacilityImport();
        cfi.cobieFileImportId = cobieFileImportId;
        cfi.selectIndicator = false;
        cfi.statusCode = COBieStatusCode.NOT_PROCESSED;
        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case NAME_COLUMN:
                    cfi.facilityNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    cfi.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    cfi.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case CATEGORY_COLUMN:
                    cfi.facilityType = SheetProcessorUtility.getStringValue(val);
                    break;
                case PROJECT_NAME_COLUMN:
                    cfi.installationName = SheetProcessorUtility.getStringValue(val);
                    break;
                case SITE_NAME_COLUMN:
                    cfi.siteName = SheetProcessorUtility.getStringValue(val);
                    break;
                case LINEAR_UNITS_COLUMN:
                    cfi.linearUnitCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case AREA_UNITS_COLUMN:
                    cfi.facilityUnitOfMeasure = SheetProcessorUtility.getStringValue(val);
                    break;
                case VOLUME_UNITS_COLUMN:
                    cfi.volumeUnitCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case CURRENCY_UNITS_COLUMN:
                    cfi.currencyUnitCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case AREA_MEASUREMENT_COLUMN:
                    cfi.grossArea = SheetProcessorUtility.getDoubleValue(val);
                    break;
                case EXT_SYSTEM_COLUMN:
                    cfi.externalSystemName = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_OBJECT_COLUMN:
                    cfi.externalInstallationObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_IDENTIFIER_COLUMN:
                    cfi.externalInstallationObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SITE_OBJECT_COLUMN:
                    cfi.externalSiteObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_SITE_IDENTIFIER_COLUMN:
                    cfi.externalSiteObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_FACILITY_OBJECT_COLUMN:
                    cfi.externalFacilityObjectTypeCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case EXT_FACILITY_IDENTIFIER_COLUMN:
                    cfi.externalFacilityObjectId = SheetProcessorUtility.getStringValue(val);
                    break;
                case DESCRIPTION_COLUMN:
                    cfi.facilityName = SheetProcessorUtility.getStringValue(val);
                    break;
                case PROJECT_DESCRIPTION_COLUMN:
                    cfi.installationDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                case SITE_DESCRIPTION_COLUMN:
                    cfi.siteDescription = SheetProcessorUtility.getStringValue(val);
                    break;
                case PHASE_COLUMN:
                    cfi.phaseCode = SheetProcessorUtility.getStringValue(val);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Facility' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieFacilityImportDao.insert(cfi);
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, NAME_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                PROJECT_NAME_COLUMN, SITE_NAME_COLUMN, LINEAR_UNITS_COLUMN, AREA_UNITS_COLUMN, VOLUME_UNITS_COLUMN,
                CURRENCY_UNITS_COLUMN, AREA_MEASUREMENT_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN,
                EXT_IDENTIFIER_COLUMN, EXT_SITE_OBJECT_COLUMN, EXT_SITE_IDENTIFIER_COLUMN, EXT_FACILITY_OBJECT_COLUMN,
                EXT_FACILITY_IDENTIFIER_COLUMN, DESCRIPTION_COLUMN, PROJECT_DESCRIPTION_COLUMN, SITE_DESCRIPTION_COLUMN,
                PHASE_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        int lastRow = sheet.getLastRowNum() + 1;
        Row newRow = sheet.createRow(lastRow);
        SheetProcessorUtility.setRowData(newRow, 0, exportData.facilityData.facilityNumber);
        SheetProcessorUtility.setRowData(newRow, 1, exportData.exportedByEmail);
        SheetProcessorUtility.setRowData(newRow, 2, exportData.exportDate);
        SheetProcessorUtility.setRowData(newRow, 3, exportData.facilityData.facilityTypeName);
        SheetProcessorUtility.setRowData(newRow, 4, exportData.facilityData.siteName);
        SheetProcessorUtility.setRowData(newRow, 5, exportData.facilityData.siteName);
        SheetProcessorUtility.setRowData(newRow, 7,
                SheetProcessorUtility.getStringValue(exportData.facilityData.areaUnitOfMeasure, ""));
        SheetProcessorUtility.setRowData(newRow, 10,
                SheetProcessorUtility.getDoubleValue(exportData.facilityData.areaMeasurement, 0.0));
        SheetProcessorUtility.setRowData(newRow, 18, exportData.facilityData.facilityName);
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
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 10,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 11, 17,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 18, 21,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
    }
}
