package logicole.servers.realproperty.dao.lookupdata.installation;

import logicole.common.datamodels.realproperty.lookupdata.installation.EpaRegion;
import logicole.common.datamodels.realproperty.lookupdata.installation.EpaRegionRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;


@Dependent
public class EpaRegionDao extends BaseLookUpDataDao<EpaRegion> {

    private static final String COLLECTION_NAME = "EpaRegion";
    private static final boolean ALLOW_DELETE = true;

    public EpaRegionDao() {
        super(EpaRegion.class, COLLECTION_NAME, EpaRegionRef.class, ALLOW_DELETE);
    }

    public EpaRegion findByCode(String code) {

        Query<EpaRegion> query = getQuery();
        query.field("code").equal(code);
        EpaRegion epaRegion = query.get();

        return epaRegion;
    }

}
