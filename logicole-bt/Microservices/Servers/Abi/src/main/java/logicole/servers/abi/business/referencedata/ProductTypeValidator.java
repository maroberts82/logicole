package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.ProductType;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.ProductTypeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ProductTypeValidator extends BaseManager implements ICollectionValidator<ProductType> {
    @Inject
    private ProductTypeDao productTypeDao;

    @Override
    public CollectionValidationResult validateBeforeUpsert(ProductType recordToUpsert) {
        CollectionValidationResult result = new CollectionValidationResult();
        if (recordToUpsert != null) {

            String id = recordToUpsert.getId();
            String productType = recordToUpsert.productType;

            if (StringUtil.isEmptyOrNull(productType)) {
                result.validationMessages.add("Record must contain a value for Product Type.");
            }

            ProductType existingRecord = (StringUtil.isEmptyOrNull(id)) ? null : productTypeDao.findById(id);
            ProductType recordWithProductType = productTypeDao.findProductType(productType);

            if ((StringUtil.isEmptyOrNull(id)) || (existingRecord == null)) {
                if (recordWithProductType != null) {
                    result.validationMessages.add("A record with productType '" + productType + "' already exists.");
                }
            } else if (recordWithProductType != null) {
                if (!recordWithProductType.getId().equals(id)) {
                    result.validationMessages.add("A record with productType '" + productType + "' already exists.");
                }
            }
        } else {
            result.validationMessages.add("Product Type record cannot be saved, and may be in an invalid format.");
        }
        return result;
    }
}
