package logicole.gateway.services.equipment;

import io.swagger.annotations.*;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristics;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.process.RequestCompletionOptions;
import logicole.common.datamodels.equipment.workflow.process.Review;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.equipment.workflow.process.WorkflowSmeReviewSummary;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.gateway.rest.ExternalRestApi;
import org.apache.commons.io.IOUtils;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

@Api(tags = {"EquipmentRequest"})
@ApplicationScoped
@Path("/equipmentRequest")
public class EquipmentRequestRestApi extends ExternalRestApi<EquipmentRequestService> {

    @Inject
    private MultiPartFormUtil uploadUtil;

    @GET
    @Path("/getCurrentUser")
    public CurrentUser getCurrentUser() {
        return service.getCurrentUser();
    }

    @GET
    @Path("/getNewEquipmentRequest")
    public EquipmentRequest getNewEquipmentRequest() {
        return service.getNewEquipmentRequest();
    }

    @GET
    @Path("/getEquipmentRequests")
    public List<RequestTable> getEquipmentRequests(@QueryParam("filterId") String filterId,
                                                   @QueryParam("isCompleted") boolean isCompleted) {
        return service.getEquipmentRequests(filterId, isCompleted);
    }

    @GET
    @Path("/getEquipRequestDashboardInfo")
    public EquipRequestDashboardInfo getEquipRequestDashboardInfo() {
        return service.getEquipRequestDashboardInfo();
    }

    @GET
    @Path("/getDevices")
    public List<Device> getDevices() {
        return service.getDevices();
    }

    @GET
    @Path("/getEquipmentRequestReasons")
    public List<EquipmentRequestReason> getEquipmentRequestReasons() {
        return service.getEquipmentRequestReasons();
    }

    @GET
    @Path("/getEquipmentManufacturers")
    public List<EquipmentManufacturer> getEquipmentManufacturers() {
        return service.getEquipmentManufacturers();
    }

    @GET
    @Path("/getEquipmentOptionCategories")
    public List<EquipmentOptionCategory> getEquipmentOptionCategories() {
        return service.getEquipmentOptionCategories();
    }

    @GET
    @Path("/getEquipmentMountingTypes")
    public List<EquipmentMountingType> getEquipmentMountingTypes() {
        return service.getEquipmentMountingTypes();
    }

    @GET
    @Path("/getEquipmentTraineeTypes")
    public List<EquipmentTraineeType> getEquipmentTraineeTypes() {
        return service.getEquipmentTraineeTypes();
    }

    @POST
    @Path("/getRequestHasConsultants")
    public boolean getHasConsultantsByNomenclatureCodeAndType(
            @NotNull @QueryParam("nomenclatureCode") String nomenclatureCode,
            @NotNull @QueryParam("assetType") String assetType,
            @NotNull OrganizationRef site) {
        return service.getRequestHasConsultants(nomenclatureCode, assetType, site);
    }

    @POST
    @Path("/getNomenclatureByCodeTypeAndOrg")
    public Nomenclature getNomenclatureByCodeTypeAndOrg(
            @NotNull @QueryParam("nomenclatureCode") String nomenclatureCode,
            @NotNull @QueryParam("assetType") String assetType,
            @NotNull OrganizationRef site) {
        return service.getNomenclatureByCodeTypeAndOrg(nomenclatureCode, assetType, site);
    }

    @GET
    @Path("/buildModalityDocumentationList")
    public AcquisitionInformation buildModalityDocumentationList(@QueryParam("deviceCode") String deviceCode) {
        return service.buildModalityDocumentationList(deviceCode);
    }

    @GET
    @Path("/getTraineeLocationTypes")
    public List<TraineeLocationType> getTraineeLocationTypes() {
        return service.getTraineeLocationTypes();
    }

    @GET
    @Path("/getOrganization")
    public Organization getOrganization(@QueryParam("organizationId") String organizationId) {
        return service.getOrganization(organizationId);
    }

