package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimMetroStatisticalArea;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimMetroStatisticalAreaDao extends BaseLookUpDataDao<RpimMetroStatisticalArea> {

    private static final String COLLECTION_NAME = "RpimMetroStatisticalArea";
    private static final boolean ALLOW_DELETE = true;

    public RpimMetroStatisticalAreaDao() {
        super(RpimMetroStatisticalArea.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimMetroStatisticalArea findByCode(String code) {

        Query<RpimMetroStatisticalArea> query = getQuery();
        query.field("code").equal(code);
        RpimMetroStatisticalArea rpimMetroStatisticalArea = query.get();

        return rpimMetroStatisticalArea;
    }
    
    public RpimMetroStatisticalArea findByCodePlaceAndState(String code, String state, String place) {
        Query<RpimMetroStatisticalArea> query = getQuery();
        query.field("code").equal(code);
        query.field("state").equal(state);
        query.field("place").equal(place);
        
        return query.get();
    }
}
