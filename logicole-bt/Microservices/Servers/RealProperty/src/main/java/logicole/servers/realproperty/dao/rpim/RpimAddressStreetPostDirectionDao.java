package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimAddressStreetPostDirection;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimAddressStreetPostDirectionDao extends BaseLookUpDataDao<RpimAddressStreetPostDirection> {

    private static final String COLLECTION_NAME = "RpimAddressStreetPostDirection";
    private static final boolean ALLOW_DELETE = true;

    public RpimAddressStreetPostDirectionDao() {
        super(RpimAddressStreetPostDirection.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public RpimAddressStreetPostDirection findByCode(String code) {

        Query<RpimAddressStreetPostDirection> query = getQuery();
        query.field("code").equal(code);
        RpimAddressStreetPostDirection rpimAddressStreetPostDirectionDO = query.get();

        return rpimAddressStreetPostDirectionDO;
    }
}
