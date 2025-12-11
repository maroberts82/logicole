package logicole.servers.abi.dao;

import logicole.common.datamodels.abi.ProductNoun;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class ProductNounDao extends BaseAbiDao<ProductNoun> {
    private static final String COLLECTION_NAME = "ProductNoun";
    private static final String PRODUCT_NOUN_FIELD = "productNoun";

    @Inject
    private ObjectMapper objectMapper;

    public ProductNounDao() {
        super(ProductNoun.class, COLLECTION_NAME);
    }

    public List<String> getProductNounList() {
        Query<ProductNoun> query = this.getQuery();
        query.order(PRODUCT_NOUN_FIELD);
        List<ProductNoun> productNouns = query.asList();
        return productNouns.stream().map(productNoun -> productNoun.productNoun).collect(Collectors.toList());
    }

    public List<ProductNoun> getData(String collectionQueryObject) {
        Query<ProductNoun> query = getQuery();
        ProductNoun queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(ProductNoun.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.productNoun) ) {
                query.criteria(PRODUCT_NOUN_FIELD).equalIgnoreCase(queryObject.productNoun);
            }
        }
        query.order(PRODUCT_NOUN_FIELD);
        return query.asList();
    }

    public List<ProductNoun> getAllData() {
        Query<ProductNoun> query = getQuery();
        query.order(PRODUCT_NOUN_FIELD);
        return query.asList();
    }

    public ProductNoun findProductNoun(String productNoun) {
        Query<ProductNoun> query = this.getQuery();
        query.criteria(PRODUCT_NOUN_FIELD).equalIgnoreCase(productNoun);
        return query.get();
    }

}