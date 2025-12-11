package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimEpaRegion;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimEpaRegionDao extends BaseLookUpDataDao<RpimEpaRegion> {

    private static final String COLLECTION_NAME = "RpimEpaRegion";
    private static final boolean ALLOW_DELETE = true;

    public RpimEpaRegionDao() {
        super(RpimEpaRegion.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimEpaRegion findByCode(String code) {

        Query<RpimEpaRegion> query = getQuery();
        query.field("code").equal(code);
        RpimEpaRegion rpimEpaRegion = query.get();

        return rpimEpaRegion;
    }
}
