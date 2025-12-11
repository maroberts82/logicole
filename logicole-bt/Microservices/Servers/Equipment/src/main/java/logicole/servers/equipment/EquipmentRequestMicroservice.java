package logicole.servers.equipment;

import logicole.apis.equipment.IEquipmentRequestMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristicsRef;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.definition.CustomCriteria;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.equipment.workflow.state.StateRule;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.equipment.business.EquipmentRequestFilterManager;
import logicole.servers.equipment.business.EquipmentRequestManager;
import logicole.servers.equipment.business.WorkflowDefinitionManager;
import logicole.servers.equipment.business.WorkflowProcessingManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;
import javax.ws.rs.QueryParam;
import java.util.Date;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EquipmentRequestMicroservice extends Microservice implements IEquipmentRequestMicroserviceApi {
    @Inject
    private EquipmentRequestFilterManager equipmentRequestFilterManager;
    @Inject
    private EquipmentRequestManager equipmentRequestManager;
    @Inject
    private WorkflowProcessingManager workflowProcessingManager;
    @Inject
    private WorkflowDefinitionManager workflowDefinitionManager;

    public EquipmentRequestMicroservice() {
        super("Equipment Request");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = equipmentRequestManager;
    }

    @Override
    public List<RequestTable> getEquipmentRequests(@QueryParam("filterId") String filterId, @QueryParam("isCompleted")
            boolean isCompleted, @QueryParam("agencyId") String agencyId, OrgIdsRoles orgIdsRoles) {
        return equipmentRequestFilterManager.getEquipmentRequests(filterId, isCompleted, orgIdsRoles.userRoles, orgIdsRoles.organizationIds, agencyId);
    }

    @Override
    public List<RequestTable> getRequestsReviewedBelow(@QueryParam("organizationIdList") List<String> organizationIdList, @QueryParam("isCompleted") boolean isCompleted) {
        return equipmentRequestFilterManager.getRequestsReviewedBelow(organizationIdList, isCompleted);
    }

    @Override
    public EquipRequestDashboardInfo getEquipRequestDashboardInfo(CurrentUser currentUser) {
        return equipmentRequestManager.getEquipRequestDashboardInfo(currentUser);
    }

    @Override
    public List<Device> getDevices() {
        return equipmentRequestManager.getDevices();
    }

    @Override
    public List<EquipmentRequestReason> getEquipmentRequestReasons() {
        return equipmentRequestManager.getEquipmentRequestReasons();
    }

    @Override
    public List<EquipmentManufacturer> getEquipmentManufacturers() {
        return equipmentRequestManager.getEquipmentManufacturers();
    }

    @Override
    public List<EquipmentOptionCategory> getEquipmentOptionCategories() {
        return equipmentRequestManager.getEquipmentOptionCategories();
    }

    @Override
    public List<EquipmentMountingType> getEquipmentMountingTypes() {
        return equipmentRequestManager.getEquipmentMountingTypes();
    }

    @Override
    public List<EquipmentTraineeType> getEquipmentTraineeTypes() {
        return equipmentRequestManager.getEquipmentTraineeTypes();
    }

    @Override
    public List<TraineeLocationType> getTraineeLocationTypes() {
        return equipmentRequestManager.getTraineeLocationTypes();
    }

    @Override
    public boolean checkIfMecRefExistsInActiveEquipmentRequests(@QueryParam("mecId") String mecId) {
        return equipmentRequestManager.checkIfMecRefExistsInActiveEquipmentRequests(mecId);
    }

    @Override
    public AcquisitionInformation buildModalityDocumentationList(Modality modality) {
        return equipmentRequestManager.buildModalityDocumentationList(modality);
    }

    @Override
    public List<Device> getAllDeviceCodes() {
        return equipmentRequestManager.getAllDeviceCodes();
    }

    @Override
    public List<Device> getDevicesByDeviceCodes(List<String> deviceCodes) {
        return equipmentRequestManager.getDevicesByDeviceCodes(deviceCodes);
    }

    @Override
    public List<SiteNerCustomer> getNerCustomers(@QueryParam("orgName") String orgName) {
        return equipmentRequestManager.getNerCustomers(orgName);
    }

    @Override
    public EquipmentRequest saveUnsubmittedRequest(EquipmentRequest request) throws ApplicationException {
        return equipmentRequestManager.saveUnsubmittedRequest(request);
    }

    @Override
    public EquipmentRequest saveRequest(EquipmentRequest request) {
        return equipmentRequestManager.saveRequest(request);
    }

    public List<Attachment> removeAttachment(String requestId,
                                             String fileId) {
        return equipmentRequestManager.removeAttachment(requestId, fileId);
    }

    public Attachment saveAttachment(String requestId, Attachment attachmentToSave) {
        return equipmentRequestManager.saveAttachment(requestId, attachmentToSave);
    }

    @Override
    public EquipmentRequest getEquipmentRequest(@QueryParam("id") String id) {
        return equipmentRequestManager.getEquipmentRequest(id);
    }

    @Override
    public EquipmentRequest saveRequestCustomerInfo(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestCustomerInfo(request);
    }

    @Override
    public EquipmentRequest saveRequestEquipmentInfo(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestEquipmentInfo(request);
    }

    @Override
    public EquipmentRequest saveRequestExtraItems(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestExtraItems(request);
    }

    @Override
    public EquipmentRequest saveRequestInfo(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestInfo(request);
    }

    @Override
    public EquipmentRequest saveRequestSourceOfSupply(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestSourceOfSupply(request);
    }

    @Override
    public EquipmentRequest saveRequestTraining(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestTraining(request);
    }

    @Override
    public EquipmentRequest saveRequestSafety(EquipmentRequest request) {
        return equipmentRequestManager.saveSafety(request);
    }

    @Override
    public EquipmentRequest saveRequestTechnology(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestTechnology(request);
    }

    @Override
    public List<EquipmentRequestType> getEquipmentRequestTypes() {
        return equipmentRequestManager.getEquipmentRequestTypes();
    }

    @Override
    public List<RequestCriticality> getCriticalCodes(String milServiceId) {
        return equipmentRequestManager.getCriticalCodes(milServiceId);
    }

    @Override
    public EquipmentRequest saveFacilities(EquipmentRequest request) {
        return equipmentRequestManager.saveFacilities(request);
    }

    @Override
    public List<LiteratureType> getLiteratureTypes() {
        return equipmentRequestManager.getLiteratureTypes();
    }

    @Override
    public Review addReviewComment(@QueryParam("reviewDisplayName") String reviewDisplayName,
                                   @QueryParam("comment") String comment, WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.addReviewComment(reviewDisplayName, comment, workflowBuilder);
    }

    @Override
    public Review removeReviewComment(@QueryParam("reviewDisplayName") String reviewDisplayName,
                                      @QueryParam("commentId") String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException {
        return workflowProcessingManager.removeReviewComment(reviewDisplayName, commentId, workflowBuilder);
    }

    @Override
    public EquipmentRequest submitForProcessing(WorkflowBuilder workflowBuilder) throws ApplicationException {
        return workflowProcessingManager.submitForProcessing(workflowBuilder);
    }

    @Override
    public List<EmailMessage> notifyAwaitingManagerReview(Map<String, UserProfile> mngrProfileHash, @QueryParam("requestId") String requestId) throws MessagingException, ApplicationException {
        return workflowProcessingManager.notifyAwaitingManagerReview(mngrProfileHash, requestId);
    }

    @Override
    public List<EmailMessage> notifyNextLevelManagers(NerNotificationWrapper nerNotificationWrapper) throws MessagingException, ApplicationException {
        return workflowProcessingManager.notifyNextLevelManagers(nerNotificationWrapper);
    }

    @Override
    public EquipmentRequest reactivateRequest(WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.reactivateRequest(workflowBuilder);
    }

    public List<EmailMessage> notifySubmitter(WorkflowBuilder workflowBuilder, String newStatus) throws ApplicationException {
        return workflowProcessingManager.notifySubmitter(workflowBuilder, newStatus);
    }

    public ReviewWrapper submitReviewStatus(@QueryParam("status") String status,
                                            @QueryParam("reviewDisplayName") String reviewDisplayName,
                                            @QueryParam("selectedUserId") String selectedUserId,
                                            @QueryParam("comment") String comment,
                                            WorkflowBuilder workflowBuilder)
            throws ApplicationException, MessagingException {

        return workflowProcessingManager.submitReviewStatus(status, reviewDisplayName, selectedUserId, comment, workflowBuilder);
    }

    @Override
    public WorkflowDefinition getWorkflowDefinitionByService(@QueryParam("service") String service) {
        return workflowDefinitionManager.getWorkflowDefinitionByService(service);
    }

    @Override
    public WorkflowDefinition getWorkflowDefinitionById(@QueryParam("id") String id) {
        return workflowDefinitionManager.getWorkflowDefinitionById(id);
    }

    @Override
    public EquipmentRequest saveWorkflowProcess(WorkflowBuilder workflowBuilder) throws ApplicationException {
        return workflowProcessingManager.saveWorkflowProcess(workflowBuilder);
    }

    @Override
    public WorkflowProcessing getWorkflowProcessById(@QueryParam("id") String id) {
        return workflowProcessingManager.getWorkflowProcessById(id);
    }

    @Override
    public boolean getCustomCriteriaMet(List<CustomCriteria> customCriteria, String requestId) {
        return equipmentRequestManager.getCustomCriteriaMet(customCriteria, requestId);
    }

    @Override
    public EquipmentRequestWrapper approveRequest(WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.approveRequest(workflowBuilder);
    }

    @Override
    public EquipmentRecord verifyEcn(@QueryParam("ecn") String ecn,
                                     @QueryParam("customerID") String customerId, @QueryParam("organizationId") String organizationId) throws ApplicationException {
        return equipmentRequestManager.verifyEcn(ecn, customerId, organizationId);
    }

    @Override
    public EquipmentRequest deleteRequest(EquipmentRequest equipmentRequest) {
        return equipmentRequestManager.deleteRequest(equipmentRequest);
    }

    @Override
    public EquipmentRequest saveRequestMaintenance(EquipmentRequest request) {
        return equipmentRequestManager.saveRequestMaintenance(request);
    }

    @Override
    public EquipmentRequest rejectRequest(@QueryParam("processComment") String processComment, WorkflowBuilder workflowBuilder) throws ApplicationException {
        return workflowProcessingManager.rejectRequest(processComment, workflowBuilder);
    }

    @Override
    public EquipmentRequest holdRequest(WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.holdRequest(workflowBuilder);
    }

    @Override
    public WorkflowProcessing addProcessComment(@QueryParam("comment") String comment, WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.addProcessComment(comment, workflowBuilder);
    }

    @Override
    public WorkflowProcessing removeProcessComment(@QueryParam("commentId") String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException {
        return workflowProcessingManager.removeProcessComment(commentId, workflowBuilder);
    }

    @Override
    public EquipmentRequest reworkRequest(WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.updateRequest(workflowBuilder);
    }

    @Override
    public EquipmentRequest cancelRequest(@QueryParam("processComment") String processComment, WorkflowBuilder workflowBuilder) throws ApplicationException {
        return workflowProcessingManager.cancelRequest(processComment, workflowBuilder);
    }

    @Override
    public WorkflowProcessing reSendToPrioritization(WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.reSendToPrioritization(workflowBuilder);
    }

    @Override
    public EquipmentRequest retractRequest(WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.updateRequest(workflowBuilder);
    }

    @Override
    public List<EmailMessage> notifyOfStatusChange(Map<String, UserProfile> mngrProfileHash, @QueryParam("requesId") String requestId, @QueryParam("status") String status) throws MessagingException, ApplicationException {
        return workflowProcessingManager.notifyOfStatusChange(mngrProfileHash, requestId, status);
    }

    @Override
    public WorkflowProcessing resubmitRequest(WorkflowBuilder workflowBuilder) {
        return workflowProcessingManager.resubmitRequest(workflowBuilder);
    }

    @Override
    public EquipmentRequest submitReviewResult(@QueryParam("resultCode") Integer resultCode,
                                               @QueryParam("resultText") String resultText,
                                               @QueryParam("reviewDisplayName") String reviewDisplayName,
                                               @QueryParam("comment") String comment,
                                               WorkflowBuilder workflowBuilder) throws ApplicationException {
        return workflowProcessingManager.submitReviewResult(resultCode, resultText, reviewDisplayName, comment, workflowBuilder);
    }

    @Override
    public List<StateRule> loadStateRules() {
        return equipmentRequestManager.loadStateRules();
    }

    @Override
    public EquipmentRequest sendEquipmentRequestToDMLSSById(String objId) throws ApplicationException {
        return equipmentRequestManager.sendEquipmentRequestToDmlssbyId(objId);
    }

    @Override
    public EquipmentRequest sendEquipmentRequestToDMLSSByReqNum(String reqNum) throws ApplicationException {
        return equipmentRequestManager.sendEquipmentRequestToDMLSSByReqNum(reqNum);
    }

    @Override
    public EquipmentRequest getEquipmentRequestByReqNum(String reqNum) throws ApplicationException {
        return equipmentRequestManager.getEquipmentRequestByReqNum(reqNum);
    }

    @Override
    public void processEquipmentRequestResponse(EquipmentRequestResponse equipmentRequestResponse) {
        workflowProcessingManager.processEquipmentRequestResponse(equipmentRequestResponse);
    }

    @Override
    public List<RequestPrioritization> getPrioritizedRequestPrioritization() {
        return equipmentRequestManager.getPrioritizedRequestPrioritization();
    }

    @Override
    public List<RequestPrioritization> getUnprioritizedRequestPrioritization() {
        return equipmentRequestManager.getUnprioritizedRequestPrioritization();
    }

    @Override
    public int updatePrioritizedRequests(List<RequestPrioritization> items) {
        return equipmentRequestManager.updatePrioritizedRequests(items);
    }

    @Override
    public RequestPrioritization getRequestPrioritizationByRequestId(String requestId) {
        return equipmentRequestManager.getRequestPrioritizationByRequestId(requestId);
    }

    @Override
    public List<RequestPrioritization> sendPrioritizedRequestsToDmlss(List<RequestPrioritization> itemIds) throws ApplicationException {
        return equipmentRequestManager.sendPrioritizedRequestsToDmlss(itemIds);
    }

    @Override
    public List<EquipmentRequest> getEquipmentRequestsByWorflowProcessing(String id) {
        List<EquipmentRequest> results = equipmentRequestManager.getEquipmentRequestsByWorflowProcessing(id);
        return results;
    }

    @Override
    public void updateEquipmentRequestWorkflowProcessing(String id, WorkflowProcessingRef workflowProcessingRef) {
        equipmentRequestManager.updateEquipmentRequestWorkflowProcessing(id, workflowProcessingRef);
    }

    @Override
    public void updateMecRefInEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        equipmentRequestManager.updateMecRefInEquipmentRequests(mecRef);
    }

    @Override
    public void removeMecRefFromEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        equipmentRequestManager.removeMecRefFromEquipmentRequests(mecRef);
    }

    @Override
    public Double getValueOfRequestsSentToDmlss(Date startDate, Date endDate) {
        return equipmentRequestManager.getValueOfRequestsSentToDmlss(startDate, endDate);
    }

    @Override
    public List<RequestPrioritization> cancelPrioritization(List<RequestPrioritization> items) {
        return equipmentRequestManager.cancelPrioritization(items);
    }

    @Override
    public List<RequestPrioritization> removeRequestPrioritization(String id) {
        return equipmentRequestManager.removeRequestPrioritization(id);
    }

    @Override
    public EquipmentRequest getNewEquipmentRequest() {
        return equipmentRequestManager.getNewEquipmentRequest();
    }

    @Override
    public List<EquipmentRequest> updateSiteNerCustomer(List<SiteNerCustomer> siteNerCustomerList) {
        return equipmentRequestManager.updateSiteNerCustomer(siteNerCustomerList);
    }

    @Override
    public List<EmailMessage> notifyUsersOfDeletedCustomer(String id, Map<String, UserProfile> userProfileMap) throws MessagingException {
        return equipmentRequestManager.notifyUsersOfDeletedCustomer(id, userProfileMap);
    }

    @Override
    public List<String> getDocumentTypes() {
        return equipmentRequestManager.getDocumentTypes();
    }

    @Override
    public List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodes(List<String> deviceCodes, String orgId) {
        return equipmentRequestManager.getNERPendingConsultantReviewsByDeviceCodes(deviceCodes, orgId);
    }

    @Override
    public List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodesAndConsultantId(List<String> deviceCodes, String consultantId, String orgId) {
        return equipmentRequestManager.getNERPendingConsultantReviewsByDeviceCodesAndConsultantId(deviceCodes, consultantId, orgId);
    }

    @Override
    public void recallReviewsByReviewer(String userId, String reviewDisplayName) {
        workflowProcessingManager.recallReviewsByReviewer(userId, reviewDisplayName);
    }

    @Override
    public void updateReviewSelectedUser(String oldUserId, String newUserId, String reviewDisplayName) {
        workflowProcessingManager.updateReviewSelectedUser(oldUserId, newUserId, reviewDisplayName);
    }

    @Override
    public void validateRequest(WorkflowBuilder workflowBuilder) {
        workflowProcessingManager.validateRequest(workflowBuilder);
    }

        @Override
    public List<EquipmentRequestRef> getActiveEquipmentRequestRefs() {
        return equipmentRequestManager.getActiveEquipmentRequestRefs();
    }

    @Override
    public void resyncEquipmentRequestWorkflowProcess() {
        equipmentRequestManager.resyncEquipmentRequestWorkflowProcess();
    }

    @Override
    public EquipmentRequestMoveResult updateEquipmentRequestInResponseToSubmitterMoving(EquipmentRequestMoveData equipmentRequestMoveData) {
        return equipmentRequestManager.updateEquipmentRequestInResponseToSubmitterMoving(equipmentRequestMoveData);
    }

    @Override
    public void fireAllEquipmentRequestWorkflowDefinitionDRUs() {
        equipmentRequestManager.fireAllEquipmentRequestWorkflowDefintionDRUs();
    }

    @Override
    public Review updateReviewSelectedUserByRequestId(String requestId, String oldUserId, String newUserId, String reviewDisplayName) {
        return workflowProcessingManager.updateReviewSelectedUserByRequestId(requestId, oldUserId, newUserId, reviewDisplayName);
    }

    @Override
    public CheckNerResult storeCheckNerResult(String runName, String message) {
        return equipmentRequestManager.storeCheckNerResult(runName, message);
    }

    @Override
    public List<CheckNerResult> getCheckNersResults() {
        return equipmentRequestManager.getCheckNersResults();
    }

    @Override
    public void deleteCheckNersResults(String runName) {
        equipmentRequestManager.deleteCheckNersResults(runName);
    }
}

