package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.EquipmentRequestType;

import javax.enterprise.context.Dependent;

@Dependent
public class EquipmentRequestTypeDao extends BaseEquipmentDao<EquipmentRequestType> {

    private static final String COLLECTION_NAME = "EquipRequestType";

    public EquipmentRequestTypeDao() {
        super(EquipmentRequestType.class, COLLECTION_NAME);
    }
}
