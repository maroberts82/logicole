package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimRpaOperationalStatus;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimRpaOperationalStatusDao extends BaseLookUpDataDao<RpimRpaOperationalStatus> {

    private static final String COLLECTION_NAME = "RpimRpaOperationalStatus";
    private static final boolean ALLOW_DELETE = true;

    public RpimRpaOperationalStatusDao() {
        super(RpimRpaOperationalStatus.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimRpaOperationalStatus findByCode(String code) {

        Query<RpimRpaOperationalStatus> query = getQuery();
        query.field("code").equal(code);
        RpimRpaOperationalStatus rpimRpaOperationalStatusDO = query.get();

        return rpimRpaOperationalStatusDO;
    }
}
