package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.GenericIdUnspscMap;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class GenericIdUnspscMapDao extends BaseAbiDao<GenericIdUnspscMap> {

    @Inject
    private ObjectMapper objectMapper;

    public GenericIdUnspscMapDao() {
        super(GenericIdUnspscMap.class, "genericIdUnspscMap", true);
    }

    public GenericIdUnspscMap getUnspsc(Integer genericId) {
        Query<GenericIdUnspscMap> query = getQuery();
        query.criteria("genericId").equal(genericId);
        return query.get();
    }

    public Long getRecordCount() {
        Query<GenericIdUnspscMap> query = getQuery();
        return query.count();
    }

    public List<GenericIdUnspscMap> getData(String collectionQueryObject) {
        Query<GenericIdUnspscMap> query = getQuery();
        GenericIdUnspscMap queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(GenericIdUnspscMap.class, collectionQueryObject);

            if (queryObject.genericId != null) {
                query.criteria("genericId").equal(queryObject.genericId);
            }
            if (queryObject.unspscRef != null) {
                query.criteria("unspscRef.commodity").equal(queryObject.unspscRef.commodityId);
            }
        }
        return query.asList();
    }

    public List<GenericIdUnspscMap> getAllData() {
        Query<GenericIdUnspscMap> query = getQuery();
        return query.asList();
    }
}
