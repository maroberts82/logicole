import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {WorkOrder} from '../models/work-order.model';
import {ApiService} from '../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Attachment, Note} from '@lc-app-models';
import {SearchInput} from '../../../models/search-input.model';
import {SearchResult} from '../../../models/search-result.model';
import {PriorityGroup} from '../models/priority-group.model';
import {ClassificationType} from '../models/classification-type.model';
import {WorkOrderHistory} from '../models/work-order-history.model';
import {Impact} from '../models/impact.model';
import {ImpactReason} from '../models/impact-reason.model';
import {ImpactType} from '../models/impact-type.model';
import {Comment} from '../models/comment.model';
import {ZoneRef} from '../../real-property/space/models/zone-ref.model';
import {FloorRooms} from '../models/floor-rooms.model';
import {WorkOrderType} from '../models/work-order-type.model';
import {ActualCost} from '../models/actual-cost.model';
import {NonCatalogPart} from '../models/non-catalog-part.model';
import {PartOption} from '../models/part-option.model';
import {map} from 'rxjs/operators';
import {OccupantRef} from '../../real-property/space/models/occupant-ref.model';
import {Facility} from '../../real-property/models/facility.model';
import {WorkflowAction} from '../../../common-components/lc-workflow/models/workflow-action.model';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowStepSummary} from '../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowApiService} from '../../../common-components/lc-workflow/models/workflow-api.service';
import {Assignment} from '../models/assignment.model';
import {SkillRef} from '../../asset/maintenance-procedures/models/skill-ref.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {BusinessContact} from '../../utilities/business-contacts/models/business-contact.model';
import {FacilitySummary} from '../../real-property/models/facility-summary.model';
import {Site} from '../../real-property/models/site.model';
import {FrequencyRef} from '../../asset/maintenance-procedures/models/frequency-ref.model';
import {Installation} from '../../real-property/models/installation.model';
import {BusinessContactSearch} from '../../utilities/business-contacts/models/business-contact-search.model';
import {WorkLoadSearchCriteria} from '../models/work-load-search-criteria.model';
import {WorkLoadSummary} from '../models/work-load-summary.model';
import {Standards} from '../models/standards.model';
import {RegulatoryComplianceCodeRef} from '../../asset/maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../asset/maintenance-procedures/models/regulatory-compliance-subject.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {RoomSummary} from '../../real-property/space/models/room-summary.model';
import {WorkOrderDashboardInfo} from '../../dashboard/models/work-order-dashboard-info';
import {LaborRateFactor} from '../models/labor-rate-factor.model';
import {Zone} from 'app/home/real-property/space/models/zone.model';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {SectionSummary} from '../../real-property/section/models/section-summary.model';
import {Project} from '../../real-property/project/models/project.model';
import {SeverityRef} from '../models/severity-ref.model';
import {CustomFieldValue} from '../../../models/custom-field-value.model';
import {UnscheduledWorkRequestForm} from '../models/unscheduled-work-request-form.model';
import {Section} from '../../real-property/section/models/section.model';
import {TagRef} from '../../../models/tag-ref.model';
import {PreventativeMaintenanceWorkOrderForm} from '../models/preventative-maintenance-work-order-form.model';
import {WorkRequestReport} from '../models/work-request-report.model';
import {Navfac9WorkRequestForm} from '../models/navfac9-work-request-form.model';
import {CustomerComplaintRecordForm} from '../models/customer-complaint-record-form.model';
import {CmmsExpenseCenter} from '../models/cmms-expense-center.model';
import {CmmsExpenseCenterRef} from '../models/cmms-expense-center-ref.model';
import {Requirement} from '../../real-property/requirements/models/requirement.model';
import {CmmsErrorSearchCriteria} from '../models/cmms-error-search-criteria.model';
import {DaForm4283Form} from '../models/da-form-4283-form.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {RealPropertyFundingNodeSummary} from '../../real-property/models/real-property-funding-node-summary.model';
import {AssignmentEstimateResult} from '../models/assignment-estimate-result.model';
import {ActiveStatus} from '../../../models/active-status.enum';

