package logicole.servers.order.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.order.order.OrderInformation;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.order.order.OrderItemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Collections;
import java.util.List;

@Dependent
public class OrderInformationDao extends BaseOrderDao<OrderInformation> {
    private static final String COLLECTION_NAME = "OrderInformation";
    private static final String CATALOG_MANAGED_BY_NODE_REF = "orderItemRefs.catalog.buyerRef.managedByNodeRef";
    private static final String CATALOG_NODE_REF = "orderItemRefs.catalog.buyerRef.currentNodeRef";
    private static final String ITEM_REF_MANAGED_BY_NODE_REF = "orderItemRefs.catalog.itemRef.managedByNodeRef";
    private static final String BUYER_NODE_REF = "buyer.nodeRef";
    private static final String BUYER_MANAGED_BY_NODE_REF = "buyer.managedByNodeRef";

    private static final String FUNDING_SOURCE_REFS_OWNING_ORG =
            "fundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "fundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    private static final String CATALOG_BUYER_REF_MANAGED_BY_NODE_REF =
            "orderItemRefs.$[element].catalog.buyerRef.managedByNodeRef";
    private static final String CATALOG_BUYER_REF_MANAGED_BY_NODE_REF_ID =
            "orderItemRefs.catalog.buyerRef.managedByNodeRef.id";
    private static final String CATALOG_BUYER_REF_MANAGED_BY_NODE_REF_ID_FILTER =
            "element.catalog.buyerRef.managedByNodeRef.id";

    private static final String CATALOG_BUYER_REF_CURRENT_NODE_REF =
            "orderItemRefs.$[element].catalog.buyerRef.currentNodeRef";
    private static final String CATALOG_BUYER_REF_CURRENT_NODE_REF_ID =
            "orderItemRefs.catalog.buyerRef.currentNodeRef.id";
    private static final String CATALOG_BUYER_REF_CURRENT_NODE_REF_ID_FILTER =
            "element.catalog.buyerRef.currentNodeRef.id";

    private static final String CATALOG_ITEM_REF_MANAGED_BY_NODE_REF =
            "orderItemRefs.$[element].catalog.itemRef.managedByNodeRef";
    private static final String CATALOG_ITEM_REF_MANAGED_BY_NODE_REF_ID =
            "orderItemRefs.catalog.itemRef.managedByNodeRef.id";
    private static final String CATALOG_ITEM_REF_MANAGED_BY_NODE_REF_ID_FILTER =
            "element.catalog.itemRef.managedByNodeRef.id";

    public OrderInformationDao() {
        super(OrderInformation.class, COLLECTION_NAME, OrderInformationRef.class);
    }

    public List<OrderInformation> getDlaGsaOrderList() {
        Query<OrderInformation> query = getQuery();
        query.and(
                query.or(
                        query.criteria("seller.sellerTypeRef.sellerType").equal("DLA"),
                        query.criteria("seller.sellerTypeRef.sellerType").equal("GSA")
                ),
                query.criteria("orderItemRefs.0.catalog").exists()
        );

        return query.asList();
    }

    public Integer updateOrderItemRefs(OrderItemRef orderItemRef) {
        return this.updateArrayRefs("orderItemRefs", orderItemRef);
    }

    public Integer removeOrderItem(OrderItemRef orderItemRef) {
        return this.deleteArrayRefs("orderItemRefs", orderItemRef);
    }

    public void updateOrganizationRef(OrganizationRef organizationRef) {
        updateRefs(BUYER_NODE_REF, organizationRef);
        updateRefs(BUYER_MANAGED_BY_NODE_REF, organizationRef);

        updateDeepOrgRef(organizationRef,
                FUNDING_SOURCE_REFS_OWNING_ORG_ID, FUNDING_SOURCE_REFS_OWNING_ORG, ELEMENT_OWNING_ORG_ID_FILTER);

        updateDeepOrgRef(organizationRef,
                CATALOG_BUYER_REF_MANAGED_BY_NODE_REF_ID, CATALOG_BUYER_REF_MANAGED_BY_NODE_REF,
                CATALOG_BUYER_REF_MANAGED_BY_NODE_REF_ID_FILTER);
        updateDeepOrgRef(organizationRef,
                CATALOG_BUYER_REF_CURRENT_NODE_REF_ID, CATALOG_BUYER_REF_CURRENT_NODE_REF,
                CATALOG_BUYER_REF_CURRENT_NODE_REF_ID_FILTER);
        updateDeepOrgRef(organizationRef,
                CATALOG_ITEM_REF_MANAGED_BY_NODE_REF_ID, CATALOG_ITEM_REF_MANAGED_BY_NODE_REF,
                CATALOG_ITEM_REF_MANAGED_BY_NODE_REF_ID_FILTER);
    }

    public int updateDeepOrgRef(OrganizationRef organizationRef, String orgId, String orgRef, String orgIdFilter) {
        String refId = organizationRef.getId();

        Query<OrderInformation> query = getQuery();
        query.field(orgId).equal(refId);

        UpdateOperations<OrderInformation> operations = getDatabaseOperation();
        operations.set(orgRef, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(orgIdFilter, refId)));

        return this.update(query, operations, options);
    }
}
