package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimAsset;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class RpimAssetDao extends BaseRealPropertyDao<RpimAsset> {
    private static final String COLLECTION_NAME = "RpimAsset";

    public RpimAssetDao() {
        super(RpimAsset.class, COLLECTION_NAME);
    }

    public RpimAsset findByRpuid(String rpuid) throws ApplicationException {
        RpimAsset retVal = null;

        Query<RpimAsset> query = getQuery();
        query.field("realPropertyUniqueIdentifier").equal(rpuid);

        List<RpimAsset> rpimAssetList = query.asList();
        if(rpimAssetList == null || rpimAssetList.size() > 1){
            throw new ApplicationException("No rows or too many rows");
        }

        if (!rpimAssetList.isEmpty()){
            retVal = rpimAssetList.get(0);
        }

        return retVal;
    }

}
