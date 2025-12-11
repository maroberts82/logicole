package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.space.lookupdata.EMeasurementUnitData;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class EMeasurementUnitDataDao extends BaseSpaceDao<EMeasurementUnitData> {

    private static final String COLLECTION_NAME = "EMeasurementUnitData";

    public EMeasurementUnitDataDao() {
        super(EMeasurementUnitData.class, COLLECTION_NAME);
    }

}
