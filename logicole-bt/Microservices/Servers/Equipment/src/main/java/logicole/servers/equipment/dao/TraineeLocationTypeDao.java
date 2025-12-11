package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.TraineeLocationType;

import javax.enterprise.context.Dependent;

@Dependent
public class TraineeLocationTypeDao extends BaseEquipmentDao<TraineeLocationType> {

    private static final String COLLECTION_NAME = "TraineeLocationType";

    public TraineeLocationTypeDao() {
        super(TraineeLocationType.class, COLLECTION_NAME);
    }
}