package logicole.servers.abi.business.dataquality;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.EnterpriseProductIdentifierTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class DataQualityValidationsManager extends BaseManager {

    private static final String EQUIPMENT = "equipment";

    @Inject
    private EnterpriseProductIdentifierTypeDao enterpriseProductIdentifierTypeDao;
    @Inject
    private UnspscLookup unspscLookup;
    @Inject
    private ABiCatalogStagingLookup abiCatalogStagingLookup;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private PackageUnitLookup packageUnitLookup;


    private boolean enterpriseProductIdentifierIsSpecified(String enterpriseProductIdentifier) {
        return !StringUtil.isBlankOrNull(enterpriseProductIdentifier);
    }

    public boolean enterpriseProductIdentifierTypeIsSpecified(AbiCatalogBase catalogRecord) {
        return enterpriseProductIdentifierTypeIsSpecified(catalogRecord.enterpriseProductIdentifierType);
    }

    public boolean enterpriseProductIdentifierIsSpecified(AbiCatalogBase catalogRecord) {
        return enterpriseProductIdentifierIsSpecified(catalogRecord.enterpriseProductIdentifier);
    }

    private boolean enterpriseProductIdentifierTypeIsSpecified(String enterpriseProductIdentifierType) {
        return !StringUtil.isBlankOrNull(enterpriseProductIdentifierType);
    }

    public boolean enterpriseProductIdentifierTypeIsValid(AbiCatalogBase catalogRecord) {
        return enterpriseProductIdentifierTypeIsValid(catalogRecord.enterpriseProductIdentifierType);
    }

    private boolean enterpriseProductIdentifierTypeIsValid(String enterpriseProductIdentifierType) {
        boolean isValid = false;
        if (!StringUtil.isBlankOrNull(enterpriseProductIdentifierType)) {
            List<String> validEntProdIdList =
                    enterpriseProductIdentifierTypeDao.getEnterpriseProductIdentifierTypeList();
            isValid = validEntProdIdList.contains(enterpriseProductIdentifierType);
        }
        return isValid;
    }

    public boolean enterpriseProductIdentifierFormatIsValid(AbiCatalogBase catalogRecord) {
        String entProdIdType = catalogRecord.enterpriseProductIdentifierType;
        String entProdId = catalogRecord.enterpriseProductIdentifier;
        return enterpriseProductIdentifierFormatIsValid(entProdIdType, entProdId);
    }

    private boolean enterpriseProductIdentifierFormatIsValid(String entProdIdType, String entProdId) {
        boolean isValid = enterpriseProductIdentifierTypeIsValid(entProdIdType);
        if (isValid) {
            switch (entProdIdType) {
                case EnterpriseProductIdentifierTypeConstants.GTIN:
                    isValid = StringUtil.isNumericString(entProdId, 14);
                    break;
                case EnterpriseProductIdentifierTypeConstants.NDC:
                    isValid = StringUtil.isNumericString(entProdId, 11);
                    break;
                default:
                    break;
            }
        }
        return isValid;
    }

    public boolean manufacturerIsSpecified(AbiCatalogBase catalogRecord) {
        return manufacturerIsSpecified(catalogRecord.manufacturer);
    }

    private boolean manufacturerIsSpecified(String manufacturer) {
        return !StringUtil.isBlankOrNull(manufacturer);
    }

    public boolean ndcIsSpecified(AbiCatalogBase catalogRecord) {
        return ndcIsSpecified(catalogRecord.ndc);
    }

    private boolean ndcIsSpecified(String ndc) {
        return !StringUtil.isBlankOrNull(ndc);
    }

    private boolean manufacturerCatalogNumberIsSpecified(String manufacturerCatalogNumber) {
        return !StringUtil.isBlankOrNull(manufacturerCatalogNumber);
    }

    public boolean manufacturerCatalogNumberIsSpecified(AbiCatalogBase catalogRecord) {
        return manufacturerCatalogNumberIsSpecified(catalogRecord.manufacturerCatalogNumber);
    }

    private boolean ndcIsValidFormat(String ndc) {
        boolean isValidFormat = true;
        if (!StringUtil.isBlankOrNull(ndc) && !StringUtil.isNumericString(ndc, 11)) {
            isValidFormat = false;
        }
        return isValidFormat;
    }

    public boolean ndcIsValidFormat(AbiCatalogBase catalogRecord) {
        return ndcIsValidFormat(catalogRecord.ndc);
    }

    private boolean commodityTypeIsSpecified(String commodityType) {
        return !StringUtil.isBlankOrNull(commodityType);
    }

    public boolean commodityTypeIsSpecified(AbiCatalogBase catalogRecord) {
        return commodityTypeIsSpecified(catalogRecord.commodityType);
    }

    public boolean clinicalDescriptionIsSpecified(AbiCatalogBase catalogRecord) {
        return clinicalDescriptionIsSpecified(catalogRecord.clinicalDescription);
    }

    private boolean clinicalDescriptionIsSpecified(String clinicalDescription) {
        return !StringUtil.isBlankOrNull(clinicalDescription);
    }

    public boolean shortItemDescriptionIsSpecified(AbiCatalogBase catalogRecord) {
        return shortItemDescriptionIsSpecified(catalogRecord.shortItemDescription);
    }

    private boolean shortItemDescriptionIsSpecified(String shortItemDescription) {
        return !StringUtil.isBlankOrNull(shortItemDescription);
    }

    public boolean longItemDescriptionIsSpecified(AbiCatalogBase catalogRecord) {
        return longItemDescriptionIsSpecified(catalogRecord.longItemDescription);
    }

    private boolean longItemDescriptionIsSpecified(String longItemDescription) {
        return !StringUtil.isBlankOrNull(longItemDescription);
    }

    private boolean gtinIsSpecified(String gtin) {
        return !StringUtil.isBlankOrNull(gtin);
    }

    public boolean gtinIsSpecified(PackagingDetail detail) {
        return gtinIsSpecified(detail.gtin);
    }

    public boolean gtinIsValidFormat(PackagingDetail detail) {
        return gtinIsValidFormat(detail.gtin);
    }

    public boolean gtinIsValidFormat(String gtin) {
        boolean isValidFormat = true;
        if (!StringUtil.isBlankOrNull(gtin) && !StringUtil.isNumericString(gtin, 14)) {
            isValidFormat = false;
        }
        return isValidFormat;
    }

    public boolean nsnIsSpecified(PackagingDetail detail) {
        return nsnIsSpecified(detail.nsn);
    }

    private boolean nsnIsSpecified(List<String> nsn) {
        return ((nsn != null) && (!nsn.isEmpty()));
    }

    public boolean nsnIsValidFormat(String nsn) {
        return StringUtil.isNumericString(nsn, 13);
    }

    public boolean deviceCodeIsSpecified(AbiCatalogBase catalogRecord) {
        return deviceCodeIsSpecified(catalogRecord.commodityType, catalogRecord.deviceCode);
    }

    private boolean deviceCodeIsSpecified(String commodityType, String deviceCode) {
        boolean exists = true;
        if (EQUIPMENT.equalsIgnoreCase(commodityType) && StringUtil.isBlankOrNull(deviceCode)) {
            exists = false;
        }
        return exists;
    }

    public boolean unspscCodeIsSpecified(AbiCatalogBase catalogRecord) {
        return unspscCodeIsSpecified(catalogRecord.commodityType, catalogRecord.unspscCode);
    }

    private boolean unspscCodeIsSpecified(String commodityType, Integer unspscCode) {
        boolean exists = true;
        if (!(EQUIPMENT.equalsIgnoreCase(commodityType)) && null == unspscCode) {
            exists = false;
        }
        return exists;
    }

    public boolean unspscCodeIsValid(AbiCatalogBase catalogRecord) {
        return unspscCodeIsValid(catalogRecord.commodityType, catalogRecord.unspscCode);
    }

    private boolean unspscCodeIsValid(String commodityType, Integer unspscCode) {
        boolean isValid = true;
        if (!(EQUIPMENT.equalsIgnoreCase(commodityType)) && null != unspscCode && !unspscLookup.doesUnspscCodeExist(unspscCode.toString())) {
            isValid = false;
        }
        return isValid;
    }

    public boolean packagingDescriptionIsSpecified(AbiCatalogBase catalogRecord) {
        return !StringUtil.isBlankOrNull(catalogRecord.packagingDescription);
    }

    public boolean hasAtLeastOnePackagingRecord(AbiCatalogBase catalogRecord) {
        return null != catalogRecord.packaging && !catalogRecord.packaging.isEmpty();
    }

    public boolean enterpriseProductIdentifierIsUnique(AbiCatalogBase catalogRecord) {
        return enterpriseProductIdentifierIsUnique(catalogRecord.enterpriseProductIdentifier, catalogRecord.getId(), false);
    }

    private boolean enterpriseProductIdentifierIsUnique(String enterpriseProductIdentifier, String id, boolean useLookupTable) {
        boolean isUnique = true;
        if (!StringUtil.isBlankOrNull(enterpriseProductIdentifier) && doesEnterpriseProductIdentifierExist(id, enterpriseProductIdentifier, useLookupTable)) {
            isUnique = false;
        }
        return isUnique;
    }

    private boolean doesEnterpriseProductIdentifierExist(String recordId, String enterpriseProductIdentifier, boolean useLookupTable) {
        boolean exists;
        if (useLookupTable) {
            exists = (abiCatalogStagingLookup.getEnterpriseProductIdentifierCount(enterpriseProductIdentifier) > 1);
        } else {
            exists = (abiCatalogStagingDao.getEnterpriseProductIdentifierCount(recordId, enterpriseProductIdentifier) > 0);
        }
        return exists;
    }

    public boolean productNounIsSpecified(AbiCatalogBase catalogRecord) {
        return !StringUtil.isBlankOrNull(catalogRecord.productNoun);
    }

    public boolean productTypeIsSpecified(AbiCatalogBase catalogRecord) {
        return productTypeIsSpecified(catalogRecord.productType);
    }

    private boolean productTypeIsSpecified(String productType) {
        return !StringUtil.isBlankOrNull(productType);
    }

    public boolean enterprisePackageIdentifierIsSpecified(PackagingDetail detail) {
        return enterprisePackageIdentifierIsSpecified(detail.enterprisePackageIdentifier);
    }

    private boolean enterprisePackageIdentifierIsSpecified(String enterprisePackageIdentifier) {
        return !StringUtil.isBlankOrNull(enterprisePackageIdentifier);
    }

    public boolean packageUnitDescriptionIsSpecified(PackagingDetail detail) {
        return packageUnitDescriptionIsSpecified(detail.packageUnitDescription);
    }

    private boolean packageUnitDescriptionIsSpecified(String packageUnitDescription) {
        return !StringUtil.isBlankOrNull(packageUnitDescription);
    }

    public boolean packageUnitIsSpecified(PackagingDetail detail) {
        return packageUnitIsSpecified(detail.packageUnit);
    }

    private boolean packageUnitIsSpecified(String packageUnit) {
        return !StringUtil.isBlankOrNull(packageUnit);
    }

    public boolean packageUnitIsValid(PackagingDetail detail) {
        return packageUnitIsValid(detail.packageUnit);
    }

    private boolean packageUnitIsValid(String packageUnit) {
        boolean isValid = true;
        if (packageUnitIsSpecified(packageUnit)) {
            isValid = packageUnitLookup.doesPackageUnitExist(packageUnit);
        }
        return isValid;
    }

    public boolean packageQuantityIsSpecified(PackagingDetail detail) {
        return packageQuantityIsSpecified(detail.packageQuantity);
    }

    private boolean packageQuantityIsSpecified(Integer packageQuantity) {
        return packageQuantity != null;
    }

    public boolean enterprisePackageIdentifierIsUnique(AbiCatalogBase catalogRecord, PackagingDetail detail) {
        boolean isUnique = enterprisePackageIdentifierIsUniqueInPackaging(catalogRecord, detail);

        if (isUnique) {
            isUnique = enterprisePackageIdentifierIsUnique(detail.enterprisePackageIdentifier, catalogRecord.getId(), false);
        }
        return isUnique;
    }

    private boolean enterprisePackageIdentifierIsUniqueInPackaging(AbiCatalogBase catalogRecord, PackagingDetail detail) {
        String enterprisePackageIdentifier = detail.enterprisePackageIdentifier;
        int entPkgIdCount = 0;
        for (int i = 0; i < catalogRecord.packaging.size(); i++) {
            PackagingDetail dtl = catalogRecord.packaging.get(i);
            String entPkgId = dtl.enterprisePackageIdentifier;
            if (entPkgId != null && entPkgId.equalsIgnoreCase(enterprisePackageIdentifier)) {
                entPkgIdCount++;
            }
        }
        return (entPkgIdCount == 1);
    }

    private boolean enterprisePackageIdentifierIsUnique(String enterprisePackageIdentifier, String id, boolean useLookupTable) {
        boolean isUnique = true;
        if (!StringUtil.isBlankOrNull(enterprisePackageIdentifier) && doesEnterprisePackageIdentifierExist(id, enterprisePackageIdentifier, useLookupTable)) {
            isUnique = false;
        }
        return isUnique;
    }

    private boolean doesEnterprisePackageIdentifierExist(String recordId, String enterprisePackageIdentifier, boolean useLookupTable) {
        if (useLookupTable) {
            return (abiCatalogStagingLookup.getEnterprisePackageIdentifierCount(enterprisePackageIdentifier) > 1);
        } else {
            return (abiCatalogStagingDao.getEnterprisePackageIdentifierCount(recordId, enterprisePackageIdentifier) > 0);
        }
    }

    private boolean fullDescriptionIsSpecified(String fullDescription) {
        return !StringUtil.isBlankOrNull(fullDescription);
    }

    public boolean fullDescriptionIsSpecified(AbiCatalogBase catalogRecord) {
        return fullDescriptionIsSpecified(catalogRecord.fullDescription);
    }

    public boolean hibccIsValidFormat(String hibcc) {
        boolean isValidFormat = true;
        if (!StringUtil.isBlankOrNull(hibcc)) {
            char firstChar = hibcc.charAt(0);
            if ((!Character.isAlphabetic(firstChar)) || (!Character.isUpperCase(firstChar))) {
                isValidFormat = false;
            }
        }
        return isValidFormat;
    }
}
