package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.EquipmentMountingType;

import javax.enterprise.context.Dependent;

@Dependent
public class EquipmentMountingTypeDao extends BaseEquipmentDao<EquipmentMountingType> {

    private static final String COLLECTION_NAME = "EquipMountingType";

    public EquipmentMountingTypeDao() {
        super(EquipmentMountingType.class, COLLECTION_NAME);
    }
}