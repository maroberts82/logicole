package logicole.apis.realpropertyproject;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.*;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowProcess;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/requirement")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IRequirementMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/updateRequirementWorkflowProcess")
    Requirement updateRequirementWorkflowProcess(@QueryParam("requirementId") String requirementId, RequirementWorkflowProcess requirementWorkflowProcess);


    @POST
    @Path("/notifyWorkflowReviewStatusChange")
    public List<EmailMessage> notifyWorkflowReviewStatusChange(@QueryParam("reviewId") String reviewId, Requirement requirement);

    @POST
    @Path("/notifyWorkflowReviewResultChange")
    public List<EmailMessage> notifyWorkflowReviewResultChange(@QueryParam("reviewId") String reviewId, Requirement requirement);

    @GET
    @Path("/getUserName")
    @Produces(MediaType.TEXT_PLAIN)
    String getUserName();

    @GET
    @Path("/getRequirementProgramFiscalYears")
    List<String> getRequirementProgramFiscalYears();

    @POST
    @Path("/getUnfundedRequirementsByProgramFiscalYear")
    List<Requirement> getUnfundedRequirementsByProgramFiscalYear(RequirementPrioritizationActionInfo prioritization);

    @POST
    @Path("/saveRequirementPrioritization")
    List<Requirement> saveRequirementPrioritization(RequirementPrioritizationActionInfo requirementPrioritizationActionInfo);

    @GET
    @Path("/getAllRequirements")
    List<Requirement> getAllRequirements();

    @GET
    @Path("/getRequirementsByFacilityId")
    List<Requirement> getRequirementsByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/getRequirementsList")
    List<Requirement> getRequirementsList(List<RequirementSummary> list);

    @POST
    @Path("/getRequirementsByPackageIds")
    List<Requirement> getRequirementsByPackageIds(List<String> packageIds);

    @GET
    @Path("/getAvailableRequirementsToPackage")
    List<Requirement> getAvailableRequirementsToPackage(@QueryParam("packageId") String packageId,
                                                        @QueryParam("facilityId") String facilityId);


    @POST
    @Path("/getAvailableRequirementsForProjects")
    List<Requirement> getAvailableRequirementsForProject(RealPropertyProject project);

    @GET
    @Path("/getRequirementById")
    Requirement getRequirementById(@QueryParam("id") String id);

    @GET
    @Path("findBySiteDodaacAndDmlssRequirementSerial")
    List<Requirement> findBySiteDodaacAndDmlssRequirementSerial(@NotNull @QueryParam("siteDodaac")String siteDodaac,
                                                                @NotNull @QueryParam("dmlssRequirementSerial") Integer dmlssRequirementSerial);

    @GET
    @Path("/findbySiteDodaacAndDmlssRequirementNumber")
    List<Requirement> findbySiteDodaacAndDmlssRequirementNumber(@NotNull @QueryParam("siteDodaac") String siteDodaac,
                                                                @NotNull @QueryParam("dmlssRequirementNumber") String dmlssRequirementNumber);

    @POST
    @Path("/getRequirementsByRequirementRefs")
    List<Requirement> getRequirementsByRequirementRefs(List<RequirementRef> list);

    @POST
    @Path("/getRequirementsByIds")
    List<Requirement> getRequirementsByIds(List<String> requirementIds);

    @GET
    @Path("/getRequirementsByWorkOrderId")
    List<Requirement> getRequirementsByWorkOrderId(@QueryParam("workOrderId") String workOrderId);

    @POST
    @Path("/createRequirement")
    Requirement createRequirement(Requirement requirement);


    @POST
    @Path("/updateRequirementHeader")
    Requirement updateRequirementHeader(RequirementHeader requirementHeader);

    @POST
    @Path("/updateRequirementDescription")
    Requirement updateRequirementDescription(RequirementDescription requirementDescription);

    @POST
    @Path("/updateRequirementRequest")
    Requirement updateRequirementRequest(RequirementRequest requirementRequest);

    @POST
    @Path("/updateRequirementJustification")
    Requirement updateRequirementJustification(RequirementJustification requirementJustification);

    @POST
    @Path("/updateRequirementClassification")
    Requirement updateRequirementClassification(RequirementClassification requirementClassification);

    @POST
    @Path("/updateRequirementProgram")
    Requirement updateRequirementProgram(RequirementProgram requirementProgram);

    @POST
    @Path("/updateRequirementArea")
    Requirement updateRequirementArea(RequirementArea area);

    @POST
    @Path("/updateRequirementAudit")
    Requirement updateRequirementAudit(RequirementAudit requirementAudit);

    @POST
    @Path("/updateRequirementAdditional")
    Requirement updateRequirementAdditional(RequirementAdditional requirementAdditional);

    @POST
    @Path("/updateRequirementAnalysis")
    Requirement updateRequirementAnalysis(RequirementAnalysis requirementAnalysis);

    @GET
    @Path("/updateImpactNotProvided")
    Requirement updateImpactNotProvided(@QueryParam("id") String id, @QueryParam("impactNotProvided") String impactNotProvided);

    @GET
    @Path("/updateCurrentSituation")
    Requirement updateCurrentSituation(@QueryParam("id") String id, @QueryParam("currentSituation") String currentSituation);

    @GET
    @Path("/updateRequirementExplanation")
    Requirement updateRequirementExplanation(@QueryParam("id") String id, @QueryParam("requirementExplanation") String requirementExplanation);

    @GET
    @Path("/updateHazmatInfo")
    Requirement updateHazmatInfo(@QueryParam("id") String id, @QueryParam("hazmatInfo") String hazmatInfo);

    @GET
    @Path("/updateProjectExplanation")
    Requirement updateProjectExplanation(@QueryParam("id") String id, @QueryParam("projectExplanation") String projectExplanation);

    @GET
    @Path("/updateEconomicAnalysis")
    Requirement updateEconomicAnalysis(@QueryParam("id") String id, @QueryParam("economicAnalysis") String economicAnalysis);

    @GET
    @Path("/updatePhasingSummary")
    Requirement updatePhasingSummary(@QueryParam("id") String id, @QueryParam("phasingSummary") String phasingSummary);

    @GET
    @Path("/updateOtherProposedProjects")
    Requirement updateOtherProposedProjects(@QueryParam("id") String id, @QueryParam("otherProposedProjects") String otherProposedProjects);

    @POST
    @Path("/updateRequirementAssets")
    Requirement updateRequirementAssets(@NotNull @QueryParam("id") String id, List<AssetRef> requirementAssets);

    @POST
    @Path("/updateRequirementSections")
    Requirement updateRequirementSections(@NotNull @QueryParam("id") String id, List<SectionRef> sectionRefList);

    @POST
    @Path("/updateRequirementRooms")
    Requirement updateRequirementRooms(@NotNull @QueryParam("id") String id, List<SpaceRef> requirementRooms);

    @POST
    @Path("/updateRequirementZones")
    Requirement updateRequirementZones(@NotNull @QueryParam("id") String id, List<ZoneRef> requirementZones);

    @POST
    @Path("/saveRequirementAttachment")
    Attachment saveRequirementAttachment(@QueryParam("requirementId") String requirementId, Attachment attachmentToSave);

    @GET
    @Path("/removeRequirementAttachment")
    boolean removeRequirementAttachment(@QueryParam("requirementId") String requirementId, @QueryParam("fileId") String fileId);

    @GET
    @Path("/getMaxRequirementAttachmentSize")
    Integer getMaxRequirementAttachmentSize();

    @POST
    @Path("/updateEstimateHeader")
    Requirement updateEstimateHeader(RequirementEstimateHeader estimateHeader);

    @POST
    @Path("/updateCostEstimates")
    Requirement updateCostEstimates(RequirementEstimateCost requirement);

    @POST
    @Path("/updateOverhead")
    Requirement updateOverhead(@QueryParam("id") String id, List<RequirementOverhead> overheadList);

    @POST
    @Path("/updateValidation")
    Requirement updateValidation(@QueryParam("id") String id, RequirementValidation requirementValidation);

    @POST
    @Path("/updatePackageRequirements")
    Requirement updatePackageRequirements(@NotNull @QueryParam("requirementId") String requirementId, RequirementPackage requirementPackage);

    @POST
    @Path("/getRequirementSearchResults")
    SearchResult<Requirement> getRequirementSearchResults(SearchInput searchInput);

    @GET
    @Path("getRequirementSearchEngine")
    ESearchEngine getRequirementSearchEngine();

    @GET
    @Path("/getRequirementsByEquipmentId")
    List<Requirement> getRequirementsByEquipmentId(@QueryParam("equipmentId") String equipmentId);

    @GET
    @Path("/getRequirementsByRoomId")
    List<Requirement> getRequirementsByRoomId(@QueryParam("roomId") String roomId);

    @POST
    @Path("/getRequirementsByRoomIds")
    List<AssociatedRecordsWithRoom<Requirement>> getRequirementsByRoomIds(List<String> roomIds);

    @GET
    @Path("/getRequirementCountInSpace")
    long getRequirementCountInSpace(@QueryParam("spaceId") String spaceId, @QueryParam("spaceIdentifier") String spaceIdentifier);

    @GET
    @Path("/deletePackage")
    boolean deletePackage(@QueryParam("requirementId") String requirementId);

    @POST
    @Path("/deleteRequirement")
    boolean deleteRequirement(Requirement requirement);

    @GET
    @Path("/getAllCustomFields")
    List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId);

    @GET
    @Path("/getAllCustomFieldValues")
    List<CustomFieldValue> getAllCustomFieldValues(@QueryParam("id") String id);

    @POST
    @Path("/addCustomField")
    CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                               @NotNull CustomField customField);

    @POST
    @Path("/updateCustomField")
    CustomField updateCustomField(@NotNull CustomField customField);

    @POST
    @Path("/deleteCustomField")
    void deleteCustomField(@NotNull CustomField customField);

    @GET
    @Path("/checkIfCustomFieldValuesExist")
    boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId);

    @GET
    @Path("/checkDuplicateLabel")
    boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                @QueryParam("label") String label);

    @POST
    @Path("/saveCustomFieldValues")
    List<CustomFieldValue> saveCustomFieldValues(@QueryParam("id") String id, List<CustomFieldValue> customFieldValues);

    @POST
    @Path("/createRequirementFromAsset")
    Requirement createRequirementFromAsset(RequirementAssetWrapper requirementAssetWrapper);

    @POST
    @Path("/updateAssociatedProject")
    Requirement updateAssociatedProject(@QueryParam("requirementId") String requirementId, RealPropertyProjectRef projectRef);

    @POST
    @Path("/removeAssociatedProject")
    void removeAssociatedProject(List<String> requirementList);

    @GET
    @Path("/removeParentPackageRefIdFromRequirement")
    Requirement removeParentPackageRefIdFromRequirement(@NotNull @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/getRequirementStatusCountByFacilityId")
    long getRequirementStatusCountByFacilityId(@QueryParam("facilityId") String facilityId, @QueryParam("isActive") Boolean isActive);

    @GET
    @Path("/getActiveRequirementCountByAsset")
    long getActiveRequirementCountByAsset(@QueryParam("assetId") String assetId);

    @POST
    @Path("/saveWorkOrderRef")
    void saveWorkOrderRef(@NotNull @QueryParam("requirementId") String requirementId, WorkOrderRef workOrderRef);

    @GET
    @Path("/populatePackageChildren")
    Requirement populatePackageChildren(@NotNull @QueryParam("requirementId") String requirementId);

    @POST
    @Path("/bulkUpdateRequirementsActive")
    BulkUpdateResult bulkUpdateRequirementsActive(@NotNull @QueryParam("isActive") boolean isActive, @NotNull @QueryParam("cascade") boolean cascade, List<String> ids);

    @POST
    @Path("/getAvailableRequirementsToPackageByFacilityIds")
    List<Requirement> getAvailableRequirementsToPackageByFacilityIds(@NotNull @QueryParam("packageId") String packageId, List<String> facilityIds);

    @GET
    @Path("/getAvailableRequirementsToPackageBySite")
    List<Requirement> getAvailableRequirementsToPackageBySite(@NotNull @QueryParam("packageId") String packageId,
                                                              @QueryParam("siteId") String siteId);

    @GET
    @Path("/getRequirementsBySectionId")
    List<Requirement> getRequirementsBySectionId(@QueryParam("sectionId") String sectionId, @QueryParam("isActive") Boolean isActive);

    @GET
    @Path("/getRequirementJournals")
    List<Journal> getRequirementJournals(@QueryParam("requirementId") String requirementId);

    @POST
    @Path("/saveRequirementJournal")
    Requirement saveRequirementJournal(@QueryParam("requirementId") String requirementId, Journal journal);

    @GET
    @Path("/deleteRequirementJournal")
    Requirement deleteRequirementJournal(@QueryParam("requirementId") String requirementId, @QueryParam("journalId") String journalId);

    @GET
    @Path("/updateRequirementActive")
    Requirement updateRequirementActive(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("isActive") boolean isActive, @NotNull @QueryParam("withCascade") boolean withCascade);

    @POST
    @Path("/updateRequirementsActiveByFacilityIds")
    long updateRequirementsActiveByFacilityIds(List<String> facilityId);

    @POST
    @Path("/addComment")
    List<RequirementComment> addComment(@QueryParam("requirementId") String requirementId, RequirementComment comment);

    @POST
    @Path("/saveComment")
    List<RequirementComment> saveComment(@QueryParam("requirementId") String requirementId, RequirementComment comment);

    @POST
    @Path("/removeComment")
    List<RequirementComment> removeComment(@QueryParam("requirementId") String requirementId, RequirementComment comment);

    @POST
    @Path("/convertWorkOrderToRequirement")
    Requirement convertWorkOrderToRequirement(WorkOrder workOrder);

    @GET
    @Path("/getRequirementFromWorkOrderId")
    Requirement getRequirementFromWorkOrderId(@NotNull @QueryParam("workOrderId") String workOrderId);

    @POST
    @Path("/getRequirementDashboardStats")
    RequirementDashboardInfo getRequirementDashboardStats(@QueryParam("currentUserNodeRefId") String currentUserNodeRefId, List<String> facilityIds);

    @POST
    @Path("/getRequirementsByJournalActionInfo")
    List<RequirementJournalActionInfo> getRequirementsByJournalActionInfo(List<String> facilityIds);

    @POST
    @Path("/getRequirementsByRequestActionInfo")
    List<RequirementRequestActionInfo> getRequirementsByRequestActionInfo(UserProfile userProfile);

    @GET
    @Path("/getOpenRequirementCountByFacilityId")
    long getOpenRequirementCountByFacilityId(@NotNull @QueryParam("facilityId") String facilityId);

    @POST
    @Path("/addLegacyWorkflowHistory")
    Requirement addLegacyWorkflowHistory(@NotNull @QueryParam("requirementId") String requirementId,
                                         RequirementLegacyWorkflowHistory legacyWorkflowHistory);

    @POST
    @Path("/addReplaceLegacyWorkflowHistories")
    Requirement addReplaceLegacyWorkflowHistories(@NotNull @QueryParam("requirementId") String requirementId,
                                                  List<RequirementLegacyWorkflowHistory> legacyWorkflowHistories);

    @POST
    @Path("/removeLegacyWorkflowHistory")
    Requirement removeLegacyWorkflowHistory(@NotNull @QueryParam("requirementId") String requirementId,
                                            RequirementLegacyWorkflowHistory legacyWorkflowHistory);

    @GET
    @Path("/removeAllLegacyWorkflowHistories")
    Requirement removeAllLegacyWorkflowHistories(@NotNull @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/removeAssociatedWorkOrder")
    List<Requirement> removeAssociatedWorkOrder(@QueryParam("workOrderId") String workOrderId);
    
    @GET
    @Path("/updateRequirementFundsActive")
    Requirement updateRequirementFundsActive(@NotNull @QueryParam("requirementId") String requirementId, @NotNull @QueryParam("isActive") boolean isActive);
    
    @POST
    @Path("/saveRequestFunds")
    Requirement saveRequestFunds(@NotNull @QueryParam("requirementId") String requirementId, List<RealPropertyProjectFund> requestFundList);
    
    @POST
    @Path("/saveProgrammedFunds")
    Requirement saveProgrammedFunds(@NotNull @QueryParam("requirementId") String requirementId, List<RealPropertyProjectFund> programmedFundList);

    @POST
    @Path("/saveFundUpdateBusinessEvent")
	BusinessEventHistory saveFundUpdateBusinessEvent(@NotNull @QueryParam("requirementId") String requirementId, @NotNull @QueryParam("eventType") String eventType, RPRequirementBusinessEvent event);
}
