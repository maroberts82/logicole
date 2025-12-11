package logicole.apis.equipment;

import logicole.common.api.IMicroserviceApi;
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

import javax.mail.MessagingException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Path("/request")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IEquipmentRequestMicroserviceApi extends IMicroserviceApi {


    @POST
    @Path("/getEquipmentRequests")
    List<RequestTable> getEquipmentRequests(@QueryParam("filterId") String filterId, @QueryParam("isCompleted")
            boolean isCompleted, @QueryParam("agencyId") String agencyId, OrgIdsRoles orgIdsRoles);

    @GET
    @Path("/getRequestsReviewedBelow")
    List<RequestTable> getRequestsReviewedBelow(@QueryParam("organizationIdList") List<String> organizationIdList, @QueryParam("isCompleted") boolean isCompleted);

    @POST
    @Path("/getEquipRequestDashboardInfo")
    EquipRequestDashboardInfo getEquipRequestDashboardInfo(CurrentUser currentUser);

    @GET
    @Path("/getDevices")
    List<Device> getDevices();

    @GET
    @Path("/getEquipmentRequestReasons")
    List<EquipmentRequestReason> getEquipmentRequestReasons();

    @GET
    @Path("/getEquipmentManufacturers")
    List<EquipmentManufacturer> getEquipmentManufacturers();

    @GET
    @Path("/getEquipmentOptionCategories")
    List<EquipmentOptionCategory> getEquipmentOptionCategories();

    @GET
    @Path("/getEquipmentMountingTypes")
    List<EquipmentMountingType> getEquipmentMountingTypes();

    @GET
    @Path("/getEquipmentTraineeTypes")
    List<EquipmentTraineeType> getEquipmentTraineeTypes();

    @GET
    @Path("/getTraineeLocationTypes")
    List<TraineeLocationType> getTraineeLocationTypes();

    @GET
    @Path("/checkIfMecRefExistsInActiveEquipmentRequests")
    boolean checkIfMecRefExistsInActiveEquipmentRequests(@QueryParam("mecId") String mecId);

    @POST
    @Path("/buildModalityDocumentationList")
    AcquisitionInformation buildModalityDocumentationList(Modality modality);

    @GET
    @Path("/getAllDeviceCodes")
    List<Device> getAllDeviceCodes();

    @POST
    @Path("/getDevicesByDeviceCodes")
    List<Device> getDevicesByDeviceCodes(List<String> deviceCodes);

    @GET
    @Path("/getNerCustomers")
    List<SiteNerCustomer> getNerCustomers(@QueryParam("orgName") String orgName);

    @POST
    @Path("/request/saveUnsubmittedRequest")
    EquipmentRequest saveUnsubmittedRequest(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/save")
    EquipmentRequest saveRequest(EquipmentRequest request) throws ApplicationException;

    @GET
    @Path("/request/removeAttachment")
    List<Attachment> removeAttachment(@QueryParam("requestId") String requestId, @QueryParam("fileId") String fileId) throws ApplicationException;

    @POST
    @Path("/request/saveAttachment")
    Attachment saveAttachment(@QueryParam("requestId") String requestId, Attachment attachmentToSave);

    @GET
    @Path("/getEquipmentRequest")
    EquipmentRequest getEquipmentRequest(@QueryParam("id") String id);

    @POST
    @Path("/request/saveRequestCustomerInfo")
    EquipmentRequest saveRequestCustomerInfo(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/saveRequestEquipmentInfo")
    EquipmentRequest saveRequestEquipmentInfo(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/saveRequestExtraItems")
    EquipmentRequest saveRequestExtraItems(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/saveRequestInfo")
    EquipmentRequest saveRequestInfo(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/saveRequestSourceOfSupply")
    EquipmentRequest saveRequestSourceOfSupply(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/saveRequestTraining")
    EquipmentRequest saveRequestTraining(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/saveSafety")
    EquipmentRequest saveRequestSafety(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/saveTechnology")
    EquipmentRequest saveRequestTechnology(EquipmentRequest request) throws ApplicationException;

    @GET
    @Path("/getEquipmentRequestTypes")
    List<EquipmentRequestType> getEquipmentRequestTypes();

    @POST
    @Path("/getCriticalCodes")
    List<RequestCriticality> getCriticalCodes(String milServiceId);

    @POST
    @Path("/request/saveFacilities")
    EquipmentRequest saveFacilities(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/addReviewComment")
    Review addReviewComment(@QueryParam("reviewDisplayName") String reviewDisplayName,
                            @QueryParam("comment") String comment, WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/removeReviewComment")
    Review removeReviewComment(@QueryParam("reviewDisplayName") String reviewDisplayName,
                               @QueryParam("commentId") String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException;

    @GET
    @Path("/getLiteratureTypes")
    List<LiteratureType> getLiteratureTypes();

    @POST
    @Path("/request/submitForProcessing")
    EquipmentRequest submitForProcessing(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/notifyAwaitingManagerReview")
    List<EmailMessage> notifyAwaitingManagerReview(Map<String, UserProfile> mngrProfileHash, @QueryParam("requestId") String requestId) throws MessagingException, ApplicationException;

    @POST
    @Path("/notifyNextLevelManagers")
    List<EmailMessage> notifyNextLevelManagers(NerNotificationWrapper nerNotificationWrapper) throws MessagingException, ApplicationException;

    @POST
    @Path("/notifySubmitter")
    List<EmailMessage> notifySubmitter(WorkflowBuilder workflowBuilder, @QueryParam("newStatus") String newStatus) throws ApplicationException;

    @POST
    @Path("/notifyOfStatusChange")
    List<EmailMessage> notifyOfStatusChange(Map<String, UserProfile> mngrProfileHash, @QueryParam("requestId") String requestId, @QueryParam("status") String status) throws MessagingException, ApplicationException;

    @POST
    @Path("/request/reactivate")
    EquipmentRequest reactivateRequest(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/submitReviewStatus")
    ReviewWrapper submitReviewStatus(@QueryParam("status") String status,
                                     @QueryParam("reviewDisplayName") String reviewDisplayName,
                                     @QueryParam("selectedUserId") String selectedUserId,
                                     @QueryParam("comment") String comment,
                                     WorkflowBuilder workflowBuilder) throws ApplicationException, MessagingException;

    @GET
    @Path("/request/workflowDefinition/getDefinition")
    WorkflowDefinition getWorkflowDefinitionByService(@QueryParam("service") String service);

    @GET
    @Path("/request/workflowDefinition/getWorkflowDefinitionById")
    WorkflowDefinition getWorkflowDefinitionById(@QueryParam("id") String id);


    @POST
    @Path("/request/saveWorkflowProcess")
    EquipmentRequest saveWorkflowProcess(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/getWorkflowProcessById")
    WorkflowProcessing getWorkflowProcessById(@QueryParam("id") String id);

    @GET
    @Path("/request/getCustomCriteriaMet")
    boolean getCustomCriteriaMet(List<CustomCriteria> customCriteria, String requestId);

    @POST
    @Path("/request/approve")
    EquipmentRequestWrapper approveRequest(WorkflowBuilder workflowBuilder);

    @GET
    @Path("/request/verifyEcn")
    EquipmentRecord verifyEcn(@QueryParam("ecn") String ecn, @QueryParam("customerID") String customerId, @QueryParam("organizationId") String organizationId) throws ApplicationException;

    @POST
    @Path("/request/delete")
    EquipmentRequest deleteRequest(EquipmentRequest equipmentRequest) throws ApplicationException;

    @POST
    @Path("/request/saveMaintenance")
    EquipmentRequest saveRequestMaintenance(EquipmentRequest request) throws ApplicationException;

    @POST
    @Path("/request/reject")
    EquipmentRequest rejectRequest(@QueryParam("processComment") String processComment, WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/hold")
    EquipmentRequest holdRequest(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/addProcessComment")
    WorkflowProcessing addProcessComment(@QueryParam("comment") String comment, WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/removeProcessComment")
    WorkflowProcessing removeProcessComment(@QueryParam("commentId") String commentId, WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/rework")
    EquipmentRequest reworkRequest(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/cancel")
    EquipmentRequest cancelRequest(@QueryParam("processComment") String processComment, WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/reSendToPrioritization")
    WorkflowProcessing reSendToPrioritization(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/retract")
    EquipmentRequest retractRequest(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/resubmit")
    WorkflowProcessing resubmitRequest(WorkflowBuilder workflowBuilder) throws ApplicationException;

    @POST
    @Path("/request/submitReviewResult")
    EquipmentRequest submitReviewResult(@QueryParam("resultCode") Integer resultCode,
                                        @QueryParam("resultText") String resultText,
                                        @QueryParam("reviewDisplayName") String reviewDisplayName,
                                        @QueryParam("comment") String comment,
                                        WorkflowBuilder workflowBuilder) throws ApplicationException;

    @GET
    @Path("/request/loadStateRules")
    List<StateRule> loadStateRules();

    @GET
    @Path("/request/sendEquipmentRequestToDMLSSById")
    EquipmentRequest sendEquipmentRequestToDMLSSById(@QueryParam("objId") String objId) throws ApplicationException;

    @GET
    @Path("/request/sendEquipmentRequestToDMLSSByReqNum")
    EquipmentRequest sendEquipmentRequestToDMLSSByReqNum(@QueryParam("reqNum") String reqNum) throws ApplicationException;

    @GET
    @Path("/request/getEquipmentRequestByReqNum")
    EquipmentRequest getEquipmentRequestByReqNum(@QueryParam("reqNum") String reqNum) throws ApplicationException;

    @POST
    @Path("/request/processEquipmentRequestResponse")
    void processEquipmentRequestResponse(EquipmentRequestResponse equipmentRequestResponse);

    @GET
    @Path("/request/getPrioritizedRequestPrioritization")
    List<RequestPrioritization> getPrioritizedRequestPrioritization();

    @GET
    @Path("/request/getUnprioritizedRequestPrioritization")
    List<RequestPrioritization> getUnprioritizedRequestPrioritization();

    @POST
    @Path("/request/updatePrioritizedRequests")
    int updatePrioritizedRequests(List<RequestPrioritization> items);

    @GET
    @Path("/request/getRequestPrioritizationByRequestId")
    RequestPrioritization getRequestPrioritizationByRequestId(@QueryParam("requestId") String requestId);

    @GET
    @Path("/request/getValueOfRequestsSentToDmlss")
    public Double getValueOfRequestsSentToDmlss(@QueryParam("startDate") Date startDate,
                                                @QueryParam("endDate") Date endDate);

    @POST
    @Path("/request/sendPrioritizedRequestsToDmlss")
    List<RequestPrioritization> sendPrioritizedRequestsToDmlss(List<RequestPrioritization> itemIds) throws ApplicationException;

    @GET
    @Path("/request/getEquipmentRequestsByWorflowProcessing")
    List<EquipmentRequest> getEquipmentRequestsByWorflowProcessing(@QueryParam("id") String id);

    @POST
    @Path("/request/updateEquipmentRequestWorkflowProcessing")
    void updateEquipmentRequestWorkflowProcessing(@QueryParam("id") String id, WorkflowProcessingRef workflowProcessingRef);

    @POST
    @Path("/updateMecRefInEquipmentRequests")
    void updateMecRefInEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef);

    @POST
    @Path("/removeMecRefFromEquipmentRequests")
    void removeMecRefFromEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef);

    @POST
    @Path("/request/cancelPrioritization")
    List<RequestPrioritization> cancelPrioritization(List<RequestPrioritization> items);

    @GET
    @Path("/request/removeRequestPrioritization")
    List<RequestPrioritization> removeRequestPrioritization(@QueryParam("id") String id);

    @GET
    @Path("/request/getNewEquipmentRequest")
    EquipmentRequest getNewEquipmentRequest();

    @POST
    @Path("/updateSiteNerCustomer")
    List<EquipmentRequest> updateSiteNerCustomer(List<SiteNerCustomer> siteNerCustomerList);

    @POST
    @Path("/notifyUsersOfDeletedCustomer")
    List<EmailMessage> notifyUsersOfDeletedCustomer(@QueryParam("id") String id,
                                                    Map<String, UserProfile> userProfileMap) throws MessagingException;

    @GET
    @Path("/getDocumentTypes")
    List<String> getDocumentTypes();

    @POST
    @Path("/getNERPendingConsultantReviewsByDeviceCodes")
    List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodes(List<String> deviceCodes, @QueryParam("orgId") String orgId);

    @POST
    @Path("/getNERPendingConsultantReviewsByDeviceCodesAndConsultantId")
    List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodesAndConsultantId(List<String> deviceCodes, @QueryParam("consultantId") String consultantId,
                                                                                        @QueryParam("orgId") String orgId);

    @GET
    @Path("/request/recallReviewsByReviewer")
    void recallReviewsByReviewer(@QueryParam("userId") String userId, @QueryParam("reviewDisplayName") String reviewDisplayName);

    @GET
    @Path("/request/updateReviewSelectedUser")
    void updateReviewSelectedUser(@QueryParam("oldUserId") String oldUserId, @QueryParam("newUserId") String newUserId, @QueryParam("reviewDisplayName") String reviewDisplayName);

    @POST
    @Path("/request/validateRequest")
    void validateRequest(WorkflowBuilder workflowBuilder);

    @GET
    @Path("/request/getActiveEquipmentRequestRefs")
    List<EquipmentRequestRef> getActiveEquipmentRequestRefs();

    @GET
    @Path("/request/resyncEquipmentRequestWorkflowProcess")
    void resyncEquipmentRequestWorkflowProcess();

    @POST
    @Path("/request/updateEquipmentRequestInResponseToSubmitterMoving")
    EquipmentRequestMoveResult updateEquipmentRequestInResponseToSubmitterMoving(EquipmentRequestMoveData equipmentRequestMoveData);

    @GET
    @Path("/request/fireAllEquipmentRequestWorkflowDefinitionDRUs")
    void fireAllEquipmentRequestWorkflowDefinitionDRUs();

    @GET
    @Path("/request/updateReviewSelectedUserByRequestId")
    Review updateReviewSelectedUserByRequestId(@QueryParam("requestId") String requestId,
                                               @QueryParam("oldUserId") String oldUserId,
                                               @QueryParam("newUserId") String newUserId,
                                               @QueryParam("reviewDisplayName") String reviewDisplayName);

    @GET
    @Path("/request/storeCheckNerResult")
    CheckNerResult storeCheckNerResult(@QueryParam("runName") String runName, @QueryParam("result") String result);

    @GET
    @Path("/request/getCheckNersResults")
    List<CheckNerResult> getCheckNersResults();

    @GET
    @Path("/request/deleteCheckNersResults")
    void deleteCheckNersResults(@QueryParam("runName") String runName);
}
