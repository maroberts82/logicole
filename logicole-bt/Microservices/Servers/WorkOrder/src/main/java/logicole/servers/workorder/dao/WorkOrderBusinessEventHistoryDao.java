package logicole.servers.workorder.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Collections;

@Dependent
public class WorkOrderBusinessEventHistoryDao extends BaseWorkOrderDao<BusinessEventHistory>{
    private static final String COLLECTION_NAME = "BusinessEventHistory";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    private static final String EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "workOrderBusinessEvent.realPropertyProjectFund.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "workOrderBusinessEvent.realPropertyProjectFund.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "workOrderBusinessEvent.realPropertyProjectFund.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "workOrderBusinessEvent.realPropertyProjectFund.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    public WorkOrderBusinessEventHistoryDao() {
        super(BusinessEventHistory.class, COLLECTION_NAME, true);
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateExpenseFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateProjectFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }
}
