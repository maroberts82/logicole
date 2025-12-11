package logicole.servers.realpropertyproject.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Collections;

@Dependent
public class BusinessEventHistoryDao extends BaseProjectDao<BusinessEventHistory> {

    private static final String COLLECTION_NAME = "BusinessEventHistory";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "rpProjectBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "rpProjectBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "rpProjectBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "rpProjectBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String REQUIREMENT_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "rpRequirementBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String REQUIREMENT_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "rpRequirementBusinessEvent.realPropertyProjectFund.funding.expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String REQUIREMENT_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF =
            "rpRequirementBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String REQUIREMENT_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID =
            "rpRequirementBusinessEvent.realPropertyProjectFund.funding.projectFundingNodeRef.fundingSourceRefs.owningOrg.id";

    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    public BusinessEventHistoryDao() { super(BusinessEventHistory.class, COLLECTION_NAME); }


    public int updateManagedByNodeRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public int updateExpenseFundingSourceRefsOwningOrgRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateProjectFundingSourceRefsOwningOrgRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateRequirementExpenseFundingSourceRefsOwningOrgRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(REQUIREMENT_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(REQUIREMENT_EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateRequirementProjectFundingSourceRefsOwningOrgRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<BusinessEventHistory> query = getQuery();
        query.field(REQUIREMENT_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF_ID).equal(refId);

        UpdateOperations<BusinessEventHistory> operations = getDatabaseOperation();
        operations.set(REQUIREMENT_PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }
}
