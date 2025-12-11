package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimOrganizationCode;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimOrganizationCodeDao extends BaseLookUpDataDao<RpimOrganizationCode> {

    private static final String COLLECTION_NAME = "RpimOrganizationCode";
    private static final boolean ALLOW_DELETE = true;

    public RpimOrganizationCodeDao() {
        super(RpimOrganizationCode.class, COLLECTION_NAME, ALLOW_DELETE);
    }
    
    public RpimOrganizationCode findByCode(String code) {
        Query<RpimOrganizationCode> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }
}
