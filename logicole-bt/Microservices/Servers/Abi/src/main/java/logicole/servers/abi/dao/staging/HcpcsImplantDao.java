package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.HcpcsImplant;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class HcpcsImplantDao extends BaseAbiDao<HcpcsImplant> {

    @Inject
    private ObjectMapper objectMapper;

    public HcpcsImplantDao() {
        super(HcpcsImplant.class, "hcpcsImplant", true);
    }

    public Boolean isImplant(String hcpcsCode) {
        boolean isImplant = false;
        Query<HcpcsImplant> query = getQuery();
        query.criteria("hcpcsCode").equal(hcpcsCode);
        List<HcpcsImplant> results = query.asList();
        if ((results != null) && (!results.isEmpty())) {
            isImplant = true;
        }
        return isImplant;
    }

    public Long getRecordCount() {
        Query<HcpcsImplant> query = getQuery();
        return query.count();
    }

    public List<HcpcsImplant> getData(String collectionQueryObject) {
        Query<HcpcsImplant> query = getQuery();
        HcpcsImplant queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(HcpcsImplant.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.hcpcsCode)) {
                query.criteria("hcpcsCode").equalIgnoreCase(queryObject.hcpcsCode);
            }
        }
        return query.asList();
    }

    public List<HcpcsImplant> getAllData() {
        Query<HcpcsImplant> query = getQuery();
        return query.asList();
    }
}
