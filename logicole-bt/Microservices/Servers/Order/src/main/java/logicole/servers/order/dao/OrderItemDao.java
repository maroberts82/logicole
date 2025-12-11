package logicole.servers.order.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.order.order.OrderItem;
import logicole.common.datamodels.order.order.OrderItemRef;
import logicole.common.datamodels.order.order.OrderReviewStatus;
import logicole.common.datamodels.order.order.PurchasingStatus;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class OrderItemDao extends BaseOrderDao<OrderItem> {

    private static final String COLLECTION_NAME = "OrderItem";
    private static final String CATALOG_PURCHASE_ASSEMBLAGE_REF_ID = "catalogPurchase.assemblageRef.id";

    private static final String CATALOG_BUYER_REF_CURRENT_NODE_REF = "catalogPurchase.catalog.buyerRef.currentNodeRef";
    private static final String CATALOG_BUYER_REF_MANAGED_BY_NODE_REF = "catalogPurchase.catalog.buyerRef.managedByNodeRef";

    private static final String CATALOG_ITEM_REF_MANAGED_BY_NODE_REF = "catalogPurchase.catalog.itemRef.managedByNodeRef";
    private static final String ITEM_MANAGED_BY_NODE_REF = "catalogPurchase.item.managedByNodeRef";

    private static final String ORDER_INFORMATION_REF_BUYER_REF_CURRENT_NODE_REF = "orderInformationRef.buyerRef.currentNodeRef";
    private static final String ORDER_INFORMATION_REF_BUYER_REF_MANAGED_BY_NODE_REF = "orderInformationRef.buyerRef.managedByNodeRef";

    private static final String FUNDING_SOURCE_REFS_OWNING_ORG =
            "fundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "fundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    private static final String ORDER_INFORMATION_FUNDING_SOURCE_REFS_OWNING_ORG =
            "orderInformationRef.fundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String ORDER_INFORMATION_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "orderInformationRef.fundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String CATALOG_PURCHASE_ASSEMBLAGE_REF_CURRENT_NODE_REF = "catalogPurchase.assemblageRef.customerNodeRef";
    private static final String CATALOG_PURCHASE_ASSEMBLAGE_REF_MANAGED_BY_NODE_REF = "catalogPurchase.assemblageRef.managedByNodeRef";

    public OrderItemDao() {
        super(OrderItem.class, COLLECTION_NAME, OrderItemRef.class);
    }

    public List<OrderItem> getOrderItemsByOrderInformationId(String orderInformationId) {
        Query<OrderItem> query = getQuery();
        query.field("orderInformationRef.id").equal(orderInformationId);
        return query.asList();
    }

    public List<OrderItem> getOrdersByBuyerId(String buyerId) {
        Query<OrderItem> query = getQuery();
        query.field("orderInformation.buyer._id").equal(new ObjectId(buyerId));
        return query.asList();
    }

    public List<OrderItem> getOrdersByUserId(String userId) {
        Query<OrderItem> query = getQuery();
        query.field("orderInformation.createdBy.id").equal(userId);
        return query.asList();
    }

    public List<OrderItem> getOrdersByItemIds(List<String> itemIds) {
        List<ObjectId> objectIdList = itemIds.stream().map(s -> new ObjectId(s)).collect(Collectors.toList());
        Query<OrderItem> query = getQuery();
        query.field("catalog._id").in(objectIdList);
        return query.asList();
    }

    public List<OrderItem> getOrderItemsByAssemblageAndItemId(String assemblageId, String itemId) {
        Query<OrderItem> query = getQuery();
        query.criteria(CATALOG_PURCHASE_ASSEMBLAGE_REF_ID).equal(assemblageId);
        query.criteria("catalogPurchase.catalog.itemRef.id").equal(itemId);
        return query.asList();
    }

    public Integer updateOrderInformationRefInOrderItemInfo(OrderInformationRef orderInformationRef){
        Query<OrderItem> query = getQuery();
        query.field("orderInformationRef.id").equal(orderInformationRef.getId());
        UpdateOperations<OrderItem> op = getDatabaseOperation();
        op.set("orderInformationRef", orderInformationRef);
        return this.update(query, op);
    }

    public OrderItem getOrderItemByContractInformation(String contractNumber, String callNumber, Integer orderLineNumber) {
        Query<OrderItem> query = getQuery();
        query.criteria("orderInformationRef.contractNumber").equal(contractNumber);
        query.criteria("orderInformationRef.callNumber").equal(callNumber);
        query.criteria("orderLineNumber").equal(orderLineNumber);
        return query.get();
    }

    public void addOrderItemStatus(String orderItemId, PurchasingStatus purchasingStatus) {
        UpdateOperations<OrderItem> op = getDatabaseOperation();
        op.push("purchasingStatuses", purchasingStatus);
        findOneAndUpdate(orderItemId, op);
    }

    public List<OrderItem> getPendingOrderItems() {
        Query<OrderItem> query = getQuery();
        query.field("orderReviewStatus").equal(OrderReviewStatus.PENDING.displayText);
        return query.asList();
    }

    public OrderItem getOrderItemByDocumentNumber(String documentNumber) {
        Query<OrderItem> query = getQuery();
        query.criteria("documentNumber").equal(documentNumber);
        query.criteria("remainingQuantity").greaterThan(0);
        return query.get();
    }

    public List<OrderItem> getPendingOrderItemsByBuyerAndSeller(String buyerId, String sellerId) {
        Query<OrderItem> query = getQuery();
        query.field("catalogPurchase.catalog.buyerRef.id").equal(buyerId);
        query.field("catalogPurchase.catalog.sellerRef.id").equal(sellerId);
        query.field("orderReviewStatus").equal(OrderReviewStatus.PENDING.displayText);
        return query.asList();
    }

    public int deleteOrderItemsForAssemblages(List<String> assemblageIds) {
        int docsDeleted = 0;
        DeleteResult deleteResult = null;
        Query<OrderItem> query = this.getQuery();
        for (String assemblageId: assemblageIds) {
            query.criteria(CATALOG_PURCHASE_ASSEMBLAGE_REF_ID).equal(assemblageId);
            query.criteria("remainingQuantity").equal(0);
            deleteResult = deleteMany(query.getFilter());
            docsDeleted += deleteResult.getDeletedCount();
        }
        return docsDeleted;
    }

    public List<OrderItem> getOrderItemsByAssemblageId(String assemblageId) {
        Query<OrderItem> query = getQuery();
        query.criteria(CATALOG_PURCHASE_ASSEMBLAGE_REF_ID).equal(assemblageId);
        return query.asList();
    }

    public void updateOrganizationRef(OrganizationRef organizationRef) {
        updateRefs(ORDER_INFORMATION_REF_BUYER_REF_CURRENT_NODE_REF, organizationRef);
        updateRefs(ORDER_INFORMATION_REF_BUYER_REF_MANAGED_BY_NODE_REF, organizationRef);

        updateRefs(CATALOG_BUYER_REF_CURRENT_NODE_REF, organizationRef);
        updateRefs(CATALOG_BUYER_REF_MANAGED_BY_NODE_REF, organizationRef);
        updateRefs(CATALOG_ITEM_REF_MANAGED_BY_NODE_REF, organizationRef);
        updateRefs(ITEM_MANAGED_BY_NODE_REF, organizationRef);

        updateDeepOrgRef(organizationRef,
                FUNDING_SOURCE_REFS_OWNING_ORG_ID, FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                ORDER_INFORMATION_FUNDING_SOURCE_REFS_OWNING_ORG_ID, ORDER_INFORMATION_FUNDING_SOURCE_REFS_OWNING_ORG,
                ELEMENT_OWNING_ORG_ID_FILTER);

        updateRefs(CATALOG_PURCHASE_ASSEMBLAGE_REF_MANAGED_BY_NODE_REF, organizationRef);
        updateRefs(CATALOG_PURCHASE_ASSEMBLAGE_REF_CURRENT_NODE_REF, organizationRef);
    }

    public int updateDeepOrgRef(OrganizationRef organizationRef, String orgId, String orgRef, String orgIdFilter) {
        String refId = organizationRef.getId();

        Query<OrderItem> query = getQuery();
        query.field(orgId).equal(refId);

        UpdateOperations<OrderItem> operations = getDatabaseOperation();
        operations.set(orgRef, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(orgIdFilter, refId)));

        return this.update(query, operations, options);
    }

    public int updateOrganizationRef(String fieldName, OrganizationRef ref){
        Query<OrderItem> query = getQuery();
        query.criteria(fieldName + ".id").equal(ref.id);
        UpdateOperations<OrderItem> databaseOperation = getDatabaseOperation();
        databaseOperation.set(fieldName + ".ancestry", ref.ancestry);
        return update(query, databaseOperation);
    }
}
