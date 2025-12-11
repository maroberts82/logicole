package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.datamodels.abi.CriticalItemCategory;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.CriticalItemCategoryDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CriticalItemCategoryValidator extends BaseManager implements ICollectionValidator<CriticalItemCategory> {
    @Inject
    private CriticalItemCategoryDao criticalItemCategoryDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(CriticalItemCategory recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String category = recordToUpsert.category;
            String subCategory = recordToUpsert.subCategory;

            if ( category.contains("_") ){
                result.validationMessages.add("Record must not contain '_' within the value for the Category.");
            }

            if ( StringUtil.isEmptyOrNull(category) || StringUtil.isEmptyOrNull(subCategory) ){
                result.validationMessages.add("Record must contain values for both Category and SubCategory.");
            } else {
                CriticalItemCategory existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : criticalItemCategoryDao.findById(id);
                List<CriticalItemCategory> recordsThatMatch = criticalItemCategoryDao.findByCategoryAndSubCategory(category, subCategory);
                if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                    if ((recordsThatMatch != null) && (!recordsThatMatch.isEmpty())) {
                        result.validationMessages.add("A record with a category of '" + category + "' and a subCategory of '" + subCategory + "' already exists.");
                    }
                } else if ((recordsThatMatch != null) && (!recordsThatMatch.isEmpty())) {
                    for (CriticalItemCategory rec : recordsThatMatch) {
                        if (!rec.getId().equals(id)) {
                            result.validationMessages.add("A record with a category of '" + category + "' and a subCategory of '" + subCategory + "' already exists.");
                            break;
                        }
                    }
                }
            }
        } else {
            result.validationMessages.add("Record cannot be saved. One or more fields may be in an invalid format.");
        }
        return result;
    }
}
