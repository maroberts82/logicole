package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.OccupancyType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class OccupancyTypeDao extends BaseLookUpDataDao<OccupancyType> {

    private static final String COLLECTION_NAME = "OccupancyType";
    private static final boolean ALLOW_DELETE = true;

    public OccupancyTypeDao() {
        super(OccupancyType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public OccupancyType findByType(String code) {
        Query<OccupancyType> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        return query.get();
    }
}
