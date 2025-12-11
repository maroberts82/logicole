package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimRpaInterestType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimRpaInterestTypeDao extends BaseLookUpDataDao<RpimRpaInterestType> {

    private static final String COLLECTION_NAME = "RpimRpaInterestType";
    private static final boolean ALLOW_DELETE = true;

    public RpimRpaInterestTypeDao() {
        super(RpimRpaInterestType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimRpaInterestType findByCode(String code) {

        Query<RpimRpaInterestType> query = getQuery();
        query.field("code").equal(code);
        RpimRpaInterestType rpimRpaInterestTypeDO = query.get();

        return rpimRpaInterestTypeDO;
    }
}
