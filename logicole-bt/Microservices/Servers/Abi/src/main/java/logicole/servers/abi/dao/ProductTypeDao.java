package logicole.servers.abi.dao;

import logicole.common.datamodels.abi.ProductNoun;
import logicole.common.datamodels.abi.ProductType;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class ProductTypeDao extends BaseAbiDao<ProductType> {
    private static final String COLLECTION_NAME = "ProductType";
    private static final String PRODUCT_TYPE_FIELD = "productType";

    @Inject
    private ObjectMapper objectMapper;

    public ProductTypeDao() {
        super(ProductType.class, COLLECTION_NAME);
    }

    public List<String> getProductTypeList() {
        Query<ProductType> query = this.getQuery();
        query.order(PRODUCT_TYPE_FIELD);
        List<ProductType> productTypes = query.asList();
        return productTypes.stream().map(productType -> productType.productType).collect(Collectors.toList());
    }


    public List<ProductType> getData(String collectionQueryObject) {
        Query<ProductType> query = getQuery();
        ProductType queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(ProductType.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.productType) ) {
                query.criteria(PRODUCT_TYPE_FIELD).equalIgnoreCase(queryObject.productType);
            }
        }
        query.order(PRODUCT_TYPE_FIELD);
        return query.asList();
    }

    public List<ProductType> getAllData() {
        Query<ProductType> query = getQuery();
        query.order(PRODUCT_TYPE_FIELD);
        return query.asList();
    }

    public ProductType findProductType(String productType) {
        Query<ProductType> query = this.getQuery();
        query.criteria(PRODUCT_TYPE_FIELD).equalIgnoreCase(productType);
        return query.get();
    }

}