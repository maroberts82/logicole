package logicole.servers.realproperty.dao.address;

import logicole.common.datamodels.realproperty.address.AddressStreetPostDirection;
import logicole.common.datamodels.realproperty.address.AddressStreetPostDirectionRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class AddressStreetPostDirectionDao extends BaseLookUpDataDao<AddressStreetPostDirection> {

    private static final String COLLECTION_NAME = "AddressStreetPostDirection";
    private static final boolean ALLOW_DELETE = true;

    public AddressStreetPostDirectionDao() {
        super(AddressStreetPostDirection.class, COLLECTION_NAME, AddressStreetPostDirectionRef.class, ALLOW_DELETE);
    }

    public AddressStreetPostDirection findByCode(String code) {

        Query<AddressStreetPostDirection> query = getQuery();
        query.field("code").equal(code);
        AddressStreetPostDirection addressStreetPostDirectionDO = query.get();

        return addressStreetPostDirectionDO;
    }
}
