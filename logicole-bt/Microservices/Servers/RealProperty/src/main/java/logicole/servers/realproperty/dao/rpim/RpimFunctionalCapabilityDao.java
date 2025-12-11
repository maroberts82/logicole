package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimFunctionalCapability;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimFunctionalCapabilityDao extends BaseLookUpDataDao<RpimFunctionalCapability> {

    private static final String COLLECTION_NAME = "RpimFunctionalCapability";
    private static final boolean ALLOW_DELETE = true;

    public RpimFunctionalCapabilityDao() {
        super(RpimFunctionalCapability.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimFunctionalCapability findByCode(String code) {

        Query<RpimFunctionalCapability> query = getQuery();
        query.field("code").equal(code);
        RpimFunctionalCapability rpimFunctionalCapabilityDO = query.get();

        return rpimFunctionalCapabilityDO;
    }
}
