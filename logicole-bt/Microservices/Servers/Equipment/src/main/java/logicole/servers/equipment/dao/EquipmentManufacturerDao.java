package logicole.servers.equipment.dao;

import logicole.common.datamodels.equipment.request.EquipmentManufacturer;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class EquipmentManufacturerDao extends BaseEquipmentDao<EquipmentManufacturer> {

    private static final String COLLECTION_NAME = "EquipManufacturer";

    public EquipmentManufacturerDao() {
        super(EquipmentManufacturer.class, COLLECTION_NAME);
    }

    public List<EquipmentManufacturer> findCodeAndText() {
        Query query = this.getQuery();
        query.project("organizationNm", true)
                .field("deleteInd").equal("N");

        return query.asList();
    }
}