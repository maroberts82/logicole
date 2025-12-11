package logicole.servers.workorder.dao;


import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.WorkLoadSearchCriteria;
import logicole.common.datamodels.workorder.WorkLoadSummary;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class WorkLoadSummaryDao extends BaseWorkOrderDao<WorkLoadSummary> {

    private static final String COLLECTION_NAME = "WorkOrder";
    private static final boolean ALLOW_DELETE = false;
    private static final String ESTIMATED_START_DATE = "estimatedStartDate";
    private static final String IS_ROLLED_UP = "isRolledUp";
    private static final String WORKFLOW_STATE = "workflowState.currentStep.name";
    private static final String FACILITY_REF_ID = "facilityRef.id";
    private static final String FREQUENCY_REF_ID = "maintenanceProcedureRef.frequencyRef.id";
    private static final String BUSINESS_CONTACT_ID = "scheduleBusinessContact.businessContactRef.id";
    private static final String MANGED_BY_ORGANIZATION_REF_ANCESTRY = "managedByOrganizationRef.ancestry";
    private static final String SCHEDULE_IDENTIFIER = "scheduleRef.scheduleIdentifier";
    private static final String PROCEDURE_IDENTIFIER = "maintenanceProcedureRef.procedureIdentifier";

    public WorkLoadSummaryDao() {
        super(WorkLoadSummary.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    private Query<WorkLoadSummary> createWorkLoadSummaryQuery(WorkLoadSearchCriteria searchCriteria) {
        Query<WorkLoadSummary> query = this.getQuery();
        query.limit(1000);

        List<Constraint> filters = new ArrayList<>();
        includeDomainQueryFilter(filters, query, EMaintenanceDomain.REAL_PROPERTY);
        filters.add(query.criteria(WORKFLOW_STATE).regexMatchIgnoreCase(EWorkflowStepName.SCHEDULED.displayText));
        filters.add(query.or(
                query.criteria(IS_ROLLED_UP).equal(false),
                query.criteria(IS_ROLLED_UP).doesNotExist()));

        if (StringUtils.isNotBlank(searchCriteria.node) && !OrganizationConstants.DEV_ORG_ID.equals(searchCriteria.node)) {
            filters.add(query.criteria(MANGED_BY_ORGANIZATION_REF_ANCESTRY).contains(searchCriteria.node));
        }

        if (searchCriteria.fromDate != null) {
            filters.add(query.criteria(ESTIMATED_START_DATE).greaterThanOrEq(searchCriteria.fromDate));
        }

        if (searchCriteria.toDate != null) {
            filters.add(query.criteria(ESTIMATED_START_DATE).lessThanOrEqual(searchCriteria.toDate));
        }

        if (StringUtils.isNotBlank(searchCriteria.facilityId)) {
            filters.add(query.criteria(FACILITY_REF_ID).equal(searchCriteria.facilityId));
        }

        // TODO - currently the siteRef is not populated for Scheduled work orders
        // if(searchCriteria.siteIds != null && !searchCriteria.siteIds.isEmpty()){
        //     filters.add(query.criteria("siteRef.id").in(searchCriteria.siteIds));
        // }

        if (StringUtils.isNotBlank(searchCriteria.frequencyId)) {
            filters.add(query.criteria(FREQUENCY_REF_ID).equal(searchCriteria.frequencyId));
        }

        if (StringUtils.isNotBlank(searchCriteria.businessContactId)) {
            filters.add(query.criteria(BUSINESS_CONTACT_ID).equal(searchCriteria.businessContactId));
        }

        if (StringUtils.isNotBlank(searchCriteria.scheduleIdentifier)) {
            filters.add(query.criteria(SCHEDULE_IDENTIFIER).equal(searchCriteria.scheduleIdentifier));
        }

        if (StringUtils.isNotBlank(searchCriteria.procedureIdentifier)) {
            filters.add(query.criteria(PROCEDURE_IDENTIFIER).equal(searchCriteria.procedureIdentifier));
        }

        query.order(ESTIMATED_START_DATE);
        query.and(filters);
        return query;
    }

    public List<WorkLoadSummary> getWorkLoadSummary(WorkLoadSearchCriteria searchCriteria) {
        return createWorkLoadSummaryQuery(searchCriteria).asList();
    }

    public long getSizeOfWorkLoad(WorkLoadSearchCriteria searchCriteria) {
        return createWorkLoadSummaryQuery(searchCriteria).count();
    }
}
