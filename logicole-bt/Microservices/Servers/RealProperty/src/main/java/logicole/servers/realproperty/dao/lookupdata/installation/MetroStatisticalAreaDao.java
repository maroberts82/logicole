package logicole.servers.realproperty.dao.lookupdata.installation;

import logicole.common.datamodels.realproperty.lookupdata.installation.MetroStatisticalArea;
import logicole.common.datamodels.realproperty.lookupdata.installation.MetroStatisticalAreaRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class MetroStatisticalAreaDao extends BaseLookUpDataDao<MetroStatisticalArea> {

    private static final String COLLECTION_NAME = "MetroStatisticalArea";
    private static final boolean ALLOW_DELETE = true;

    public MetroStatisticalAreaDao() {
        super(MetroStatisticalArea.class, COLLECTION_NAME, MetroStatisticalAreaRef.class, ALLOW_DELETE);
    }

    public MetroStatisticalArea findByCode(String code) {

        Query<MetroStatisticalArea> query = getQuery();
        query.field("code").equal(code);
        MetroStatisticalArea metroStatisticalArea = query.get();

        return metroStatisticalArea;
    }
}
