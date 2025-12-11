import {Observable, of} from 'rxjs';
import {WorkOrder} from '../models/work-order.model';
import {PriorityGroupRef} from '../models/priority-group-ref.model';
import {ClassificationType} from '../models/classification-type.model';
import {WorkOrderHistory} from '../models/work-order-history.model';
import {WorkOrderType} from '../models/work-order-type.model';
import {FacilitySummary} from '../../real-property/models/facility-summary.model';
import {Installation} from '../../real-property/models/installation.model';
import {Site} from '../../real-property/models/site.model';
import {FrequencyRef} from '../../asset/maintenance-procedures/models/frequency-ref.model';
import {BusinessContactSearch} from '../../utilities/business-contacts/models/business-contact-search.model';
import {Standards} from '../models/standards.model';
import {RegulatoryComplianceCodeRef} from '../../asset/maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../asset/maintenance-procedures/models/regulatory-compliance-subject.model';
import {WorkLoadSummary} from '../models/work-load-summary.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {RoomSummary} from '../../real-property/space/models/room-summary.model';
import {LaborRateFactor} from '../models/labor-rate-factor.model';
import {Assignment} from '../models/assignment.model';
import {ZoneRef} from '../../real-property/space/models/zone-ref.model';
import {Zone} from 'app/home/real-property/space/models/zone.model';
import {ItemRecipient} from '../../asset/maintenance-procedures/models/item-recipient.model';
import {ActualCost} from '../models/actual-cost.model';
import {SectionSummary} from '../../real-property/section/models/section-summary.model';
import {Project} from '../../real-property/project/models/project.model';
import {BusinessContact} from '../../utilities/business-contacts/models/business-contact.model';
import {SeverityRef} from '../models/severity-ref.model';
import {PriorityGroup} from '../models/priority-group.model';
import {UnscheduledWorkRequestForm} from '../models/unscheduled-work-request-form.model';
import {OccupantRef} from '../../real-property/space/models/occupant-ref.model';
import {WorkRequestReport} from '../models/work-request-report.model';
import {PreventativeMaintenanceWorkOrderForm} from '../models/preventative-maintenance-work-order-form.model';
import {TagRef} from '../../../models/tag-ref.model';
import {Navfac9WorkRequestForm} from '../models/navfac9-work-request-form.model';
import {CustomerComplaintRecordForm} from '../models/customer-complaint-record-form.model';
import {CmmsExpenseCenterRef} from '../models/cmms-expense-center-ref.model';
import {CmmsExpenseCenter} from '../models/cmms-expense-center.model';
import {Requirement} from '../../real-property/requirements/models/requirement.model';
import {CmmsErrorSearchCriteria} from '../models/cmms-error-search-criteria.model';
import {CmmsError} from '../models/cmms-error.model';
import {Comment} from '../models/comment.model';
import {DaForm4283Form} from '../models/da-form-4283-form.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {RealPropertyFundingNodeSummary} from '../../real-property/models/real-property-funding-node-summary.model';
import {AssignmentEstimateResult} from '../models/assignment-estimate-result.model';

export class WorkOrdersApiServiceMock {

  public getWorkOrders(searchInput: string, roomId: string): Observable<WorkOrder[]> {
    return of([new WorkOrder({
      id: '123',
      workOrderNumber: 'abc123',
      requestDate: new Date(),
      requester: 'John Doe',
      priority: 'High',
      subject: 'Subject 1',
      classification: 'Class 1',
      isActive: true,
      status: 'Status 1'
    }),
      new WorkOrder({
        id: '456',
        workOrderNumber: 'abc456',
        requestDate: new Date(),
        requester: 'Jane Doe',
        priority: 'Low',
        subject: 'Subject 2',
        classification: 'Class 2',
        isActive: false,
        status: 'Status 2'
      })
    ]);
  }

  public getPriorityGroups(): Observable<PriorityGroupRef[]> {
    return of([]);
  }

  public getSeverityRefs(): Observable<SeverityRef[]> {
    return of([]);
  }

  public getClassificationTypes(): Observable<ClassificationType[]> {
    return of([]);
  }

  public getWorkOrderHistoryByAssetId(assetId: string): Observable<WorkOrderHistory[]> {
    return of([]);
  }

  public updateEnvironmentalImpacts(workOrder: WorkOrder): Observable<WorkOrder> {
    return of(new WorkOrder());
  }

  public getWorkOrderTypes(): Observable<WorkOrderType[]> {
    return of([]);
  }

  public getMaxPostSize(): Observable<number> {
    return of();
  }

  public getEnvironmentalImpactOptions(): Observable<string[]> {
    return of([]);
  }

  public getOccupantRefsBySite(siteId: string): Observable<OccupantRef[]> {
    return of([new OccupantRef()]);
  }

  public getActiveFacilitiesBySiteUid(rpsuid): Observable<FacilitySummary[]> {
    return of();
  }

