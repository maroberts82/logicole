package logicole.servers.assemblage.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.EWorkflowStepName;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Collections;
import java.util.List;

@Dependent
public class AuthoritativeAssemblageStagingDao extends BaseAssemblageDao<AuthoritativeAssemblage>{

    private static final String COLLECTION_NAME = "AuthoritativeAssemblageStaging";
    private static final String ID_FIELD = "_id";
    private static final String EXTERNAL_REFERENCE_NUMBER = "externalReferenceNumber";
    private static final String DESCRIPTION = "description";
    private static final String AUTHORITATIVE_ASSEMBLAGE_DESCRIPTION = "authoritativeAssemblageDescription";
    private static final String IDENTIFIER = "identifier";
    private static final String INCREMENT = "increment";
    private static final String TYPE = "type";
    private static final String BUILD_CONTROL_NUMBER = "buildControlNumber";
    private static final String STOCK_NUMBER = "stockNumber";
    private static final String SUB_ASSEMBLAGE = "subAssemblage";
    private static final String AUTHORITATIVE_SOURCE_REF = "authoritativeSourceRef";
    private static final String ORGANIZATION_REF = "managedByNodeRef";
    private static final String ASSOCIATED_ORGANIZATION = "associatedOrganization";
    private static final String REJECT_COMMENTS = "rejectComments";
    private static final String WORKFLOW_STATE_CURRENT_STEP_NAME = "workflowState.currentStep.name";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String SUBJECT_MATTER_EXPERT_REF = "subjectMatterExpertRef";
    private static final String WORKFLOW_STATE_ORGANIZATION_REF = "workflowState.organizationRef";
    private static final String WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID = "workflowState.workflowStepHistories.currentUserBtRef.organizationRef.id";
    private static final String WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF = "workflowState.workflowStepHistories.$[element].currentUserBtRef.organizationRef";

    public AuthoritativeAssemblageStagingDao() {  super(AuthoritativeAssemblage.class, COLLECTION_NAME); }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        int count = 0;
        count += updateRefs(MANAGED_BY_NODE_REF, organizationRef);
        count += updateRefs(SUBJECT_MATTER_EXPERT_REF, organizationRef);
        count += updateRefs(WORKFLOW_STATE_ORGANIZATION_REF, organizationRef);
        count += updateWorkflowStateWorkflowStepHistoriesCurrentUserBtRefOrganizationRef(organizationRef);
        return count;
    }

    public int updateWorkflowStateWorkflowStepHistoriesCurrentUserBtRefOrganizationRef(OrganizationRef organizationRef) {
        String refId = organizationRef.getId();

        Query<AuthoritativeAssemblage> query = getQuery();
        query.field(WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF_ID).equal(refId);

        UpdateOperations<AuthoritativeAssemblage> operations = getDatabaseOperation();
        operations.set(WORKFLOW_STATE_WORKFLOW_STEP_HISTORIES_CURRENT_USER_BT_REF_ORGANIZATION_REF, organizationRef);

        UpdateOptions options = new UpdateOptions();
        options.arrayFilters(Collections.singletonList(Filters.eq("element.currentUserBtRef.organizationRef.id", refId)));

        return this.update(query, operations, options);
    }

    public AuthoritativeAssemblage addRejectComments(String id, String rejectComments) {
        Query<AuthoritativeAssemblage> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<AuthoritativeAssemblage> updateOperations = getDatabaseOperation();
        updateOperations.set("rejectComments", rejectComments);

        return findOneAndUpdate(query, updateOperations);
    }

    public AuthoritativeAssemblage removeRejectComments(String id) {
        Query<AuthoritativeAssemblage> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<AuthoritativeAssemblage> updateOperations = getDatabaseOperation();
        updateOperations.unset("rejectComments");

        return findOneAndUpdate(query, updateOperations);
    }

    public List<AuthoritativeAssemblage> getApprovedAuthoritativeAssemblagesInStage() {
        Query<AuthoritativeAssemblage> query = getQuery();
        query.field(WORKFLOW_STATE_CURRENT_STEP_NAME).equal(EWorkflowStepName.APPROVED.displayText);
        return query.asList();
    }

}
