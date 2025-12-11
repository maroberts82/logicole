package logicole.servers.equipment.dao;

import com.mongodb.client.model.Filters;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinitionRef;
import logicole.common.datamodels.equipment.workflow.process.EReviewStatus;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessingRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class WorkflowProcessingDao extends BaseEquipmentDao<WorkflowProcessing> {

    private static final String COLLECTION_NAME = "EquipmentRequestWorkflowProcess";
    private static final boolean ALLOW_DELETE = false;
    private static final String CURRENT_NODE_REF = "currentNodeRef";
    private static final String CURRENT_LEVEL_NODE_REF = "currentLevel.nodeRef";
    private static final String LEVELS_NODE_REF = "levels.nodeRef";
    private static final String REVIEWS = "levels.reviews";
    private static final String REVIEW_STATUS = "reviewStatus";
    private static final String REVIEW_ROLE_ID = "roleId";
    private static final String REVIEW_USER_ID = "selectedUserId";
    private static final String REVIEW_NAME = "reviewDisplayName";
    private static final String IS_COMPLETE = "isCompleted";
    private static final String WORKFLOW_DEFINITION_REF = "workflowDefinitionRef";

    public WorkflowProcessingDao() {
        super(WorkflowProcessing.class, COLLECTION_NAME, ALLOW_DELETE, WorkflowProcessingRef.class);
    }

    public WorkflowProcessing findByRequestId(String requestId) {
        Query<WorkflowProcessing> query = getQuery();
        query.filter("requestId", requestId);
        return query.get();
    }

    public List<WorkflowProcessing> findByRequestIds(List<String> requestIdsFound) {
        Query<WorkflowProcessing> query = getQuery();
        query.field("requestId").hasAnyOf(requestIdsFound);
        return query.asList();
    }

    public List<WorkflowProcessing> findForcedUpByNodeId(String nodeID, boolean isCompleted) {
        Query<WorkflowProcessing> query = getQuery();

        query.and(
                query.criteria("isCompleted").equal(isCompleted),
                query.criteria("levels.status").equal("ForcedUp"),
                query.criteria("levels.nodeRef.id").equal(nodeID)
        );

        return query.asList();
    }

    public List<WorkflowProcessing> findByCurrentNodeIdAndCompletion(String orgId, boolean isCompleted) {
        Query<WorkflowProcessing> query = getQuery();
        query.filter("currentNodeRef.id", orgId);
        query.filter("isCompleted", isCompleted);
        return query.asList();
    }

    public List<WorkflowProcessing> findByCurrentNodeIdAndCompletion(List<String> orgs, boolean isCompleted) {
        Query<WorkflowProcessing> query = getQuery();
        query.field("currentNodeRef.id").in(orgs);
        query.field("isCompleted").equal(isCompleted);
        return query.asList();
    }

    public List<WorkflowProcessing> findCompletedReviewByReviewRoleId(String id, String reviewDisplayName) {
        return find(Filters.and(
                Filters.eq("_id", new ObjectId(id)),
                Filters.eq(IS_COMPLETE, false),
                Filters.elemMatch(REVIEWS,
                        Filters.and(
                                Filters.eq(REVIEW_NAME, reviewDisplayName),
                                Filters.eq(REVIEW_STATUS, EReviewStatus.SUBMITTED.displayText)
                        ))))
                .into(new ArrayList<>());
    }

    public List<WorkflowProcessing> findByPendingReview(List<String> ids, String roleId) {
        List<ObjectId> idList = new ArrayList<>();
        ids.forEach(n -> idList.add(new ObjectId(n)));

        return find(Filters.and(
                        Filters.in("_id", idList),
                        Filters.eq(IS_COMPLETE, false),
                        Filters.elemMatch(REVIEWS,
                                Filters.and(
                                        Filters.eq(REVIEW_ROLE_ID, roleId),
                                        Filters.or(
                                                Filters.eq(REVIEW_STATUS, EReviewStatus.PENDING.displayText),
                                                Filters.eq(REVIEW_STATUS, EReviewStatus.REWORK.displayText),
                                                Filters.eq(REVIEW_STATUS, EReviewStatus.HOLD.displayText)
                                        )
                                ))))
                        .into(new ArrayList<>());
    }

    public List<WorkflowProcessing> findByPendingReviewAndConsultantId(List<String> ids, String consultantId, String roleId) {
        List<ObjectId> idList = new ArrayList<>();
        ids.forEach(n -> idList.add(new ObjectId(n)));

        return find(Filters.and(
                        Filters.in("_id", idList),
                        Filters.eq(IS_COMPLETE, false),
                        Filters.elemMatch(REVIEWS,
                                Filters.and(
                                        Filters.eq(REVIEW_ROLE_ID, roleId),
                                        Filters.eq(REVIEW_USER_ID, consultantId),
                                        Filters.or(
                                                Filters.eq(REVIEW_STATUS, EReviewStatus.PENDING.displayText),
                                                Filters.eq(REVIEW_STATUS, EReviewStatus.REWORK.displayText),
                                                Filters.eq(REVIEW_STATUS, EReviewStatus.HOLD.displayText)
                                        )
                                ))))
                        .into(new ArrayList<>());
    }

    public List<WorkflowProcessing> findActiveReviewByUserIdAndReviewName(String userId, String reviewDisplayName) {
        return find(Filters.and(
                        Filters.eq(IS_COMPLETE, false),
                        Filters.elemMatch(REVIEWS,
                                Filters.and(
                                        Filters.eq(REVIEW_USER_ID, userId),
                                        Filters.eq(REVIEW_NAME, reviewDisplayName)
                                ))))
                        .into(new ArrayList<>());
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs(CURRENT_NODE_REF, organizationRef);
        updateRefs(CURRENT_LEVEL_NODE_REF, organizationRef);

        Query<WorkflowProcessing> query = getQuery();
        query.criteria(LEVELS_NODE_REF + ".id").equal(organizationRef.id);
        UpdateOperations<WorkflowProcessing> databaseOperation = getDatabaseOperation();
        databaseOperation.set("levels.$.nodeRef", organizationRef);
        update(query, databaseOperation);
    }

    public void updateWorkflowDefinitionRefs(WorkflowDefinitionRef workflowDefinitionRef) {
        updateRefs(WORKFLOW_DEFINITION_REF, workflowDefinitionRef);
    }
}
