package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.FacCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacCodeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class FacCodeDao extends BaseLookUpDataDao<FacCode> {

    private static final String COLLECTION_NAME = "FacCode";
    private static final boolean ALLOW_DELETE = true;

    public FacCodeDao() {
        super(FacCode.class, COLLECTION_NAME, FacCodeRef.class, ALLOW_DELETE);
    }

    public FacCode findByCode(String code) {

        Query<FacCode> query = getQuery();
        query.field("code").equal(code);

        return query.get();
    }

    public FacCode findByCodeIgnoreCase(String code) {

        Query<FacCode> query = getQuery();
        query.field("code").equalIgnoreCase(code);

        return query.get();
    }
}