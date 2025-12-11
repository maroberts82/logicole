package logicole.servers.equipment.business;

import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.request.EquipmentRequestResponse;
import logicole.common.datamodels.equipment.request.EquipmentRequestWrapper;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.process.EDmlssStatus;
import logicole.common.datamodels.equipment.workflow.process.NerNotificationWrapper;
import logicole.common.datamodels.equipment.workflow.process.Review;
import logicole.common.datamodels.equipment.workflow.process.EReviewStatus;
import logicole.common.datamodels.equipment.workflow.process.ReviewUser;
import logicole.common.datamodels.equipment.workflow.process.ReviewWrapper;
import logicole.common.datamodels.equipment.workflow.process.EWorkflowLevelStatus;
import logicole.common.datamodels.equipment.workflow.process.WorkflowLevelProcessing;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;

import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.equipment.dao.EquipmentRequestDao;
import logicole.servers.equipment.dao.WorkflowProcessingDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.jms.JMSRuntimeException;
import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@ApplicationScoped
public class WorkflowProcessingManager extends BaseManager {

    public static final String ERROR_MSG_UNAVAILABLE = "The request is no longer available at this level, click refresh to view the latest updates.";
    public static final String ERROR_MSG_REQUEST_COMPLETED = "The request has been ";
    public static final String ERROR_MSG_SUFFIX = "click refresh to view the latest updates.";
    public static final String DMLSS_STATUS_SEND = "Sending equipment request to DMLSS";
    private static final String PRIORITIZATION_SEND = "Sending equipment request to Prioritization";
    private static final String ERROR_MSG_DUPLICATE_ACTION = "Another user already completed this action, click refresh to view the latest updates.";
    private static final String MODALITY_CONSULTANT_REVIEW = "Modality Consultant";

    private String holdStatus = EWorkflowLevelStatus.HOLD.toString();
    private String reworkStatus = EWorkflowLevelStatus.REWORK.toString();

    @Inject
    private EquipmentRequestDao equipmentRequestDao;
    @Inject
    private WorkflowBuilderHelper workflowBuilderHelper;
    @Inject
    private WorkflowProcessingDao workflowProcessingDao;
    @Inject
    private EquipmentRequestManager equipRequestManager;
    @Inject
    private EquipmentRequestNotificationManager nerNotificationManager;
    @Inject
    private RequestValidator requestValidator;
    @Inject
    private RequestPrioritizationManager requestPrioritizationManager;

    String isAvailable(EquipmentRequest submittedNer) {
        String exceptionMsg = null;

        if (!StringUtil.isEmptyOrNull(submittedNer.getId())) {

            EquipmentRequest persistedNer = equipRequestManager.getEquipmentRequest(submittedNer.getId());
            if (null != persistedNer.workflowProcessingRef.id && null != submittedNer.workflowProcessingRef.id) {
                WorkflowProcessing workflowProcessingPersisted = getWorkflowProcessById(persistedNer.workflowProcessingRef.id);
                WorkflowProcessing workflowProcessingSubmited = getWorkflowProcessById(submittedNer.workflowProcessingRef.id);
                // Has the NER been completed
                if (workflowProcessingPersisted.isCompleted) {
                    String status = workflowProcessingPersisted.currentStatus;
                    exceptionMsg = ERROR_MSG_REQUEST_COMPLETED + status.toLowerCase() + ", " + ERROR_MSG_SUFFIX;
                }

                // Is the NER not at the user's level
                else if (!workflowProcessingPersisted.currentLevelId.equals(workflowProcessingSubmited.currentLevelId)) {
                    exceptionMsg = ERROR_MSG_UNAVAILABLE;
                }

            }
        }
        return exceptionMsg;
    }

    boolean isNotNullEmptyAndUndefined(String param) {
        boolean isNotNull = false;
        if (!param.equals(StringConstants.NULL) && !param.trim().equals("") && !param.equals(StringConstants.UNDEFINED)) {
            isNotNull = true;
        }
        return isNotNull;
    }

