package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.EPickListStatus;
import logicole.common.datamodels.inventory.PickList;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class PickListDao extends BaseInventoryDao<PickList> {

    public static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "PickList";
    private static final String INVENTORY_SYSTEM_ID = "inventorySystemId";
    private static final String STATUS = "status";
    private static final String DATE_STRING = "dateString";

    public PickListDao() {
        super(PickList.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<PickList> getPickListsByInventorySystemId(String inventorySystemId) {
        Query<PickList> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(STATUS).equal(EPickListStatus.GENERATED.toString());
        return query.asList();
    }

    public List<PickList> getConfirmedPickListsByInventorySystemId(String inventorySystemId) {
        Query<PickList> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(STATUS).equal(EPickListStatus.CONFIRMED.toString());
        return query.asList();
    }

    public List<PickList> getPicklistBySystemDateAndSequence(String inventorySystemId, String dateString) {
        Query<PickList> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(DATE_STRING).equal(dateString);
        query.order(Sort.descending("sequence"));
        return query.asList();
    }


}
