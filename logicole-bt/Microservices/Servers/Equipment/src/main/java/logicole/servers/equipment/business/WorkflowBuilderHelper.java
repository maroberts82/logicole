package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.request.Comment;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.definition.*;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WorkflowBuilderHelper extends BaseManager {

    static final String INITIAL_REQUEST = "Initial Request";
    private static final String NER_SECTION_MANAGE = "Manage";
    private static final String NER_SECTION_REQUEST = "Request";
    private static final String NER_REVIEW = " Review";

    private static final String OWN_COMMENT_REMOVAL_ERR_MSG = "You can only remove your own comments.";


    // Doing this based on the reviewDisplayName is a bit risky
    String getReviewStatus(String reviewDisplayName, WorkflowBuilder workflowBuilder) {
        String reviewFound = null;
        WorkflowLevelProcessing workflowLevelProcessing = getLevel(workflowBuilder.wfProcessing);

        for (Review review : workflowLevelProcessing.reviews) {
            if (review.reviewDisplayName.equals(reviewDisplayName)) {
                reviewFound = review.reviewStatus;
                break;
            }
        }

        return reviewFound;
    }

    public WorkflowProcessing buildWorkflowProcessing(WorkflowBuilder workflowBuilder) {
        Integer currentLevelId = 0;
        String currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        String currentOwner = null;

        // Build the levels according to the definition
        List<WorkflowLevelProcessing> levels = new ArrayList<>();
        for (WorkflowLevelDefinition levelDef : workflowBuilder.wfDefinition.levelDefinitions) {

            // Build the next level
            WorkflowLevelProcessing workflowLevelProcessing = new WorkflowLevelProcessing();
            Integer levelId = levelDef.levelId;
            workflowLevelProcessing.levelId = levelId;
            workflowLevelProcessing.levelName = levelDef.name;

            if (Objects.equals(currentLevelId, levelId)) {
                workflowLevelProcessing.status = currentStatus;
                currentOwner = levelDef.ownerRoleId;

                // This assumes the first processing level is the same node and level as the user making the submission
                setWfLevelNodeTypeRef(workflowLevelProcessing, workflowBuilder.user.nodeTypeRef.id, workflowBuilder.user.nodeTypeRef.name);
                OrganizationRef organizationRef = workflowBuilder.user.currentNodeRef;
                workflowLevelProcessing.nodeRef = organizationRef;
            }

            // Build Reviews for the next level
            List<Review> reviews = new ArrayList<>();
            for (LevelDefinitionReview levelDefinitionReview : levelDef.levelDefinitionReviews) {
                Review review = new Review();
                review.elementName = levelDefinitionReview.elementName;
                review.roleId = levelDefinitionReview.roleId;
                review.reviewDisplayName = levelDefinitionReview.reviewDisplayName;
                review.reviewStatus = EReviewStatus.NEW.toString();
                review.selectedUserId = "";
                reviews.add(review);
            }
            workflowLevelProcessing.reviews = reviews;

            levels.add(workflowLevelProcessing);
        }

        // Build WFP
        WorkflowProcessing workflowProcessing = new WorkflowProcessing();

        workflowProcessing.currentNodeRef = workflowBuilder.user.currentNodeRef;

        workflowProcessing.currentLevelId = currentLevelId;
        workflowProcessing.currentStatus = currentStatus;
        workflowProcessing.currentOwnerRole = currentOwner;
        workflowProcessing.levels = levels;
        workflowProcessing.isCompleted = false;
        workflowProcessing.requestId = workflowBuilder.request.getId();
        workflowProcessing.submissionDate = new Date();

        WorkflowHistory historyItem = createHistory(NER_SECTION_REQUEST, "Request submitted for processing", INITIAL_REQUEST);
        workflowProcessing.history.add(historyItem);
        workflowProcessing.workflowDefinitionRef.id = workflowBuilder.wfDefinition.getId();

        return workflowProcessing;
    }

    void completeWorkflow(WorkflowProcessing workflowProcessing, String dmlssStatus) {
        workflowProcessing.isCompleted = true;
        workflowProcessing.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        WorkflowLevelProcessing workflowLevelProcessing = getLevel(workflowProcessing);
        for (WorkflowLevelProcessing levelProcessing : workflowProcessing.levels) {
            if (levelProcessing.levelId.equals(workflowProcessing.currentLevelId)) {
                levelProcessing.status = EWorkflowLevelStatus.APPROVED.toString();
                break;
            }
        }
        workflowProcessing.dmlssStatus = dmlssStatus;

        addHistory(workflowLevelProcessing.levelName, NER_SECTION_MANAGE, "Approved, processing completed", workflowProcessing);
    }

    void updateCurrentLevel(int newLevelId, EWorkflowLevelStatus newStatus, String historicalMsg, WorkflowBuilder workflowBuilder) {
        workflowBuilder.wfProcessing.currentLevelId = newLevelId;
        workflowBuilder.wfProcessing.currentStatus = newStatus.toString();

        WorkflowLevelDefinition workflowLevelDefinition = getWorkflowLevelDefinition(newLevelId, workflowBuilder);
        workflowBuilder.wfProcessing.currentOwnerRole = workflowLevelDefinition.ownerRoleId;

        WorkflowLevelProcessing workflowLevelProcessing = new WorkflowLevelProcessing();

        workflowLevelProcessing = getWorkflowLevelProcessing(newLevelId, workflowBuilder, workflowLevelProcessing);
        workflowLevelProcessing.status = newStatus.toString();

        workflowBuilder.wfProcessing.currentNodeRef = workflowLevelProcessing.nodeRef;

        addHistory(workflowLevelProcessing.levelName, NER_SECTION_MANAGE, historicalMsg, workflowBuilder.wfProcessing);

        if (EWorkflowLevelStatus.APPROVED.toString().equals(newStatus.toString()) ||
                EWorkflowLevelStatus.REJECTED.toString().equals(newStatus.toString()) ||
                EWorkflowLevelStatus.CANCELLED.toString().equals(newStatus.toString())) {
            workflowBuilder.wfProcessing.isCompleted = true;
        }
    }


    WorkflowLevelProcessing getWorkflowLevelProcessing(int newLevelId, WorkflowBuilder workflowBuilder, WorkflowLevelProcessing workflowLevelProcessing) {
        for (WorkflowLevelProcessing levelProcessing : workflowBuilder.wfProcessing.levels) {
            if (levelProcessing.levelId.equals(newLevelId)) {
                workflowLevelProcessing = levelProcessing;
                break;
            }
        }
        return workflowLevelProcessing;
    }

    public WorkflowLevelDefinition getWorkflowLevelDefinition(int newLevelId, WorkflowBuilder workflowBuilder) {
        WorkflowLevelDefinition levelDefinition = new WorkflowLevelDefinition();
        for (WorkflowLevelDefinition workflowLevelDefinition : workflowBuilder.wfDefinition.levelDefinitions
        ) {
            if (workflowLevelDefinition.levelId.equals(newLevelId)) {
                levelDefinition = workflowLevelDefinition;
                break;
            }
        }
        return levelDefinition;
    }


    void addHistory(String levelName, String appSection, String action, WorkflowProcessing workflowProcessing) {
        WorkflowHistory historyItem = createHistory(appSection, action, levelName);
        workflowProcessing.history.add(historyItem);
    }

    WorkflowHistory createHistory(String appSection, String action, String levelName) {
        WorkflowHistory historyItem = new WorkflowHistory();
        historyItem.id = Long.toString(new Date().getTime());
        historyItem.action = action;
        historyItem.section = appSection;
        historyItem.level = levelName;
        historyItem.user = getUserFullName();
        historyItem.when = new Date();
        return historyItem;
    }

    String getUserFullName() {
        return getCurrentUser().fullName;
    }

    String getUserFirstName(String fullName) {
        String[] split = fullName.trim().split(",");
        String firstName = " ";
        if (split.length > 0) {
            firstName = split[1];
        }
        return firstName;
    }

    String getUserLastName(String fullName) {
        String[] split = fullName.trim().split(",");
        String lastName = " ";
        if (split.length > 0) {
            lastName = split[0];
        }
        return lastName;
    }

    Comment createComment(String comment) {
        Comment commentObj = new Comment();
        commentObj.comment = comment;
        commentObj.created = new Date();
        commentObj.id = new Date().getTime();
        commentObj.firstName = getUserFirstName(getUserFullName());
        commentObj.lastName = getUserLastName(getUserFullName());
        commentObj.userId = getCurrentUser().id;
        return commentObj;
    }

    Review getUpdatedReview(String reviewDisplayName, WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        Review review1 = null;

        for (Review review : currentLevelProcessing.reviews) {
            if (reviewDisplayName.equals(review.reviewDisplayName)) {
                review1 = review;
                break;
            }
        }
        return review1;
    }

    void updateAllReviews(WorkflowLevelProcessing currentLevel, String status) {
        for (Review review : currentLevel.reviews) {
            review.reviewStatus = status;
        }
    }

    void updateSpecificReview(WorkflowLevelProcessing currentLevel, String reviewDisplayName, String status) {
        for (Review review : currentLevel.reviews)
            if (reviewDisplayName.equals(review.reviewDisplayName)) {
                review.reviewStatus = status;

                if (EReviewStatus.REWORK.toString().equals(status)) {
                    review.reviewResult = null;
                }

                if (EReviewStatus.SKIPPED.toString().equals(status)) {
                    review.selectedUserId = null;
                }

                if (EReviewStatus.NEW.toString().equals(status) && review.selectedUserId == null) {
                    review.selectedUserId = "";
                }

                break;
            }
    }

    void updateReviewStatus(WorkflowLevelProcessing currentLevel, String reviewDisplayName, String status) {
        if (StringUtil.isEmptyOrNull(reviewDisplayName)) {
            updateAllReviews(currentLevel, status);
        } else {
            updateSpecificReview(currentLevel, reviewDisplayName, status);
        }
    }

    Review addReviewComment(String reviewDisplayName, String comment, WorkflowProcessing workflowProcessing) {
        WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowProcessing);
        Review reviewOut = null;
        for (Review review : currentLevelProcessing.reviews) {
            if (review.reviewDisplayName.equals(reviewDisplayName)) {
                review.comments.add(createComment(comment));
                reviewOut = review;
                break;
            }
        }
        String section = reviewDisplayName + NER_REVIEW;
        String action = "Review comment added";
        addHistory(currentLevelProcessing.levelName, section, action, workflowProcessing);
        return reviewOut;
    }

    public WorkflowLevelProcessing getLevel(WorkflowProcessing workflowProcessing) {
        WorkflowLevelProcessing levelFound = null;
        for (WorkflowLevelProcessing level : workflowProcessing.levels) {
            if (level.levelId.equals(workflowProcessing.currentLevelId)) {
                levelFound = level;
                break;
            }
        }
        return levelFound;
    }

    void addReviewStatus(String status, String reviewDisplayName, WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        String previousReviewStatus = getReviewStatus(reviewDisplayName, workflowBuilder);
        updateReviewStatus(currentLevelProcessing, reviewDisplayName, status);

        String section = reviewDisplayName + NER_REVIEW;
        String action = reviewDisplayName + " review status submitted: " + status;
        if (EReviewStatus.HOLD.toString().equals(previousReviewStatus) && EReviewStatus.PENDING.toString().equals(status)){
            action = reviewDisplayName + " review status submitted: Resumed";
        }
        addHistory(currentLevelProcessing.levelName, section, action, workflowBuilder.wfProcessing);
    }

    void setReviewSelectedUserId(String selectedUserId, String reviewDisplayName, WorkflowBuilder workflowBuilder, String reviewerName) {
        WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowBuilder.wfProcessing);

        for (Review review : currentLevelProcessing.reviews) {
            if (reviewDisplayName.equals(review.reviewDisplayName)) {
                review.selectedUserId = selectedUserId;
                break;
            }
        }
        String section = reviewDisplayName + NER_REVIEW;
        String action = String.format("%s %s: %s", reviewDisplayName, "review user set", reviewerName == null ? selectedUserId : reviewerName);
        addHistory(currentLevelProcessing.levelName, section, action, workflowBuilder.wfProcessing);
    }

    void setWfLevelNodeTypeRef(WorkflowLevelProcessing workflowLevelProcessing, String id, String name) {
        OrganizationTypeRef organizationTypeRef = new OrganizationTypeRef();
        organizationTypeRef.id = id;
        organizationTypeRef.name = name;
        workflowLevelProcessing.nodeTypeRef = organizationTypeRef;
    }

    void addProcessComment(String comment, WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        WorkflowComment newComment = buildComment(comment, currentLevelProcessing, workflowBuilder);
        workflowBuilder.wfProcessing.comments.add(newComment);
        addHistory(currentLevelProcessing.levelName, NER_SECTION_MANAGE, "General comment added", workflowBuilder.wfProcessing);
    }


    void removeProcessComment(String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException {
        List<WorkflowComment> comments = workflowBuilder.wfProcessing.comments;

        if (null != comments && !comments.isEmpty()) {
            for (WorkflowComment comment : comments) {
                if (comment.id.toString().equals(commentId)) {

                    if (workflowBuilder.user.getId().equals(comment.userId)) {
                        comments.remove(comment);
                    } else {
                        throw new ApplicationException(OWN_COMMENT_REMOVAL_ERR_MSG);
                    }
                    break;
                }
            }
            String action = "General comment removed";
            WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowBuilder.wfProcessing);
            addHistory(currentLevelProcessing.levelName, NER_SECTION_MANAGE, action, workflowBuilder.wfProcessing);
        } else {
            logger.warn("Comment list is empty, unable to remove comment: " + commentId);
        }
    }

    WorkflowComment buildComment(String comment, WorkflowLevelProcessing currentLevelProcessing, WorkflowBuilder workflowBuilder) {
        WorkflowComment comment1 = new WorkflowComment();
        comment1.id = new Date().getTime();
        comment1.comment = comment;
        comment1.created = new Date();
        comment1.firstName = workflowBuilder.user.firstName;
        comment1.lastName = workflowBuilder.user.lastName;
        comment1.levelName = currentLevelProcessing.levelName;
        comment1.userId = workflowBuilder.user.getId();
        return comment1;
    }


    void cancel(WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing workflowLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        workflowLevelProcessing.status = EWorkflowLevelStatus.CANCELLED.toString();
        workflowLevelProcessing.updatedBy = getUserFullName();
        workflowLevelProcessing.updatedDate = new Date();
        workflowBuilder.wfProcessing.isCompleted = true;
        workflowBuilder.wfProcessing.currentStatus = EWorkflowLevelStatus.CANCELLED.toString();

        String action = "Request cancelled";
        addHistory(workflowLevelProcessing.levelName, NER_SECTION_MANAGE, action, workflowBuilder.wfProcessing);
    }


    public Review removeReviewComment(String reviewDisplayName, String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException {
        WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        Review newReview = new Review();
        if (null != currentLevelProcessing.reviews && !currentLevelProcessing.reviews.isEmpty()) {
            for (Review review : currentLevelProcessing.reviews) {
                if (review.reviewDisplayName.equals(reviewDisplayName)) {
                    newReview = review;
                    if (null != review.comments && !review.comments.isEmpty()) {
                        for (Comment comment : review.comments) {
                            if (comment.id.toString().equals(commentId)) {
                                if (workflowBuilder.user.getId().equals(comment.userId)) {
                                    review.comments.remove(comment);
                                } else {
                                    throw new ApplicationException(OWN_COMMENT_REMOVAL_ERR_MSG);
                                }
                                break;
                            }
                        }
                    } else {
                        logger.warn("Review comment list is empty, unable to remove comment: " + commentId);
                    }
                }
            }
            String action = "Review comment removed";
            addHistory(currentLevelProcessing.levelName, NER_SECTION_MANAGE, action, workflowBuilder.wfProcessing);
        } else {
            logger.warn("Review list is empty, unable to remove comment: " + commentId);
        }
        return newReview;
    }


    WorkflowProcessing resubmit(WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing levelProcessing = getLevel(workflowBuilder.wfProcessing);
        levelProcessing.status = EWorkflowLevelStatus.ACTIVE.toString();
        workflowBuilder.wfProcessing.currentStatus = EWorkflowLevelStatus.ACTIVE.toString();
        workflowBuilder.wfProcessing.currentNodeRef = workflowBuilder.user.currentNodeRef;

        addHistory(levelProcessing.levelName, NER_SECTION_REQUEST, "Request resubmitted", workflowBuilder.wfProcessing);

        return workflowBuilder.wfProcessing;
    }

    void addReviewResult(Integer resultCode, String resultText, String reviewDisplayName, WorkflowBuilder workflowBuilder) {
        updateReviewResult(workflowBuilder, reviewDisplayName, resultCode, resultText);
        WorkflowLevelProcessing workflowLevelProcessing = getLevel(workflowBuilder.wfProcessing);

        String section = reviewDisplayName + NER_REVIEW;
        String action = reviewDisplayName + " review submitted: " + resultText;
        addHistory(workflowLevelProcessing.levelName, section, action, workflowBuilder.wfProcessing);
    }

    void updateReviewResult(WorkflowBuilder workflowBuilder, String reviewDisplayName, Integer resultCode, String resultText) {
        WorkflowLevelProcessing currentLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        Integer currLevelId = currentLevelProcessing.levelId;

        WorkflowLevelDefinition wfLevelDef = getWorkflowLevelDefinition(currLevelId, workflowBuilder);
        Rules rules = wfLevelDef.rules;
        //This checks if autoApprove is allowed on the level
        Boolean canAutoApprove = rules.allowAutoApproveAfterReview;
        //This checks if the levelOwner has chosen to autoApprove the request
        Boolean isAutoApprove = currentLevelProcessing.autoApproveAfterReviews;

        for (Review review : currentLevelProcessing.reviews) {
            if (reviewDisplayName.equals(review.reviewDisplayName)) {
                ReviewResult result = review.reviewResult;
                if (result == null) {
                    result = new ReviewResult();
                    review.reviewResult = result;
                }
                result.code = resultCode;
                result.text = resultText;
                review.reviewStatus = EReviewStatus.SUBMITTED.toString();
                break;
            }
        }

        if (Boolean.TRUE.equals(canAutoApprove) && Boolean.TRUE.equals(isAutoApprove)) {
            autoApprove(currentLevelProcessing, workflowBuilder);
        }
    }

    void autoApprove(WorkflowLevelProcessing currentLevel, WorkflowBuilder workflowBuilder) {
        if (allReviewsApproved(currentLevel.reviews)) {
            completeWorkflow(workflowBuilder);
        }
    }

    boolean allReviewsApproved(List<Review> reviews) {
        boolean retVal = true;
        for (Review review : reviews) {
            ReviewResult result = review.reviewResult;
            // if skipped then OK
            // if submitted then it must be approved, recommend approved, or neutral
            String status = review.reviewStatus;
            if (!(EReviewStatus.SUBMITTED.toString().equals(status)
                    && (result.hashCode() == 1
                    || result.code == 0)
                    || EReviewStatus.SKIPPED.toString().equals(status))) {
                retVal = false;
                break;
            }
        }
        return retVal;
    }

    void completeWorkflow(WorkflowBuilder workflowBuilder) {
        workflowBuilder.wfProcessing.isCompleted = true;
        workflowBuilder.wfProcessing.currentStatus = EWorkflowLevelStatus.APPROVED.toString();
        WorkflowLevelProcessing workflowLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        workflowLevelProcessing.status = EWorkflowLevelStatus.APPROVED.toString();
        workflowBuilder.wfProcessing.dmlssStatus = EDmlssStatus.SENT_TO_DMLSS.toString();
        workflowBuilder.wfProcessing.sentForProcurementDate = new Date();

        addHistory(workflowLevelProcessing.levelName, NER_SECTION_MANAGE, "Approved, processing completed", workflowBuilder.wfProcessing);
    }

}
