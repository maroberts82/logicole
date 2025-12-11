package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.RpaSustainability;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaSustainabilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpaSustainabilityDao extends BaseLookUpDataDao<RpaSustainability> {

    private static final String COLLECTION_NAME = "RpaSustainability";
    private static final boolean ALLOW_DELETE = true;

    public RpaSustainabilityDao() {
        super(RpaSustainability.class, COLLECTION_NAME, RpaSustainabilityRef.class, ALLOW_DELETE);
    }

    public RpaSustainability findByCode(String code) {

        Query<RpaSustainability> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public RpaSustainability findByCodeIgnoreCase(String code) {

        Query<RpaSustainability> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }
}