    @GET
    @Path("/getDevicesByMec")
    public List<Device> getDevicesByMec(@NotNull @QueryParam("mecId") String mecId) {
        return service.getDevicesByMec(mecId);
    }

    @GET
    @Path("/getAllMinimumEssentialCharacteristics")
    public List<MinimumEssentialCharacteristics> getAllMinimumEssentialCharacteristics() {
        return service.getAllMinimumEssentialCharacteristics();
    }

    @GET
    @Path("/getMinimumEssentialCharacteristicsByDeviceCode")
    public List<MinimumEssentialCharacteristics> getMinimumEssentialCharacteristicsByDeviceCode(
            @QueryParam("deviceCode") String deviceCode) {
        return service.getMinimumEssentialCharacteristicsByDeviceCode(deviceCode);
    }

    @GET
    @Path("/getMilitaryStandard1691ById")
    public MilitaryStandard1691 getMilitaryStandard1691ById(@NotNull @QueryParam("id") String id) {
        return service.getMilitaryStandard1691ById(id);
    }

    @GET
    @Path("/getMilitaryStandard1691ByJsn")
    public MilitaryStandard1691 getMilitaryStandard1691ByJsn(@NotNull @QueryParam("jsn") String jsn) {
        return service.getMilitaryStandard1691ByJsn(jsn);
    }

    @GET
    @Path("/getNerCustomers")
    public List<SiteNerCustomer> getNerCustomers() {
        return service.getNerCustomers();
    }

    @POST
    @Path("/request/saveUnsubmittedRequest")
    public EquipmentRequest saveUnsubmittedRequest(EquipmentRequest request) throws ApplicationException {
        return service.saveUnsubmittedRequest(request);
    }

    @POST
    @Path("/request/save")
    public EquipmentRequest saveRequest(EquipmentRequest request) throws ApplicationException {
        return service.saveRequest(request);
    }

    @GET
    @Path("request/buildReviews")
    public List<Review> buildReviews(@QueryParam("requestId") String requestId)
            throws ObjectNotFoundException , MessagingException {
        return service.buildReviews(requestId);
    }

    @GET
    @Path("/request/getWorkflowSmeReviewSummaryList")
    public List<WorkflowSmeReviewSummary> getWorkflowSmeReviewSummaryList(@QueryParam("requestId") String requestId)
            throws ObjectNotFoundException {
        return service.getWorkflowSmeReviewSummaryList(requestId);
    }

    @GET
    @Path("/getEquipmentRequest")
    public EquipmentRequest getEquipmentRequest(@QueryParam("id") String id) {
        return service.getEquipmentRequest(id);
    }

    @POST
    @Path("/request/saveRequestCustomerInfo")
    public EquipmentRequest saveRequestCustomerInfo(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestCustomerInfo(request);
    }

    @POST
    @Path("/request/saveRequestEquipmentInfo")
    public EquipmentRequest saveRequestEquipmentInfo(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestEquipmentInfo(request);
    }

    @POST
    @Path("/request/saveRequestExtraItems")
    public EquipmentRequest saveRequestExtraItems(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestExtraItems(request);
    }

    @POST
    @Path("/request/saveRequestInfo")
    public EquipmentRequest saveRequestInfo(EquipmentRequest request) throws ApplicationException {
        return service.saveRequestInfo(request);
    }

    @POST
    @Path("/request/saveRequestSourceOfSupply")
    public EquipmentRequest saveRequestSourceOfSupply(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestSourceOfSupply(request);
    }

    @POST
    @Path("/request/saveRequestTraining")
    public EquipmentRequest saveRequestTraining(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestTraining(request);
    }

    @POST
    @Path("/request/saveSafety")
    public EquipmentRequest saveRequestSafety(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestSafety(request);
    }

    @POST
    @Path("/request/saveTechnology")
    public EquipmentRequest saveRequestTechnology(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestTechnology(request);
    }

    @GET
    @Path("/getEquipmentRequestTypes")
    public List<EquipmentRequestType> getEquipmentRequestTypes() {
        return service.getEquipmentRequestTypes();
    }

