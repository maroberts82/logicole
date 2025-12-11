package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimHistoricStatus;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimHistoricStatusDao extends BaseLookUpDataDao<RpimHistoricStatus> {

    private static final String COLLECTION_NAME = "RpimHistoricStatus";
    private static final boolean ALLOW_DELETE = true;

    public RpimHistoricStatusDao() {
        super(RpimHistoricStatus.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimHistoricStatus findByCode(String code) {

        Query<RpimHistoricStatus> query = getQuery();
        query.field("code").equal(code);
        RpimHistoricStatus rpimHistoricStatusDO = query.get();

        return rpimHistoricStatusDO;
    }
}
