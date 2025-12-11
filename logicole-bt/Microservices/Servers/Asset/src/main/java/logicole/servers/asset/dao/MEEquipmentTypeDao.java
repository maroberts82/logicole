package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.MEEquipmentType;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MEEquipmentTypeDao extends BaseAssetDao<MEEquipmentType> {
    private static final String COLLECTION_NAME = "EquipmentType";
    private static final boolean ALLOW_DELETE = false;

    public MEEquipmentTypeDao() {  super(MEEquipmentType.class, COLLECTION_NAME, ALLOW_DELETE); }

    public List<MEEquipmentType> getAllMEEquipmentTypeRecords() {
        Query<MEEquipmentType> query = getQuery();
        return query.asList();
    }
}
