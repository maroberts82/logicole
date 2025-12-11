package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.technician.MasterTrainingRecord;
import logicole.common.datamodels.maintenance.technician.MasterTrainingRecordRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MasterTrainingRecordDao extends BaseMaintenanceDao<MasterTrainingRecord> {
    private static final String COLLECTION_NAME = "MasterTrainingRecord";
    private static final boolean ALLOW_DELETE = true;
    private static final String MANAGED_BY_NODE_REF_ID = "managedByNodeRef.id";


    public MasterTrainingRecordDao() {
        super(MasterTrainingRecord.class, COLLECTION_NAME, MasterTrainingRecordRef.class, ALLOW_DELETE);
    }

    public List<MasterTrainingRecord> getMasterTrainingRecords(String nodeId) {
        Query<MasterTrainingRecord> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).contains(nodeId);
        return query.asList();
    }

}
