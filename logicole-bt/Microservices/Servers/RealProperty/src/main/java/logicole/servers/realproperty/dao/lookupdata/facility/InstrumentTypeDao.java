package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.InstrumentType;
import logicole.common.datamodels.realproperty.lookupdata.facility.InstrumentTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class InstrumentTypeDao extends BaseLookUpDataDao<InstrumentType> {

    private static final String COLLECTION_NAME = "InstrumentType";
    private static final boolean ALLOW_DELETE = true;

    public InstrumentTypeDao() {
        super(InstrumentType.class, COLLECTION_NAME, InstrumentTypeRef.class, ALLOW_DELETE);
    }

    public InstrumentType findByCode(String code) {

        Query<InstrumentType> query = getQuery();
        query.field("code").equal(code);
        return query.get();

    }
}