    @GET
    @Path("/getCriticalCodes")
    public List<RequestCriticality> getCriticalCodes() {
        return service.getCriticalCodes();
    }

    @POST
    @Path("/request/saveFacilities")
    public EquipmentRequest saveRequestFacilities(EquipmentRequest request)
            throws ApplicationException {
        return service.saveFacilities(request);
    }

    @GET
    @Path("/getLiteratureTypes")
    public List<LiteratureType> getLiteratureTypes() {
        return service.getLiteratureTypes();
    }

    @POST
    @Path("/request/addReviewComment")
    public Review addReviewComment(@QueryParam("requestId") String requestId,
                                   @QueryParam("reviewDisplayName") String reviewDisplayName,
                                   String comment) throws ApplicationException {
        return service.addReviewComment(requestId, reviewDisplayName, comment);
    }

    @GET
    @Path("/request/removeReviewComment")
    public Review removeReviewComment(@QueryParam("requestId") String requestId,
                                      @QueryParam("reviewDisplayName") String reviewDisplayName,
                                      @QueryParam("commentId") String commentId) throws ApplicationException {
        return service.removeReviewComment(requestId, reviewDisplayName, commentId);
    }

    @POST
    @Path("/request/submitForProcessing")
    public EquipmentRequest submitForProcessing(EquipmentRequest request)
            throws ApplicationException {
        return service.submitForProcessing(request);
    }

    @POST
    @Path("/request/reactivate")
    public EquipmentRequest reactivateRequest(EquipmentRequest request)
            throws ApplicationException {
        return service.reactivateRequest(request);
    }

    @POST
    @Path("/request/submitReviewStatus")
    public Review submitReviewStatus(@QueryParam("requestId") String requestId,
                                     @QueryParam("status") String status,
                                     @QueryParam("reviewDisplayName") String reviewDisplayName,
                                     @QueryParam("selectedUserId") String selectedUserId,
                                     String comment) throws ApplicationException, MessagingException, ValidationException {
        return service
                .submitReviewStatus(requestId, status, reviewDisplayName, selectedUserId, comment);
    }

    @GET
    @Path("/request/workflowDefinition/getWorkflowDefinitionByService")
    public WorkflowDefinition getWorkflowDefinitionByService(
            @QueryParam("service") String service1) {
        return service.getWorkflowDefinitionByService(service1);
    }

    @GET
    @Path("/request/workflowDefinition/getDefinitionById")
    public WorkflowDefinition getWorkflowDefinitionById(@QueryParam("id") String id) {
        return service.getWorkflowDefinitionById(id);
    }

    @POST
    @Path("/request/getWorkflowProcessById")
    public WorkflowProcessing getWorkflowProcessById(@QueryParam("id") String id) {
        return service.getWorkflowProcessById(id);
    }

    @POST
    @Path("/request/saveWorkflowProcess")
    public EquipmentRequest saveWorkflowProcess(EquipmentRequest request)
            throws ApplicationException {
        return service.saveWorkflowProcess(request);
    }

    @POST
    @Path("/request/submitForHigherLevelApproval")
    public EquipmentRequest submitForHigherLevelApproval(EquipmentRequest request)
            throws ApplicationException {
        return service.submitForHigherLevelApproval(request);
    }

    @POST
    @Path("/request/approve")
    public EquipmentRequest approveRequest(EquipmentRequest request) throws ValidationException {
        return service.approveRequest(request);
    }

    @GET
    @Path("/request/verifyEcn")
    public EquipmentRecord verifyEcn(@QueryParam("ecn") String ecn,
                                     @QueryParam("customerID") String customerId) throws ApplicationException {
        return service.verifyEcn(ecn, customerId);
    }

    @GET
    @Path("/searchSiteEquipmentCatalog")
    public List<SiteCatalogRecord> searchSiteEquipmentCatalog(
            @QueryParam("searchString") String searchString) {
        return service.searchSiteEquipmentCatalog(searchString);
    }

