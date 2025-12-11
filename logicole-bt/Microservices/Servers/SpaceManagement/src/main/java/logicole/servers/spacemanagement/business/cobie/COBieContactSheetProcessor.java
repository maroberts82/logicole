package logicole.servers.spacemanagement.business.cobie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.EBusinessContactType;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.cobie.staging.COBieContactImport;
import logicole.common.datamodels.space.cobie.staging.COBieFileExportData;
import logicole.common.datamodels.space.cobie.staging.COBieStatusCode;
import logicole.common.datamodels.user.EPhoneNumberType;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.general.util.ListUtil;
import logicole.servers.spacemanagement.business.COBieExportManager;
import logicole.servers.spacemanagement.dao.cobie.COBieContactImportDao;
import logicole.servers.spacemanagement.dao.cobie.COBieFileImportDao;

@ApplicationScoped
public class COBieContactSheetProcessor implements ICOBieSheetProcessor {
    public static final String EMAIL_COLUMN = "Email";
    public static final String CREATED_BY_COLUMN = "CreatedBy";
    public static final String CREATED_ON_COLUMN = "CreatedOn";
    public static final String CATEGORY_COLUMN = "Category";
    public static final String COMPANY_COLUMN = "Company";
    public static final String PHONE_COLUMN = "Phone";
    public static final String EXT_SYSTEM_COLUMN = "ExtSystem";
    public static final String EXT_OBJECT_COLUMN = "ExtObject";
    public static final String EXT_IDENTIFIER_COLUMN = "ExtIdentifier";
    public static final String DEPARTMENT_COLUMN = "Department";
    public static final String ORGANIZATION_CODE_COLUMN = "OrganizationCode";
    public static final String GIVEN_NAME_COLUMN = "GivenName";
    public static final String FAMILY_NAME_COLUMN = "FamilyName";
    public static final String STREET_COLUMN = "Street";
    public static final String POSTAL_BOX_COLUMN = "PostalBox";
    public static final String TOWN_COLUMN = "Town";
    public static final String STATE_REGION_COLUMN = "StateRegion";
    public static final String POSTAL_CODE_COLUMN = "PostalCode";
    public static final String COUNTRY_COLUMN = "Country";
    public static final String FAX_NUMBER_COLUMN = "FaxNumber";
    public static final String DOD_UNIT_CODE_COLUMN = "DODUnitcode";
    public static final String DOD_UNIT_CODE_ALT_COLUMN = "DOD Unit Code";
    public static final String DMIS_CODE_COLUMN = "DMISCode";
    public static final String DMIS_CODE_ALT_COLUMN = "DMIS Code";
    public static final String LOGICOLE_BUSINESS_TYPE_COLUMN = "LogiColeBusinessType";
    public static final String LOGICOLE_BUSINESS_TYPE_ALT_COLUMN = "Organization Type";
    public static final String LOGICOLE_BUSINESS_TYPE_ALT2_COLUMN = "DMLSSOrganizationType";

    @Inject
    private COBieContactImportDao cobieContactImportDao;
    @Inject
    private COBieFileImportDao cobieFileImportDao;

    @Override
    public String getSheetName() {
        return "Contact";
    }

