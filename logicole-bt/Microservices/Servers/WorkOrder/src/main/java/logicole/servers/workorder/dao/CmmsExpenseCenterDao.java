package logicole.servers.workorder.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.workorder.CmmsExpenseCenter;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.Collections;
import java.util.List;

@Dependent
public class CmmsExpenseCenterDao extends BaseWorkOrderDao<CmmsExpenseCenter> {

    private static final String COLLECTION_NAME = "CmmsExpenseCenter";
    private static final boolean ALLOW_DELETE = false;
    public static final String FISCAL_YEAR = "fiscalYear";
    public static final String INSTALLATION_REF = "installationRef";
    public static final String INSTALLATION_REF_ID = INSTALLATION_REF + ".id";
    public static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String MANAGED_BY_NODE_REF_ANCESTRY = MANAGED_BY_NODE_REF + ".ancestry";
    private static final String MANAGED_BY_REF_NAME = MANAGED_BY_NODE_REF + ".name";
    private static final String MANAGED_BY_NODE_REF_DODAAC = MANAGED_BY_NODE_REF + ".nodeIdentifier";

    private static final String EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG =
            "expenseFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "expenseFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG =
            "projectFundingNodeRef.fundingSourceRefs.$[element].owningOrg";
    private static final  String PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID =
            "projectFundingNodeRef.fundingSourceRefs.owningOrg.id";
    private static final String ELEMENT_OWNING_ORG_ID_FILTER = "element.owningOrg.id";

    public CmmsExpenseCenterDao() {
        super(CmmsExpenseCenter.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCenters() {
        Query<CmmsExpenseCenter> query = getQuery();
        query.order(Sort.descending(FISCAL_YEAR), Sort.ascending(MANAGED_BY_REF_NAME));
        return query.asList();
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationId(String organizationId) {
        Query<CmmsExpenseCenter> query = getQuery();
        if (isNotRootOrDevUser(organizationId)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).regexMatch(organizationId);
        }
        query.order(Sort.descending(FISCAL_YEAR));
        return query.asList();
    }

    public List<CmmsExpenseCenter> findByExpenseCenterId(String expenseCenterId) {
        Query<CmmsExpenseCenter> query = getQuery();
        query.criteria("expenseCenterId").equal(expenseCenterId);
        return query.asList();
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCentersByDodaacAndFiscalYear(String dodaac, String fiscalYear) {
        Query<CmmsExpenseCenter> query = getQuery();
        query.criteria(MANAGED_BY_NODE_REF_DODAAC).equal(dodaac);
        query.criteria(FISCAL_YEAR).equal(fiscalYear);
        return query.asList();
    }

    public List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationAndFiscalYear(String orgId, String fiscalYear) {
        Query<CmmsExpenseCenter> query = getQuery();
        query.criteria(MANAGED_BY_NODE_REF_ID).equal(orgId);
        query.criteria(FISCAL_YEAR).equal(fiscalYear);
        return query.asList();
    }

    public int updateInstallationRefs(InstallationRef installationRef) {
        return updateRefs(INSTALLATION_REF, installationRef);
    }

    private boolean isNotRootOrDevUser(String userOrgId) {
        return (!StringUtil.isEmptyOrNull(userOrgId) && !OrganizationConstants.isRootOrDevUser(userOrgId));
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        updateExpenseFundingSourceRefsOwningOrg(organizationRef);
        updateProjectFundingSourceRefsOwningOrg(organizationRef);
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public CmmsExpenseCenter findByExpenseCenterIdAndOrg(String expenseCenterId, String orgId ) {
        Query<CmmsExpenseCenter> query = getQuery();
        query.criteria("expenseCenterId").equal(expenseCenterId);
        query.criteria(MANAGED_BY_NODE_REF_ID).equal(orgId);
        return query.get();
    }

    public int updateExpenseFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<CmmsExpenseCenter> query = getQuery();
        query.field(EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<CmmsExpenseCenter> operations = getDatabaseOperation();
        operations.set(EXPENSE_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

    public int updateProjectFundingSourceRefsOwningOrg(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<CmmsExpenseCenter> query = getQuery();
        query.field(PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG_ID).equal(refId);

        UpdateOperations<CmmsExpenseCenter> operations = getDatabaseOperation();
        operations.set(PROJECT_FUNDING_SOURCE_REFS_OWNING_ORG, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq(ELEMENT_OWNING_ORG_ID_FILTER, refId)));

        return this.update(query, operations, options);
    }

}
