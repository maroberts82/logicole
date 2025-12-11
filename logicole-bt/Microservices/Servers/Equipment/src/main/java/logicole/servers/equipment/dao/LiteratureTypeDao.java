package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.LiteratureType;

import javax.enterprise.context.Dependent;

@Dependent
public class LiteratureTypeDao extends BaseEquipmentDao<LiteratureType> {

    private static final String COLLECTION_NAME = "LiteratureType";

    public LiteratureTypeDao() {
        super(LiteratureType.class, COLLECTION_NAME);
    }
}