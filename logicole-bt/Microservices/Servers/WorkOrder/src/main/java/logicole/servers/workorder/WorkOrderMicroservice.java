package logicole.servers.workorder;

import logicole.apis.workorder.IWorkOrderMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.HealthCheckResult;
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
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.notification.NotificationProfileUtil;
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
import logicole.common.general.util.FileUtil;
import logicole.common.servers.servers.Microservice;
import logicole.servers.workorder.business.WorkOrderManager;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class WorkOrderMicroservice extends Microservice implements IWorkOrderMicroserviceApi {

    private static final String FROM = "LogiCole-AutomatedEmail@DoNotReply";
    @Inject
    private WorkOrderManager workOrderManager;
    @Inject
    private NotificationProfileUtil notificationProfileUtil;
    @Inject
    private FileUtil fileUtil;

    public WorkOrderMicroservice() {
        super("Work Order");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        this.manager = workOrderManager;
    }

    @Override
    public Integer getMaxUploadSize() {
        return workOrderManager.getMaxUploadSize();
    }

    @Override
    public WorkOrder findById(String id) {
        return workOrderManager.findById(id);
    }

    @Override
    public List<WorkOrder> getWorkOrdersByRoomId(String roomId) {
        return workOrderManager.getWorkOrdersByRoomId(roomId);
    }

    @Override
    public ApplicationNotificationWrapper getWorkOrderNotifications(ApplicationNotificationWrapper wrapper) {
        try {
            EmailMessage emailMessage = new EmailMessage();
            String emailBodyString = "";
            emailBodyString = fileUtil.getClasspathFileString(wrapper.notificationType.fileName);

            if (emailBodyString != null) {
                for (Map.Entry<String, String> entry : wrapper.messageData.entrySet()) {
                    emailBodyString = emailBodyString.replaceAll(entry.getKey(), entry.getValue());
                }
            }

            emailMessage.to.add(wrapper.submitterProfile.email);
            emailMessage.bcc.addAll(wrapper.emailAddresses);
            emailMessage.from = FROM;
            emailMessage.subject = wrapper.notificationType.subject;

            emailMessage.body = emailBodyString;
            wrapper.emailMessage = emailMessage;

            String notificationText = wrapper.notificationType.notificationText;
            for (Map.Entry<String, String> entry : wrapper.messageData.entrySet()) {
                notificationText = notificationText.replaceAll(entry.getKey(), entry.getValue());
            }

            ApplicationNotification applicationNotification = new ApplicationNotification();
            applicationNotification.content = notificationText;
            applicationNotification.profiles = notificationProfileUtil.buildProfiles(wrapper.applicationNotificationIds);
            applicationNotification.subSystem = wrapper.notificationType.subsystem;

            wrapper.notification = applicationNotification;

        } catch (IOException e) {
            logger.info("Failed to get Work Order Notifications: " + e.getMessage(), e);
        }

        return wrapper;
    }

    @Override
    public List<CmmsErrorType> getCmmsErrorTypes() {
        return workOrderManager.getCmmsErrorTypes();
    }

    @Override
    public CmmsErrorType getCmmsErrorTypeByKey(String errorType) {
        return workOrderManager.getCmmsErrorTypeByKey(errorType);
    }

    @Override
    public List<CmmsError> getCmmsErrors(CmmsErrorSearchCriteria cmmsErrorSearchCriteria) {
        return workOrderManager.getCmmsErrors(cmmsErrorSearchCriteria);
    }

    @Override
    public CmmsError createCmmsError(CmmsError cmmsError) {
        return workOrderManager.createCmmsError(cmmsError);
    }

    @Override
    public void deleteCmmsError(String cmmsErrorId) {
        workOrderManager.deleteCmmsError(cmmsErrorId);
    }

    @Override
    public long getWorkOrderCountInSpace(String spaceId, String spaceIdentifier) {
        return workOrderManager.getWorkOrderCountInSpace(spaceId, spaceIdentifier);
    }

    @Override
    public List<WorkOrder> getWorkOrdersByFacilityIds(List<String> facilityIds) {
        return workOrderManager.getWorkOrdersByFacilityIds(facilityIds);
    }

    @Override
    public List<WorkOrderSummary> getWorkOrderSummariesBySchedule(String scheduleId) {
        return workOrderManager.getWorkOrderSummariesBySchedule(scheduleId);
    }

    @Override
    public void deleteWorkOrdersBySchedule(String scheduleId) {
        workOrderManager.deleteWorkOrdersBySchedule(scheduleId);
    }

    @Override
    public List<WorkOrder> findByIds(List<String> ids) {
        return workOrderManager.findByIds(ids);
    }

    @Override
    public PriorityGroup addPriorityGroup(PriorityGroup priorityGroup) {
        return workOrderManager.addPriorityGroup(priorityGroup);
    }

    @Override
    public PriorityGroup updatePriorityGroup(PriorityGroup priorityGroup) {
        return workOrderManager.updatePriorityGroup(priorityGroup);
    }

    @Override
    public void deletePriorityGroup(PriorityGroup priorityGroup) {
        workOrderManager.deletePriorityGroup(priorityGroup);
    }

    @Override
    public List<PriorityGroup> getActivePriorityGroups() {
        return workOrderManager.getActivePriorityGroups();
    }

    @Override
    public List<PriorityGroup> getActiveServiceRequestPriorityGroups() {
        return workOrderManager.getActiveServiceRequestPriorityGroups();
    }

    @Override
    public List<PriorityGroup> getHigherPriorityGroups(Integer priority) {
        return workOrderManager.getHigherPriorityGroups(priority);
    }

    @Override
    public List<PriorityGroup> getLowerPriorityGroups(Integer priority) {
        return workOrderManager.getLowerPriorityGroups(priority);
    }

    @Override
    public List<Severity> getActiveSeverities() {
        return workOrderManager.getActiveSeverities();
    }

    @Override
    public PriorityGroup getPriorityGroupById(String id) {
        return workOrderManager.getPriorityGroupById(id);
    }

    @Override
    public PriorityGroup getPriorityGroupByName(String name) {
        return workOrderManager.getPriorityGroupByName(name);
    }

    @Override
    public List<WorkOrder> generateWorkOrdersForReplace(Schedule schedule) {
        return workOrderManager.generateWorkOrdersForReplace(schedule);
    }

    @Override
    public List<WorkOrder> generateWorkOrdersForAppend(Schedule schedule) {
        return workOrderManager.generateWorkOrdersForAppend(schedule);
    }

    @Override
    public List<WorkOrder> saveWorkOrders(List<WorkOrder> workOrders) {
        return workOrderManager.saveWorkOrders(workOrders);
    }

    @Override
    public WorkOrder saveWorkOrder(WorkOrder workOrder) {
        return workOrderManager.saveWorkOrder(workOrder);
    }

    @Override
    public WorkOrder updateMigratedWorkOrder(WorkOrder workOrder) {
        return workOrderManager.updateMigratedWorkOrder(workOrder);
    }
    
    @Override
    public WorkOrder updateMigratedWOFundings(WorkOrder workOrder) {
        return workOrderManager.updateMigratedWOFundings(workOrder);
    }

    @Override
    public void deleteWorkOrders(List<String> ids) {
        List<ObjectId> objectIds = new ArrayList<>();

        for (String id : ids) {
            objectIds.add(new ObjectId(id));
        }

        workOrderManager.deleteWorkOrders(objectIds);
    }

    @Override
    public HealthCheckResult checkHealth() {
        return workOrderManager.checkHealth();
    }

    @Override
    public ClassificationType addClassificationType(ClassificationType classificationType) {
        return workOrderManager.addClassificationType(classificationType);
    }

    @Override
    public ClassificationType updateClassificationType(ClassificationType classificationType) {
        return workOrderManager.updateClassificationType(classificationType);
    }

    @Override
    public void deleteClassificationType(ClassificationType classificationType) {
        workOrderManager.deleteClassificationType(classificationType);
    }

    @Override
    public List<ClassificationType> getActiveClassificationTypes() {
        return workOrderManager.getActiveClassificationTypes();
    }

    @Override
    public ClassificationType getClassificationTypeById(String id) {
        return workOrderManager.getClassificationTypeById(id);
    }

    @Override
    public ClassificationType getClassificationTypeByName(String name) {
        return workOrderManager.getClassificationTypeByName(name);
    }

    @Override
    public Attachment saveAttachment(String id, Attachment attachmentToSave) {
        return workOrderManager.saveAttachment(id, attachmentToSave);
    }

    @Override
    public List<Attachment> removeAttachment(String id, String fileId) {
        return workOrderManager.removeAttachment(id, fileId);
    }

    @Override
    public WorkOrder addNote(String id, Note note) {
        return workOrderManager.addNote(id, note);
    }

    @Override
    public WorkOrder saveNote(String id, Note note) {
        return workOrderManager.saveNote(id, note);
    }

    @Override
    public WorkOrder removeNote(String id, Note note) {
        return workOrderManager.removeNote(id, note);
    }

    @Override
    public List<Note> getNotes(String id) {
        return workOrderManager.getNotes(id);
    }

    @Override
    public List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId) {
        return workOrderManager.getAllCustomFields(customizableTypeId);
    }

    @Override
    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        return workOrderManager.getAllCustomFieldValues(id);
    }

    @Override
    public CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        return workOrderManager.addCustomField(maxCustomFieldRecords, customField);
    }

    @Override
    public CustomField updateCustomField(@NotNull CustomField customField) {
        return workOrderManager.updateCustomField(customField);
    }

    @Override
    public void deleteCustomField(@NotNull CustomField customField) {
        workOrderManager.deleteCustomField(customField);
    }

    @Override
    public boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId) {
        return workOrderManager.checkIfCustomFieldValuesExist(customFieldId);
    }

    @Override
    public boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                       String label) {
        return workOrderManager.checkDuplicateLabel(customizableTypeId, label);
    }

    @Override
    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        return workOrderManager.saveCustomFieldValues(id, customFieldValues);
    }

    @Override
    public void updateCustomFieldRefInWorkOrders(CustomFieldRef customFieldRef) {
        workOrderManager.updateCustomFieldRefInWorkOrders(customFieldRef);
    }

    @Override
    public void removeCustomFieldRefFromWorkOrders(CustomFieldRef customFieldRef) {
        workOrderManager.removeCustomFieldRefFromWorkOrders(customFieldRef);
    }

    @Override
    public List<TagRef> saveWorkOrderTags(String id, List<TagRef> tagRefList) {
        return workOrderManager.saveWorkOrderTags(id, tagRefList);
    }

    @Override
    public ESearchEngine getWorkOrderSearchEngine() {
        return workOrderManager.getWorkOrderSearchEngine();
    }

    @Override
    public SearchResult<WorkOrder> getWorkOrderSearchResults(SearchInput searchInput) {
        return workOrderManager.getWorkOrderSearchResults(searchInput);
    }

    @Override
    public List<WorkOrderHistory> getWorkOrderHistoryByAssetId(String assetId, Boolean includeScheduled,
                                                               Boolean includeUnscheduled) {
        return workOrderManager.getWorkOrderHistoryByAssetId(assetId, includeScheduled, includeUnscheduled);
    }

    @Override
    public List<Assignment> getAssignmentsForWorkOrder(String id) {
        return workOrderManager.getAssignmentsForWorkOrder(id);
    }

    @Override
    public int updateWorkOrderIsDeferred(String id, boolean isDeferred) {
        return workOrderManager.updateWorkOrderIsDeferred(id, isDeferred);
    }

    @Override
    public WorkOrder createWorkOrder(WorkOrder workOrder) {
        return workOrderManager.createWorkOrder(workOrder);
    }

    @Override
    public WorkOrder updateWorkOrderDetails(WorkOrder workOrder) {
        return workOrderManager.updateWorkOrderDetails(workOrder);
    }

    @Override
    public WorkOrder updateWorkOrderRequester(WorkOrder workOrder) {
        return workOrderManager.updateWorkOrderRequester(workOrder);
    }

    @Override
    public WorkOrder updateWorkOrderLocation(WorkOrder workOrder) {
        return workOrderManager.updateWorkOrderLocation(workOrder);
    }

    @Override
    public WorkOrder updateSpaceDetails(WorkOrder workOrder) {
        return workOrderManager.updateSpaceDetails(workOrder);
    }

    @Override
    public WorkOrder updateZones(WorkOrder workOrder) {
        return workOrderManager.updateZones(workOrder);
    }

    @Override
    public WorkOrder updateSpaces(WorkOrder workOrder) {
        return workOrderManager.updateSpaces(workOrder);
    }

    @Override
    public WorkOrder updateEstimatedCosts(String workOrderId, CostSummary costSummary) {
        return workOrderManager.updateEstimatedCosts(workOrderId, costSummary);
    }

    @Override
    public WorkOrder addAssignment(String workOrderId, Assignment assignment) {
        return workOrderManager.addAssignment(workOrderId, assignment);
    }

    @Override
    public WorkOrder saveAssignment(String workOrderId, Assignment assignment) {
        return workOrderManager.saveAssignment(workOrderId, assignment);
    }

    @Override
    public WorkOrder removeAssignment(String workOrderId, Assignment assignment) {
        return workOrderManager.removeAssignment(workOrderId, assignment);
    }

    @Override
    public WorkOrder calculateEstimatedAndActualTotals(WorkOrder workOrder) {
        return workOrderManager.calculateEstimatedAndActualTotals(workOrder);
    }

    @Override
    public List<WorkOrder> getScheduledWorkOrdersByBusinessContact(String businessContactId) {
        return workOrderManager.getScheduledWorkOrdersByBusinessContact(businessContactId);
    }

    public List<Standards> getStandardsForWorkOrder(String workOrderId) {
        return workOrderManager.getStandardsForWorkOrder(workOrderId);
    }

    public WorkOrder addStandard(String workOrderId, Standards standards) {
        return workOrderManager.addStandard(workOrderId, standards);
    }

    public WorkOrder saveStandard(String workOrderId, Standards standards) {
        return workOrderManager.saveStandard(workOrderId, standards);
    }

    public WorkOrder removeStandard(String workOrderId, Standards standards) {
        return workOrderManager.removeStandard(workOrderId, standards);
    }

    @Override
    public BulkResponse updateSectionInspectionForWorkOrders(List<String> ids, boolean isSectionInspection, List<Asset> assets) {
        return workOrderManager.updateSectionInspectionForWorkOrders(ids, isSectionInspection, assets);
    }

    @Override
    public List<WorkOrder> getScheduledWithExclusion(String id) {
        return workOrderManager.getScheduledWithExclusion(id);
    }

    @Override
    public WorkOrder updateEnvironmentalImpacts(String workOrderId, EnvironmentalImpactSummary environmentalImpactSummary) {
        return workOrderManager.updateEnvironmentalImpacts(workOrderId, environmentalImpactSummary);
    }

    @Override
    public long getCountByPriorityGroupAndScope(String priorityGroupId, List<String> orgIds, List<String> workflowDefinitionNames, List<Integer> excludePositions) {
        return workOrderManager.getCountByPriorityGroupAndScope(priorityGroupId, orgIds, workflowDefinitionNames, excludePositions);
    }

    @Override
    public long getCountByClassificationTypeAndScope(String classificationTypeId, List<String> orgIds, List<String> workflowDefinitionNames, List<Integer> excludePositions) {
        return workOrderManager.getCountByClassificationTypeAndScope(classificationTypeId, orgIds, workflowDefinitionNames, excludePositions);
    }

    @Override
    public ImpactReason updateImpactReason(String id, String name) {
        return workOrderManager.updateImpactReason(id, name);
    }

    @Override
    public void deleteImpactReason(ImpactReason impactReason) {
        workOrderManager.deleteImpactReason(impactReason);
    }

    @Override
    public ImpactType updateImpactType(String id, String name) {
        return workOrderManager.updateImpactType(id, name);
    }

    @Override
    public void deleteImpactType(ImpactType impactType) {
        workOrderManager.deleteImpactType(impactType);
    }

    @Override
    public void processImpactReasonRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        workOrderManager.processImpactReasonRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processImpactTypeRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        workOrderManager.processImpactTypeRefUpdate(dataReferenceUpdate);
    }

    @Override
    public List<ImpactType> getImpactTypes() {
        return workOrderManager.getImpactTypes();
    }

    @Override
    public List<ImpactReason> getImpactReasons() {
        return workOrderManager.getImpactReasons();
    }

    @Override
    public WorkOrder addImpact(String id, Impact impact) {
        return workOrderManager.addImpact(id, impact);
    }

    @Override
    public WorkOrder saveImpact(String id, Impact impact) {
        return workOrderManager.saveImpact(id, impact);
    }

    @Override
    public WorkOrder removeImpact(String id, Impact impact) {
        return workOrderManager.removeImpact(id, impact);
    }

    @Override
    public void processTagRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        workOrderManager.processTagRefUpdate(dataReferenceUpdate);
    }

    @Override
    public WorkOrder addComment(String id, Comment comment) {
        return workOrderManager.addComment(id, comment);
    }

    @Override
    public WorkOrder removeComment(String id, Comment comment) {
        return workOrderManager.removeComment(id, comment);
    }

    @Override
    public WorkOrder saveComment(String id, Comment comment) {
        return workOrderManager.saveComment(id, comment);
    }

    @Override
    public List<WorkOrderType> getActiveWorkOrderTypes() {
        return workOrderManager.getActiveWorkOrderTypes();
    }

    @Override
    public WorkOrderType updateWorkOrderType(WorkOrderType workOrderType) {
        return workOrderManager.updateWorkOrderType(workOrderType);
    }

    @Override
    public WorkOrderType createWorkOrderType(WorkOrderType workOrderType) {
        return workOrderManager.createWorkOrderType(workOrderType);
    }

    @Override
    public boolean deleteWorkOrderType(String id) {
        return workOrderManager.deleteWorkOrderType(id);
    }

    @Override
    public WorkOrderType getWorkOrderTypeByName(String name) {
        return workOrderManager.getWorkOrderTypeByName(name);
    }

    @Override
    public WorkOrderType getWorkOrderTypeById(String id) {
        return workOrderManager.getWorkOrderTypeById(id);
    }

    @Override
    public WorkOrder addNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        return workOrderManager.addNonCatalogPart(id, nonCatalogPart);
    }

    @Override
    public WorkOrder updateNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        return workOrderManager.updateNonCatalogPart(id, nonCatalogPart);
    }

    @Override
    public WorkOrder removeNonCatalogPart(String id, NonCatalogPart nonCatalogPart) {
        return workOrderManager.removeNonCatalogPart(id, nonCatalogPart);
    }

    @Override
    public String findDupeNonCatalogPart(String workOrderId, NonCatalogPart nonCatalogPart) {
        return workOrderManager.findDupeNonCatalogPart(workOrderId, nonCatalogPart);
    }

    @Override
    public List<NonCatalogPart> getNonCatalogParts() {
        return workOrderManager.getNonCatalogParts();
    }

    @Override
    public List<String> findSourceOptions() {
        return workOrderManager.findSourceOptions();
    }

    @Override
    public List<PartOption> findPartOptions() {
        return workOrderManager.findPartOptions();
    }

    @Override
    public List<String> getAvailableCostTypes(String workOrderId) {
        return workOrderManager.getAvailableCostTypes(workOrderId);
    }

    @Override
    public WorkOrder addActualCost(String workOrderId, String assignmentId, ActualCost actualCost) {
        return workOrderManager.addActualCost(workOrderId, assignmentId, actualCost);
    }

    @Override
    public WorkOrder replaceActualCosts(String workOrderId, String assignmentId, List<ActualCost> actualCostList){
        return workOrderManager.replaceActualCosts(workOrderId, assignmentId, actualCostList);
    }

    @Override
    public WorkOrder updateActualCost(String workOrderId, ActualCost actualCost) {
        return workOrderManager.updateActualCost(workOrderId, actualCost);
    }

    @Override
    public WorkOrder deleteActualCost(String assignmentId, ActualCost actualCost) {
        return workOrderManager.deleteActualCost(assignmentId, actualCost);
    }

    @Override
    public WorkOrder prorateCostAndHours(String workOrderId, String assignmentId, String actualCostId) {
        return workOrderManager.prorateCostAndHours(workOrderId, assignmentId, actualCostId);
    }

    @Override
    public List<ActualCost> getProratedActualCost(String workOrderId, ActualCost actualCost) {
        return workOrderManager.getProratedActualCost(workOrderId, actualCost);
    }

    @Override
    public void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        workOrderManager.processAssetRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processScheduleRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        workOrderManager.processScheduleRefUpdate(dataReferenceUpdate);
    }

    @Override
    public PriorityGroupRef getPriorityGroupFromRequirementCriticality(ERequirementCriticality eRequirementCriticality) {
        return workOrderManager.getPriorityGroupFromRequirementCriticality(eRequirementCriticality);
    }

    @Override
    public SeverityRef getSeverityFromRequirementCriticality(ERequirementCriticality eRequirementCriticality) {
        return workOrderManager.getSeverityFromRequirementCriticality(eRequirementCriticality);
    }

    @Override
    public PriorityGroupRef getDefaultPriorityGroupRef() {
        return workOrderManager.getDefaultPriorityGroupRef();
    }

    @Override
    public SeverityRef getDefaultSeverityRef() {
        return workOrderManager.getDefaultSeverityRef();
    }

    @Override
    public ClassificationTypeRef getDefaultClassificationTypeRef() {
        return workOrderManager.getDefaultClassificationTypeRef();
    }

    @Override
    public WorkOrder createDeficiencyWorkOrder(Asset asset, String requesterName, String requesterContactNumber) {
        return workOrderManager.createDeficiencyWorkOrder(asset, requesterName, requesterContactNumber);
    }

    @Override
    public List<WorkOrder> getByAssetIds(List<String> assetIds) {
        return workOrderManager.getByAssetIds(assetIds);
    }

    @Override
    public void processAssetGroupRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        workOrderManager.processAssetGroupRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void updateAssetGroupScheduledWorkOrderAssetRefs(Schedule schedule) {
        workOrderManager.updateAssetGroupScheduledWorkOrderAssetRefs(schedule);
    }

    @Override
    public List<WorkLoadSummary> getWorkLoadSummary(WorkLoadSearchCriteria workLoadSearchCriteria) {
        return workOrderManager.getWorkLoadSummary(workLoadSearchCriteria);
    }

    @Override
    public List<WorkOrder> getHigherPriorityWorkOrders(Schedule schedule) {
        return workOrderManager.getHigherPriorityWorkOrders(schedule);
    }

    @Override
    public List<WorkOrder> getLowerPriorityWorkOrders(Schedule schedule) {
        return workOrderManager.getLowerPriorityWorkOrders(schedule);
    }

    @Override
    public List<WorkOrder> getRelatedWorkOrders(Schedule schedule) {
        return workOrderManager.getRelatedWorkOrders(schedule);
    }

    @Override
    public WorkOrderDashboardInfo getWorkOrderDashboardStats() {
        return workOrderManager.getWorkOrderDashboardStats();
    }

    @Override
    public List<WorkLoadSummary> getWorkLoadSummaryForNextMonth(WorkLoadSearchCriteria workLoadSearchCriteria) {
        return workOrderManager.getWorkLoadSummaryForNextMonth(workLoadSearchCriteria);
    }

    @Override
    public List<WorkOrder> getWorkOrdersBySectionId(String sectionId) {
        return workOrderManager.getWorkOrdersBySectionId(sectionId);
    }

    @Override
    public List<LaborRateFactor> getLaborRateFactors() {
        return workOrderManager.getLaborRateFactors();
    }

    @Override
    public WorkOrder saveAssignmentEstimate(String workOrderId, Assignment assignment) {
        return workOrderManager.saveAssignmentEstimate(workOrderId, assignment);
    }

    @Override
    public WorkOrder saveDonatedResources(String workOrderId, List<String> donatedResources) {
        return workOrderManager.saveDonatedResources(workOrderId, donatedResources);
    }

    @Override
    public void updateScheduledWorkOrders(Schedule schedule) {
        workOrderManager.updateScheduledWorkOrders(schedule);
    }

    @Override
    public WorkOrder updateWorkOrderSections(WorkOrder workOrder) {
        return workOrderManager.updateWorkOrderSections(workOrder);
    }

    @Override
    public List<WorkOrder> getAssociateWorkOrders(String workOrderId) {
        return workOrderManager.getAssociateWorkOrders(workOrderId);
    }

    @Override
    public List<WorkOrder> getAssociateAndNonAssociateWorkOrders(String workOrderId) {
        return workOrderManager.getAssociateAndNonAssociateWorkOrders(workOrderId);
    }

    @Override
    public WorkOrder updateAssociateWorkOrders(WorkOrder workOrder) {
        return workOrderManager.updateAssociateWorkOrders(workOrder);
    }

    @Override
    public void addAssociateWorkOrder(String workOrderNumber, String workOrderNumberToAdd) {
        workOrderManager.addAssociateWorkOrder(workOrderNumber, workOrderNumberToAdd);
    }

    @Override
    public void removeAssociateWorkOrder(String workOrderNumber, String workOrderNumberToRemove) {
        workOrderManager.removeAssociateWorkOrder(workOrderNumber, workOrderNumberToRemove);
    }

    @Override
    public WorkOrder updateWorkOrderAssets(WorkOrder workOrder) {
        return workOrderManager.updateWorkOrderAssets(workOrder);
    }

    @Override
    public WorkOrder updateWorkOrderProject(String id, RealPropertyProjectRef projectRef) {
        return workOrderManager.updateWorkOrderProject(id, projectRef);
    }

    @Override
    public WorkOrder updateQuality(WorkOrder workOrder) {
        return workOrderManager.updateQuality(workOrder);
    }

    @Override
    public WorkOrder addQualityEvent(String id, QualityEvent qualityEvent) {
        return workOrderManager.addQualityEvent(id, qualityEvent);
    }

    @Override
    public int getBulkUpdateRecordLimit() {
        return workOrderManager.getBulkUpdateRecordLimit();
    }

    @Override
    public List<WorkOrder> getWorkOrdersForPrioritization(String priorityGroupId, String classificationTypeId, String facilityId) {
        return workOrderManager.getWorkOrdersForPrioritization(priorityGroupId, classificationTypeId, facilityId);
    }

    @Override
    public int updateWorkOrderPriorityOrder(List<WorkOrder> workOrders) {
        return workOrderManager.updateWorkOrderPriorityOrder(workOrders);
    }

    @Override
    public long getClosedWorkOrderCountByFacilityId(String facilityId) {
        return workOrderManager.getClosedWorkOrderCountByFacilityId(facilityId);
    }

    @Override
    public long getOpenWorkOrderCountByFacilityId(String facilityId) {
        return workOrderManager.getOpenWorkOrderCountByFacilityId(facilityId);
    }

    @Override
    public long getActiveWorkOrderCountByAssetId(String assetId) {
        return workOrderManager.getActiveWorkOrderCountByAssetId(assetId);
    }

    @Override
    public int getNextPriorityNumber(String priorityGroupId, String classificationTypeId, String facilityId) {
        return workOrderManager.getNextPriorityNumber(priorityGroupId, classificationTypeId, facilityId);
    }

    @Override
    public WorkOrder saveLeavingReviewStepData(WorkOrder workOrder) {
        return workOrderManager.saveLeavingReviewStepData(workOrder);
    }

    @Override
    public WorkOrder updateWorkOrderRequirementRef(WorkOrder workOrder) {
        return workOrderManager.updateWorkOrderRequirementRef(workOrder.getId(), workOrder.requirementRef);
    }

    @Override
    public WorkOrder clearCloseOutReason(WorkOrder workOrder) {
        return workOrderManager.clearCloseOutReason(workOrder);
    }

    @Override
    public WorkOrder saveQualitySelections(WorkOrder workOrder) {
        return workOrderManager.saveQualitySelections(workOrder);
    }

    @Override
    public List<WorkOrder> getByExternalWorkOrderId(String externalWorkOrderId, String managedByOrgId) {
        return workOrderManager.getByExternalWorkOrderId(externalWorkOrderId, managedByOrgId);
    }

    @Override
    public void addMaximoEventHistory(String workOrderId, MaximoEventHistory maximoEventHistory) {
        workOrderManager.addMaximoEventHistory(workOrderId, maximoEventHistory);
    }

    @Override
    public WorkOrder updateWorkOrderEquipmentInspections(WorkOrder workOrder) {
        return workOrderManager.updateWorkOrderEquipmentInspections(workOrder);
    }

    @Override
    public List<CmmsExpenseCenter> getCmmsExpenseCenters() {
        return workOrderManager.getCmmsExpenseCenters();
    }

    @Override
    public List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationId(String organizationId) {
        return workOrderManager.getCmmsExpenseCentersByOrganizationId(organizationId);
    }

    @Override
    public CmmsExpenseCenter getCmmsExpenseCenterByExpenseCenterId(String expenseCenterId) {
        return workOrderManager.getCmmsExpenseCenterByExpenseCenterId(expenseCenterId);
    }

    @Override
    public CmmsExpenseCenter getCmmsExpenseCenterIdAndOrg(String expenseCenterId,
            String organizationId) {
        return workOrderManager.getCmmsExpenseCenterIdAndOrg(expenseCenterId, organizationId);
    }

    @Override
    public CmmsExpenseCenter createCmmsExpenseCenter(CmmsExpenseCenter cmmsExpenseCenter) {
        return workOrderManager.createCmmsExpenseCenter(cmmsExpenseCenter);
    }

    @Override
    public CmmsExpenseCenter updateCmmsExpenseCenter(CmmsExpenseCenter cmmsExpenseCenter) {
        return workOrderManager.updateCmmsExpenseCenter(cmmsExpenseCenter);
    }

    @Override
    public void deleteCmmsExpenseCenter(String id) {
        workOrderManager.deleteCmmsExpenseCenter(id);
    }

    @Override
    public List<CmmsExpenseCenter> getCmmsExpenseCentersByOrganizationAndFiscalYear(String orgId, String fiscalYear) {
        return workOrderManager.getCmmsExpenseCentersByOrganizationAndFiscalYear(orgId, fiscalYear);
    }

    @Override
    public CmmsExpenseCenter getDefaultCmmsExpenseCenter(String orgId, String fiscalYear) {
        return workOrderManager.getDefaultCmmsExpenseCenter(orgId, fiscalYear);
    }

    @Override
    public CmmsExpenseCenter getCmmsExpenseCenterById(String id) {
        return workOrderManager.getCmmsExpenseCenterById(id);
    }

    @Override
    public WorkOrder saveCmmsExpenseCenter(WorkOrder workOrder) {
        return workOrderManager.saveCmmsExpenseCenter(workOrder);
    }

    @Override
    public void updateWorkOrderCompletionDate(String workOrderId, Date completionDate) {
        workOrderManager.updateWorkOrderCompletionDate(workOrderId, completionDate);
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return workOrderManager.getAllConfigurations();
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return workOrderManager.addUpdateConfiguration(configuration);
    }

    @Override
    public Configuration getConfiguration(String id) {
        return workOrderManager.getConfiguration(id);
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return workOrderManager.getConfigurationByName(name);
    }

    @Override
    public WorkOrder createServiceRequest(WorkOrder workOrder) {
        return workOrderManager.createServiceRequest(workOrder);
    }

    @Override
    public List<ServiceRequest> getServiceRequests(ServiceRequestSearchCriteria searchCriteria) {
        return workOrderManager.getServiceRequests(searchCriteria);
    }

    @Override
    public WorkOrder cloneServiceRequest(String id) {
        return workOrderManager.cloneServiceRequest(id);
    }

    @Override
    public WorkOrder updateServiceRequestLocation(WorkOrder workOrder) {
        return workOrderManager.updateServiceRequestLocation(workOrder);
    }

    @Override
    public WorkOrder updateServiceRequestDetails(WorkOrder workOrder) {
        return workOrderManager.updateServiceRequestDetails(workOrder);
    }

    @Override
    public void processSpaceRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        workOrderManager.processSpaceRefUpdate(dataReferenceUpdate);
    }

    @Override
    public WorkOrder updateWorkOrderSurvey(String workOrderId, WorkOrderSurvey survey) {
        return workOrderManager.updateWorkOrderSurvey(workOrderId, survey);
    }

    @Override
    public WorkOrder addSurveyComment(String id, Comment comment) {
        return workOrderManager.addSurveyComment(id, comment);
    }

    @Override
    public WorkOrder removeSurveyComment(String id, Comment comment) {
        return workOrderManager.removeSurveyComment(id, comment);
    }

    @Override
    public List<WorkOrder> findBySiteDodaacAndDmlssWorkRequestSerial(String siteDodaac, Integer dmlssWorkRequestSerial) {
        return workOrderManager.findBySiteDodaacAndDmlssWorkRequestSerial(siteDodaac, dmlssWorkRequestSerial);
    }

    @Override
    public WorkOrder addReplaceLegacyWorkRequestStatusHistories(String workOrderId,
                                                                List<LegacyWorkRequestStatusHistory> statusHistories) {
        return workOrderManager.addReplaceLegacyWorkRequestStatusHistories(workOrderId, statusHistories);
    }

    @Override
    public List<WorkOrder> getWorkOrdersByRequirementId(@NotNull @QueryParam("requirementId") String requirementId) {
        return workOrderManager.getWorkOrdersByRequirementId(requirementId);
    }

    @Override
    public WorkOrder saveSurveyComment(String id, Comment comment) {
        return workOrderManager.saveSurveyComment(id, comment);
    }

	@Override
	public List<CmmsExpenseCenterRef> getAvailableCmmsExpenseCenterRefs(@NotNull String workOrderId,
			@NotNull String fiscalYear) {
		return workOrderManager.getAvailableCmmsExpenseCenterRefs(workOrderId, fiscalYear);
	}

	@Override
	public List<WorkOrder> getWorkOrdersBySchedule(@NotNull String scheduleId) {
		return workOrderManager.getWorkOrdersBySchedule(scheduleId);
	}

	@Override
	public BusinessEventHistory saveFundUpdateBusinessEvent(@NotNull String workOrderId,
			@NotNull String eventType, WorkOrderBusinessEvent event) {
		return workOrderManager.saveFundUpdateBusinessEvent(workOrderId, eventType, event);
	}
}
