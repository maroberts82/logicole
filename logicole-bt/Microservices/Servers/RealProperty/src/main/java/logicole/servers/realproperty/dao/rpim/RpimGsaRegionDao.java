package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimGsaRegion;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimGsaRegionDao extends BaseLookUpDataDao<RpimGsaRegion> {

    private static final String COLLECTION_NAME = "RpimGsaRegion";
    private static final boolean ALLOW_DELETE = true;

    public RpimGsaRegionDao() {
        super(RpimGsaRegion.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimGsaRegion findByCode(String code) {

        Query<RpimGsaRegion> query = getQuery();
        query.field("code").equal(code);
        RpimGsaRegion rpimGsaRegion = query.get();

        return rpimGsaRegion;
    }
}
