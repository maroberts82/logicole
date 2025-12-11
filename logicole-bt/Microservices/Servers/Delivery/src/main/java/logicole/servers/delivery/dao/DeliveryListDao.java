package logicole.servers.delivery.dao;

import logicole.common.datamodels.delivery.DeliveryList;
import org.bson.types.ObjectId;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class DeliveryListDao extends BaseDeliveryDao<DeliveryList> {
    private static final String COLLECTION_NAME = "DeliveryList";
    private static final String INVENTORY_SYSTEM_ID = "inventorySystemId";
    private static final String DATE_STRING = "dateString";
    private static final String STATUS = "status";
    private static final String BUYER_ID = "buyerRef.id";
    private static final String MODIFIED_DATE = "_metadata.modifiedDate";
    private static final String CREATED_DATE = "_metadata.createdDate";
    private static final String IS_HAZARDOUS = "isHazardous";
    private static final String IS_CONTROLLED_ITEM = "isControlledItem";
    private static final String SOURCE = "source";

    public DeliveryListDao() {
        super(DeliveryList.class, COLLECTION_NAME);
    }

    public DeliveryList getLatestGeneratedDeliveryListByBuyer(String buyerId, String inventorySystemId, Boolean isHazardous, Boolean isControlledItem, String source) {
        Query<DeliveryList> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(BUYER_ID).equal(buyerId);
        query.field(STATUS).equal("Generated");
        query.field(SOURCE).equal(source);
        query.field(IS_HAZARDOUS).equal(isHazardous);
        query.field(IS_CONTROLLED_ITEM).equal(isControlledItem);
        query.order(Sort.descending(MODIFIED_DATE));
        query.limit(1);
        return query.get();
    }


    public List<DeliveryList> getGeneratedDeliveryListsByInventorySystemId(String inventorySystemId){
        Query<DeliveryList> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(STATUS).equal("Generated");
        return query.asList();
    }

    public List<DeliveryList> getProcessedDeliveryListsByInventorySystemId(String inventorySystemId, Date todayMinus30days){
        Query<DeliveryList> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(STATUS).equal("Processed");
        query.field(CREATED_DATE).greaterThanOrEq(todayMinus30days);
        return query.asList();
    }

    public List<DeliveryList> getDeliveryListByDateInventorySystemId(String inventorySystemId, String dateString, String buyerId) {
        Query<DeliveryList> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(DATE_STRING).equal(dateString);
        query.field(BUYER_ID).equal(buyerId);

        query.order(Sort.descending("sequence"));
        return query.asList();
    }
}
