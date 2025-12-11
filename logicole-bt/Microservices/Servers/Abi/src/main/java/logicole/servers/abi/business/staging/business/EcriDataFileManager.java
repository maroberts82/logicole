package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.Device;
import logicole.common.datamodels.abi.types.EcriUploadRecordType;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.dao.staging.AbiCatalogRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.DeviceDao;
import logicole.servers.abi.dao.staging.UtilityDao;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

;

@ApplicationScoped
public class EcriDataFileManager extends BaseManager {
    @Inject
    private FieldArrayUtility fieldArrayUtility;
    @Inject
    private DeviceDao deviceDao;
    @Inject
    private UtilityDao utilityDao;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private AbiCatalogRecordDao abiCatalogRecordDao;

    public EcriUploadRecordType parseInputRecord(int recordNumber, String inputLine) throws ApplicationException {
        EcriUploadRecordType record = new EcriUploadRecordType();
        String[] fields = inputLine.split("\t");
        int fieldIndex = 0;

        try {
            record.recordNumber = recordNumber;
            if (fields.length > 0) {
                record.sourcebaseManufacturer = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 1) {
                record.sourcebaseCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 2) {
                record.product = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 3) {
                record.catalogNumber = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 4) {
                record.umdns = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 5) {
                record.umdnsCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
            if (fields.length > 6) {
                record.productIdentifier = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
        } catch (Exception ex) {
            throw new ApplicationException("Error parsing field " + fieldIndex + ". ", ex);
        }
        return record;
    }

    private <T extends AbiCatalogBase> boolean doesEcriGuidExist(Query<T> query, String ecriGuid) {
        query.criteria("ecriGuid").equal(ecriGuid);
        return query.count() > 0;
    }

    public List<String> validateInputData(EcriUploadRecordType inputRecord) {
        List<String> validationErrors = new ArrayList<>();

        List<String> missingFields = new ArrayList<>();
        if (StringUtil.isEmptyOrNull(inputRecord.sourcebaseManufacturer)) {
            missingFields.add("* ECRI Standardized Sourcebase Manufacturer");
        }
        if (StringUtil.isEmptyOrNull(inputRecord.sourcebaseCode)) {
            missingFields.add("* ECRI Standardized Sourcebase Code");
        }
        if ((StringUtil.isEmptyOrNull(inputRecord.product)) && (StringUtil.isEmptyOrNull(inputRecord.catalogNumber))) {
            missingFields.add("* ECRI Standardized Product");
            missingFields.add("* ECRI Standardized Catalog Number");
        }
        if (StringUtil.isEmptyOrNull(inputRecord.umdns)) {
            missingFields.add("* ECRI Standardized UMDNS");
        }

        if (StringUtil.isEmptyOrNull(inputRecord.umdnsCode)) {
            missingFields.add("* ECRI Standardized UMDNS Code");
        } else {
            String deviceCode = inputRecord.umdnsCode;
            Device deviceRecord = deviceDao.getByDeviceCode(deviceCode);

            if (deviceRecord == null) {
                validationErrors.add("Could not locate device record for deviceCode '" + deviceCode + "'.");
            }
        }

        if (StringUtil.isEmptyOrNull(inputRecord.productIdentifier)) {
            missingFields.add("* ECRI Standardized Product Identifier");
        } else {
            String ecriGuid = inputRecord.productIdentifier;
            if (doesEcriGuidExist(abiCatalogStagingDao.getABiCatalogStagingQuery(), ecriGuid)) {
                validationErrors.add("Equipment Record with ECRI Standardized Product Identifier '" + ecriGuid + "' already exists in ABi Catalog Staging.");
            }
            if (doesEcriGuidExist(abiCatalogRecordDao.getABiCatalogQuery(), ecriGuid)) {
                validationErrors.add("Equipment Record with ECRI Standardized Product Identifier '" + ecriGuid + "' already exists in ABi Catalog.");
            }
        }

        if (!missingFields.isEmpty()) {
            validationErrors.add("The following required fields were missing from the input record: " +
                    ABiStagingUtility.NEWLINE_WITH_TWO_TABS +
                    String.join(ABiStagingUtility.NEWLINE_WITH_TWO_TABS, missingFields));
        }

        return validationErrors;
    }

    public AbiCatalogStaging convertToABiStagingRecord(EcriUploadRecordType inputRecord) {
        String ecriGuid = inputRecord.productIdentifier;
        if (doesEcriGuidExist(abiCatalogStagingDao.getABiCatalogStagingQuery(), ecriGuid)) {
            return null;
        }
        AbiCatalogStaging stagingRecord = new AbiCatalogStaging();

        String enterpriseProductIdentifier = buildEnterpriseProductIdentifier(inputRecord);
        stagingRecord.enterpriseProductIdentifier = enterpriseProductIdentifier;

        String deviceCode = inputRecord.umdnsCode;
        Device deviceRecord = deviceDao.getByDeviceCode(deviceCode);

        if (deviceRecord != null) {
            stagingRecord.clinicalDescription = StringUtil.truncate(deviceRecord.deviceText, 30);
            stagingRecord.shortItemDescription = StringUtil.truncate(deviceRecord.deviceText, 40);
            stagingRecord.longItemDescription = deviceRecord.deviceText + " [" + inputRecord.product + "]";
            stagingRecord.deviceClassCode = deviceRecord.deviceClassCode;
            stagingRecord.deviceClassText = deviceRecord.deviceClassText;
            stagingRecord.deviceCode = deviceCode;
            stagingRecord.deviceText = deviceRecord.deviceText;
        } else {
            return null;
        }

        stagingRecord.manufacturer = inputRecord.sourcebaseManufacturer;
        if (!StringUtil.isEmptyOrNull(inputRecord.catalogNumber)) {
            stagingRecord.manufacturerCatalogNumber = inputRecord.catalogNumber;
        } else {
            stagingRecord.manufacturerCatalogNumber = inputRecord.product;
        }
        stagingRecord.commodityType = "Equipment";
        stagingRecord.productStatus = "Active";
        stagingRecord.recordStatus = "Unverified";
        stagingRecord.packagingDescription = "Each";
        stagingRecord.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;

        List<PackagingDetail> packaging = new ArrayList<>();
        PackagingDetail detail = new PackagingDetail();
        detail.enterprisePackageIdentifier = enterpriseProductIdentifier;
        detail.packageUnit = "EA";
        detail.packageUnitText = "Each";
        detail.packageUnitDescription = "Each";
        detail.packageQuantity = 1;
        packaging.add(detail);
        stagingRecord.packaging = packaging;


        stagingRecord.commonModel = inputRecord.product;
        stagingRecord.ecriGuid = inputRecord.productIdentifier;
        stagingRecord.ecriStandardizedManufacturer = inputRecord.sourcebaseManufacturer;
        stagingRecord.ecriDeviceCode = inputRecord.umdnsCode;
        stagingRecord.ecriStandardizedCatalogNumber = inputRecord.catalogNumber;
        stagingRecord.ecriStandardizedProduct = inputRecord.product;
        stagingRecord.catalogSource = "ECRI";

        stagingRecord.inUseIndicator = "Y";
        return stagingRecord;
    }

    private String buildEnterpriseProductIdentifier(EcriUploadRecordType inputRecord) {
        StringBuilder sb = new StringBuilder(32);
        Long serial = utilityDao.getNextEcriSerial();
        sb.append(inputRecord.umdnsCode);
        sb.append("E");
        sb.append(String.format("%07d", serial));
        return sb.toString();
    }
}