  public getAllInstallations(): Observable<Installation[]> {
    return of();
  }

  public getAllSites(): Observable<Site[]> {
    return of();
  }

  public getSitesForInstallation(installationId: string): Observable<Site[]> {
    return of();
  }

  public getAllFrequencyRefs(): Observable<FrequencyRef[]> {
    return of();
  }

  public getAllBusinessContacts(): Observable<BusinessContactSearch[]> {
    return of();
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

  public getWorkOrderTags(): Observable<TagRef[]> {
    return of([]);
  }

  public saveWorkOrderTags(id: string, tagRefList: TagRef[]): Observable<TagRef[]> {
    return of([]);
  }

  public getRegulatoryComplianceCodeRefs(): Observable<RegulatoryComplianceCodeRef[]> {
    return of([new RegulatoryComplianceCodeRef()]);
  }

  public getRegulatoryComplianceSubjects(): Observable<RegulatoryComplianceSubject[]> {
    return of([new RegulatoryComplianceSubject()]);
  }

  public getWorkLoadSummary(): Observable<WorkLoadSummary[]> {
    return of();
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return of();
  }

  public updateWorkOrderLocation(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return of();
  }

  public getLaborRateFactors(): Observable<LaborRateFactor[]> {
    return of();
  }

  public saveAssignmentEstimate(workOrderId: string, assignment: Assignment): Observable<AssignmentEstimateResult> {
    return of();
  }

  public saveDonatedResources(workOrderId: string, donatedResources: string[]): Observable<WorkOrder> {
    return of();
  }

  public getDonatedResources(): Observable<string[]> {
    return of();
  }

  public getZoneRefsByFacilityId(facilityId: string): Observable<ZoneRef[]> {
    return of([]);
  }

  public getZonesByFacilityId(facilityId: string): Observable<Zone[]> {
    return of([]);
  }

  public getZonesByIds(zoneIds: Array<string>): Observable<Zone[]> {
    return of([]);
  }

  public getAllItemRecipients(): Observable<ItemRecipient[]> {
    return of([new ItemRecipient()]);
  }

  public getAvailableCostTypes(workOrderId: string): Observable<string[]> {
    return of();
  }

  public prorateCostAndHours(workOrderId: string, assignmentId: string, actualCostId: string): Observable<WorkOrder> {
    return of();
  }

  public getProratedActualCost(workOrderId: string, cost: ActualCost): Observable<ActualCost[]> {
    return of();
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

  public getProjectsByFacility(facilityId: string): Observable<Project[]> {
    return of();
  }

  public getAssignedBusinessContacts(id: string): Observable<BusinessContact[]> {
    return of();
  }

  public getHigherPriorityGroups(priority: number): Observable<PriorityGroup[]> {
    return of();
  }

  public getLowerPriorityGroups(priority: number): Observable<PriorityGroup[]> {
    return of();
  }

  public generateUnscheduledWorkRequestForm(workOrderIds: string[], isWithActions: boolean, isWithEquipment: boolean): Observable<UnscheduledWorkRequestForm[]> {
    return of();
  }

  public generatePreventativeMaintenanceWorkRequestForm(workRequestReport: WorkRequestReport): Observable<PreventativeMaintenanceWorkOrderForm[]> {
    return of();
  }

  public generateNavfac9WorkRequestForm(workOrderIds: string[]): Observable<Navfac9WorkRequestForm[]> {
    return of();
  }

  public generateCustomerComplaintRecordForm(workOrderIds: string[]): Observable<CustomerComplaintRecordForm[]> {
    return of();
  }

  public generateWorkLoadSummaryForm(workOrderIds: string[]) {
    return of();
  }

  public getRequirementFromWorkOrderId(workOrderId: string): Observable<Requirement> {
    return of(new Requirement());
  }

  public updateWorkOrderEquipmentInspections(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
  }

  public getAvailableCmmsExpenseCenterRefs(orgId: string, fundingFiscalYear: string): Observable<CmmsExpenseCenterRef[]> {
    return of();
  }

  public checkIfMaximoEnabled(): Observable<boolean> {
    return of(true);
  }

  public getCmmsExpenseCenters(): Observable<CmmsExpenseCenter[]> {
    return of();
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

  public generateDaForm4283Form(workOrderIds: string[]): Observable<DaForm4283Form[]> {
    return of();
  }

  public getProjectFundingNodeSummaries(organizationNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return of();
  }

  public getActualCostProjectFundingNodeSummaries(workOrderId: string, assignmentId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return of();
  }

  public getExpenseFundingNodeSummaries(projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return of();
  }

  public getActualCostExpenseFundingNodeSummaries(workOrderId: string, assignmentId: string, projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return of();
  }

  public getCommodityCodeRefs(organizationNodeId: string): Observable<CommodityCodeRef[]> {
    return of();
  }
}
