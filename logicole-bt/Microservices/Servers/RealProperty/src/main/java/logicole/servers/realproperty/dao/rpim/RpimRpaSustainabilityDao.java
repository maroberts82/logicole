package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimRpaSustainability;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimRpaSustainabilityDao extends BaseLookUpDataDao<RpimRpaSustainability> {

    private static final String COLLECTION_NAME = "RpimRpaSustainability";
    private static final boolean ALLOW_DELETE = true;

    public RpimRpaSustainabilityDao() {
        super(RpimRpaSustainability.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimRpaSustainability findByCode(String code) {

        Query<RpimRpaSustainability> query = getQuery();
        query.field("code").equal(code);
        RpimRpaSustainability rpimRpaSustainabilityDO = query.get();

        return rpimRpaSustainabilityDO;
    }
}
