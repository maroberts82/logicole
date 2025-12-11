package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.GenericIdUnspscMap;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.GenericIdUnspscMapDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class GenericIdUnspscMapValidator extends BaseManager implements ICollectionValidator<GenericIdUnspscMap> {
    @Inject
    private GenericIdUnspscMapDao genericIdUnspscMapDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(GenericIdUnspscMap recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null && recordToUpsert.unspscRef != null) {
            String id = recordToUpsert.getId();
            Integer genericId = recordToUpsert.genericId;
            String unspscCode = recordToUpsert.unspscRef.commodityId;

            if ((genericId == null) || (unspscCode == null)) {
                result.validationMessages.add("Record must contain values for both Generic ID and UNSPSC Code.");
            }

            GenericIdUnspscMap foundRecord = genericIdUnspscMapDao.getUnspsc(genericId);
            if ((foundRecord != null) && (!foundRecord.getId().equals(id))) {
                result.validationMessages.add("A Generic ID UNSPSC Map record already exists for Generic ID '" +
                        genericId + "'.");
            }
        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