    public List<EmailMessage> notifyNextLevelManagers(NerNotificationWrapper nerNotificationWrapper) throws MessagingException, ApplicationException {
        return nerNotificationManager.notifyAwaitingManagerReview(nerNotificationWrapper.profileHash,
                nerNotificationWrapper.workflowBuilder.request,
                nerNotificationWrapper.workflowBuilder.wfProcessing);
    }

    void saveRequest(@NotNull EquipmentRequest request, WorkflowBuilder workflowBuilder) {
        EquipmentRequest persisted = equipmentRequestDao.findById(request.getId());
        boolean alreadySaved = persisted != null;

        if (null != workflowBuilder) {
            saveProcessing(workflowBuilder);
        }
        request.updatedBy = getFullName();
        request.updatedDate = new Date();
        if (alreadySaved) {
            recallModalityReviewIfModalityChanged(persisted, request);
            equipmentRequestDao.save(request);
        } else {
            equipmentRequestDao.insert(request);
        }
    }
    public List<EmailMessage> notifySubmitter(WorkflowBuilder workflowBuilder, String newStatus) throws ApplicationException {
        return nerNotificationManager.notifySubmitter(workflowBuilder, newStatus);
    }

    public String getFullName() {
        return getCurrentUser().fullName;
    }

    void saveProcessing(WorkflowBuilder workflowBuilder) {
        workflowBuilder.wfProcessing.updatedBy = getFullName();
        workflowBuilder.wfProcessing.updatedDate = new Date();
        workflowProcessingDao.update(workflowBuilder.wfProcessing);
        workflowBuilder.request.workflowProcessingRef = workflowBuilder.wfProcessing.getRef();
        workflowBuilder.request.updatedBy = getFullName();
        workflowBuilder.request.updatedDate = new Date();
        equipmentRequestDao.save(workflowBuilder.request);
    }

    private void recallModalityReviewIfModalityChanged(EquipmentRequest persisted, EquipmentRequest request) {
        ModalityRef oldModalityRef = (persisted.acquisitionInformation != null && persisted.acquisitionInformation.modalityRef != null) ?
                persisted.acquisitionInformation.modalityRef : new ModalityRef();

        ModalityRef newModalityRef = (request.acquisitionInformation != null && request.acquisitionInformation.modalityRef != null) ?
                request.acquisitionInformation.modalityRef : new ModalityRef();

        if ((StringUtil.isEmptyOrNull(oldModalityRef.getId()) && !StringUtil.isEmptyOrNull(newModalityRef.getId()))
                || (!StringUtil.isEmptyOrNull(oldModalityRef.getId()) && !oldModalityRef.getId().equals(newModalityRef.getId()))) {
            recallReviewByRequestIdAndReview(persisted.getId(), MODALITY_CONSULTANT_REVIEW);
        }
    }

    List<WorkflowProcessing> findForcedUpByNodeId(String nodeID, boolean isCompleted) {
        return workflowProcessingDao.findForcedUpByNodeId(nodeID, isCompleted);
    }

    List<WorkflowProcessing> getWfpByCurrentNodeIdAndCompletion(String orgId, boolean isCompleted) {
        return workflowProcessingDao.findByCurrentNodeIdAndCompletion(orgId, isCompleted);
    }

    List<WorkflowProcessing> getWfpByCurrentNodeIdAndCompletion(List<String> orgs, boolean isCompleted) {
        return workflowProcessingDao.findByCurrentNodeIdAndCompletion(orgs, isCompleted);
    }