    @GET
    @Path("/request/delete")
    public EquipmentRequest deleteRequest(@QueryParam("requestId") String requestId)
            throws ApplicationException {
        return service.deleteRequest(requestId);
    }

    @POST
    @Path("/request/saveMaintenance")
    public EquipmentRequest saveRequestMaintenance(EquipmentRequest request)
            throws ApplicationException {
        return service.saveRequestMaintenance(request);
    }

    @POST
    @Path("/request/reject")
    public EquipmentRequest rejectRequest(@QueryParam("requestId") String requestId, String processComment) throws ApplicationException {
        return service.rejectRequest(processComment, requestId);
    }

    @POST
    @Path("/request/hold")
    public EquipmentRequest holdRequest(@QueryParam("requestId") String requestId, String processComment) throws ApplicationException {
        return service.holdRequest(processComment, requestId);
    }

    @POST
    @Path("/request/addProcessComment")
    public WorkflowProcessing addProcessComment(@QueryParam("requestId") String requestId,
                                                String comment) throws ApplicationException {
        return service.addProcessComment(requestId, comment);
    }

    @POST
    @Path("/request/removeProcessComment")
    public WorkflowProcessing removeProcessComment(@QueryParam("requestId") String requestId,
                                                   @QueryParam("commentId") String commentId) throws ApplicationException {
        return service.removeProcessComment(requestId, commentId);
    }

    @GET
    @Path("/request/getRequestCompletionOptions")
    public RequestCompletionOptions getRequestCompletionOptions(
            @QueryParam("requestId") String requestId) {
        return service.getRequestCompletionOptions(requestId);
    }

    @POST
    @Path("/request/rework")
    public EquipmentRequest reworkRequest(@QueryParam("requestId") String requestId, String processComment)
            throws ApplicationException, MessagingException, ValidationException {
        return service.reworkRequest(processComment, requestId);
    }

    @POST
    @Path("/request/cancel")
    public EquipmentRequest cancelRequest(@QueryParam("requestId") String requestId, String processComment) throws ApplicationException {
        return service.cancelRequest(processComment, requestId);
    }

    @GET
    @Path("/request/reSendToPrioritization")
    public WorkflowProcessing reSendToPrioritization(@QueryParam("requestId") String requestId)
            throws ApplicationException {
        return service.reSendToPrioritization(requestId);
    }

    @POST
    @Path("/request/retract")
    public EquipmentRequest retractRequest(@QueryParam("requestId") String requestId, String processComment)
            throws ApplicationException {
        return service.retractRequest(processComment, requestId);
    }

    @GET
    @Path("/request/resubmit")
    public WorkflowProcessing resubmitRequest(@QueryParam("requestId") String requestId)
            throws ApplicationException, MessagingException, ValidationException {
        return service.resubmitRequest(requestId);
    }

    @POST
    @Path("/request/submitReviewResult")
    public EquipmentRequest submitReviewResult(@QueryParam("requestId") String requestId,
                                               @QueryParam("resultCode") Integer resultCode,
                                               @QueryParam("resultText") String resultText,
                                               @QueryParam("reviewDisplayName") String reviewDisplayName,
                                               String comment) throws ApplicationException {

        return service.submitReviewResult(requestId,
                resultCode, resultText, reviewDisplayName, comment);
    }

    @POST
    @Path("/uploadFile")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Upload a file")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to upload",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public FileManager uploadFile(
            @ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form)
            throws ApplicationException {
        InputStream inputStream;
        byte[] content;
        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        try {
            inputStream = inputPart.getBody(InputStream.class, null);
            content = IOUtils.toByteArray(inputStream);
        } catch (IOException ioe) {
            throw new FatalProcessingException(
                    "Was not able to extract file from request " + uploadedFileName);
        }

        Integer maxUploadSize = service.getMaxUploadSize();

        if (content.length > maxUploadSize) {
            throw new FatalProcessingException(
                    "Uploaded file size exceeds server max POST Size value  of " + maxUploadSize
                            + " bytes");
        }

        return service.uploadFile(content, uploadedFileName);
    }

