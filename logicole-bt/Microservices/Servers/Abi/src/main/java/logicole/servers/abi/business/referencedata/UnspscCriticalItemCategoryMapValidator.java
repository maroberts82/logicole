package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.CriticalItemCategory;
import logicole.common.datamodels.abi.UnspscCriticalItemCategoryMap;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.CriticalItemCategoryDao;
import logicole.servers.abi.dao.staging.UnspscCriticalItemCategoryMapDao;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class UnspscCriticalItemCategoryMapValidator extends BaseManager implements ICollectionValidator<UnspscCriticalItemCategoryMap>{
    @Inject
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;
    @Inject
    private CriticalItemCategoryDao criticalItemCategoryDao;
    @Inject
    private ABiTaxonomyDao aBiTaxonomyDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(UnspscCriticalItemCategoryMap recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String name = recordToUpsert.criticalItemCategoryRef.name;
            Integer unspscCode = recordToUpsert.unspscCode;

            if ((unspscCode == null)) {
                result.validationMessages.add("New unspscCriticalItemCategoryMap Record must contain value for UNSPSC Code.");
            }

            if ( StringUtil.isEmptyOrNull(name) ) {
                result.validationMessages.add("New unspscCriticalItemCategoryMap Record must contain a value for Critical Item Category.");
            } else if ( ! name.contains("_")  ){
                result.validationMessages.add("The Critical Item Category name uses '_' as the separator between the category and subCategory.");
            }

            List<CriticalItemCategory> existingCriticalItemRecord = (StringUtil.isEmptyOrNull(name)) ? null : criticalItemCategoryDao.findByName(name);
            if (existingCriticalItemRecord == null || existingCriticalItemRecord.size() == 0){
                result.validationMessages.add("A CriticalItemCategory record with a name of " + name + " must exist.");
            }

            if (unspscCode < 10000000 || unspscCode> 99999999) {
                result.validationMessages.add("UNSPSC Code must be 8 digits");
            }
            if (aBiTaxonomyDao.getTaxonomyLevelDetailsByUnspscCode(unspscCode) == null){
                result.validationMessages.add("UNSPSC Code not found");
            }

            UnspscCriticalItemCategoryMap existingUnspscCriticalItemCategoryMap = unspscCriticalItemCategoryMapDao.findByUnspscCode(unspscCode);
            if (existingUnspscCriticalItemCategoryMap != null && !existingUnspscCriticalItemCategoryMap._id.equals(id)){
                result.validationMessages.add("A unspscCriticalItemCategoryMap Record with unspscCode " + unspscCode + " already exists");
            }

        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
