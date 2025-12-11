package logicole.servers.realproperty.dao.address;

import logicole.common.datamodels.realproperty.address.AddressStreetType;
import logicole.common.datamodels.realproperty.address.AddressStreetTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class AddressStreetTypeDao extends BaseLookUpDataDao<AddressStreetType> {

    private static final String COLLECTION_NAME = "AddressStreetType";
    private static final boolean ALLOW_DELETE = true;

    public AddressStreetTypeDao() {
        super(AddressStreetType.class, COLLECTION_NAME, AddressStreetTypeRef.class, ALLOW_DELETE);
    }

    public AddressStreetType findByCode(String code) {

        Query<AddressStreetType> query = getQuery();
        query.field("code").equal(code);
        AddressStreetType addressStreetTypeDO = query.get();

        return addressStreetTypeDO;
    }
}
