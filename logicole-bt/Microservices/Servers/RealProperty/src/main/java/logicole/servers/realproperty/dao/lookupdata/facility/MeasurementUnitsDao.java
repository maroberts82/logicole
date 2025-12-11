package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementUnits;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class MeasurementUnitsDao extends BaseLookUpDataDao<MeasurementUnits> {

    private static final String COLLECTION_NAME = "MeasurementUnits";
    private static final boolean ALLOW_DELETE = true;

    public MeasurementUnitsDao() {
        super(MeasurementUnits.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public MeasurementUnits findByCode(String code) {

        Query<MeasurementUnits> query = getQuery();
        query.field("code").equal(code);
        MeasurementUnits measurementUnits = query.get();

        return measurementUnits;
    }
}
