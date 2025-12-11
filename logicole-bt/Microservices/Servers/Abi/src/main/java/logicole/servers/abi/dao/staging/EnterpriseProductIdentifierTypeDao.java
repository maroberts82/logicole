package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.EnterpriseProductIdentifierType;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class EnterpriseProductIdentifierTypeDao extends BaseAbiDao<EnterpriseProductIdentifierType> {

    public EnterpriseProductIdentifierTypeDao() {
        super(EnterpriseProductIdentifierType.class, ENTERPRISE_PRODUCT_IDENTIFIER_TYPE, true);
    }

    private static final String ENTERPRISE_PRODUCT_IDENTIFIER_TYPE = "enterpriseProductIdentifierType";

    @Inject
    private ObjectMapper objectMapper;

    public List<String> getEnterpriseProductIdentifierTypeList() {
        Query<EnterpriseProductIdentifierType> query = this.getQuery();
        query.project(ENTERPRISE_PRODUCT_IDENTIFIER_TYPE, true);
        query.project("_id", false);
        List<EnterpriseProductIdentifierType> objectList = query.asList();
        List<String> valueList = new ArrayList<>();
        for (EnterpriseProductIdentifierType obj : objectList) {
            valueList.add(obj.enterpriseProductIdentifierType);
        }
        valueList.sort((left, right) ->
                (left.compareTo(right))
        );
        return valueList;
    }

    public List<EnterpriseProductIdentifierType> findByEnterpriseProductIdentifierType(String enterpriseProductIdentifierType) {
        Query<EnterpriseProductIdentifierType> query = getQuery();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER_TYPE).equalIgnoreCase(enterpriseProductIdentifierType.trim());
        return query.asList();
    }

    public List<EnterpriseProductIdentifierType> getData(String collectionQueryObject) {
        Query<EnterpriseProductIdentifierType> query = getQuery();
        EnterpriseProductIdentifierType queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(EnterpriseProductIdentifierType.class, collectionQueryObject);

            if (!StringUtil.isBlankOrNull(queryObject.enterpriseProductIdentifierType)) {
                query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER_TYPE).equalIgnoreCase(queryObject.enterpriseProductIdentifierType);
            }
        }
        return query.asList();
    }

    public Long getRecordCount() {
        Query<EnterpriseProductIdentifierType> query = getQuery();
        return query.count();
    }

    public List<EnterpriseProductIdentifierType> getAllData() {
        Query<EnterpriseProductIdentifierType> query = getQuery();
        return query.asList();
    }
}
