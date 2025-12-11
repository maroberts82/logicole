package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.RpaOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaOperationalStatusRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpaOperationalStatusDao extends BaseLookUpDataDao<RpaOperationalStatus> {

    private static final String COLLECTION_NAME = "RpaOperationalStatus";
    private static final boolean ALLOW_DELETE = true;

    public RpaOperationalStatusDao() {
        super(RpaOperationalStatus.class, COLLECTION_NAME, RpaOperationalStatusRef.class, ALLOW_DELETE);
    }

    public RpaOperationalStatus findByCode(String code) {

        Query<RpaOperationalStatus> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public RpaOperationalStatus findByCodeIgnoreCase(String code) {

        Query<RpaOperationalStatus> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }
}
