package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimAddressStreetType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimAddressStreetTypeDao extends BaseLookUpDataDao<RpimAddressStreetType> {

    private static final String COLLECTION_NAME = "RpimAddressStreetType";
    private static final boolean ALLOW_DELETE = true;

    public RpimAddressStreetTypeDao() {
        super(RpimAddressStreetType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimAddressStreetType findByCode(String code) {

        Query<RpimAddressStreetType> query = getQuery();
        query.field("code").equal(code);
        RpimAddressStreetType rpimAddressStreetTypeDO = query.get();

        return rpimAddressStreetTypeDO;
    }
}
