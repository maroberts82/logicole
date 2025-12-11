package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.FunctionalCapability;
import logicole.common.datamodels.realproperty.lookupdata.facility.FunctionalCapabilityRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class FunctionalCapabilityDao extends BaseLookUpDataDao<FunctionalCapability> {

    private static final String COLLECTION_NAME = "FunctionalCapability";
    private static final boolean ALLOW_DELETE = true;

    public FunctionalCapabilityDao() {
        super(FunctionalCapability.class, COLLECTION_NAME, FunctionalCapabilityRef.class, ALLOW_DELETE);
    }

    public FunctionalCapability findByCode(String code) {

        Query<FunctionalCapability> query = getQuery();
        query.field("code").equal(code);
        FunctionalCapability functionalCapabilityDO = query.get();

        return functionalCapabilityDO;
    }
}
