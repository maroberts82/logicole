package logicole.servers.asset.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Collections;

@Dependent
public class BusinessEventHistoryDao extends BaseAssetDao<BusinessEventHistory> {

    private static final String COLLECTION_NAME = "BusinessEventHistory";

    private static final boolean ALLOW_DELETE = false;
    private static final String ASSET_BUSINESS_EVENT_CUSTOMER_REF = "assetBusinessEvent.customerRef";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String ITEM_REF_MANAGED_BY_NODE_REF = "itemRef.managedByNodeRef";
    private static final String FINANCE_ITEM_ITEM_MANAGED_BY_NODE_REF = "financeBusinessEvent.financeItem.item.managedByNodeRef";
    private static final String ITEM_NOMENCLATURE_REF_LIST_MANAGED_BY_NODE_REF =
            "financeBusinessEvent.financeItem.item.nomenclatureRefList.$[element].managedByNodeRef";
    private static final String ITEM_NOMENCLATURE_REF_LIST_MANAGED_BY_NODE_REF_ID =
            "financeBusinessEvent.financeItem.item.nomenclatureRefList.managedByNodeRef.id";
    private static final String ITEM_CATALOG_BUYER_REF_CURRENT_NODE_REF =
            "financeBusinessEvent.financeItem.item.catalog.buyerRef.currentNodeRef";
    private static final String ITEM_CATALOG_BUYER_REF_MANAGED_BY_NODE_REF =
            "financeBusinessEvent.financeItem.item.catalog.buyerRef.managedByNodeRef";
    private static final String ITEM_CATALOG_ITEM_REF_MANAGED_BY_NODE_REF =
            "financeBusinessEvent.financeItem.item.catalog.itemRef.managedByNodeRef";
    private static final String PROJECT_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "financeBusinessEvent.projectCenterRef.fundingSourceRefs.$[element].owningOrg";
    private static final String PROJECT_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "financeBusinessEvent.projectCenterRef.fundingSourceRefs.owningOrg.id";
    private static final String EXPENSE_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "financeBusinessEvent.expenseCenterRef.fundingSourceRefs.$[element].owningOrg";
    private static final String EXPENSE_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "financeBusinessEvent.expenseCenterRef.fundingSourceRefs.owningOrg.id";

    private static final String ELEMENT_MANAGED_BY_NODE_ID_FILTER = "element.managedByNodeRef.id";
    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    public BusinessEventHistoryDao() { super(BusinessEventHistory.class, COLLECTION_NAME, ALLOW_DELETE); }

    public int updateAssetBusinessEventCustomerRefs(OrganizationRef organizationRef) {
        return updateRefs(ASSET_BUSINESS_EVENT_CUSTOMER_REF, organizationRef);
    }

    public int updateManagedByNodeRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateItemRefManagedByNodeRefs(OrganizationRef organizationRef) {
        return updateRefs(ITEM_REF_MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateFinanceItemItemManagedByNodeRefs(OrganizationRef organizationRef) {
        return updateRefs(FINANCE_ITEM_ITEM_MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateNomenclatureRefListManagedByNodeRefs(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(ITEM_NOMENCLATURE_REF_LIST_MANAGED_BY_NODE_REF_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(ITEM_NOMENCLATURE_REF_LIST_MANAGED_BY_NODE_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_MANAGED_BY_NODE_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateItemCatalogBuyerRefCurrentNodeRef(OrganizationRef organizationRef) {
        return updateRefs(ITEM_CATALOG_BUYER_REF_CURRENT_NODE_REF, organizationRef);
    }

    public int updateItemCatalogBuyerRefManagedByNodeRef(OrganizationRef organizationRef) {
        return updateRefs(ITEM_CATALOG_BUYER_REF_MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateItemCatalogItemRefManagedByNodeRef(OrganizationRef organizationRef) {
        return updateRefs(ITEM_CATALOG_ITEM_REF_MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateProjectCenterRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(PROJECT_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(PROJECT_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateExpenseCenterRefFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(EXPENSE_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(EXPENSE_CENTER_REF_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }
}
