package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimGrant;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class RpimGrantDao extends BaseRealPropertyDao<RpimGrant> {
    private static final String COLLECTION_NAME = "RpimGrant";

    public RpimGrantDao() {
        super(RpimGrant.class, COLLECTION_NAME);
    }

    public RpimGrant findByRpuid(String rpuid) throws ApplicationException {
        RpimGrant retVal = null;

        Query<RpimGrant> query = getQuery();
        query.field("realPropertyUniqueIdentifier").equal(rpuid);

        List<RpimGrant> rpimGrantList = query.asList();
        if(rpimGrantList == null || rpimGrantList.size() > 1){
            throw new ApplicationException("No rows or too many rows");
        }

        if (!rpimGrantList.isEmpty()){
            retVal = rpimGrantList.get(0);
        }

        return retVal;
    }
}
