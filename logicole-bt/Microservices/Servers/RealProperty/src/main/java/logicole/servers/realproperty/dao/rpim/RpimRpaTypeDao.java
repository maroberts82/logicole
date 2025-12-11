package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimRpaType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimRpaTypeDao extends BaseLookUpDataDao<RpimRpaType> {

    private static final String COLLECTION_NAME = "RpimRpaType";
    private static final boolean ALLOW_DELETE = true;

    public RpimRpaTypeDao() {
        super(RpimRpaType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimRpaType findByCode(String code) {

        Query<RpimRpaType> query = getQuery();
        query.field("code").equal(code);
        RpimRpaType rpimRpaTypeDO = query.get();

        return rpimRpaTypeDO;
    }
}
