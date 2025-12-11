import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {WorkOrder} from '../models/work-order.model';
import {SearchInput} from '../../../models/search-input.model';
import {PriorityGroup} from '../models/priority-group.model';
import {ClassificationTypeRef} from '../models/classification-type-ref.model';
import {NonCatalogPart} from '../models/non-catalog-part.model';
import {PartOption} from '../models/part-option.model';
import {Impact} from '../models/impact.model';
import {Facility} from '../../real-property/models/facility.model';
import {SkillRef} from '../../asset/maintenance-procedures/models/skill-ref.model';
import {AssignmentReason} from '../constants/assignment-reason.enum';
import {WorkLoadSearchCriteria} from '../models/work-load-search-criteria.model';
import {WorkLoadSummary} from '../models/work-load-summary.model';
import {RegulatoryComplianceCodeRef} from '../../asset/maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../asset/maintenance-procedures/models/regulatory-compliance-subject.model';
import {Standards} from '../models/standards.model';
import {BusinessContact} from '../../utilities/business-contacts/models/business-contact.model';
import {RoomSummary} from '../../real-property/space/models/room-summary.model';
import {ZoneRef} from '../../real-property/space/models/zone-ref.model';
import {Zone} from 'app/home/real-property/space/models/zone.model';
import {SectionSummary} from '../../real-property/section/models/section-summary.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {WorkflowState} from '../../../common-components/lc-workflow/models/workflow-state.model';
import {WorkflowStep} from '../../../common-components/lc-workflow/models/workflow-step.model';
import {SeverityRef} from '../models/severity-ref.model';
import {PriorityGroupRef} from '../models/priority-group-ref.model';
import {OccupantRef} from '../../real-property/space/models/occupant-ref.model';
import {TagRef} from '../../../models/tag-ref.model';
import {CmmsExpenseCenterRef} from '../models/cmms-expense-center-ref.model';
import {Requirement} from '../../real-property/requirements/models/requirement.model';
import {CmmsErrorSearchCriteria} from '../models/cmms-error-search-criteria.model';
import {CmmsError} from '../models/cmms-error.model';
import {Comment} from '../models/comment.model';

@Injectable({
  providedIn: 'root'
})
export class WorkOrdersServiceMock {

  public workOrder: WorkOrder;
  public searchInput: SearchInput = new SearchInput();
  public currentImpact: Impact = new Impact();

  constructor() {
    this.workOrder = new WorkOrder();
    this.workOrder.workflowState = new WorkflowState();
    this.workOrder.workflowState.currentStep = new WorkflowStep();
    this.workOrder.workflowState.currentStep.stepEntryDate = new Date();
    this.workOrder.priorityGroupRef = new PriorityGroupRef();
  }

  public findById(): Observable<WorkOrder> {
    return of(new WorkOrder());
  }

  public getWorkOrders(): Observable<WorkOrder[]> {
    return of([new WorkOrder()]);
  }

  public getMaxPostSize() {
    return of();
  }

  public updateEnvironmentalImpacts(): Observable<void> {
    return of();
  }

  public loadPriorityGroupOptions(): Observable<void> {
    return of();
  }

  public loadClassificationOptions(): Observable<void> {
    return of();
  }

  public loadImpactTypeOptions(): Observable<void> {
    return new Observable<void>();
  }

  public loadImpactReasonOptions(): Observable<void> {
    return new Observable<void>();
  }

  public loadZones(): Observable<void> {
    return new Observable<void>();
  }

  public loadWorkOrderTypeOptions(): Observable<void> {
    return of();
  }

  public getWorkOrderFacilityFloorsAndRooms() {
    return of([]);
  }

  public addPriorityGroup(priorityGroup: PriorityGroup) {
    return of();
  }

  public updatePriorityGroup(priorityGroup: PriorityGroup) {
    return of();
  }

  public deletePriorityGroup(priorityGroup: PriorityGroup) {
    return of();
  }

  public getPriorityGroupsRefs(): Observable<PriorityGroup[]> {
    return of();
  }

  public getSeverityRefs(): Observable<SeverityRef[]> {
    return of();
  }

  public addClassificationType(classificationType: ClassificationTypeRef) {
    return of();
  }

  public updateClassificationType(classificationType: ClassificationTypeRef) {
    return of();
  }

  public deleteClassificationType(classificationType: ClassificationTypeRef) {
    return of();
  }

  public getClassificationTypeRefs(): Observable<ClassificationTypeRef[]> {
    return of();
  }

