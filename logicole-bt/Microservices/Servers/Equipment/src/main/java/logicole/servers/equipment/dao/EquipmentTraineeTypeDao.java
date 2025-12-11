package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.EquipmentTraineeType;

import javax.enterprise.context.Dependent;

@Dependent
public class EquipmentTraineeTypeDao extends BaseEquipmentDao<EquipmentTraineeType> {

    private static final String COLLECTION_NAME = "EquipTraineeType";

    public EquipmentTraineeTypeDao() {
        super(EquipmentTraineeType.class, COLLECTION_NAME);
    }
}