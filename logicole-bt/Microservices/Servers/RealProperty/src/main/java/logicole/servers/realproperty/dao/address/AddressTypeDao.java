package logicole.servers.realproperty.dao.address;

import logicole.common.datamodels.realproperty.address.AddressType;
import logicole.common.datamodels.realproperty.address.AddressTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class AddressTypeDao extends BaseLookUpDataDao<AddressType> {

    private static final String COLLECTION_NAME = "AddressType";
    private static final boolean ALLOW_DELETE = true;

    public AddressTypeDao() {
        super(AddressType.class, COLLECTION_NAME, AddressTypeRef.class, ALLOW_DELETE);
    }

    public AddressType findByCode(String code) {

        Query<AddressType> query = getQuery();
        query.field("code").equal(code);
        AddressType addressTypeDO = query.get();

        return addressTypeDO;
    }
}
