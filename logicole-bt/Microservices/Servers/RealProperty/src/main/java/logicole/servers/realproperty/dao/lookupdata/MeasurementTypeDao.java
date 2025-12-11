package logicole.servers.realproperty.dao.lookupdata;

import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementType;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class MeasurementTypeDao extends BaseLookUpDataDao<MeasurementType> {

    private static final String COLLECTION_NAME = "MeasurementType";
    private static final boolean ALLOW_DELETE = true;

    public MeasurementTypeDao() {
        super(MeasurementType.class, COLLECTION_NAME, MeasurementTypeRef.class, ALLOW_DELETE);
    }

    public MeasurementType findByName(String name) {
        Query<MeasurementType> query = getQuery();
        query.field("name").equal(name);
        return query.get();
    }
}
