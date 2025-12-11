package logicole.servers.delivery.dao;

import logicole.common.datamodels.delivery.DueOut;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class DueOutDao extends BaseDeliveryDao<DueOut> {

    private static final String COLLECTION_NAME = "DueOut";
    private static final String ENTERPRISE_PRODUCT_IDENTIFIER = "enterpriseProductIdentifier";
    private static final String SELLER_NODE_ID = "sellerRef.currentNodeId";
    private static final String DUE_OUT_QTY = "dueOutQuantity";
    private static final String BACK_ORDERED_QTY = "backOrderQuantity";
    private static final String PASS_THROUGH_INDICATOR = "passThroughIndicator";
    private static final String INVENTORY_SYSTEM_ID = "inventorySystemId";
    private static final String UPDATE_DATE = "updateDate";
    private static final String ITEM_LOCATION_IDENTIFIER = "itemLocationIdentifier";
    private static final String STORAGE_LOCATION_REF_ID = "locationRef.id";
    private static final String FULFILLMENT_REF = "fulfillmentRef";
    private static final String DOCUMENT_NUM = "documentNumber";
    private static final String BACKORDER = "backOrderIndicator";
    private static final String DUEIN = "dueinRef.id";
    private static final String PRIORITY = "PriorityCodeRef.value";
    private static final String DUEOUT_DATE = "updatedDate";
    private static final String DUEIN_REF = "dueinRef";

    public DueOutDao() {
        super(DueOut.class, COLLECTION_NAME);
    }

    public List<DueOut> getDueOutList(String inventorySystemId, String organizationId){
        Query<DueOut> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(SELLER_NODE_ID).equal(organizationId);
        query.field(DUE_OUT_QTY).greaterThan(0);
        query.field(PASS_THROUGH_INDICATOR).equal('N');
        query.order(ENTERPRISE_PRODUCT_IDENTIFIER);
        query.order(UPDATE_DATE);
        return query.asList();
    }

    public List<DueOut> getSumBackOrderQuantityByProduct(String productIdentifier, String organizationId){
        Query<DueOut> query = getQuery();
        query.field(SELLER_NODE_ID).equal(organizationId);
        query.field(ENTERPRISE_PRODUCT_IDENTIFIER).equal(productIdentifier);
        query.field(BACK_ORDERED_QTY).greaterThan(0);

        return query.asList();
    }

    public List<DueOut> getDueOutListByProductId(String productIdentifier, String organizationId) {
        Query<DueOut> query = getQuery();
        query.field(SELLER_NODE_ID).equal(organizationId);
        query.field(ENTERPRISE_PRODUCT_IDENTIFIER).equal(productIdentifier);
        query.field(DUE_OUT_QTY).greaterThan(0);
        return query.asList();
    }

    public List<DueOut> getDueOutBackOrderListByEnterpriseProductIdentifier(String enterpriseProductIdentifier, String inventorySystemId) {
        Query<DueOut> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        return query.asList();
    }

    public List<DueOut> getDueOutListByOrgId(String orgId) {
        Query<DueOut> query = getQuery();
        query.field(SELLER_NODE_ID).equal(orgId);
        query.field(DUE_OUT_QTY).greaterThan(0);
        query.order(ENTERPRISE_PRODUCT_IDENTIFIER);
        return query.asList();
    }

    public List<DueOut> getPassThroughDueOuts(String organizationId) {
        Query<DueOut> query = getQuery();
        query.field(SELLER_NODE_ID).equal(organizationId);
        query.field(PASS_THROUGH_INDICATOR).equal('Y');
        query.field(DUE_OUT_QTY).greaterThan(0);
        query.order(ENTERPRISE_PRODUCT_IDENTIFIER);

        return query.asList();
    }

/*    public List<DueOut> getBackOrderedDueOutListByInventorySystem(String enterpriseProductIdentifier, String inventorySystemId) {
        Query<DueOut> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        query.field(BACK_ORDERED_QTY).greaterThan(0);
        query.field(PASS_THROUGH_INDICATOR).equal('N');
        query.order(UPDATE_DATE);
        return query.asList();
    }*/

    public List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystem(String enterpriseProductIdentifier, String inventorySystemId) {
        Query<DueOut> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        query.field(FULFILLMENT_REF).doesNotExist();
        //get only unlinked dueouts.
        query.field(DUEIN_REF).doesNotExist();
        return query.asList();
    }

    public List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystemAndLocation(String enterpriseProductIdentifier, String inventorySystemId, String itemLocationIdentifier, String storageLocationId) {
        Query<DueOut> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        query.field(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        //TO DO - need to check with purchasing team.
        query.field(ITEM_LOCATION_IDENTIFIER).equal(itemLocationIdentifier);
        query.field(STORAGE_LOCATION_REF_ID).equal(storageLocationId);
        query.field(FULFILLMENT_REF).doesNotExist();
        //get only unlinked dueouts.
        query.field(DUEIN_REF).doesNotExist();
        return query.asList();
    }

    public DueOut getDueOutByDocumentNumber(String documentNumber, String backOrderInd) {
        Query<DueOut> query = getQuery();
        query.field(DOCUMENT_NUM).equal(documentNumber);
        if (backOrderInd == "Y") {
            query.field(BACKORDER).equal(backOrderInd);
        } else {
            query.or(
                    query.criteria(BACKORDER).equal(null),
                    query.criteria(BACKORDER).doesNotExist(),
                    query.criteria(BACKORDER).equal(backOrderInd)
            );
        }
        return query.get();
    }

    public List<DueOut> getDueOutListByDueInId( String id){
        Query<DueOut> query = getQuery();
        query.field(DUEIN).equal(id);
        query.order(Sort.ascending(PRIORITY), Sort.ascending(DUEOUT_DATE));
        return query.asList();
    }
}
