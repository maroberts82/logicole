package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.CriticalItemCategory;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class CriticalItemCategoryDao extends BaseAbiDao<CriticalItemCategory> {

    @Inject
    private ObjectMapper objectMapper;

    private static final String CRITICAL_ITEM_CATEGORY = "CriticalItemCategory";
    private static final String ID = "_id";
    private static final String CATEGORY = "category";
    private static final String SUB_CATEGORY = "subCategory";

    public CriticalItemCategoryDao() {
        super(CriticalItemCategory.class, CRITICAL_ITEM_CATEGORY, CriticalItemCategoryRef.class, true);
    }

    public List<CriticalItemCategory> findBySubCategory(String subCategory) {
        Query<CriticalItemCategory> query = getQuery();
        query.criteria(SUB_CATEGORY).equal(subCategory);
        return query.asList();
    }

    public List<CriticalItemCategory> findByName(String name){
        String[] parts = name.split("_", 2);
        if (parts.length < 2 || parts.length > 2) {
            return null;
        }
        return findByCategoryAndSubCategory(parts[0], parts[1]);
    }
    
    public List<CriticalItemCategory> findByCategoryAndSubCategory(String category, String subCategory) {
        Query<CriticalItemCategory> query = getQuery();
        query.criteria(CATEGORY).equalIgnoreCase(category);
        query.criteria(SUB_CATEGORY).equalIgnoreCase(subCategory);
        return query.asList();
    }

    public List<CriticalItemCategory> getData(String collectionQueryObject) {
        Query<CriticalItemCategory> query = getQuery();
        CriticalItemCategory queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(CriticalItemCategory.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.category)) {
                query.criteria("category").equalIgnoreCase(queryObject.category);
            }
            if (!StringUtil.isBlankOrNull(queryObject.subCategory)) {
                query.criteria("subCategory").equalIgnoreCase(queryObject.subCategory);
            }
        }
        
        query.order(Sort.ascending("subCategory")) ;

        return query.asList();
    }

}
