package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.RpaType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpaTypeDao extends BaseLookUpDataDao<RpaType> {

    private static final String COLLECTION_NAME = "RpaType";
    private static final boolean ALLOW_DELETE = true;

    public RpaTypeDao() {
        super(RpaType.class, COLLECTION_NAME, RpaTypeRef.class, ALLOW_DELETE);
    }

    public RpaType findByCode(String code) {

        Query<RpaType> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public RpaType findByCodeIgnoreCase(String code) {

        Query<RpaType> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }
}
