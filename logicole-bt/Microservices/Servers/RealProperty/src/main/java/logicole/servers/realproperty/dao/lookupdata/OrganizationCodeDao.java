package logicole.servers.realproperty.dao.lookupdata;

import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCode;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class OrganizationCodeDao extends BaseLookUpDataDao<OrganizationCode> {

    private static final String COLLECTION_NAME = "OrganizationCode";
    private static final boolean ALLOW_DELETE = true;

    public OrganizationCodeDao() {
        super(OrganizationCode.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public OrganizationCode findByCode(String code) {
        Query<OrganizationCode> query = this.getQuery();
        query.field("code").equal(code);
        return query.get();
    }
}