@Injectable({
  providedIn: 'root'
})
export class WorkOrdersApiService extends ApiService implements WorkflowApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.WORK_ORDERS_API, logger, http, authenticationService, loaderService);
  }

  public getMaxPostSize(): Observable<number> {
    return this.get('getMaxUploadSize');
  }

  public findById(id: string): Observable<WorkOrder> {
    return this.get(`findById?id=${id}`, true)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public findByIds(ids: string[]): Observable<WorkOrder[]> {
    return this.post(`findByIds`, ids)
      .pipe(map(workOrders => this.mapWorkOrdersToBeWorkItems(workOrders)));
  }

  public getWorkOrdersByRoomId(roomId: string): Observable<WorkOrder[]> {
    return this.get('getWorkOrdersByRoomId?roomId=' + roomId);
  }

  public saveAttachment(id: string, attachment: Attachment) {
    return this.post(`saveAttachment?id=${id}`, attachment);
  }

  public removeAttachment(id: string, attachmentId: string) {
    return this.get(`removeAttachment?id=${id}&fileId=${attachmentId}`);
  }

  public getWorkOrders(searchInput: SearchInput): Observable<SearchResult<WorkOrder>> {
    return this.post('getWorkOrders', searchInput);
  }

  public addNote(id: string, note: Note): Observable<WorkOrder> {
    return this.post(`addNote?id=${id}`, note)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public saveNote(id: string, note: Note): Observable<WorkOrder> {
    return this.post(`saveNote?id=${id}`, note)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public removeNote(id: string, note: Note): Observable<WorkOrder> {
    return this.post(`removeNote?id=${id}`, note)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getNotes(id: string) {
    return this.get(`getNotes?id=` + id);
  }

  public getAllCustomFieldValues(id: string): Observable<CustomFieldValue[]> {
    return this.get(`getAllCustomFieldValues?id=${id}`);
  }

  public saveCustomFieldValues(id: string, customFieldValues: CustomFieldValue[]): Observable<CustomFieldValue[]> {
    return this.post(`saveCustomFieldValues?id=${id}`, customFieldValues);
  }

  public getWorkOrderTags(): Observable<TagRef[]> {
    return this.get(`getWorkOrderTags`);
  }

  public saveWorkOrderTags(id: string, tagRefList: TagRef[]): Observable<TagRef[]> {
    return this.post(`saveWorkOrderTags?id=${id}`, tagRefList);
  }

  public addPriorityGroup(priorityGroup: PriorityGroup) {
    return this.post('addPriorityGroup', priorityGroup);
  }

  public updatePriorityGroup(priorityGroup: PriorityGroup) {
    return this.post('updatePriorityGroup', priorityGroup);
  }

  public deletePriorityGroup(priorityGroup: PriorityGroup) {
    return this.post('deletePriorityGroup', priorityGroup);
  }

  public getPriorityGroups(): Observable<PriorityGroup[]> {
    return this.get('getActivePriorityGroups');
  }

  public getHigherPriorityGroups(priority: number): Observable<PriorityGroup[]> {
    return this.get(`getHigherPriorityGroups?priority=${priority}`);
  }

  public getLowerPriorityGroups(priority: number): Observable<PriorityGroup[]> {
    return this.get(`getLowerPriorityGroups?priority=${priority}`);
  }

  public getSeverityRefs(): Observable<SeverityRef[]> {
    return this.get('getActiveSeverityRefs');
  }

  public addClassificationType(classificationType: ClassificationType) {
    return this.post('addClassificationType', classificationType);
  }

  public updateClassificationType(classificationType: ClassificationType) {
    return this.post('updateClassificationType', classificationType);
  }

  public deleteClassificationType(classificationType: ClassificationType) {
    return this.post('deleteClassificationType', classificationType);
  }

  public getClassificationTypes(): Observable<ClassificationType[]> {
    return this.get('getActiveClassificationTypes');
  }

  public updateWorkOrderDetails(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post('updateWorkOrderDetails', workOrder)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public updateWorkOrderRequester(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post('updateWorkOrderRequester', workOrder)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public createWorkOrder(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post('createWorkOrder', workOrder)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getWorkOrderHistoryByAssetId(assetId: string, includeScheduled: boolean, includeUnscheduled: boolean): Observable<WorkOrderHistory[]> {
    return this.get(`getWorkOrderHistoryByAssetId?assetId=` + assetId + `&includeScheduled=` + includeScheduled + `&includeUnscheduled=` + includeUnscheduled);
  }

  public updateEnvironmentalImpacts(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateEnvironmentalImpacts?workOrderId=${workOrder.id}`, workOrder.environmentalImpactSummary)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public updateWorkOrderLocation(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post('updateWorkOrderLocation', workOrder)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public updateSpaceDetails(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateSpaceDetails`, workOrder);
  }

  public updateZones(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateZones`, workOrder);
  }

  public updateSpaces(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateSpaces`, workOrder);
  }

  public getImpactTypes(): Observable<ImpactType[]> {
    return this.get('getImpactTypes');
  }

  public getImpactReasons(): Observable<ImpactReason[]> {
    return this.get('getImpactReasons');
  }

  public addImpact(id: string, impact: Impact): Observable<WorkOrder> {
    return this.post(`addImpact?id=${id}`, impact)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public saveImpact(id: string, impact: Impact): Observable<WorkOrder> {
    return this.post(`saveImpact?id=${id}`, impact)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public removeImpact(id: string, impact: Impact): Observable<WorkOrder> {
    return this.post(`removeImpact?id=${id}`, impact)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public addComment(id: string, comment: Comment): Observable<WorkOrder> {
    return this.post(`addComment?id=${id}`, comment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public removeComment(id: string, comment: Comment): Observable<WorkOrder> {
    return this.post(`removeComment?id=${id}`, comment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public saveComment(id: string, comment: Comment): Observable<WorkOrder> {
    return this.post(`saveComment?id=${id}`, comment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getZoneRefsByFacilityId(facilityId: string): Observable<ZoneRef[]> {
    return this.get(`getZoneRefsByFacilityId?facilityId=${facilityId}`);
  }

  public getZonesByFacilityId(facilityId: string): Observable<Zone[]> {
    return this.get(`getZonesByFacilityId?facilityId=${facilityId}`);
  }

  public getZonesByIds(zoneIds: Array<string>): Observable<Zone[]> {
    return this.post('getZonesByIds', zoneIds);
  }

  public getWorkOrderFacilityFloorsAndRooms(workOrderId: string): Observable<FloorRooms[]> {
    return this.get(`getWorkOrderFacilityFloorsAndRooms?workOrderId=${workOrderId}`);
  }

  public getSurveyRating(): Observable<string[]> {
    return this.get('getSurveyRating');
  }

  public updateWorkOrderSurvey(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateWorkOrderSurvey?workOrderId=${workOrder.id}`, workOrder.workOrderSurvey)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public addSurveyComment(id: string, comment: Comment): Observable<WorkOrder> {
    return this.post(`addSurveyComment?id=${id}`, comment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public removeSurveyComment(id: string, comment: Comment): Observable<WorkOrder> {
    return this.post(`removeSurveyComment?id=${id}`, comment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public saveSurveyComment(id: string, comment: Comment): Observable<WorkOrder> {
    return this.post(`saveSurveyComment?id=${id}`, comment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getWorkOrderTypes(): Observable<WorkOrderType[]> {
    return this.get('getActiveWorkOrderTypes');
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return this.post(workflowAction.apiEndpointName, workflowItem);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return this.post('buildWorkflowStepSummary', workflowItem);
  }

  public getAvailableCostTypes(workOrderId: string): Observable<string[]> {
    return this.get(`getAvailableCostTypes?workOrderId=${workOrderId}`);
  }

  public addActualCost(workOrderId: string, assignmentId: string, cost: ActualCost): Observable<WorkOrder> {
    return this.post(`addActualCost?workOrderId=${workOrderId}&assignmentId=${assignmentId}`, cost)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public updateActualCost(workOrderId: string, assignmentId: string, cost: ActualCost): Observable<WorkOrder> {
    return this.post(`updateActualCost?workOrderId=${workOrderId}&assignmentId=${assignmentId}`, cost)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public deleteActualCost(workOrderId: string, assignmentId: string, cost: ActualCost): Observable<WorkOrder> {
    return this.post(`deleteActualCost?workOrderId=${workOrderId}&assignmentId=${assignmentId}`, cost)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public prorateCostAndHours(workOrderId: string, assignmentId: string, actualCostId: string): Observable<WorkOrder> {
    return this.post(`prorateCostAndHours?workOrderId=${workOrderId}&assignmentId=${assignmentId}`, actualCostId)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getProratedActualCost(workOrderId: string, cost: ActualCost): Observable<ActualCost[]> {
    return this.post(`getProratedActualCost?workOrderId=${workOrderId}`, cost);
  }

  public addNonCatalogPart(id: string, nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return this.post(`addNonCatalogPart?id=${id}`, nonCatalogPart)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public removeNonCatalogPart(id: string, nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return this.post(`removeNonCatalogPart?id=${id}`, nonCatalogPart)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public updateNonCatalogPart(id: string, nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return this.post(`updateNonCatalogPart?id=${id}`, nonCatalogPart)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public findPartOptions(): Observable<PartOption[]> {
    return this.get(`findPartOptions`, null);
  }

  public findSourceOptions(): Observable<string[]> {
    return this.get(`findSourceOptions`, null);
  }

  public updateWorkOrderType(workOrderType: WorkOrderType) {
    return this.post('updateWorkOrderType', workOrderType);
  }

  public createWorkOrderType(workOrderType: WorkOrderType) {
    return this.post('createWorkOrderType', workOrderType);
  }

  public deleteWorkOrderType(id: string) {
    return this.get(`deleteWorkOrderType?WorkOrderTypeId=${id}`);
  }

  public bulkOpenWorkOrders(workOrderIds: string[]): Observable<BulkResponse> {
    return this.post(`bulkOpenScheduled`, workOrderIds);
  }

  public getEnvironmentalImpactOptions(): Observable<string[]> {
    return this.get(`getEnvironmentalImpactOptions`);
  }

  public mapWorkOrdersToBeWorkItems(workOrders: WorkOrder[]): WorkOrder[] {
    return workOrders.map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder));
  }

  private mapWorkOrderToBeWorkItem(workOrder: WorkOrder): WorkOrder {
    return Object.assign(new WorkOrder(), workOrder);
  }

  public getOccupantRefsBySite(id: string): Observable<OccupantRef[]> {
    return this.get(`getOccupantRefsBySite?siteId=${id}`);
  }

  public getFacilityById(id: string): Observable<Facility> {
    return this.get(`getFacilityById?id=${id}`);
  }

  public getRoomSummariesByFacilityId(facilityId: string): Observable<RoomSummary[]> {
    return this.get(`getRoomSummariesByFacilityId?facilityId=${facilityId}`);
  }

  public addAssignment(workOrderId: string, assignment: Assignment): Observable<WorkOrder> {
    return this.post(`addAssignment?workOrderId=${workOrderId}`, assignment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public saveAssignment(workOrderId: string, assignment: Assignment): Observable<WorkOrder> {
    return this.post(`saveAssignment?workOrderId=${workOrderId}`, assignment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public removeAssignment(workOrderId: string, assignment: Assignment): Observable<WorkOrder> {
    return this.post(`removeAssignment?workOrderId=${workOrderId}`, assignment)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getStandardsForWorkOrder(workOrderId: string): Observable<Standards[]> {
    return this.get(`getStandardsForWorkOrder?workOrderId=${workOrderId}`);
  }

  public getRegulatoryComplianceCodeRefs(): Observable<RegulatoryComplianceCodeRef[]> {
    return this.get(`getRegulatoryComplianceCodeRefs`);
  }

  public getRegulatoryComplianceSubjects(): Observable<RegulatoryComplianceSubject[]> {
    return this.get(`getRegulatoryComplianceSubjects`);
  }

  public addStandard(workOrderId: string, standards: Standards): Observable<WorkOrder> {
    return this.post(`addStandard?workOrderId=${workOrderId}`, standards)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public saveStandard(workOrderId: string, standards: Standards): Observable<WorkOrder> {
    return this.post(`saveStandard?workOrderId=${workOrderId}`, standards)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public removeStandard(workOrderId: string, standards: Standards): Observable<WorkOrder> {
    return this.post(`removeStandard?workOrderId=${workOrderId}`, standards)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getAllSkills(): Observable<SkillRef[]> {
    return this.get('getAllSkills');
  }

  public getBusinessContacts(): Observable<BusinessContact[]> {
    return this.get(`getBusinessContacts?`);
  }

  public getBusinessContactRef(businessContactId: string): Observable<BusinessContactRef> {
    return this.get(`getBusinessContactRef?id=${businessContactId}`);
  }

  public getBusinessContact(businessContactId: String): Observable<BusinessContact> {
    return this.get(`getBusinessContact?businessContactId=${businessContactId}`);
  }

  public getAssignmentReasonOptions(): Observable<string[]> {
    return this.get('getAssignmentReasonOptions');
  }

  public findIdsByScheduleIdentifier(scheduleIdentifier: string): Observable<string[]> {
    return this.get(`findIdsByScheduleIdentifier?scheduleIdentifier=${scheduleIdentifier}`);
  }

  public getWorkLoadSummary(apiEndpoint: string, workLoadSearchCriteria: WorkLoadSearchCriteria): Observable<WorkLoadSummary[]> {
    return this.post(apiEndpoint, workLoadSearchCriteria)
      .pipe(map(workOrders => this.mapWorkLoadSummariesToBeWorkItems(workOrders)));
  }

  private mapWorkLoadSummariesToBeWorkItems(workLoadSummaries: WorkLoadSummary[]): WorkLoadSummary[] {
    return workLoadSummaries.map(workLoadSummary => Object.assign(new WorkLoadSummary(workLoadSummary)));
  }

  public getActiveFacilitiesBySiteUid(rpsuid: string): Observable<FacilitySummary[]> {
    return this.get('getActiveFacilitiesBySiteUid?rpsuid=' + rpsuid);
  }

  public getFacilitiesBySiteId(siteId: string): Observable<FacilitySummary[]> {
    return this.get('getFacilitiesBySiteId?siteId=' + siteId);
  }

  public getAllInstallations(): Observable<Installation[]> {
    return this.get('getAllInstallations');
  }

  public getAllSites(): Observable<Site[]> {
    return this.get('getAllSites');
  }

  public getSitesForInstallation(installationId: string): Observable<Site[]> {
    return this.get(`getSitesForInstallation?installationId=${installationId}`);
  }

  public getAllFrequencyRefs(): Observable<FrequencyRef[]> {
    return this.get('getAllFrequencyRefs');
  }

  public getAllBusinessContacts(): Observable<BusinessContactSearch[]> {
    return this.get('getAllBusinessContacts');
  }

  public getWorkOrderDashboardStats(): Observable<WorkOrderDashboardInfo> {
    return this.get('getWorkOrderDashboardStats');
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return this.post('getAssetsByIds', assetList);
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return this.post('getRoomSummariesByIds', roomIds);
  }

  public updateSectionInspectionForWorkOrders(workOrderIds: string[], isSectionInspection: any): Observable<BulkResponse> {
    return this.post(`updateSectionInspectionForWorkOrders?isSectionInspection=${isSectionInspection}`, workOrderIds);
  }

  public updateWorkOrdersIsDeferred(workOrderIds: string[], isDeferred: any, reason: string): Observable<BulkResponse> {
    return this.post(`updateWorkOrdersIsDeferred?isDeferred=${isDeferred}&reason=${reason}`, workOrderIds);
  }

  public getLaborRateFactors(): Observable<LaborRateFactor[]> {
    return this.get('getLaborRateFactors');
  }

  public saveAssignmentEstimate(workOrderId: string, assignment: Assignment): Observable<AssignmentEstimateResult> {
    return this.post(`saveAssignmentEstimate?workOrderId=${workOrderId}`, assignment)
      .pipe(map(result => ({
        workOrder: this.mapWorkOrderToBeWorkItem(result.workOrder),
        financeMessages: result.financeMessages
      })));
  }

  public bulkAcceptWorkOrders(workOrderIds: string[]): Observable<BulkResponse> {
    return this.post(`bulkAcceptWorkOrders`, workOrderIds);
  }

  public bulkRejectWorkOrders(workOrders: string[], reason: string): Observable<BulkResponse> {
    return this.post(`bulkRejectWorkOrders?reason=${reason}`, workOrders);
  }

  public saveDonatedResources(workOrderId: string, donatedResources: string[]): Observable<WorkOrder> {
    return this.post(`saveDonatedResources?workOrderId=${workOrderId}`, donatedResources)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getDonatedResources(): Observable<string[]> {
    return this.get('getDonatedResources');
  }

  public bulkCancelWorkOrders(workOrderIds: string[], reason: string): Observable<BulkResponse> {
    return this.post(`bulkCancel?reason=${reason}`, workOrderIds);
  }

  public getSectionById(sectionId: string): Observable<Section> {
    return this.get('getSectionById?sectionId=' + sectionId);
  }

  public getSectionSummariesByIds(sectionIds: string[]): Observable<SectionSummary[]> {
    return this.post('getSectionSummariesByIds', sectionIds);
  }

  public getSectionSummariesByFacilityId(facilityId: string): Observable<SectionSummary[]> {
    return this.get(`getSectionSummariesByFacilityId?facilityId=${facilityId}`);
  }

  public updateWorkOrderSections(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateWorkOrderSections`, workOrder);
  }

  public generateUnscheduledWorkRequestForm(workOrderIds: string[], isWithActions: boolean, isWithEquipment: boolean): Observable<UnscheduledWorkRequestForm[]> {
    return this.post(`generateUnscheduledWorkRequestForm?isWithActions=${isWithActions}&isWithEquipment=${isWithEquipment}`, workOrderIds);
  }

  public generatePreventativeMaintenanceWorkRequestForm(workRequestReport: WorkRequestReport): Observable<PreventativeMaintenanceWorkOrderForm[]> {
    return this.post(`generatePreventativeMaintenanceWorkRequestForm`, workRequestReport);
  }

  public generateNavfac9WorkRequestForm(workOrderIds: string[]): Observable<Navfac9WorkRequestForm[]> {
    return this.post(`generateNavfac9WorkRequestForm`, workOrderIds);
  }

  public generateCustomerComplaintRecordForm(workOrderIds: string[]): Observable<CustomerComplaintRecordForm[]> {
    return this.post(`generateCustomerComplaintRecordForm`, workOrderIds);
  }

  public generateWorkLoadSummaryForm(workOrderIds: string[]) {
    return this.post(`generateWorkLoadSummaryForm`, workOrderIds, false, 'arraybuffer');
  }

  public generateDaForm4283Form(workOrderIds: string[]): Observable<DaForm4283Form[]> {
    return this.post(`generateDaForm4283Form`, workOrderIds);
  }

  public getRequirementFromWorkOrderId(workOrderId: string): Observable<Requirement> {
    return this.get(`getRequirementFromWorkOrderId?workOrderId=${workOrderId}`);
  }

  public getAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return this.get(`getAssociateWorkOrders?workOrderId=${workOrderId}`);
  }

  public getAssociateAndNonAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return this.get(`getAssociateAndNonAssociateWorkOrders?workOrderId=${workOrderId}`);
  }

  public updateAssociateWorkOrder(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post('updateAssociateWorkOrder', workOrder);
  }

  public bulkConvertToRequirement(workOrders: string[], reason: string): Observable<BulkResponse> {
    return this.post(`bulkConvertToRequirement?reason=${reason}`, workOrders);
  }

  public getAssetSummariesByFacilityId(facilityId: string, activeStatus: ActiveStatus): Observable<AssetSummary[]> {
    return this.get(`getAssetSummariesByFacilityId?facilityId=${facilityId}&activeStatus=${activeStatus}`);
  }

  public updateWorkOrderAssets(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateWorkOrderAssets`, workOrder)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public updateQuality(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateQuality`, workOrder)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public getAssignedBusinessContacts(id: string): Observable<BusinessContact[]> {
    return this.get(`getAssignedBusinessContacts?id=${id}`);
  }

  public getManagedBusinessContactsForQualityAssurance(): Observable<BusinessContact[]> {
    return this.get(`getManagedBusinessContactsForQualityAssurance`);
  }

  public getProjectsByFacility(facilityId: string): Observable<Project[]> {
    return this.get(`getProjectsByFacility?facilityId=${facilityId}`);
  }

  public getParentOrganizationName(organizationId: string): Observable<string> {
    return this.getText(`getParentOrganizationName?organizationId=${organizationId}`);
  }

  public getInstallationNameFromSiteId(siteId: string): Observable<string> {
    return this.getText(`getInstallationNameFromSiteId?siteId=${siteId}`);
  }

  public getWorkOrdersForPrioritization(facilityId: string, priorityGroupId: string, classificationTypeId: string): Observable<WorkOrder[]> {
    return this.get(`getWorkOrdersForPrioritization?facilityId=${facilityId}&priorityGroupId=${priorityGroupId}&classificationTypeId=${classificationTypeId}`);
  }

  public updateWorkOrderPriorityOrder(workOrders: WorkOrder[]): Observable<void> {
    return this.post('updateWorkOrderPriorityOrder', workOrders);
  }

  public getRelatedCauses(): Observable<string[]> {
    return this.get('getRelatedCauses');
  }

  public updateWorkOrderEquipmentInspections(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`updateWorkOrderEquipmentInspections`, workOrder)
      .pipe(map(workOrder => this.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public checkIfMaximoEnabled(): Observable<boolean> {
    return this.get(`checkIfMaximoEnabled`);
  }

  public sendToMaximo(workOrderId: string): Observable<WorkOrder> {
    return this.get(`submitWorkOrderToMaximo?workOrderId=${workOrderId}`);
  }

  public getCmmsExpenseCenters(): Observable<CmmsExpenseCenter[]> {
    return this.get(`getCmmsExpenseCenters`);
  }

  public deleteCmmsExpenseCenter(id: string): Observable<void> {
    return this.get(`deleteCmmsExpenseCenter?id=${id}`);
  }

  public updateCmmsExpenseCenter(cmmsExpenseCenter: CmmsExpenseCenter): Observable<CmmsExpenseCenter> {
    return this.post(`updateCmmsExpenseCenter`, cmmsExpenseCenter);
  }

  public createCmmsExpenseCenter(cmmsExpenseCenter: CmmsExpenseCenter): Observable<CmmsExpenseCenter> {
    return this.post(`createCmmsExpenseCenter`, cmmsExpenseCenter);
  }

  public getAvailableCmmsExpenseCenterRefs(workOrderId: string, fundingFiscalYear: string): Observable<CmmsExpenseCenterRef[]> {
    return this.get(`getAvailableCmmsExpenseCenterRefs?workOrderId=${workOrderId}&fiscalYear=${fundingFiscalYear}`);
  }

  public saveCmmsExpenseCenter(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`saveCmmsExpenseCenter`, workOrder);
  }

  public getCmmsErrors(cmmsErrorSearchCriteria: CmmsErrorSearchCriteria) {
    return this.post(`getCmmsErrors`, cmmsErrorSearchCriteria);
  }

  public deleteCmmsError(cmmsErrorId: string): Observable<void> {
    return this.get(`deleteCmmsError?cmmsErrorId=${cmmsErrorId}`);
  }

  public isAllowedToEditWorkOrder(id: string): Observable<boolean> {
    return this.get(`isAllowedToEditWorkOrder?id=${id}`);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }

  public getProjectFundingNodeSummaries(organizationNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectFundingNodeSummaries?organizationNodeId=${organizationNodeId}`);
  }

  public getActualCostProjectFundingNodeSummaries(workOrderId: string, assignmentId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getActualCostProjectFundingNodeSummaries?workOrderId=${workOrderId}&assignmentId=${assignmentId}`);
  }

  public getExpenseFundingNodeSummaries(projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getExpenseFundingNodeSummaries?projectFundingNodeId=${projectFundingNodeId}`);
  }

  public getActualCostExpenseFundingNodeSummaries(workOrderId: string, assignmentId: string, projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getActualCostExpenseFundingNodeSummaries?workOrderId=${workOrderId}&assignmentId=${assignmentId}&projectFundingNodeId=${projectFundingNodeId}`);
  }

  public getCommodityCodeRefs(organizationNodeId: string): Observable<CommodityCodeRef[]> {
    return this.get(`getCommodityCodeRefs?organizationNodeId=${organizationNodeId}`);
  }

  public bulkHoldWorkOrders(workOrderIds: string[], reason: string): Observable<BulkResponse> {
    return this.post(`bulkHoldWorkOrders?reason=${reason}`, workOrderIds);
  }

  public bulkResumeWorkOrders(workOrderIds: string[]): Observable<BulkResponse> {
    return this.post(`bulkResumeWorkOrders`, workOrderIds);
  }
}
