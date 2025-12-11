package logicole.servers.abi.dao.staging;

import com.mongodb.util.JSON;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.UnspscCriticalItemCategoryMap;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;
import org.json.simple.JSONObject;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;

import java.io.IOException;
import java.util.List;

@Dependent
public class UnspscCriticalItemCategoryMapDao extends BaseAbiDao<UnspscCriticalItemCategoryMap> {

    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private JSONUtil jsonUtil;

    public UnspscCriticalItemCategoryMapDao() {
        super(UnspscCriticalItemCategoryMap.class, "unspscCriticalItemCategoryMap", true);
    }

    public UnspscCriticalItemCategoryMap getUnspsc(CriticalItemCategoryRef criticalItemCategoryRef) {
        Query<UnspscCriticalItemCategoryMap> query = getQuery();
        query.criteria("criticalItemCategoryRef").equal(criticalItemCategoryRef);
        return query.get();
    }

    public UnspscCriticalItemCategoryMap findByName(String name){
        Query<UnspscCriticalItemCategoryMap> query = getQuery();
        query.criteria("criticalItemCategoryRef.name").equalIgnoreCase(name);
        return query.get();
    }

    public UnspscCriticalItemCategoryMap findByUnspscCode(Integer unspscCode){
        Query<UnspscCriticalItemCategoryMap> query = getQuery();
        query.criteria("unspscCode").equal(unspscCode);
        return query.get();
    }

    public Long getRecordCount() {
        Query<UnspscCriticalItemCategoryMap> query = getQuery();
        return query.count();
    }

    public List<UnspscCriticalItemCategoryMap> getData(String collectionQueryObject) {
        Query<UnspscCriticalItemCategoryMap> query = getQuery();
        UnspscCriticalItemCategoryMap queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(UnspscCriticalItemCategoryMap.class, collectionQueryObject);

            if (queryObject.criticalItemCategoryRef != null && !StringUtil.isBlankOrNull(queryObject.criticalItemCategoryRef.name) ) {
                query.criteria("criticalItemCategoryRef.name").equalIgnoreCase(queryObject.criticalItemCategoryRef.name);
            }
            if (queryObject.unspscCode != null) {
                query.criteria("unspscCode").equal(queryObject.unspscCode);
            }
        }
        return query.asList();
    }

    public List<UnspscCriticalItemCategoryMap> getAllData() {
        Query<UnspscCriticalItemCategoryMap> query = getQuery();
        return query.asList();
    }
}
