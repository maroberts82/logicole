package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.EnterpriseProductIdentifierTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class AbiCatalogStagingValidator extends BaseManager implements ICollectionValidator<AbiCatalogStaging> {
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private EnterpriseProductIdentifierTypeDao enterpriseProductIdentifierTypeDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(AbiCatalogStaging recordToUpsert) {

        final String DUPLICATE = "DUPLICATE";
        List<String> validEnterpriseProductIdentifierTypes = enterpriseProductIdentifierTypeDao.getEnterpriseProductIdentifierTypeList();

        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            if (!valueExists(recordToUpsert.enterpriseProductIdentifier)) {
                result.validationMessages.add(
                        "Record must contain the Enterprise Product Identifier."
                );
            }

            if (!valueExists(recordToUpsert.enterpriseProductIdentifierType)) {
                result.validationMessages.add(
                        "Record must contain the Enterprise Product Identifier Type."
                );
            }
            if (!valueExists(recordToUpsert.manufacturer)) {
                result.validationMessages.add(
                        "Record must contain the Manufacturer Name."
                );
            }
            if (!valueExists(recordToUpsert.manufacturerCatalogNumber)) {
                result.validationMessages.add(
                        "Record must contain the Manufacturer Catalog Number."
                );
            }
            if (!valueExists(recordToUpsert.longItemDescription)) {
                result.validationMessages.add(
                        "Record must contain the Long Item Description."
                );
            }
            if (!valueExists(recordToUpsert.clinicalDescription)) {
                result.validationMessages.add(
                        "Record must contain the Clinical Description."
                );
            }
            if (!valueExists(recordToUpsert.shortItemDescription)) {
                result.validationMessages.add(
                        "Record must contain the Short Item Description."
                );
            }
            if (!valueExists(recordToUpsert.productNoun)) {
                result.validationMessages.add(
                        "Record must contain the Noun."
                );
            }
            if (!valueExists(recordToUpsert.productType)) {
                result.validationMessages.add(
                        "Record must contain the Type."
                );
            }

            if (!validEnterpriseProductIdentifierTypes.contains(recordToUpsert.enterpriseProductIdentifierType)) {
                result.validationMessages.add(
                        "Record Enterprise Product Identifier Type: " + recordToUpsert.enterpriseProductIdentifierType + " is not in the list of allowed Types."
                );
            }

            if (recordToUpsert.enterpriseProductIdentifier.contains(DUPLICATE) || abiCatalogStagingDao.getEnterpriseProductIdentifierCount(recordToUpsert.enterpriseProductIdentifier) > 0) {
                result.validationMessages.add(
                        "Record Enterprise Product Identifier: " + recordToUpsert.enterpriseProductIdentifier.replace(DUPLICATE, "") + " is a duplicate in the file or database and must be unique."
                );
            }


            if ((Objects.nonNull(recordToUpsert.mmcProductIdentifiers)) && (!recordToUpsert.mmcProductIdentifiers.isEmpty())) {
                for (Integer mmcId : recordToUpsert.mmcProductIdentifiers) {
                    AbiCatalogStaging foundRecord = abiCatalogStagingDao.getByMmcProductIdentifier(mmcId);
                    if ((foundRecord != null)) {
                        result.validationMessages.add("An AbiCatalogStagingRecord record already exists for MMC Product Identifier '" +
                                mmcId + "'.");
                    }
                }
            }
        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }

    boolean valueExists(String value) {
        if (value == null || value.trim().equals("")) {
            return false;
        }
        return true;
    }
}
