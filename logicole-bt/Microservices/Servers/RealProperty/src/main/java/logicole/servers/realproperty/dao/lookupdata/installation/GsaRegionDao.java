package logicole.servers.realproperty.dao.lookupdata.installation;

import logicole.common.datamodels.realproperty.lookupdata.installation.GsaRegion;
import logicole.common.datamodels.realproperty.lookupdata.installation.GsaRegionRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class GsaRegionDao extends BaseLookUpDataDao<GsaRegion> {

    private static final String COLLECTION_NAME = "GsaRegion";
    private static final boolean ALLOW_DELETE = true;

    public GsaRegionDao() {
        super(GsaRegion.class, COLLECTION_NAME, GsaRegionRef.class, ALLOW_DELETE);
    }

    public GsaRegion findByCode(String code) {

        Query<GsaRegion> query = getQuery();
        query.field("code").equal(code);
        GsaRegion gsaRegion = query.get();

        return gsaRegion;
    }
}
