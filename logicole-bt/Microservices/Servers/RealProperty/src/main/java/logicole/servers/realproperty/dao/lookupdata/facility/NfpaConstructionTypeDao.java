package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.NfpaConstructionType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class NfpaConstructionTypeDao extends BaseLookUpDataDao<NfpaConstructionType> {

    private static final String COLLECTION_NAME = "NfpaConstructionType";
    private static final boolean ALLOW_DELETE = true;

    public NfpaConstructionTypeDao() {
        super(NfpaConstructionType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public NfpaConstructionType findByName(String name) {
        Query<NfpaConstructionType> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }
}
