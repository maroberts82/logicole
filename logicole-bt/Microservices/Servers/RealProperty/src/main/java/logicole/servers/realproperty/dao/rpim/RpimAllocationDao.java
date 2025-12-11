package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimAllocation;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class RpimAllocationDao extends BaseLookUpDataDao<RpimAllocation> {

    private static final String COLLECTION_NAME = "RpimAllocation";
    private static final boolean ALLOW_DELETE = true;

    public RpimAllocationDao() {
        super(RpimAllocation.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<RpimAllocation> findByRpuid(String rpuId) {

        Query<RpimAllocation> query = getQuery();
        query.field("realPropertyUniqueIdentifier").equal(rpuId);
        List<RpimAllocation> rpimAllocation = query.asList();

        return rpimAllocation;
    }
}
