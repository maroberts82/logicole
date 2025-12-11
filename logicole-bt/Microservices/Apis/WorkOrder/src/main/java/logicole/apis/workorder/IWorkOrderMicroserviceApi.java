package logicole.apis.workorder;

import logicole.common.api.IConfigurationMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementCriticality;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workorder.ActualCost;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.ClassificationType;
import logicole.common.datamodels.workorder.ClassificationTypeRef;
import logicole.common.datamodels.workorder.CmmsError;
import logicole.common.datamodels.workorder.CmmsErrorSearchCriteria;
import logicole.common.datamodels.workorder.CmmsErrorType;
import logicole.common.datamodels.workorder.CmmsExpenseCenter;
import logicole.common.datamodels.workorder.CmmsExpenseCenterRef;
import logicole.common.datamodels.workorder.Comment;
import logicole.common.datamodels.workorder.CostSummary;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.Impact;
import logicole.common.datamodels.workorder.ImpactReason;
import logicole.common.datamodels.workorder.ImpactType;
import logicole.common.datamodels.workorder.LaborRateFactor;
import logicole.common.datamodels.workorder.LegacyWorkRequestStatusHistory;
import logicole.common.datamodels.workorder.MaximoEventHistory;
import logicole.common.datamodels.workorder.NonCatalogPart;
import logicole.common.datamodels.workorder.PartOption;
import logicole.common.datamodels.workorder.PriorityGroup;
import logicole.common.datamodels.workorder.PriorityGroupRef;
import logicole.common.datamodels.workorder.QualityEvent;
import logicole.common.datamodels.workorder.ServiceRequest;
import logicole.common.datamodels.workorder.ServiceRequestSearchCriteria;
import logicole.common.datamodels.workorder.Severity;
import logicole.common.datamodels.workorder.SeverityRef;
import logicole.common.datamodels.workorder.Standards;
import logicole.common.datamodels.workorder.WorkLoadSearchCriteria;
import logicole.common.datamodels.workorder.WorkLoadSummary;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderBusinessEvent;
import logicole.common.datamodels.workorder.WorkOrderDashboardInfo;
import logicole.common.datamodels.workorder.WorkOrderHistory;
import logicole.common.datamodels.workorder.WorkOrderSummary;
import logicole.common.datamodels.workorder.WorkOrderSurvey;
import logicole.common.datamodels.workorder.WorkOrderType;
import logicole.common.datamodels.workorder.bulk.BulkResponse;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@Path("/workOrder")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IWorkOrderMicroserviceApi extends IConfigurationMicroserviceApi {

    @GET
    @Path("/findById")
    WorkOrder findById(@QueryParam("id") String id);

    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();

    @GET
    @Path("/getWorkOrdersByRoomId")
    List<WorkOrder> getWorkOrdersByRoomId(@QueryParam("roomId") String roomId);

    @GET
    @Path("/getWorkOrderCountInSpace")
    long getWorkOrderCountInSpace(@QueryParam("spaceId") String spaceId, @QueryParam("spaceIdentifier") String spaceIdentifier);

    @POST
    @Path("/getWorkOrdersByFacilityIds")
    List<WorkOrder> getWorkOrdersByFacilityIds(@QueryParam("facilityIds") List<String> facilityIds);

    @GET
    @Path("/getWorkOrderSummariesBySchedule")
    List<WorkOrderSummary> getWorkOrderSummariesBySchedule(@NotNull @QueryParam("scheduleId") String scheduleId);

    @GET
    @Path("/getWorkOrdersBySchedule")
    List<WorkOrder> getWorkOrdersBySchedule(@NotNull @QueryParam("scheduleId") String scheduleId);

    @POST
    @Path("/getWorkOrderNotifications")
    ApplicationNotificationWrapper getWorkOrderNotifications(ApplicationNotificationWrapper wrapper);

    @GET
    @Path("/deleteWorkOrdersBySchedule")
    void deleteWorkOrdersBySchedule(@NotNull @QueryParam("scheduleId") String scheduleId);

    @POST
    @Path("/findByIds")
    List<WorkOrder> findByIds(List<String> ids);

    @POST
    @Path("/addPriorityGroup")
    PriorityGroup addPriorityGroup(PriorityGroup priorityGroup);

    @POST
    @Path("/updatePriorityGroup")
    PriorityGroup updatePriorityGroup(PriorityGroup priorityGroup);

    @POST
    @Path("/deletePriorityGroup")
    void deletePriorityGroup(PriorityGroup priorityGroup);

    @GET
    @Path("/getActivePriorityGroups")
    List<PriorityGroup> getActivePriorityGroups();

    @GET
    @Path("/getActiveServiceRequestPriorityGroups")
    List<PriorityGroup> getActiveServiceRequestPriorityGroups();

    @GET
    @Path("/getHigherPriorityGroups")
    List<PriorityGroup> getHigherPriorityGroups(@NotNull @QueryParam("priority") Integer priority);

    @GET
    @Path("/getLowerPriorityGroups")
    List<PriorityGroup> getLowerPriorityGroups(@NotNull @QueryParam("priority") Integer priority);

    @GET
    @Path("/getActiveSeverities")
    List<Severity> getActiveSeverities();

    @GET
    @Path("/getWorkOrdersByRequirementId")
    List<WorkOrder> getWorkOrdersByRequirementId(@NotNull @QueryParam("requirementId") String requirementId);

    @GET
    @Path("/getPriorityGroupById")
    PriorityGroup getPriorityGroupById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getPriorityGroupByName")
    PriorityGroup getPriorityGroupByName(@NotNull @QueryParam("name") String name);

    @POST
    @Path("/addClassificationType")
    ClassificationType addClassificationType(ClassificationType classificationType);

    @POST
    @Path("/updateClassificationType")
    ClassificationType updateClassificationType(ClassificationType classificationType);

    @POST
    @Path("/deleteClassificationType")
    void deleteClassificationType(ClassificationType classificationType);

    @GET
    @Path("/getActiveClassificationTypes")
    List<ClassificationType> getActiveClassificationTypes();

    @GET
    @Path("/getClassificationTypeById")
    ClassificationType getClassificationTypeById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getClassificationTypeByName")
    ClassificationType getClassificationTypeByName(@NotNull @QueryParam("name") String name);

    @POST
    @Path("/saveAttachment")
    Attachment saveAttachment(@QueryParam("id") String id, Attachment attachmentToSave);

    @GET
    @Path("/removeAttachment")
    List<Attachment> removeAttachment(@QueryParam("id") String id, @QueryParam("fileId") String fileId);

    @POST
    @Path("/generateWorkOrders")
    List<WorkOrder> generateWorkOrdersForReplace(Schedule schedule);

    @POST
    @Path("/generateWorkOrdersForAppend")
    List<WorkOrder> generateWorkOrdersForAppend(Schedule schedule);

    @POST
    @Path("/saveWorkOrders")
    List<WorkOrder> saveWorkOrders(List<WorkOrder> workOrders);

    @POST
    @Path("/saveWorkOrder")
    WorkOrder saveWorkOrder(WorkOrder workOrder);

    @POST
    @Path("/updateMigratedWorkOrder")
    WorkOrder updateMigratedWorkOrder(WorkOrder workOrder);

    @POST
    @Path("/updateMigratedWOFundings")
    WorkOrder updateMigratedWOFundings(WorkOrder workOrder);
    
    @POST
    @Path("/deleteWorkOrders")
    void deleteWorkOrders(List<String> ids);

    @POST
    @Path("/addNote")
    WorkOrder addNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/saveNote")
    WorkOrder saveNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/removeNote")
    WorkOrder removeNote(@NotNull @QueryParam("id") String id, Note note);

    @GET
    @Path("/getNotes")
    List<Note> getNotes(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getAllCustomFields")
    List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId);

    @POST
    @Path("/addCustomField")
    CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                               @NotNull CustomField customField);

    @GET
    @Path("/getAllCustomFieldValues")
    List<CustomFieldValue> getAllCustomFieldValues(@QueryParam("id") String id);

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
    @Path("/updateCustomFieldRefInWorkOrders")
    void updateCustomFieldRefInWorkOrders(CustomFieldRef customFieldRef);

    @POST
    @Path("/removeCustomFieldRefFromWorkOrders")
    void removeCustomFieldRefFromWorkOrders(CustomFieldRef customFieldRef);

    @POST
    @Path("/saveWorkOrderTags")
    List<TagRef> saveWorkOrderTags(@QueryParam("id") String id, List<TagRef> tagRefList);

    @GET
    @Path("/getCmmsErrorTypes")
    List<CmmsErrorType> getCmmsErrorTypes();

    @GET
    @Path("/getCmmsErrorTypeByKey")
    CmmsErrorType getCmmsErrorTypeByKey(@NotNull @QueryParam("errorType") String errorType);

    @POST
    @Path("/getCmmsErrors")
    List<CmmsError> getCmmsErrors(CmmsErrorSearchCriteria cmmsErrorSearchCriteria);

    @POST
    @Path("/createCmmsError")
    CmmsError createCmmsError(CmmsError cmmsError);

    @GET
    @Path("/deleteCmmsError")
    void deleteCmmsError(@NotNull @QueryParam("cmmsErrorId") String cmmsErrorId);

    @GET
    @Path("/getWorkOrderSearchEngine")
    ESearchEngine getWorkOrderSearchEngine();

    @POST
    @Path("/getWorkOrderSearchResults")
    SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput);

    @GET
    @Path("/getWorkOrderHistoryByAssetId")
    List<WorkOrderHistory> getWorkOrderHistoryByAssetId(@NotNull @QueryParam("assetId") String assetId,
                                                        @NotNull @QueryParam("includeScheduled") Boolean includeScheduled,
                                                        @NotNull @QueryParam("includeUnscheduled") Boolean includeUnscheduled);

    @GET
    @Path("/getAssignmentsForWorkOrder")
    List<Assignment> getAssignmentsForWorkOrder(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/updateWorkOrderIsDeferred")
    int updateWorkOrderIsDeferred(@QueryParam("id") String id, @QueryParam("isDeferred") boolean isDeferred);

    @POST
    @Path("/createWorkOrder")
    WorkOrder createWorkOrder(WorkOrder workOrder);

    @POST
    @Path("/updateWorkOrderDetails")
    WorkOrder updateWorkOrderDetails(WorkOrder workOrder);

    @POST
    @Path("/updateWorkOrderRequester")
    WorkOrder updateWorkOrderRequester(WorkOrder workOrder);

    @POST
    @Path("/updateWorkOrderLocation")
    WorkOrder updateWorkOrderLocation(WorkOrder workOrder);

    @POST
    @Path("/updateSpaceDetails")
    WorkOrder updateSpaceDetails(WorkOrder workOrder);

    @POST
    @Path("/updateZones")
    WorkOrder updateZones(WorkOrder workOrder);

    @POST
    @Path("/updateSpaces")
    WorkOrder updateSpaces(WorkOrder workOrder);

    @POST
    @Path("/updateEstimatedCosts")
    WorkOrder updateEstimatedCosts(@QueryParam("workOrderId") String workOrderId, CostSummary costSummary);

    @POST
    @Path("/addAssignment")
    WorkOrder addAssignment(@NotNull @QueryParam("workOrderId") String workOrderId, Assignment assignment);

    @POST
    @Path("/saveAssignment")
    WorkOrder saveAssignment(@NotNull @QueryParam("workOrderId") String workOrderId, Assignment assignment);

    @POST
    @Path("/removeAssignment")
    WorkOrder removeAssignment(@NotNull @QueryParam("workOrderId") String workOrderId, Assignment assignment);

    @GET
    @Path("/getScheduledWorkOrdersByBusinessContact")
    List<WorkOrder> getScheduledWorkOrdersByBusinessContact(@NotNull @QueryParam("businessContactId") String businessContactId);

    @GET
    @Path("/getStandardsForWorkOrder")
    List<Standards> getStandardsForWorkOrder(@NotNull @QueryParam("workOrderId") String workOrderId);

    @POST
    @Path("/addStandard")
    WorkOrder addStandard(@NotNull @QueryParam("workOrderId") String workOrderId, Standards standards);

    @POST
    @Path("/saveStandard")
    WorkOrder saveStandard(@NotNull @QueryParam("workOrderId") String workOrderId, Standards standards);

    @POST
    @Path("/removeStandard")
    WorkOrder removeStandard(@NotNull @QueryParam("workOrderId") String workOrderId, Standards standards);

    @POST
    @Path("/updateSectionInspectionForWorkOrders")
    BulkResponse updateSectionInspectionForWorkOrders(@NotNull @QueryParam("ids") List<String> ids, @QueryParam("isSectionInspection") boolean isSectionInspection, List<Asset> assets);

    @POST
    @Path("/updateEnvironmentalImpacts")
    WorkOrder updateEnvironmentalImpacts(@NotNull @QueryParam("workOrderId") String workOrderId,
                                         EnvironmentalImpactSummary environmentalImpactSummary);

    @GET
    @Path("/getCountByPriorityGroupAndScope")
    long getCountByPriorityGroupAndScope(@NotNull @QueryParam("priorityGroupId") String priorityGroupId,
                                         @NotNull @QueryParam("orgIds") List<String> orgIds,
                                         @NotNull @QueryParam("workflowDefinitionNames") List<String> workflowDefinitionNames,
                                         @NotNull @QueryParam("excludePositions") List<Integer> excludePositions);

    @GET
    @Path("/getCountByClassificationTypeAndScope")
    long getCountByClassificationTypeAndScope(@NotNull @QueryParam("classificationTypeId") String classificationTypeId,
                                              @NotNull @QueryParam("orgIds") List<String> orgIds,
                                              @NotNull @QueryParam("workflowDefinitionNames") List<String> workflowDefinitionNames,
                                              @NotNull @QueryParam("excludePositions") List<Integer> excludePositions);

    @GET
    @Path("/updateImpactReason")
    ImpactReason updateImpactReason(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("name") String name);

    @POST
    @Path("/deleteImpactReason")
    void deleteImpactReason(ImpactReason impactReason);

    @GET
    @Path("/updateImpactType")
    ImpactType updateImpactType(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("name") String name);

    @POST
    @Path("/deleteImpactType")
    void deleteImpactType(ImpactType impactType);

    @POST
    @Path("/processImpactReasonRefUpdate")
    void processImpactReasonRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processImpactTypeRefUpdate")
    void processImpactTypeRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @GET
    @Path("/getImpactTypes")
    List<ImpactType> getImpactTypes();

    @GET
    @Path("/getImpactReasons")
    List<ImpactReason> getImpactReasons();

    @POST
    @Path("/addImpact")
    WorkOrder addImpact(@NotNull @QueryParam("id") String id, Impact impact);

    @POST
    @Path("/saveImpact")
    WorkOrder saveImpact(@NotNull @QueryParam("id") String id, Impact impact);

    @POST
    @Path("/removeImpact")
    WorkOrder removeImpact(@NotNull @QueryParam("id") String id, Impact impact);

    @POST
    @Path("/processTagRefUpdate")
    void processTagRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/addComment")
    WorkOrder addComment(@NotNull @QueryParam("id") String id, Comment comment);

    @POST
    @Path("/removeComment")
    WorkOrder removeComment(@NotNull @QueryParam("id") String id, Comment comment);

    @POST
    @Path("/saveComment")
    WorkOrder saveComment(@NotNull @QueryParam("id") String id, Comment comment);

    @POST
    @Path("/getScheduledWithExclusion")
    List<WorkOrder> getScheduledWithExclusion(@QueryParam("id") String id);

    @POST
    @Path("/updateWorkOrderType")
    WorkOrderType updateWorkOrderType(WorkOrderType workOrderType);

    @POST
    @Path("/createWorkOrderType")
    WorkOrderType createWorkOrderType(WorkOrderType workOrderType);

    @GET
    @Path("/deleteWorkOrderType")
    boolean deleteWorkOrderType(@QueryParam("WorkOrderTypeId") String id);

    @GET
    @Path("/getWorkOrderTypeByName")
    WorkOrderType getWorkOrderTypeByName(@QueryParam("Name") String name);

    @GET
    @Path("/getWorkOrderTypeById")
    WorkOrderType getWorkOrderTypeById(@QueryParam("Id") String id);

    @GET
    @Path("/getActiveWorkOrderTypes")
    List<WorkOrderType> getActiveWorkOrderTypes();

    @POST
    @Path("/addNonCatalogPart")
    WorkOrder addNonCatalogPart(@NotNull @QueryParam("id") String id, NonCatalogPart nonCatalogPart);

    @POST
    @Path("/updateNonCatalogPart")
    WorkOrder updateNonCatalogPart(@NotNull @QueryParam("id") String id, NonCatalogPart nonCatalogPart);

    @POST
    @Path("/removeNonCatalogPart")
    WorkOrder removeNonCatalogPart(@NotNull @QueryParam("id") String id, NonCatalogPart nonCatalogPart);

    @POST
    @Path("/findDupeNonCatalogPart")
    @Produces(MediaType.TEXT_PLAIN)
    String findDupeNonCatalogPart(@NotNull @QueryParam("workOrderId") String workOrderId,
                                  NonCatalogPart nonCatalogPart);

    @GET
    @Path("/getNonCatalogParts")
    List<NonCatalogPart> getNonCatalogParts();

    @GET
    @Path("/findSourceOptions")
    List<String> findSourceOptions();

    @GET
    @Path("/findPartOptions")
    List<PartOption> findPartOptions();

    @GET
    @Path("/getAvailableCostTypes")
    List<String> getAvailableCostTypes(@NotNull @QueryParam("workOrderId") String workOrderId);

    @POST
    @Path("/addActualCost")
    WorkOrder addActualCost(@NotNull @QueryParam("workOrderId") String workOrderId, @NotNull @QueryParam("assignmentId") String assignmentId, ActualCost actualCost);

    @POST
    @Path("/replaceActualCost")
    WorkOrder replaceActualCosts(@QueryParam("workOrderId") String workOrderId,
                                 @QueryParam("assignmentId") String assignmentId,
                                 List<ActualCost> actualCostList);

    @POST
    @Path("/updateActualCost")
    WorkOrder updateActualCost(@NotNull @QueryParam("workOrderId") String workOrderId, ActualCost actualCost);

    @POST
    @Path("/deleteActualCost")
    WorkOrder deleteActualCost(@NotNull @QueryParam("assignmentId") String assignmentId, ActualCost actualCost);

    @POST
    @Path("/prorateCostAndHours")
    WorkOrder prorateCostAndHours(@NotNull @QueryParam("workOrderId") String workOrderId, @NotNull @QueryParam("assignmentId") String assignmentId, String actualCostId);

    @POST
    @Path("/getProratedActualCost")
    List<ActualCost> getProratedActualCost(@NotNull @QueryParam("workOrderId") String workOrderId, ActualCost actualCost);

    @POST
    @Path("/processAssetRefUpdate")
    void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processSpaceRefUpdate")
    void processSpaceRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processScheduleRefUpdate")
    void processScheduleRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/getPriorityGroupFromRequirementCriticality")
    PriorityGroupRef getPriorityGroupFromRequirementCriticality(ERequirementCriticality eRequirementCriticality);

    @POST
    @Path("/getSeverityFromRequirementCriticality")
    SeverityRef getSeverityFromRequirementCriticality(ERequirementCriticality eRequirementCriticality);

    @GET
    @Path("/getDefaultPriorityGroupRef")
    PriorityGroupRef getDefaultPriorityGroupRef();

    @GET
    @Path("/getDefaultSeverityRef")
    SeverityRef getDefaultSeverityRef();

    @GET
    @Path("/getDefaultClassificationTypeRef")
    ClassificationTypeRef getDefaultClassificationTypeRef();

    @POST
    @Path("/createDeficiencyWorkOrder")
    WorkOrder createDeficiencyWorkOrder(Asset asset, @QueryParam("requesterName") String requesterName, @QueryParam("requesterContactNumber") String requesterContactNumber);

    @POST
    @Path("/getByAssetIds")
    List<WorkOrder> getByAssetIds(List<String> assetIds);

    @POST
    @Path("/processAssetGroupRefUpdate")
    void processAssetGroupRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/updateAssetGroupScheduledWorkOrderAssetRefs")
    void updateAssetGroupScheduledWorkOrderAssetRefs(Schedule schedule);

    @POST
    @Path("getWorkLoadSummary")
    List<WorkLoadSummary> getWorkLoadSummary(WorkLoadSearchCriteria workLoadSearchCriteria);

    @POST
    @Path("/getHigherPriorityWorkOrders")
    List<WorkOrder> getHigherPriorityWorkOrders(Schedule schedule);

    @POST
    @Path("/calculateEstimatedAndActualTotals")
    WorkOrder calculateEstimatedAndActualTotals(WorkOrder workOrder);

    @POST
    @Path("/getLowerPriorityWorkOrders")
    List<WorkOrder> getLowerPriorityWorkOrders(Schedule schedule);

    @POST
    @Path("/getRelatedWorkOrders")
    List<WorkOrder> getRelatedWorkOrders(Schedule schedule);

    @GET
    @Path("/getWorkOrderDashboardStats")
    WorkOrderDashboardInfo getWorkOrderDashboardStats();

    @POST
    @Path("/getWorkLoadSummaryForNextMonth")
    List<WorkLoadSummary> getWorkLoadSummaryForNextMonth(WorkLoadSearchCriteria workLoadSearchCriteria);

    @GET
    @Path("/getWorkOrdersBySectionId")
    List<WorkOrder> getWorkOrdersBySectionId(@QueryParam("SectionId") String sectionId);

    @GET
    @Path("/getLaborRateFactors")
    List<LaborRateFactor> getLaborRateFactors();

    @POST
    @Path("/saveAssignmentEstimate")
    WorkOrder saveAssignmentEstimate(@QueryParam("workOrderId") String workOrderId, Assignment assignment);

    @POST
    @Path("/saveDonatedResources")
    WorkOrder saveDonatedResources(@NotNull @QueryParam("workOrderId") String workOrderId, List<String> donatedResources);

    @POST
    @Path("/updateScheduledWorkOrders")
    void updateScheduledWorkOrders(@NotNull Schedule schedule);

    @POST
    @Path("/updateWorkOrderSections")
    WorkOrder updateWorkOrderSections(WorkOrder workOrder);

    @GET
    @Path("/getAssociateWorkOrders")
    List<WorkOrder> getAssociateWorkOrders(@NotNull @QueryParam("workOrderId") String workOrderId);

    @GET
    @Path("/getAssociateAndNonAssociateWorkOrders")
    List<WorkOrder> getAssociateAndNonAssociateWorkOrders(@NotNull @QueryParam("workOrderId") String workOrderId);

    @POST
    @Path("/updateAssociateWorkOrders")
    WorkOrder updateAssociateWorkOrders(@NotNull WorkOrder workOrder);

    @POST
    @Path("/addAssociateWorkOrder")
    void addAssociateWorkOrder(@NotNull @QueryParam("workOrderNumber") String workOrderNumber,
                               @NotNull @QueryParam("workOrderNumberToAdd") String workOrderNumberToAdd);

    @POST
    @Path("/removeAssociateWorkOrder")
    void removeAssociateWorkOrder(@NotNull @QueryParam("workOrderNumber") String workOrderNumber,
                                  @NotNull @QueryParam("workOrderNumberToRemove") String workOrderNumberToRemove);

    @POST
    @Path("/updateWorkOrderAssets")
    WorkOrder updateWorkOrderAssets(WorkOrder workOrder);

    @POST
    @Path("/updateWorkOrderProject")
    WorkOrder updateWorkOrderProject(@NotNull @QueryParam("id") String id, RealPropertyProjectRef projectRef);

    @POST
    @Path("/updateQuality")
    WorkOrder updateQuality(@NotNull WorkOrder workOrder);

    @POST
    @Path("/addQualityEvent")
    WorkOrder addQualityEvent(@NotNull @QueryParam("id") String id, QualityEvent qualityEvent);

    @GET
    @Path("/getBulkUpdateRecordLimit")
    int getBulkUpdateRecordLimit();

    @GET
    @Path("/getWorkOrdersForPrioritization")
    List<WorkOrder> getWorkOrdersForPrioritization(@NotNull @QueryParam("priorityGroupId") String priorityGroupId,
                                                   @NotNull @QueryParam("classificationTypeId") String classificationTypeId,
                                                   @NotNull @QueryParam("facilityId") String facilityId);

    @POST
    @Path("/updateWorkOrderPriorityOrder")
    int updateWorkOrderPriorityOrder(List<WorkOrder> workOrders);

    @GET
    @Path("/getClosedWorkOrderCountByFacilityId")
    long getClosedWorkOrderCountByFacilityId(@QueryParam("facilityId") String facilityid);

    @GET
    @Path("/getOpenWorkOrderCountByFacilityId")
    long getOpenWorkOrderCountByFacilityId(@QueryParam("facilityId") String facilityid);

    @GET
    @Path("/getActiveWorkOrderCountByAssetId")
    long getActiveWorkOrderCountByAssetId(@NotNull @QueryParam("id") String assetId);

    @GET
    @Path("/getNextPriorityNumber")
    int getNextPriorityNumber(@NotNull @QueryParam("priorityGroupId") String priorityGroupId,
                              @NotNull @QueryParam("classificationTypeId") String classificationTypeId,
                              @NotNull @QueryParam("facilityId") String facilityId);

    @POST
    @Path("/saveLeavingReviewStepData")
    WorkOrder saveLeavingReviewStepData(WorkOrder workOrder);

    @POST
    @Path("/updateWorkOrderRequirementRef")
    WorkOrder updateWorkOrderRequirementRef(WorkOrder workOrder);

    @POST
    @Path("/clearCloseOutReason")
    WorkOrder clearCloseOutReason(WorkOrder workOrder);

    @POST
    @Path("/saveQualitySelections")
    WorkOrder saveQualitySelections(WorkOrder workOrder);

    @GET
    @Path("/getByExternalWorkOrderId")
    List<WorkOrder> getByExternalWorkOrderId(@NotNull @QueryParam("externalWorkOrderId") String externalWorkOrderId,
                                             @NotNull @QueryParam("managedByOrgId") String managedByOrgId);

    @POST
    @Path("/addMaximoEventHistory")
    void addMaximoEventHistory(@NotNull @QueryParam("workOrderId") String workOrderId, MaximoEventHistory maximoEventHistory);

    @POST
    @Path("/updateWorkOrderEquipmentInspections")
    WorkOrder updateWorkOrderEquipmentInspections(WorkOrder workOrder);

    @GET
    @Path("/getCmmsExpenseCenters")
    List<CmmsExpenseCenter> getCmmsExpenseCenters();

    @GET
    @Path("/getCmmsExpenseCentersByOrganizationId")
    List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationId(@NotNull @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getCmmsExpenseCenterByExpenseCenterId")
    CmmsExpenseCenter getCmmsExpenseCenterByExpenseCenterId(
            @NotNull @QueryParam("expenseCenterId") String expenseCenterId);

    @GET
    @Path("/getCmmsExpenseCenterIdAndOrg")
    CmmsExpenseCenter getCmmsExpenseCenterIdAndOrg(
            @NotNull @QueryParam("expenseCenterId") String expenseCenterId,
            @NotNull @QueryParam("organizationId") String organizationId
    );

    @POST
    @Path("/createCmmsExpenseCenter")
    CmmsExpenseCenter createCmmsExpenseCenter(CmmsExpenseCenter cmmsExpenseCenter);

    @POST
    @Path("/updateCmmsExpenseCenter")
    CmmsExpenseCenter updateCmmsExpenseCenter(CmmsExpenseCenter cmmsExpenseCenter);

    @GET
    @Path("/deleteCmmsExpenseCenter")
    void deleteCmmsExpenseCenter(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getCmmsExpenseCentersByOrganizationAndFiscalYear")
    List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationAndFiscalYear(@NotNull @QueryParam("orgId") String orgId,
                                                                             @NotNull @QueryParam("fiscalYear") String fiscalYear);

    @GET
    @Path("/getDefaultCmmsExpenseCenter")
    CmmsExpenseCenter getDefaultCmmsExpenseCenter(@NotNull @QueryParam("maximoSourceDodaac") String maximoSourceDodaac,
                                                  @NotNull @QueryParam("fiscalYear") String fiscalYear);

    @GET
    @Path("getCmmsExpenseCenterById")
    CmmsExpenseCenter getCmmsExpenseCenterById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/saveCmmsExpenseCenter")
    WorkOrder saveCmmsExpenseCenter(@NotNull WorkOrder workOrder);

    @GET
    @Path("/updateWorkOrderCompletionDate")
    void updateWorkOrderCompletionDate(@NotNull @QueryParam("workOrderId") String workOrderId,
                                       @NotNull @QueryParam("completionDate") Date completionDate);

    @POST
    @Path("/createServiceRequest")
    WorkOrder createServiceRequest(WorkOrder workOrder);

    @POST
    @Path("/getServiceRequests")
    List<ServiceRequest> getServiceRequests(ServiceRequestSearchCriteria searchCriteria);

    @POST
    @Path("/cloneServiceRequest")
    WorkOrder cloneServiceRequest(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/updateServiceRequestLocation")
    WorkOrder updateServiceRequestLocation(WorkOrder workOrder);

    @POST
    @Path("/updateServiceRequestDetails")
    WorkOrder updateServiceRequestDetails(WorkOrder workOrder);

    @POST
    @Path("/updateWorkOrderSurvey")
    WorkOrder updateWorkOrderSurvey(@NotNull @QueryParam("id") String id,
                                    WorkOrderSurvey survey);

    @POST
    @Path("/addSurveyComment")
    WorkOrder addSurveyComment(@NotNull @QueryParam("id") String id, Comment comment);

    @POST
    @Path("/removeSurveyComment")
    WorkOrder removeSurveyComment(@NotNull @QueryParam("id") String id, Comment comment);

    @GET
    @Path("/findBySiteDodaacAndDmlssWorkRequestSerial")
    List<WorkOrder> findBySiteDodaacAndDmlssWorkRequestSerial(
            @NotNull @QueryParam("siteDodaac") String siteDodaac,
            @NotNull @QueryParam("dmlssWorkRequestSerial") Integer dmlssWorkRequestSerial);

    @POST
    @Path("/addReplaceLegacyWorkflowHistories")
    WorkOrder addReplaceLegacyWorkRequestStatusHistories(@NotNull @QueryParam("workOrderId") String workOrderId,
                                                         List<LegacyWorkRequestStatusHistory> statusHistories);

    @POST
    @Path("/saveSurveyComment")
    WorkOrder saveSurveyComment(@NotNull @QueryParam("id") String id, Comment comment);
    
    @GET
    @Path("/getAvailableCmmsExpenseCenterRefs")
    List<CmmsExpenseCenterRef> getAvailableCmmsExpenseCenterRefs(@NotNull @QueryParam("workOrderId") String workOrderId,
                                                                        @NotNull @QueryParam("fiscalYear") String fiscalYear);
    
    @POST
    @Path("/saveFundUpdateBusinessEvent")
	BusinessEventHistory saveFundUpdateBusinessEvent(@NotNull @QueryParam("workOrderId") String workOrderId, @NotNull @QueryParam("eventType") String eventType, WorkOrderBusinessEvent event);
}