  public addNonCatalogPart(nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return of();
  }

  public updateNonCatalogPart(nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return of();
  }

  public removeNonCatalogPart(nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return of();
  }

  public findPartOptions(): Observable<PartOption[]> {
    return of();
  }

  public findSourceOptions(): Observable<string[]> {
    return of();
  }

  public getEnvironmentalImpactOptions(): Observable<string[]> {
    return of([]);
  }

  public getOccupantRefsBySite(siteId: string): Observable<OccupantRef[]> {
    return of([new OccupantRef()]);
  }

  public getWorkOrderFacility() {
    return of(new Facility());
  }

  public workOrderHasFacility() {
    return true;
  }

  public addStandard(standards: Standards): Observable<WorkOrder> {
    return of();
  }

  public saveStandard(standards: Standards): Observable<WorkOrder> {
    return of();
  }

  public removeStandard(standards: Standards): Observable<WorkOrder> {
    return of();
  }

  public getStandardsForWorkOrder(): Observable<Standards[]> {
    return of([new Standards()]);
  }

  public getStandardRefs(): Observable<Standards[]> {
    return of([new Standards()]);
  }

  public getWorkOrderTags(): Observable<TagRef[]> {
    return of([]);
  }

  public getAllCustomFieldValues(): void {

  }

  public saveWorkOrderTags(tagRefList: TagRef[]): Observable<TagRef[]> {
    return of([]);
  }

  public getRegulatoryComplianceCodeRefs(): Observable<RegulatoryComplianceCodeRef[]> {
    return of([new RegulatoryComplianceCodeRef()]);
  }

  public getRegulatoryComplianceSubjects(searchInput: string): Observable<RegulatoryComplianceSubject[]> {
    return of([new RegulatoryComplianceSubject()]);
  }

  public getAllSkills(): Observable<SkillRef[]> {
    return of([new SkillRef()]);
  }

  public getAssignmentReasonOptions() {
    return of([AssignmentReason.COORDINATION]);
  }

  public getWorkLoadSummary(workLoadSearchCriteria: WorkLoadSearchCriteria): Observable<WorkLoadSummary[]> {
    return of();
  }

  public getBusinessContacts(skillId: string): Observable<BusinessContact[]> {
    return of();
  }

  public getRoomSummariesByFacilityId(id: string): Observable<RoomSummary[]> {
    return of();
  }

  public loadSeverityOptions(): Observable<void> {
    return of();
  }

  public getZoneRefsForCurrentWorkOrderFacility(): Observable<ZoneRef[]> {
    return of([]);
  }

  public getZoneRefsByFacilityId(facilityId: string): Observable<ZoneRef[]> {
    return of([]);
  }

  public getZonesByFacilityId(facilityId: string): Observable<Zone[]> {
    return of([]);
  }

  public mapZoneToZoneRef(zone: Zone): ZoneRef {
    return new ZoneRef();
  }

  public isZoneInList(zoneToFind: Zone | ZoneRef, zones: Zone[] | ZoneRef[]): boolean {
    return true;
  }

  public getSectionSummariesByIds(sectionIds: string[]): Observable<SectionSummary[]> {
    return of();
  }

  public getSectionSummariesByFacilityId(facilityId: string): Observable<SectionSummary[]> {
    return of();
  }

  public getAssetSummariesByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return of();
  }

  public getRequirementFromWorkOrderId(): Observable<Requirement> {
    return of(new Requirement());
  }

  public getAssociateWorkOrders(): Observable<WorkOrder[]> {
    return of();
  }

  public getAssociateAndNonAssociateWorkOrders(): Observable<WorkOrder[]> {
    return of();
  }

  public getRelatedCauses(): Observable<string[]> {
    return of([]);
  }

  public subscribeToRefresh() {
  }

  public getAvailableCmmsExpenseCenterRefs(): Observable<CmmsExpenseCenterRef[]> {
    return of();
  }

  public checkIfMaximoEnabled(): Observable<boolean> {
    return of(true);
  }

  public getCmmsErrors(cmmsErrorSearchCriteria: CmmsErrorSearchCriteria): Observable<CmmsError[]> {
    return of();
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }

  public getSurveyRating(): Observable<string[]> {
    return of();
  }

  public updateWorkOrderSurvey(): Observable<WorkOrder> {
   return of();
  }

  public addSurveyComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return of();
  }

  public removeSurveyComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return of();
  }

  public saveSurveyComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return of();
  }
}
