package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.datamodels.abi.staging.EnterpriseProductIdentifierType;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.EnterpriseProductIdentifierTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EnterpriseProductIdentifierTypeValidator extends BaseManager implements ICollectionValidator<EnterpriseProductIdentifierType> {
    @Inject
    private EnterpriseProductIdentifierTypeDao enterpriseProductIdentifierTypeDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(EnterpriseProductIdentifierType recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String enterpriseProductIdentifierType = recordToUpsert.enterpriseProductIdentifierType;

            if (StringUtil.isEmptyOrNull(enterpriseProductIdentifierType)) {
                result.validationMessages.add("Record must contain values for the Enterprise Product Identifier Type.");
            }
            EnterpriseProductIdentifierType existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : enterpriseProductIdentifierTypeDao.findById(id);
            List<EnterpriseProductIdentifierType> recordsWithEntProdIdType = enterpriseProductIdentifierTypeDao.findByEnterpriseProductIdentifierType(enterpriseProductIdentifierType);
            if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                if ((recordsWithEntProdIdType != null) && (!recordsWithEntProdIdType.isEmpty())) {
                    result.validationMessages.add("A record with Enterprise Product Identifier Type '" + enterpriseProductIdentifierType + "' already exists.");
                }
            } else if ((recordsWithEntProdIdType != null) && (!recordsWithEntProdIdType.isEmpty())) {
                for (EnterpriseProductIdentifierType rec : recordsWithEntProdIdType) {
                    if (!rec.getId().equals(id)) {
                        result.validationMessages.add("A record with Enterprise Product Identifier Type '" + enterpriseProductIdentifierType + "' already exists.");
                        break;
                    }
                }
            }
        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