    @GET
    @Path("/getMaxUploadSize")
    public Integer getMaxUploadSize() throws ApplicationException {
        return service.getMaxUploadSize();
    }

    @POST
    @Path("/request/saveAttachment")
    public Attachment saveAttachment(@QueryParam("requestId") String requestId, Attachment attachmentToSave) {
        return service.saveAttachment(requestId, attachmentToSave);
    }

    @GET
    @Path("/request/removeAttachment")
    public List<Attachment> removeAttachment(@QueryParam("requestId") String requestId, @QueryParam("fileId") String fileId)
            throws IOException, ApplicationException {
        return service.removeAttachment(requestId, fileId);
    }

    @GET
    @Path("/request/sendEquipmentRequestToDMLSSById")
    public EquipmentRequest sendEquipmentRequestToDMLSSById(@QueryParam("objId") String objId)
            throws ApplicationException {
        return service.sendEquipmentRequestToDMLSSById(objId);
    }

    @GET
    @Path("/sendEquipmentRequestToDMLSSByReqNum")
    public EquipmentRequest sendEquipmentRequestToDMLSSByReqNum(@QueryParam("reqNum") String reqNum)
            throws ApplicationException {
        return service.sendEquipmentRequestToDMLSSByReqNum(reqNum);
    }

    @GET
    @Path("/getEquipmentRequestByReqNum")
    public EquipmentRequest getEquipmentRequestByReqNum(@QueryParam("reqNum") String reqNum)
            throws ApplicationException {
        return service.getEquipmentRequestByReqNum(reqNum);
    }

    @GET
    @Path("/request/getPrioritizedRequestPrioritization")
    public List<RequestPrioritization> getPrioritizedRequestPrioritization() {
        return service.getPrioritizedRequestPrioritization();
    }

    @GET
    @Path("/request/getUnprioritizedRequestPrioritization")
    public List<RequestPrioritization> getUnprioritizedRequestPrioritization() {
        return service.getUnprioritizedRequestPrioritization();
    }

    @POST
    @Path("/request/updatePrioritizedRequests")
    public int updatePrioritizedRequests(List<RequestPrioritization> items) {
        return service.updatePrioritizedRequests(items);
    }

    @GET
    @Path("/request/getRequestPrioritizationByRequestId")
    public RequestPrioritization getRequestPrioritizationByRequestId(@QueryParam("requestId") String requestId) {
        return service.getRequestPrioritizationByRequestId(requestId);
    }

    @GET
    @Path("/request/getValueOfRequestsSentToDmlss")
    @Produces(MediaType.TEXT_PLAIN)
    public Double getValueOfRequestsSentToDmlss(@QueryParam("startDate") Date startDate,
                                                @QueryParam("endDate") Date endDate) {
        return service.getValueOfRequestsSentToDmlss(startDate, endDate);
    }

    @POST
    @Path("/request/sendPrioritizedRequestsToDmlss")
    public List<RequestPrioritization> sendPrioritizedRequestsToDmlss(List<RequestPrioritization> items) throws ApplicationException {
        return service.sendPrioritizedRequestsToDmlss(items);
    }

    @POST
    @Path("/request/cancelPrioritization")
    public List<RequestPrioritization> cancelPrioritization(List<RequestPrioritization> items) {
        return service.cancelPrioritization(items);
    }

    @GET
    @Path("/request/removeRequestPrioritization")
    public List<RequestPrioritization> removeRequestPrioritization(@QueryParam("id") String id) {
        return service.removeRequestPrioritization(id);
    }

    @GET
    @Path("/getDocumentTypes")
    public List<String> getDocumentTypes() {
        return service.getDocumentTypes();
    }

    @GET
    @Path("/resyncEquipmentRequestWorkflowProcess")
    public void resyncEquipmentRequestWorkflowProcess() {
        service.resyncEquipmentRequestWorkflowProcess(true);
    }

}

