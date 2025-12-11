package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.ProductNoun;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.ProductNounDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ProductNounValidator extends BaseManager implements ICollectionValidator<ProductNoun> {
    @Inject
    private ProductNounDao productNounDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(ProductNoun recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String productNoun = recordToUpsert.productNoun;

            if (StringUtil.isEmptyOrNull(productNoun)) {
                result.validationMessages.add("Record must contain a value for Product Noun.");
            } else {
                ProductNoun existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : productNounDao.findById(id);
                ProductNoun recordWithProductNoun = productNounDao.findProductNoun(productNoun);

                if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                    if (recordWithProductNoun != null) {
                        result.validationMessages.add("A record with productNoun '" + productNoun + "' already exists.");
                    }
                } else if (recordWithProductNoun != null) {
                    if (!recordWithProductNoun.getId().equals(id)) {
                        result.validationMessages.add("A record with productNoun '" + productNoun + "' already exists.");
                    }
                }
            }
        } else {
            result.validationMessages.add("Product Noun record cannot be saved, and may be in an invalid format.");
        }

        return result;
    }
}
