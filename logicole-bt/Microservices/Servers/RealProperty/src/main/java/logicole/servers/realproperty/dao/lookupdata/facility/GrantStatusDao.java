package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.GrantStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.GrantStatusRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class GrantStatusDao extends BaseLookUpDataDao<GrantStatus> {
    private static final String COLLECTION_NAME = "GrantStatus";
    private static final boolean ALLOW_DELETE = true;

    public GrantStatusDao() {
        super(GrantStatus.class, COLLECTION_NAME, GrantStatusRef.class, ALLOW_DELETE);
    }

    public GrantStatus findByCode(String code) {
        Query<GrantStatus> query = getQuery();
        query.field("code").equal(code);
        return query.get();

    }
}
