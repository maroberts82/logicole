package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.GrantAuthorityType;
import logicole.common.datamodels.realproperty.lookupdata.facility.GrantAuthorityTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class GrantAuthorityTypeDao extends BaseLookUpDataDao<GrantAuthorityType> {

    private static final String COLLECTION_NAME = "GrantAuthorityType";
    private static final boolean ALLOW_DELETE = true;

    public GrantAuthorityTypeDao() {
        super(GrantAuthorityType.class, COLLECTION_NAME, GrantAuthorityTypeRef.class, ALLOW_DELETE);
    }

    public GrantAuthorityType findByCode(String code) {

        Query<GrantAuthorityType> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }
}
