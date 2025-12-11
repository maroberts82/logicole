package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimAcquisition;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimAcquisitionDao extends BaseLookUpDataDao<RpimAcquisition> {

    private static final String COLLECTION_NAME = "RpimAcquisition";
    private static final boolean ALLOW_DELETE = true;

    public RpimAcquisitionDao() {
        super(RpimAcquisition.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimAcquisition findByRpuid(String rpuId) {

        Query<RpimAcquisition> query = getQuery();
        query.field("realPropertyUniqueIdentifier").equal(rpuId);
        RpimAcquisition rpimAcquisition = query.get();

        return rpimAcquisition;
    }
}
