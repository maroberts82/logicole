package logicole.servers.finance.dao.outputdata;


import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.finance.output.Obligation;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.finance.dao.BaseFinanceDao;

import javax.enterprise.context.Dependent;
import java.util.Collections;

@Dependent
public class ObligationDao extends BaseFinanceDao<Obligation> {

    private static final String COLLECTION_NAME = "Obligation";
    private static final String BUYER_REF_MANAGED_BY_NODE_REF = "buyerRef.managedByNodeRef";
    private static final String BUYER_REF_CURRENT_NODE_REF = "buyerRef.currentNodeRef";
    private static final String FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG =
            "fundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final String FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "fundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ELEMENT_ID_FILTER = "element.owningOrg.id";
    private static final String FUNDING_SOURCE_REF_OWNING_ORG =
            "fundingSourceRef.owningOrg";

    public ObligationDao() {
        super(Obligation.class, COLLECTION_NAME);
    }

    public void updateBuyerManagedByNodeRef(OrganizationRef organizationRef) {
        updateRefs(BUYER_REF_MANAGED_BY_NODE_REF, organizationRef);
    }

    public void updateBuyerCurrentNodeRef(OrganizationRef organizationRef) {
        updateRefs(BUYER_REF_CURRENT_NODE_REF, organizationRef);
    }

    public void updateFundingNodeRefFundingSourceRefOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<Obligation> query = getQuery();
        query.field(FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<Obligation> operations = getDatabaseOperation();
        operations.set(FUNDING_NODE_REF_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_ID_FILTER, refId)));

        this.update(query, operations, options);
    }

    public void updateFundingSourceRefOwningOrg(OrganizationRef organizationRef) {
        updateRefs(FUNDING_SOURCE_REF_OWNING_ORG, organizationRef);
    }

}