    public Review addReviewComment(@NotNull String reviewDisplayName,
                                   @NotNull String comment, @NotNull WorkflowBuilder workflowBuilder) {
        Review reviewOut = null;

        if (isNotNullEmptyAndUndefined(comment)) {
            reviewOut = workflowBuilderHelper.addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing);
            saveProcessing(workflowBuilder);
        }
        return reviewOut;
    }

    List<WorkflowProcessing> getByRequestIds(List<String> requestIdsFound) {
        return workflowProcessingDao.findByRequestIds(requestIdsFound);
    }

    public WorkflowProcessing getWorkflowProcessById(@NotNull String id) {
        return workflowProcessingDao.findById(id);
    }

    public EquipmentRequestWrapper approveRequest(WorkflowBuilder workflowBuilder) throws ValidationException {

        EquipmentRequestWrapper wrapper = new EquipmentRequestWrapper();

        String message;
        WorkflowProcessing workflowProcessing = workflowBuilder.wfProcessing;
        EquipmentRequest request = workflowBuilder.request;

        // Validate entries
        requestValidator.validate(workflowBuilder.request);

        try {

            if (requestPrioritizationManager.isMarkedForPrioritization(workflowProcessing,  workflowBuilder.wfDefinition)) {
                message = "approved and sent to Prioritization";
                workflowBuilderHelper.completeWorkflow(workflowProcessing, EDmlssStatus.SENT_TO_PRIORITIZATION.toString());
                updateDmlssStatus(workflowProcessing, EDmlssStatus.SENT_TO_PRIORITIZATION.toString());
                requestPrioritizationManager.setSiteApprovedEquipmentRequestPrioritizationFields(request, workflowProcessing.currentNodeRef);
            } else {
                workflowBuilderHelper.completeWorkflow(workflowProcessing, EDmlssStatus.SENT_TO_DMLSS.toString());
                message = "approved and sent to DMLSS for further processing";
                updateDmlssStatus(workflowProcessing, EDmlssStatus.SENT_TO_DMLSS.toString());
                equipRequestManager.sendEquipmentRequestToDmlss(request);
            }
            saveWorkflowProcess(workflowBuilder);
        } catch (JMSRuntimeException e) {
            logger.error("Error sending request to DMLSS via JMS: " + request.getId() + " - message: " + e.getMessage());
            message = "Error sending request to DMLSS";
        }

        List<EmailMessage> messages = nerNotificationManager.notifySubmitter(workflowBuilder,
                message);
        wrapper.messages = messages;
        wrapper.equipmentRequest = request;

        nerNotificationManager.notifySubmitter(workflowBuilder, message);

        return wrapper;
    }

    public WorkflowProcessing reSendToPrioritization(WorkflowBuilder workflowBuilder) {
        WorkflowProcessing workflowProcessing = workflowBuilder.wfProcessing;
        if (workflowProcessing.dmlssStatus.equals(EDmlssStatus.CANCELLED_AT_PRIORITIZATION.toString())) {
            try {
                if (requestPrioritizationManager.isMarkedForPrioritization(workflowProcessing, workflowBuilder.wfDefinition)) {
                    updateDmlssStatus(workflowProcessing, EDmlssStatus.SENT_TO_PRIORITIZATION.toString());
                    requestPrioritizationManager.setSiteApprovedEquipmentRequestPrioritizationFields(workflowBuilder.request, workflowProcessing.currentNodeRef);
                    workflowProcessing = workflowProcessingDao.update(workflowProcessing);
                }
            } catch (JMSRuntimeException e) {
                String message ="Error sending request to DMLSS via JMS: " + workflowBuilder.request.getId() + " - message: " + e.getMessage();
                throw new ApplicationException(message);
            }
        }
        return workflowProcessing;
    }


    public EquipmentRequest reactivateRequest(WorkflowBuilder workflowBuilder) {
        int levelId = workflowBuilder.wfProcessing.currentLevelId;
        workflowBuilderHelper.updateCurrentLevel(levelId, EWorkflowLevelStatus.ACTIVE, "Request resumed", workflowBuilder);

        saveProcessing(workflowBuilder);
        return workflowBuilder.request;
    }

    public EquipmentRequest saveWorkflowProcess(WorkflowBuilder workflowBuilder) throws ApplicationException {
        String errMsg = isAvailable(workflowBuilder.request);
        if (null != errMsg) {
            throw new ApplicationException(errMsg);
        }

        saveProcessing(workflowBuilder);
        return workflowBuilder.request;
    }

    private ReviewWrapper notifySMEs(HashMap<String, UserProfile> reviewersHash, String reviewStatus, WorkflowBuilder workflowBuilder, String reviewDisplayName, String previousReviewStatus) throws ApplicationException, MessagingException {
        Review review = new Review();
        ReviewWrapper reviewWrapper = new ReviewWrapper();

        String reviewStatusReadable = "An equipment request is <b>ready for your review</b>.";
        if (!StringUtil.isEmptyOrNull(reviewStatus)) {
            if (reviewStatus.equalsIgnoreCase(EReviewStatus.RECALLED.toString())) {
                reviewStatusReadable = "Your equipment request review <b>has been recalled</b>.";
                reviewWrapper.messages = nerNotificationManager.notifyAwaitingExpertReview(review, reviewersHash,
                        workflowBuilder.request, workflowBuilder.wfProcessing, reviewDisplayName, reviewStatusReadable);
            } else if (reviewStatus.equalsIgnoreCase(reworkStatus)) {
                reviewStatusReadable = "An equipment request is <b>ready for review rework</b>.";
                nerNotificationManager.notifyAwaitingExpertReview(review, reviewersHash, workflowBuilder.request, workflowBuilder.wfProcessing, reviewDisplayName, reviewStatusReadable);
                reviewWrapper.messages = nerNotificationManager.notifyAwaitingExpertReview(review, reviewersHash, workflowBuilder.request, workflowBuilder.wfProcessing, reviewDisplayName, reviewStatusReadable);
            } else if (reviewStatus.equalsIgnoreCase(EReviewStatus.PENDING.toString()) &&
                    (!StringUtil.isEmptyOrNull(previousReviewStatus) && !previousReviewStatus.equalsIgnoreCase(holdStatus))) {
                nerNotificationManager.notifyAwaitingExpertReview(review, reviewersHash, workflowBuilder.request, workflowBuilder.wfProcessing, reviewDisplayName, reviewStatusReadable);
                reviewWrapper.messages = nerNotificationManager.notifyAwaitingExpertReview(review, reviewersHash, workflowBuilder.request, workflowBuilder.wfProcessing, reviewDisplayName, reviewStatusReadable);
            }
        }
        reviewWrapper.review = review;
        return reviewWrapper;
    }

    public ReviewWrapper submitReviewStatus(String reviewStatus, String reviewDisplayName, String selectedUserId,
                                            String comment, WorkflowBuilder workflowBuilder)
            throws ApplicationException, MessagingException {

        HashMap<String, UserProfile> reviewersHash = new HashMap<>();
        String previousReviewStatus = workflowBuilderHelper.getReviewStatus(reviewDisplayName, workflowBuilder);
        ReviewWrapper reviewWrapper = new ReviewWrapper();

        workflowBuilderHelper.addReviewStatus(reviewStatus, reviewDisplayName, workflowBuilder);
        String reviewerName = null;
        if (StringConstants.NULL.equals(selectedUserId) ||
                StringConstants.ANY.equals(selectedUserId) ||
                StringConstants.UNDEFINED.equals(selectedUserId) ||
                StringUtil.isEmptyOrNull(selectedUserId) ||
                EReviewStatus.SKIPPED.toString().equals(reviewStatus)) {
            selectedUserId = "";
            reviewerName = StringConstants.ANY;
        }
        // If skipped or un-skipped (new) is checked, then skip collecting SMEs for notification
        if (!EReviewStatus.SKIPPED.toString().equals(reviewStatus) && !EReviewStatus.NEW.toString().equals(reviewStatus)) {
            // Notify all users listed as a reviewer is Any, Null or Undefined is selected as the reviewing SME
            if ((selectedUserId.equals("")) || (workflowBuilder.reviewUser == null)) {
                List<ReviewUser> reviewUserList = getReviewers(workflowBuilder, reviewDisplayName);
                List<UserProfile> userProfileList = getProfilesFromReviewers(reviewUserList);
                addProfilesToReviewersHash(reviewersHash, userProfileList);
            } else {
                reviewerName = workflowBuilder.reviewUser.getFullName();
                // Notify a specific reviewing SME
                reviewersHash.put(workflowBuilder.reviewUser.email, workflowBuilder.reviewUser);
            }
        }

        if ((EReviewStatus.PENDING.toString().equals(reviewStatus) && !EReviewStatus.HOLD.toString().equals(previousReviewStatus)) &&
                (!StringConstants.NULL.equals(selectedUserId) ||
                !StringConstants.UNDEFINED.equals(selectedUserId))) {
            workflowBuilderHelper.setReviewSelectedUserId(selectedUserId, reviewDisplayName, workflowBuilder, reviewerName);
        }
        if (isNotNullEmptyAndUndefined(comment)) {
            workflowBuilderHelper.addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing);
        }

        saveProcessing(workflowBuilder);
        Review review = workflowBuilderHelper.getUpdatedReview(reviewDisplayName, workflowBuilder);

        if (reviewersHash.size() > 0) {
            reviewWrapper = notifySMEs(reviewersHash, reviewStatus, workflowBuilder, reviewDisplayName, previousReviewStatus);
        }
        reviewWrapper.review = review;
        return reviewWrapper;
    }

    void addProfilesToReviewersHash(HashMap<String, UserProfile> reviewersHash, List<UserProfile> userProfileList) {
        for (UserProfile userProfile : userProfileList) {
            reviewersHash.put(userProfile.email, userProfile);
        }
    }

    List<UserProfile> getProfilesFromReviewers(List<ReviewUser> reviewUserList) {
        List<UserProfile> userProfileList = new ArrayList<>();
        for (ReviewUser reviewUser : reviewUserList) {
            UserProfile userProfile = new UserProfile();
            userProfile.email = reviewUser.email;
            userProfile.firstName = reviewUser.firstName;
            userProfile.lastName = reviewUser.lastName;
            userProfileList.add(userProfile);
        }
        return userProfileList;
    }

    private List<ReviewUser> getReviewers(WorkflowBuilder workflowBuilder, String reviewDisplayName) {
        List<Review> reviewList = workflowBuilder.reviews;
        List<ReviewUser> reviewUsers = new ArrayList<>();
        for (Review review : reviewList) {
            if (reviewDisplayName.equals(review.reviewDisplayName)) {
                reviewUsers = review.reviewUsers;
                break;
            }
        }
        return reviewUsers;
    }

    public EquipmentRequest submitForProcessing(WorkflowBuilder workflowBuilder) throws ApplicationException {

        equipRequestManager.generateRequestSequenceNumber(workflowBuilder.request);
        setRequestSubmitter(workflowBuilder);

        // Validate entries then, insert the new request
        requestValidator.validate(workflowBuilder.request);

        saveRequest(workflowBuilder.request, null);

        // Create the new Workflow using the builder, then insert it
        WorkflowProcessing workflowProcessing = workflowBuilderHelper.buildWorkflowProcessing(workflowBuilder);
        String requestId = workflowBuilder.request.getId();
        workflowProcessing.setId(requestId);

        workflowProcessing = workflowProcessingDao.insert(workflowProcessing, false);
        workflowBuilder.wfProcessing = workflowProcessing;

        // Re-save with workflow attached, this can be removed once hard ref is removed
        saveProcessing(workflowBuilder);

        // Create new RequestPrioritization record
        requestPrioritizationManager.createRequestPrioritization(workflowBuilder.request, workflowProcessing.currentNodeRef);

        return workflowBuilder.request;
    }

    void setRequestSubmitter(WorkflowBuilder workflowBuilder) {
        if (workflowBuilder.request.requestInformation.submitter.userId == null || workflowBuilder.request.requestInformation.submitter.userId.equals("")) {
            workflowBuilder.request.requestInformation.submitter.userId = workflowBuilder.user.getId();
            workflowBuilder.request.requestInformation.submitter.firstName = workflowBuilder.user.firstName;
            workflowBuilder.request.requestInformation.submitter.lastName = workflowBuilder.user.lastName;
            workflowBuilder.request.requestInformation.submitter.phoneNumber = workflowBuilder.user.phoneNumbers.get(0).value;
            workflowBuilder.request.requestInformation.submitter.email = workflowBuilder.user.email;
            workflowBuilder.request.requestInformation.submitter.nodeRef = workflowBuilder.user.currentNodeRef;
        }
    }

    public void updateDmlssStatus(String workflowProcessingId, String newStatus) {
        WorkflowProcessing workflowProcessing = getWorkflowProcessById(workflowProcessingId);
        workflowProcessing.sentForProcurementDate = new Date();
        workflowProcessing.dmlssStatus = newStatus;
        workflowProcessing.updatedDate = new Date();
        workflowProcessing.updatedBy = getFullName();
        workflowProcessingDao.update(workflowProcessing);
    }

    void updateDmlssStatus(WorkflowProcessing workflowProcessing, String newStatus) {
        workflowProcessing.sentForProcurementDate = new Date();
        workflowProcessing.dmlssStatus = newStatus;
        workflowProcessing.updatedDate = new Date();
        workflowProcessing.updatedBy = getFullName();
    }

    public List<EmailMessage> notifyAwaitingManagerReview(Map<String, UserProfile> mngrProfileHash, String requestId) throws MessagingException, ApplicationException {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(requestId);
        WorkflowProcessing workflowProcessing = workflowProcessingDao.findById(equipmentRequest.workflowProcessingRef.id);
        return nerNotificationManager.notifyAwaitingManagerReview(mngrProfileHash, equipmentRequest, workflowProcessing);
    }

    public EquipmentRequest rejectRequest(@NotNull String processComment, WorkflowBuilder workflowBuilder) throws ApplicationException {
        int levelId = workflowBuilder.wfProcessing.currentLevelId;
        workflowBuilderHelper.updateCurrentLevel(levelId, EWorkflowLevelStatus.REJECTED, "Request rejected", workflowBuilder);
        workflowBuilderHelper.addProcessComment(processComment, workflowBuilder);

        saveProcessing(workflowBuilder);

        nerNotificationManager.notifySubmitter(workflowBuilder, "rejected");

        return workflowBuilder.request;
    }

    public EquipmentRequest holdRequest(WorkflowBuilder workflowBuilder) {
        int levelId = workflowBuilder.wfProcessing.currentLevelId;
        workflowBuilderHelper.updateCurrentLevel(levelId, EWorkflowLevelStatus.HOLD, "Request put on hold", workflowBuilder);

        saveProcessing(workflowBuilder);

        return workflowBuilder.request;
    }

    public WorkflowProcessing addProcessComment(@NotNull String comment, WorkflowBuilder workflowBuilder) {
        if (!comment.equals(StringConstants.NULL) && !comment.trim().equals("")) {
            workflowBuilderHelper.addProcessComment(comment, workflowBuilder);
        }

        saveProcessing(workflowBuilder);

        return workflowBuilder.wfProcessing;
    }

    public WorkflowProcessing removeProcessComment(@NotNull String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException {
        workflowBuilderHelper.removeProcessComment(commentId, workflowBuilder);

        saveProcessing(workflowBuilder);

        return workflowBuilder.wfProcessing;
    }

    public EquipmentRequest updateRequest(WorkflowBuilder workflowBuilder) {
        saveProcessing(workflowBuilder);

        return workflowBuilder.request;
    }

    public EquipmentRequest cancelRequest(@NotNull String processComment, WorkflowBuilder workflowBuilder) throws ApplicationException {
        workflowBuilderHelper.addProcessComment(processComment, workflowBuilder);
        workflowBuilderHelper.cancel(workflowBuilder);

        saveProcessing(workflowBuilder);

        nerNotificationManager.notifySubmitter(workflowBuilder, "canceled");

        return workflowBuilder.request;
    }

    public List<EmailMessage> notifyOfStatusChange(Map<String, UserProfile> mngrProfileHash, String requestId, String status) throws MessagingException, ApplicationException {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(requestId);
        WorkflowProcessing workflowProcessing = workflowProcessingDao.findById(equipmentRequest.workflowProcessingRef.id);
        return nerNotificationManager.notifyOfStatusChange(mngrProfileHash, equipmentRequest, workflowProcessing, status);
    }

    public Review removeReviewComment(@NotNull String reviewDisplayName,
                                      @NotNull String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException {
        Review review = workflowBuilderHelper.removeReviewComment(reviewDisplayName, commentId, workflowBuilder);

        saveProcessing(workflowBuilder);

        return review;
    }

    public WorkflowProcessing resubmitRequest(WorkflowBuilder workflowBuilder) {
        WorkflowProcessing workflowProcessing = workflowBuilderHelper.resubmit(workflowBuilder);

        saveProcessing(workflowBuilder);

        return workflowProcessing;
    }

    public EquipmentRequest submitReviewResult(@NotNull Integer resultCode, @NotNull String resultText, @NotNull String reviewDisplayName, @NotNull String comment, WorkflowBuilder workflowBuilder) throws ApplicationException {
        String errMsg = isAvailable(workflowBuilder.request);
        if (null != errMsg) {
            throw new ApplicationException(errMsg);
        }

        workflowBuilderHelper.addReviewResult(resultCode, resultText, reviewDisplayName, workflowBuilder);

        if (isNotNullEmptyAndUndefined(comment)) {
            workflowBuilderHelper.addReviewComment(reviewDisplayName, comment, workflowBuilder.wfProcessing);
        }

        saveProcessing(workflowBuilder);

        return workflowBuilder.request;
    }

    public void processEquipmentRequestResponse(EquipmentRequestResponse equipmentRequestResponse) {
        if (null != equipmentRequestResponse && !StringUtil.isEmptyOrNull(equipmentRequestResponse.nerId)) {
            WorkflowProcessing workflowProcessing = workflowProcessingDao.findByRequestId(equipmentRequestResponse.nerId);
            if (null != workflowProcessing && !StringUtil.isEmptyOrNull(equipmentRequestResponse.responseStatus)) {
                processEquipmentRequestResponseFromDmlss(workflowProcessing, equipmentRequestResponse);
            } else {
                this.logger.error("Data missing from the equipment request response.");
            }
        } else {
            this.logger.error("NerID is missing from the equipment request response.");
        }
    }

    protected void processEquipmentRequestResponseFromDmlss(WorkflowProcessing persistedWfProcessing,
                                                            EquipmentRequestResponse equipmentRequestResponse) {
        String dmlssResponseStatus = equipmentRequestResponse.responseStatus;
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(persistedWfProcessing.requestId);

        switch (dmlssResponseStatus) {
            case EquipmentRequestResponse.ACCEPTED:
                setDmlssValuesForStatus(persistedWfProcessing,
                    equipmentRequestResponse,
                    EDmlssStatus.RECEIVED_BY_DMLSS.toString(),
                    true);
                break;
            case EquipmentRequestResponse.FAILURE:
                setDmlssValuesForStatus(persistedWfProcessing,
                    equipmentRequestResponse,
                    EDmlssStatus.FAILED_BY_DMLSS.toString(),
                    false);
                break;
            case EquipmentRequestResponse.REJECTED:
                if (StringUtil.doesStringContain(equipmentRequestResponse.message, "already created", true)) {
                    setDmlssValuesForStatus(persistedWfProcessing,
                        equipmentRequestResponse,
                        EDmlssStatus.RECEIVED_BY_DMLSS.toString(),
                        true);
                } else {
                    setDmlssValuesForStatus(persistedWfProcessing,
                        equipmentRequestResponse,
                        EDmlssStatus.REJECTED_BY_DMLSS.toString(),
                        false);
                }
                break;
            default:
                setDmlssValuesForStatus(persistedWfProcessing,
                    equipmentRequestResponse,
                    EDmlssStatus.UNKNOWN.toString(),
                    false);
        }

        workflowProcessingDao.update(persistedWfProcessing);
        equipmentRequest.workflowProcessingRef = persistedWfProcessing.getRef();
        equipmentRequest.updatedDate = new Date();
        equipmentRequestDao.save(equipmentRequest);
    }

    protected void setDmlssValuesForStatus(WorkflowProcessing persistedWfProcessing,
                                           EquipmentRequestResponse equipmentRequestResponse,
                                           String dmlssStatus,
                                           boolean includeReceivedDate) {
        persistedWfProcessing.dmlssStatus = dmlssStatus;
        persistedWfProcessing.dmlssStatusMsg = equipmentRequestResponse.message;

        if (includeReceivedDate) {
            persistedWfProcessing.dmlssReceivedDate = getReceivedDate(equipmentRequestResponse);
        }

        persistedWfProcessing.updatedDate = new Date();
        persistedWfProcessing.updatedBy = StringConstants.LOGICOLE;
    }

    protected String getReceivedDate(EquipmentRequestResponse equipmentRequestResponse) {
        String receivedDateStr = new Date().toString();

        if (!StringUtil.isEmptyOrNull(equipmentRequestResponse.receivedDate)) {
            receivedDateStr = equipmentRequestResponse.receivedDate;
        }

        return receivedDateStr;

    }

    public List<WorkflowProcessing> getWorkflowsByPendingRoleId(List<String> ids, String roleId) {
        return workflowProcessingDao.findByPendingReview(ids, roleId);
    }

    public List<WorkflowProcessing> getWorkflowsByPendingRoleIdAndConsultantId(List<String> ids, String consultantId, String roleId) {
        return workflowProcessingDao.findByPendingReviewAndConsultantId(ids, consultantId, roleId);
    }

    public void recallReviewsByReviewer(String userId, String reviewDisplayName) {
        List<WorkflowProcessing> workflowProcessings = workflowProcessingDao.findActiveReviewByUserIdAndReviewName(userId, reviewDisplayName);
        workflowProcessings.forEach(workflow -> {
            for (Review review : workflow.getCurrentLevel().reviews) {
                if (reviewDisplayName.equals(review.reviewDisplayName) && review.selectedUserId.equals(userId)) {
                    review.reviewStatus = EReviewStatus.RECALLED.displayText;
                    review.selectedUserId = "";
                    review.reviewResult = null;
                    break;
                }
            }
            workflowProcessingDao.save(workflow);
        });
    }

    public void recallReviewByRequestIdAndReview(String requestId, String reviewDisplayName) {
        List<WorkflowProcessing> workflowProcessings = workflowProcessingDao.findCompletedReviewByReviewRoleId(requestId, reviewDisplayName);
        if (!ListUtil.isEmpty(workflowProcessings)) {
            workflowProcessings.forEach(workflow -> {
                workflow.levels.forEach(level -> {
                    for (Review review : level.reviews) {
                        if (reviewDisplayName.equals(review.reviewDisplayName)) {
                            review.reviewStatus = EReviewStatus.RECALLED.displayText;
                            review.selectedUserId = "";
                            review.reviewResult = null;
                            break;
                        }
                    }
                });
                workflowProcessingDao.save(workflow);
            });
        }
    }

    public void updateReviewSelectedUser(String oldUserId, String newUserId, String reviewDisplayName) {
        List<WorkflowProcessing> workflowProcessings = workflowProcessingDao.findActiveReviewByUserIdAndReviewName(oldUserId, reviewDisplayName);
        workflowProcessings.forEach(workflow -> {
            for (Review review : workflow.getCurrentLevel().reviews) {
                if (reviewDisplayName.equals(review.reviewDisplayName) && review.selectedUserId.equals(oldUserId)) {
                    review.selectedUserId = newUserId;
                    break;
                }
            }
            workflowProcessingDao.save(workflow);
        });
    }

    public void validateRequest(WorkflowBuilder workflowBuilder) {
        requestValidator.validate(workflowBuilder.request);
    }

    public Review updateReviewSelectedUserByRequestId(String requestId, String oldUserId, String newUserId, String reviewDisplayName) {
        WorkflowProcessing workflowLevelProcessing = workflowProcessingDao.findById(requestId);
        Review updatedReview = null;
        for (Review review : workflowLevelProcessing.getCurrentLevel().reviews) {
            if (review.reviewDisplayName.equals(reviewDisplayName) && oldUserId.equals(review.selectedUserId)) {
                review.selectedUserId = newUserId;
                updatedReview = review;
                break;
            }
        }
        workflowProcessingDao.save(workflowLevelProcessing);
        return updatedReview;
    }
}
