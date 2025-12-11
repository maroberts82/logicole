package logicole.servers.order.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Collections;

@Dependent
public class OrderBusinessEventHistoryDao extends BaseOrderDao<BusinessEventHistory>{
    private static final String COLLECTION_NAME = "BusinessEventHistory";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String ITEM_REF_MANAGED_BY_NODE_REF = "itemRef.managedByNodeRef";
    private static final String FUNDING_SOURCE_REFS_OWNING_ORG =
            "orderBusinessEvent.fundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "orderBusinessEvent.fundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    public OrderBusinessEventHistoryDao() {
        super(BusinessEventHistory.class, COLLECTION_NAME);
    }

    public void updateOrganizationRef(OrganizationRef organizationRef) {
        updateRefs(MANAGED_BY_NODE_REF, organizationRef);
        updateRefs(ITEM_REF_MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }
}
