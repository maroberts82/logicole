package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimFacility;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class RpimFacilityDao extends BaseLookUpDataDao<RpimFacility> {

    private static final String COLLECTION_NAME = "RpimFacility";
    private static final boolean ALLOW_DELETE = true;

    public RpimFacilityDao() {
        super(RpimFacility.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimFacility findByRpuid(String rpuId) {

        RpimFacility retVal = null;

        Query<RpimFacility> query = getQuery();
        query.field("realPropertyUniqueIdentifier").equal(rpuId);

        List<RpimFacility> rpimFacilityList = query.asList();

        if (!rpimFacilityList.isEmpty()){
            retVal = rpimFacilityList.get(0);
        }

        return retVal;
    }

}
