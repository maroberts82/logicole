package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FulfillmentDao extends BaseSaleDao<Fulfillment> {

    private static final String COLLECTION_NAME = "Fulfillment";

    public FulfillmentDao() {
        super(Fulfillment.class, COLLECTION_NAME);
    }

    public Fulfillment findById(String id) {
        Query<Fulfillment> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        return query.get();
    }

    public List<Fulfillment> getFulfillmentList(String inventoryOwnerId){
        Query<Fulfillment> query = getQuery();
        query.filter("inventoryOwnerId", inventoryOwnerId);
        return query.asList();
    }

    public List<Fulfillment> getFulfillmentListByOrderId(String orderId){
        Query<Fulfillment> query = getQuery();
//        query.filter("orderRef.id", orderId);
        query.field("orderRef.id").equal(orderId);
        return query.asList();
    }

}