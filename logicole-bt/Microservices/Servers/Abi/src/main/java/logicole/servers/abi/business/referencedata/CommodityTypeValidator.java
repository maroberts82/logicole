package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.datamodels.abi.staging.CommodityType;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.CommodityTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class CommodityTypeValidator extends BaseManager implements ICollectionValidator<CommodityType> {
    @Inject
    private CommodityTypeDao commodityTypeDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(CommodityType recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            Integer unspscCode = recordToUpsert.unspscCode;
            String commodityType = recordToUpsert.commodityType;

            if ((unspscCode == null) || (StringUtil.isEmptyOrNull(commodityType))) {
                result.validationMessages.add("Record must contain values for both UNSPSC Code and Commodity Type.");
            }

            if ((unspscCode != null) && ((unspscCode % 100) != 0)) {
                result.validationMessages.add("UNSPSC Code '" + unspscCode + "' must be at the commodity level and end with '00'.");
            }

            CommodityType existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : commodityTypeDao.findById(id);
            CommodityType recordWithUnspsc = commodityTypeDao.findByUnspscCode(unspscCode);

            if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                if (recordWithUnspsc != null) {
                    result.validationMessages.add("A record with UNSPSC Code '" + unspscCode + "' already exists.");
                }
            } else if (recordWithUnspsc != null) {
                if (!recordWithUnspsc.getId().equals(id)) {
                    result.validationMessages.add("A record with UNSPSC Code '" + unspscCode + "' already exists.");
                }
            }
        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
