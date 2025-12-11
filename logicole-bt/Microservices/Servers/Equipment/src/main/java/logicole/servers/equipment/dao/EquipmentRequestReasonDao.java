package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.EquipmentRequestReason;

import javax.enterprise.context.Dependent;

@Dependent
public class EquipmentRequestReasonDao extends BaseEquipmentDao<EquipmentRequestReason> {

    private static final String COLLECTION_NAME = "EquipRequestReason";

    public EquipmentRequestReasonDao() {
        super(EquipmentRequestReason.class, COLLECTION_NAME);
    }
}
