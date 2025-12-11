package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.MmcNsnMap;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.dataquality.DataQualityValidationsManager;
import logicole.servers.abi.dao.staging.MmcNsnMapDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class MmcNsnMapValidator extends BaseManager implements ICollectionValidator<MmcNsnMap> {
    @Inject
    private MmcNsnMapDao mmcNsnMapDao;
    @Inject
    private DataQualityValidationsManager dataQualityValidationManager;

    @Override
    public CollectionValidationResult validateBeforeUpsert(MmcNsnMap recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            Integer mmcProductIdentifier = recordToUpsert.mmcProductIdentifier;
            Integer packageQuantity = recordToUpsert.packageQuantity;
            String nsn = recordToUpsert.nsn;

            boolean mmcProductIdentifierIsValid = false;
            boolean packageQuantityIsValid = false;
            boolean nsnIsValid = false;

            if (mmcProductIdentifier == null) {
                result.validationMessages.add("An MMC Product Identifier must be specified.");
            } else {
                mmcProductIdentifierIsValid = true;
            }

            if ((packageQuantity == null) || (packageQuantity <= 0)) {
                result.validationMessages.add("An integer package quantity with a value greater than zero must be specified.");
            } else {
                packageQuantityIsValid = true;
            }

            if (StringUtil.isEmptyOrNull(nsn)) {
                result.validationMessages.add("An NSN must be specified.");
            } else if (!dataQualityValidationManager.nsnIsValidFormat(nsn)) {
                result.validationMessages.add("The NSN field must be a 13 digit numeric string.");
            } else {
                nsnIsValid = true;
            }

            if (mmcProductIdentifierIsValid && packageQuantityIsValid && nsnIsValid &&
                    mmcNsnMapDao.recordAlreadyExists(mmcProductIdentifier, packageQuantity, nsn)) {
                result.validationMessages.add("A record already exists with the specified MMC Product Identifier, Package Quantity, and NSN.");
            }
        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
