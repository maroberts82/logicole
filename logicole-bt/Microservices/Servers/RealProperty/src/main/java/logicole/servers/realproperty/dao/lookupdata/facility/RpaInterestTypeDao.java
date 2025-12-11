package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.RpaInterestType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaInterestTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpaInterestTypeDao extends BaseLookUpDataDao<RpaInterestType> {

    private static final String COLLECTION_NAME = "RpaInterestType";
    private static final boolean ALLOW_DELETE = true;

    public RpaInterestTypeDao() {
        super(RpaInterestType.class, COLLECTION_NAME, RpaInterestTypeRef.class, ALLOW_DELETE);
    }

    public RpaInterestType findByCode(String code) {

        Query<RpaInterestType> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public RpaInterestType findByCodeIgnoreCase(String code) {

        Query<RpaInterestType> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }
}