    @Override
    public Integer getSheetIndex() {
        return 2;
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
        COBieContactImport cci = new COBieContactImport();
        cci.cobieFileImportId = cobieFileImportId;
        cci.selectIndicator = false;
        cci.statusCode = COBieStatusCode.NOT_PROCESSED;
        for (Map.Entry<String, Object> keyValuePair : columns.entrySet()) {
            Object val = keyValuePair.getValue();
            switch (keyValuePair.getKey()) {
                case EMAIL_COLUMN:
                    cci.orgEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_BY_COLUMN:
                    cci.createUserEmail = SheetProcessorUtility.getStringValue(val);
                    break;
                case CREATED_ON_COLUMN:
                    cci.createdDate = SheetProcessorUtility.getDateValue(val);
                    break;
                case CATEGORY_COLUMN:
                    cci.cobieCategoryRole = SheetProcessorUtility.getStringValue(val);
                    break;
                case COMPANY_COLUMN:
                    cci.organizationName = SheetProcessorUtility.getStringValue(val);
                    break;
                case PHONE_COLUMN:
                    cci.phoneNumber = SheetProcessorUtility.getStringValue(val);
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
                case DEPARTMENT_COLUMN:
                    cci.division = SheetProcessorUtility.getStringValue(val);
                    break;
                case ORGANIZATION_CODE_COLUMN:
                    cci.organizationCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case GIVEN_NAME_COLUMN:
                    cci.pocFirstName = SheetProcessorUtility.getStringValue(val);
                    break;
                case FAMILY_NAME_COLUMN:
                    cci.pocLastName = SheetProcessorUtility.getStringValue(val);
                    break;
                case STREET_COLUMN:
                    cci.streetAddressLine1 = SheetProcessorUtility.getStringValue(val);
                    break;
                case POSTAL_BOX_COLUMN:
                    cci.streetAddressLine2 = SheetProcessorUtility.getStringValue(val);
                    break;
                case TOWN_COLUMN:
                    cci.city = SheetProcessorUtility.getStringValue(val);
                    break;
                case STATE_REGION_COLUMN:
                    cci.state = SheetProcessorUtility.getStringValue(val);
                    break;
                case POSTAL_CODE_COLUMN:
                    cci.zipCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case COUNTRY_COLUMN:
                    cci.country = SheetProcessorUtility.getStringValue(val);
                    break;
                case FAX_NUMBER_COLUMN:
                    cci.faxNumber = SheetProcessorUtility.getStringValue(val);
                    break;
                case DOD_UNIT_CODE_COLUMN:
                case DOD_UNIT_CODE_ALT_COLUMN:
                    cci.unitIdCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case DMIS_CODE_COLUMN:
                case DMIS_CODE_ALT_COLUMN:
                    cci.dmisCode = SheetProcessorUtility.getStringValue(val);
                    break;
                case LOGICOLE_BUSINESS_TYPE_COLUMN:
                case LOGICOLE_BUSINESS_TYPE_ALT_COLUMN:
                case LOGICOLE_BUSINESS_TYPE_ALT2_COLUMN:
                    cci.organizationTypeName = SheetProcessorUtility.getStringValue(val);
                    break;
                default:
                    cobieFileImportDao.addWarningMessage(cobieFileImportId,
                            "  Sheet 'Contact' contains unknown column: '" + keyValuePair.getKey());
                    break;
            }
        }
        cobieContactImportDao.insert(cci);
    }

    @Override
    public Row writeColumnHeaderRow(Sheet sheet) {
        Row row = sheet.createRow(0);
        SheetProcessorUtility.setRowData(row, EMAIL_COLUMN, CREATED_BY_COLUMN, CREATED_ON_COLUMN, CATEGORY_COLUMN,
                COMPANY_COLUMN, PHONE_COLUMN, EXT_SYSTEM_COLUMN, EXT_OBJECT_COLUMN, EXT_IDENTIFIER_COLUMN,
                DEPARTMENT_COLUMN, ORGANIZATION_CODE_COLUMN, GIVEN_NAME_COLUMN, FAMILY_NAME_COLUMN, STREET_COLUMN,
                POSTAL_BOX_COLUMN, TOWN_COLUMN, STATE_REGION_COLUMN, POSTAL_CODE_COLUMN, COUNTRY_COLUMN,
                FAX_NUMBER_COLUMN, DOD_UNIT_CODE_COLUMN, DMIS_CODE_COLUMN, LOGICOLE_BUSINESS_TYPE_COLUMN);
        return row;
    }

