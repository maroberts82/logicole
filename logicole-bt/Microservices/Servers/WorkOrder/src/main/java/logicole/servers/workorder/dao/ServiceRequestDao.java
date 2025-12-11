package logicole.servers.workorder.dao;


import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.ServiceRequest;
import logicole.common.datamodels.workorder.ServiceRequestSearchCriteria;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class ServiceRequestDao extends BaseWorkOrderDao<ServiceRequest> {

    private static final String COLLECTION_NAME = "WorkOrder";
    private static final boolean ALLOW_DELETE = false;
    private static final String MANGED_BY_ORGANIZATION_REF_ANCESTRY = "managedByOrganizationRef.ancestry";
    private static final String CREATED_BY_USER_ID = "createdByRef.id";
    private static final String CLASSIFICATION_TYPE_SERVICE_REQUEST = "60364f65918baf8ff616136c";
    private static final String CLASSIFICATION_TYPE = "classificationTypeRef.id";
    private static final String REQUEST_DATE = "requestDate";
    private static final String WORKFLOW_CLOSED = "workflowState.currentStep.workflowStepDefinition.isEndOfWorkflow";
    private static final String WORKFLOW_LAST_ACTION_NAME = "workflowState.currentStep.previousActionName";
    private static final String WORKFLOW_CURRENT_STEP_NAME = "workflowState.currentStep.name";
    private static final String IS_SURVEY_COMPLETED = "isSurveyCompleted";
    private static final String IS_SERVICE_REQUEST = "isServiceRequest";

    public ServiceRequestDao() {
        super(ServiceRequest.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<ServiceRequest> getWorkRequests(ServiceRequestSearchCriteria searchCriteria) {
        Query<ServiceRequest> query = this.getQuery();
        query.limit(1000);

        List<Constraint> filters = new ArrayList<>();
        includeDomainQueryFilter(filters, query, EMaintenanceDomain.REAL_PROPERTY);
        filters.add(query.criteria(CLASSIFICATION_TYPE).equal(CLASSIFICATION_TYPE_SERVICE_REQUEST));

        if (StringUtils.isNotBlank(searchCriteria.userId)) {
            filters.add(query.criteria(CREATED_BY_USER_ID).equal(searchCriteria.userId));
        }

        if (StringUtils.isNotBlank(searchCriteria.node) && !OrganizationConstants.DEV_ORG_ID.equals(searchCriteria.node)) {
            filters.add(query.criteria(MANGED_BY_ORGANIZATION_REF_ANCESTRY).contains(searchCriteria.node));
        }

        if (searchCriteria.closed != null) {
            filters.add(query.criteria(WORKFLOW_CLOSED).equal(searchCriteria.closed));
        }

        if (searchCriteria.isSurveyCompleted != null) {
            filters.add(query.criteria(IS_SURVEY_COMPLETED).equal(searchCriteria.isSurveyCompleted));
        }

        query.order(REQUEST_DATE);
        query.and(filters);
        return query.asList();
    }

    public long getCancellationRequestsCount(ServiceRequestSearchCriteria serviceRequestSearchCriteria) {
        Query<ServiceRequest> query = this.getQuery();
        includeDomainQueryFilter(query, EMaintenanceDomain.REAL_PROPERTY);
        query.criteria(MANGED_BY_ORGANIZATION_REF_ANCESTRY).contains(serviceRequestSearchCriteria.node);
        query.criteria(IS_SERVICE_REQUEST).equal(Boolean.TRUE);
        query.criteria(WORKFLOW_LAST_ACTION_NAME).equal(EWorkflowActionName.REQUEST_CANCEL.displayText);
        return query.count();
    }

    public long getSubmittedRequestsCount(ServiceRequestSearchCriteria serviceRequestSearchCriteria) {
        Query<ServiceRequest> query = this.getQuery();
        includeDomainQueryFilter(query, EMaintenanceDomain.REAL_PROPERTY);
        query.criteria(MANGED_BY_ORGANIZATION_REF_ANCESTRY).contains(serviceRequestSearchCriteria.node);
        query.criteria(IS_SERVICE_REQUEST).equal(Boolean.TRUE);
        query.criteria(WORKFLOW_CURRENT_STEP_NAME).equal(EWorkflowStepName.SUBMITTED.displayText);
        return query.count();
    }
}
