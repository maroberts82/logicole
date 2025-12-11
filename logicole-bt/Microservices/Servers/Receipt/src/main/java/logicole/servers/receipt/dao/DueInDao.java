package logicole.servers.receipt.dao;

import logicole.common.datamodels.receipt.DueIn;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;
import java.util.regex.Pattern;


@Dependent
public class DueInDao extends BaseReceiptDao<DueIn> {

    private static final String COLLECTION_NAME = "DueIn";
    private static final String BUYER_ID = "buyerRef.id";
    private static final String DOCUMENT_NUM = "documentNumber";
    private static final String ORDER_ITEM_LINE_ID = "orderItemLineId";

    public DueInDao() {
        super(DueIn.class,COLLECTION_NAME,true);

    }

    public List<DueIn> getDueInsByBuyerId(String id){
        Query<DueIn> query = getQuery();
        query.field(BUYER_ID).equal(id);
        return query.asList();
    }

    public List<DueIn> getAllDueIns(){
        Query<DueIn> query = getQuery();
        return query.asList();
    }


    public List<DueIn> getDueInsBySellerId(String id){
        Query<DueIn> query = getQuery();
        query.field("sellerRef.id").equal(id);

        return query.asList();
    }

    public List<DueIn> getDueInsByPartialEnterpriseProductIdentifier(String partialProductIdentifier) {
        Query<DueIn> query = this.getQuery();
        //query.field("organizationIdentifier").equal(organizationIdentifier);
        query.field("customerItemSourcing.enterpriseProductIdentifier").startsWith(partialProductIdentifier);
        return query.asList();
    }

    public List<DueIn> getDueInsByOrderId(String orderId) {
        Query<DueIn> query = getQuery();
        query.field("orderRef.id").equal(orderId);

        return query.asList();
    }

    public DueIn getDueInByOrderLineId(String id) {
        Query<DueIn> query = getQuery();
        query.field(ORDER_ITEM_LINE_ID).equal(id);

        return query.get();
    }

    public List<DueIn> getDueInListbyProductId(String productIdentifier, String buyerId){
        Query<DueIn> query = getQuery();
        query.field(BUYER_ID).equal(buyerId);
        query.field("catalog.itemRef.enterpriseProductIdentifier").equal(productIdentifier);
        query.field("quantity").greaterThan(0);
        // query.order("enterpriseProductIdentifier");
        return query.asList();
    }

    public List<DueIn> getDueInsByBuyerIdAndItemId(String buyerId, String itemId) {
        Query<DueIn> query = getQuery();
        query.field(BUYER_ID).equal(buyerId);
        query.field("customerItemSourcing.itemRef.id").equal(itemId);

        return query.asList();
    }

    public DueIn getDueInByDocumentNumber(String documentNumber, String buyerId, String fulfillmentRefOrderLineItemId) {
        Query<DueIn> query = getQuery();
        query.field(DOCUMENT_NUM).equal(documentNumber);
        query.field(BUYER_ID).equal(buyerId);
        query.field(ORDER_ITEM_LINE_ID).equal(fulfillmentRefOrderLineItemId);
        return query.get();
    }
}
