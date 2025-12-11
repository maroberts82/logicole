package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.HistoricStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.HistoricStatusRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class HistoricStatusDao extends BaseLookUpDataDao<HistoricStatus> {

    private static final String COLLECTION_NAME = "HistoricStatus";
    private static final boolean ALLOW_DELETE = true;

    public HistoricStatusDao() {
        super(HistoricStatus.class, COLLECTION_NAME, HistoricStatusRef.class, ALLOW_DELETE);
    }

    public HistoricStatus findByCode(String code) {

        Query<HistoricStatus> query = getQuery();
        query.field("code").equal(code);
        HistoricStatus historicStatusDO = query.get();

        return historicStatusDO;
    }
}
