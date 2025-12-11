package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.EquipmentOptionCategory;

import javax.enterprise.context.Dependent;

@Dependent
public class EquipmentOptionCategoryDao extends BaseEquipmentDao<EquipmentOptionCategory> {

    private static final String COLLECTION_NAME = "EquipmentOptionCategory";

    public EquipmentOptionCategoryDao() {
        super(EquipmentOptionCategory.class, COLLECTION_NAME);
    }
}