    @Override
    public void writeSpreadsheetData(String cobieFileExportId, COBieExportManager cobieExportManager,
            FacilityRef facilityRef, COBieFileExportData exportData, Sheet sheet) {
        if ((exportData.facilityBusinessContactList == null) || (exportData.facilityBusinessContactList.isEmpty())) {
            SheetProcessorUtility.createNewRow(sheet);
            return;
        }
        int lastRow = sheet.getLastRowNum() + 1;
        cobieExportManager.addInformationMessage(cobieFileExportId,
                "   Processing " + exportData.facilityBusinessContactList.size() + " contact records.");
        ProgressChecker progressChecker = new ProgressChecker();
        for (BusinessContact businessContact : exportData.facilityBusinessContactList) {
            List<String> businessContactTypes = getBusinessContactTypes(businessContact.types);
            for (String businessContactType : businessContactTypes) {
                for (Contact c : businessContact.contacts) {
                    if (progressChecker.needToReportProgress()) {
                        cobieExportManager.addDiagnosticMessage(cobieFileExportId, "   Processing sheet '"
                                + sheet.getSheetName() + "' record " + progressChecker.getCount() + ".");
                    }
                    Row newRow = sheet.createRow(lastRow++);
                    SheetProcessorUtility.setRowData(newRow, 0, SheetProcessorUtility.getStringValue(c.email, ""));
                    SheetProcessorUtility.setRowData(newRow, 1, exportData.exportedByEmail);
                    SheetProcessorUtility.setRowData(newRow, 2, exportData.exportDate);
                    SheetProcessorUtility.setRowData(newRow, 4,
                            SheetProcessorUtility.getStringValue(businessContact.name));
                    SheetProcessorUtility.setRowData(newRow, 5,
                            getPhoneNumberString(c.phoneNumbers, EPhoneNumberType.WORK));
                    SheetProcessorUtility.setRowData(newRow, 9, SheetProcessorUtility.getStringValue(c.division, ""));
                    SheetProcessorUtility.setRowData(newRow, 11, SheetProcessorUtility.getStringValue(c.firstName, ""));
                    SheetProcessorUtility.setRowData(newRow, 12, SheetProcessorUtility.getStringValue(c.lastName, ""));
                    SheetProcessorUtility.setRowData(newRow, 13,
                            SheetProcessorUtility.getStringValue(businessContact.address.line1, ""));
                    SheetProcessorUtility.setRowData(newRow, 14,
                            SheetProcessorUtility.getStringValue(businessContact.address.line2, ""));
                    SheetProcessorUtility.setRowData(newRow, 15,
                            SheetProcessorUtility.getStringValue(businessContact.address.city, ""));
                    SheetProcessorUtility.setRowData(newRow, 16,
                            SheetProcessorUtility.getStringValue(businessContact.address.state, ""));
                    SheetProcessorUtility.setRowData(newRow, 17,
                            SheetProcessorUtility.getStringValue(businessContact.address.zip, ""));
                    SheetProcessorUtility.setRowData(newRow, 18,
                            SheetProcessorUtility.getStringValue(businessContact.address.country, ""));
                    SheetProcessorUtility.setRowData(newRow, 19,
                            getPhoneNumberString(c.phoneNumbers, EPhoneNumberType.FAX));
                    SheetProcessorUtility.setRowData(newRow, 22,
                            SheetProcessorUtility.getStringValue(businessContactType, ""));
                }
            }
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
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 3, 5,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 6, 8,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.EXTERNAL_REFERENCE));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 9, 18,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.SPECIFIED_AS_REQUIRED));
        SheetProcessorUtility.applyStyleToRange(sheet, 1, numRows, 19, 22,
                cellStyleLookup.getCellStyle(ECOBieCellStyleType.DMLSS_DATA));
    }

    protected Object getPhoneNumberString(List<PhoneNumber> phoneNumbers, EPhoneNumberType phoneNumberType) {
        String phoneNumber = "";
        if (!ListUtil.isEmpty(phoneNumbers)) {
            for (PhoneNumber pn : phoneNumbers) {
                if (pn.phoneNumberType == phoneNumberType) {
                    phoneNumber = pn.value;
                    break;
                }
            }
        }
        return phoneNumber;
    }

    protected List<String> createOrganizationTypesList(List<EBusinessContactType> types) {
        List<String> organizationTypes = new ArrayList<>();
        if (ListUtil.isEmpty(types)) {
            organizationTypes.add("");
        } else {
            for (EBusinessContactType type : types) {
                String strType = getCobieOrgType(type);
                if (!organizationTypes.contains(strType)) {
                    organizationTypes.add(strType);
                }
            }
        }
        return organizationTypes;
    }

    protected String getCobieOrgType(EBusinessContactType type) {
        String strType = null;
        switch (type) {
            case CONTRACTOR:
                strType = "CONTRACTOR";
                break;
            case ENVIRONMENTAL_SERVICE_IN_HOUSE:
            case ENVIRONMENTAL_SERVICE_OUTSOURCED:
            case MAINTENANCE_ACTIVITY_IN_HOUSE:
            case MAINTENANCE_ACTIVITY_OUTSOURCED:
                strType = "DOD";
                break;
            case MANUFACTURER:
                strType = "MANUFACTURER";
                break;
            case VENDOR:
                strType = "VENDOR";
                break;
            case OTHER:
            default:
                strType = "OTHER";
                break;
        }
        return strType;
    }

    protected List<String> getBusinessContactTypes(List<EBusinessContactType> types) {
        List<String> contactTypes = new ArrayList<>();
        for (EBusinessContactType type : types) {
            contactTypes.add(type.toString());
        }
        return contactTypes;
    }

}
