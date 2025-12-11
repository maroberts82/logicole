import {Injectable} from '@angular/core';
import {WorkOrdersApiService} from './work-orders-api.service';
import {BehaviorSubject, Observable} from 'rxjs';
import {WorkOrder} from '../models/work-order.model';
import {LoggerService} from '@lc-logger-service';
import {Attachment, Note} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {PriorityGroupRef} from '../models/priority-group-ref.model';
import {map, tap} from 'rxjs/operators';
import {ClassificationTypeRef} from '../models/classification-type-ref.model';
import {AssetSearchResult} from '../../asset/asset-management/models/asset-search-result.model';
import {Impact} from '../models/impact.model';
import {ImpactTypeRef} from '../models/impact-type-ref.model';
import {ImpactReasonRef} from '../models/impact-reason-ref.model';
import {Comment} from '../models/comment.model';
import {ZoneRef} from '../../real-property/space/models/zone-ref.model';
import {ImpactArea} from '../models/impact-area.model';
import {FloorRooms} from '../models/floor-rooms.model';
import {PriorityGroup} from '../models/priority-group.model';
import {WorkOrderTypeRef} from '../models/work-order-type-ref.model';
import {ActualCost} from '../models/actual-cost.model';
import {NonCatalogPart} from '../models/non-catalog-part.model';
import {PartOption} from '../models/part-option.model';
import {OccupantRef} from '../../real-property/space/models/occupant-ref.model';
import {Facility} from '../../real-property/models/facility.model';
import {Assignment} from '../models/assignment.model';
import {SkillRef} from '../../asset/maintenance-procedures/models/skill-ref.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {BusinessContact} from '../../utilities/business-contacts/models/business-contact.model';
import {Standards} from '../models/standards.model';
import {RegulatoryComplianceCodeRef} from '../../asset/maintenance-procedures/models/regulatory-compliance-code-ref.model';
import {RegulatoryComplianceSubject} from '../../asset/maintenance-procedures/models/regulatory-compliance-subject.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {RoomSummary} from '../../real-property/space/models/room-summary.model';
import {WorkLoadSearchCriteria} from '../models/work-load-search-criteria.model';
import {WorkLoadSummary} from '../models/work-load-summary.model';
import {Zone} from 'app/home/real-property/space/models/zone.model';
import {SpaceRef} from '../../real-property/space/models/space-ref.model';
import {SectionSummary} from '../../real-property/section/models/section-summary.model';
import {SectionRef} from '../../real-property/section/models/section-ref.model';
import {AssociateWorkOrder} from '../models/associate-work-order';
import {SeverityRef} from '../models/severity-ref.model';
import {UtilService} from '../../../services/util.service';
import {CustomFieldValue} from '../../../models/custom-field-value.model';
import {Section} from '../../real-property/section/models/section.model';
import {TagRef} from '../../../models/tag-ref.model';
import {CmmsExpenseCenterRef} from '../models/cmms-expense-center-ref.model';
import {Requirement} from '../../real-property/requirements/models/requirement.model';
import {CmmsErrorSearchCriteria} from '../models/cmms-error-search-criteria.model';
import {CmmsError} from '../models/cmms-error.model';
import {ActiveStatus} from '../../../models/active-status.enum';

@Injectable({
  providedIn: 'root'
})
export class WorkOrdersService {

  public newWorkOrderInProgress: boolean;
  public editWorkOrder: WorkOrder;
  public currentImpact: Impact;
  public editingImpacts: boolean = false;
  public displayImpactDetails: boolean = false;

  public priorityGroupRefs: PriorityGroupRef[];
  public priorityGroupOptions: any[];
  public priorityGroupIdSelected: string;
  public severityRefs: SeverityRef[];
  public severityOptions: any[];
  public severityIdSelected: string;
  public classificationTypeRefs: ClassificationTypeRef[];
  public classificationTypeOptions: any[];
  public classificationTypeIdSelected: string;
  private impactTypeRefs: ImpactTypeRef[];
  public impactTypeOptions: any[];
  private impactReasonRefs: ImpactReasonRef[];
  public impactReasonOptions: any[];
  public refreshWorkOrders$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public zoneRefs: ZoneRef[] = [];
  public zoneRefOptions: ZoneRef[] = [];
  public updateImpacts$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public updateZones$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public workOrderTypeRefs: WorkOrderTypeRef[];
  public workOrderTypeOptions: any[];
  public workOrderTypeIdSelected: string;
  public updatePermissions$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public processSpaceAddition$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshCostAssignment$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshComments$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshSurvey$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public isAllowedToEditWorkOrder: boolean = false;
  public minRequestDate: Date;
  public maxRequestDate: Date;
  public refreshOtherLocation$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public currentPage: number = 1;
  public pagedWorkOrderIds: string[];
  public isComingFromDashboard: boolean;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private utilService: UtilService,
              public workOrdersApiService: WorkOrdersApiService) {
  }

  public getMaxPostSize() {
    return this.workOrdersApiService.getMaxPostSize();
  }

  public saveAttachment(workOrderId: string, attachment: Attachment) {
    return this.workOrdersApiService.saveAttachment(workOrderId, attachment);
  }

  public removeAttachment(workOrderId: string, attachmentId: string) {
    return this.workOrdersApiService.removeAttachment(workOrderId, attachmentId);
  }

  public addNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return this.workOrdersApiService.addNote(workOrderId, note);
  }

  public saveNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return this.workOrdersApiService.saveNote(workOrderId, note);
  }

  public removeNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return this.workOrdersApiService.removeNote(workOrderId, note);
  }

  public getAllCustomFieldValues(workOrderId: string): Observable<CustomFieldValue[]> {
    return this.workOrdersApiService.getAllCustomFieldValues(workOrderId);
  }

  public saveCustomFieldValues(workOrderId: string, customFieldValues: CustomFieldValue[]): Observable<CustomFieldValue[]> {
    return this.workOrdersApiService.saveCustomFieldValues(workOrderId, customFieldValues);
  }

  public getWorkOrderTags(): Observable<TagRef[]> {
    return this.workOrdersApiService.getWorkOrderTags();
  }

  public saveWorkOrderTags(workOrderId: string, tagRefList: TagRef[]): Observable<TagRef[]> {
    return this.workOrdersApiService.saveWorkOrderTags(workOrderId, tagRefList);
  }

  public startNewWorkOrder(): void {
    this.newWorkOrderInProgress = true;
    const profile = this.loginService.getCurrentUser().profile;
    this.resetWorkOrderOptionSelections();
    this.setRequestDateLimits();
    this.editWorkOrder = new WorkOrder({
      requestDate: new Date(),
      managedByOrganizationRef: profile.currentNodeRef
    });
    // Setting this to null as it's being defaulted to an empty object in the constructor.
    // Asset Group won't have a value during this process, and saving an empty object throws off the search facets.
    // We may need to discuss the practice of defaulting to empty objects in constructors.
    this.editWorkOrder.assetGroupRef = null;
  }

  public addPriorityGroup(priorityGroup: PriorityGroup) {
    return this.workOrdersApiService.addPriorityGroup(priorityGroup);
  }

  public updatePriorityGroup(priorityGroup: PriorityGroup) {
    return this.workOrdersApiService.updatePriorityGroup(priorityGroup);
  }

  public deletePriorityGroup(priorityGroup: PriorityGroup) {
    return this.workOrdersApiService.deletePriorityGroup(priorityGroup);
  }

  public getPriorityGroupsRefs(): Observable<PriorityGroup[]> {
    return this.workOrdersApiService.getPriorityGroups().pipe(
      map(groups => {
        return groups.map(group => {
          return new PriorityGroup(group);
        });
      })
    );
  }

  public getSeverityRefs(): Observable<SeverityRef[]> {
    return this.workOrdersApiService.getSeverityRefs().pipe(
      map(severityRefs => {
        return severityRefs.map(ref => {
          return new SeverityRef(ref);
        });
      })
    );
  }

  public addClassificationType(classificationType: ClassificationTypeRef) {
    return this.workOrdersApiService.addClassificationType(classificationType);
  }

  public updateClassificationType(classificationType: ClassificationTypeRef) {
    return this.workOrdersApiService.updateClassificationType(classificationType);
  }

  public deleteClassificationType(classificationType: ClassificationTypeRef) {
    return this.workOrdersApiService.deleteClassificationType(classificationType);
  }

  public getClassificationTypeRefs(): Observable<ClassificationTypeRef[]> {
    return this.workOrdersApiService.getClassificationTypes().pipe(
      map(types => {
        return types.map(type => {
          return new ClassificationTypeRef(type);
        });
      })
    );
  }

  public getWorkOrderTypeRefs(): Observable<WorkOrderTypeRef[]> {
    return this.workOrdersApiService.getWorkOrderTypes().pipe(
      map(types => {
        return types.map(type => {
          return new WorkOrderTypeRef(type);
        });
      })
    );
  }

  public createWorkOrder(): Observable<WorkOrder> {
    return this.workOrdersApiService.createWorkOrder(this.editWorkOrder);
  }

  public cancelNewWorkOrder(): void {
    this.newWorkOrderInProgress = false;
    this.editWorkOrder = null;
  }

  public startWorkOrderEdit(workOrder: WorkOrder): void {
    this.editWorkOrder = new WorkOrder(workOrder);
  }

  public updateWorkOrderDetails(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateWorkOrderDetails(this.editWorkOrder);
  }

  public cancelWorkOrderEdit(): void {
    this.editWorkOrder = null;
  }

  public updateWorkOrderRequester(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateWorkOrderRequester(this.editWorkOrder);
  }

  public loadPriorityGroupOptions(): Observable<void> {
    return this.getPriorityGroupsRefs().pipe(
      tap(groupRefs => {
        this.priorityGroupRefs = this.utilService.sortResults(groupRefs, 'priority', true);
        this.priorityGroupOptions = this.priorityGroupRefs.map(groupRef => {
          return {text: groupRef.name, value: groupRef.id};
        });
      }),
      map(() => null)
    );
  }

  public loadSeverityOptions(): Observable<void> {
    return this.getSeverityRefs().pipe(
      tap(severityRefs => {
        this.severityRefs = this.utilService.sortByName(severityRefs, 'name');
        this.severityOptions = this.severityRefs.map(severityRef => {
          return {text: severityRef.name, value: severityRef.id};
        });
      }),
      map(() => null)
    );
  }

  public loadClassificationOptions(): Observable<void> {
    return this.getClassificationTypeRefs().pipe(
      tap(classificationTypeRefs => {
        this.classificationTypeRefs = classificationTypeRefs;
        this.classificationTypeOptions = this.classificationTypeRefs.map(classificationTypeRef => {
          return {text: classificationTypeRef.name, value: classificationTypeRef.id};
        });
      }),
      map(() => null)
    );
  }

  public loadWorkOrderTypeOptions(): Observable<void> {
    return this.getWorkOrderTypeRefs().pipe(
      tap(typeRefs => {
        this.workOrderTypeRefs = this.utilService.sortResults(typeRefs, 'name', true);
        this.workOrderTypeOptions = this.workOrderTypeRefs.map(typeRef => {
          return {text: typeRef.name, value: typeRef.id};
        });
      }),
      map(() => null)
    );
  }

  public priorityGroupValueChanged(workOrder: WorkOrder, id: string): void {
    workOrder.priorityGroupRef = this.priorityGroupRefs.find(groupRef => groupRef.id === id);
  }

  public severityValueChanged(workOrder: WorkOrder, id: string): void {
    workOrder.severityRef = this.severityRefs.find(severityRef => severityRef.id === id);
  }

  public classificationTypeValueChanged(workOrder: WorkOrder, id: string): void {
    workOrder.classificationTypeRef = this.classificationTypeRefs.find(groupRef => groupRef.id === id);
  }

  public setPrioritySelection(): void {
    if (this.editWorkOrder.priorityGroupRef) {
      this.priorityGroupIdSelected = this.editWorkOrder.priorityGroupRef.id;
    } else {
      this.priorityGroupIdSelected = null;
    }
  }

  public setSeveritySelection(): void {
    if (this.editWorkOrder.severityRef) {
      this.severityIdSelected = this.editWorkOrder.severityRef.id;
    } else {
      this.severityIdSelected = null;
    }
  }

  public setClassificationTypeSelection(): void {
    if (this.editWorkOrder.classificationTypeRef) {
      this.classificationTypeIdSelected = this.editWorkOrder.classificationTypeRef.id;
    } else {
      this.classificationTypeIdSelected = null;
    }
  }

  public setWorkOrderTypeSelection(): void {
    if (this.editWorkOrder.workOrderTypeRef) {
      this.workOrderTypeIdSelected = this.editWorkOrder.workOrderTypeRef.id;
    } else {
      this.workOrderTypeIdSelected = null;
    }
  }

  public preSelectRoutinePriorityGroup(): void {
    const routinePriorityGroup = this.priorityGroupRefs.find(groupRef => groupRef.name === 'Routine');
    if (routinePriorityGroup) {
      this.priorityGroupIdSelected = routinePriorityGroup.id;
      this.editWorkOrder.priorityGroupRef = routinePriorityGroup;
    } else {
      this.priorityGroupIdSelected = null;
    }
  }

  public updateEnvironmentalImpacts(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateEnvironmentalImpacts(this.editWorkOrder);
  }

  public updateWorkOrderLocation(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateWorkOrderLocation(this.editWorkOrder);
  }

  public updateSpaceDetails(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateSpaceDetails(this.editWorkOrder);
  }

  public updateZones(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateZones(this.editWorkOrder);
  }

  public updateSpaces(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateSpaces(this.editWorkOrder);
  }

  public findById(id: string): Observable<WorkOrder> {
    return this.workOrdersApiService.findById(id);
  }

  public findByIds(ids: string[]): Observable<WorkOrder[]> {
    return this.workOrdersApiService.findByIds(ids);
  }

  public getImpactTypeRefs(): Observable<ImpactTypeRef[]> {
    return this.workOrdersApiService.getImpactTypes().pipe(
      map(impactTypes => {
        return impactTypes.map(impactType => {
          return new ImpactTypeRef(impactType);
        });
      })
    );
  }

  public loadImpactTypeOptions(): Observable<void> {
    return this.getImpactTypeRefs().pipe(
      tap(impactTypeRefs => {
        this.impactTypeRefs = impactTypeRefs;
        this.impactTypeOptions = this.impactTypeRefs.map(impactTypeRef => {
          return {text: impactTypeRef.name, value: impactTypeRef.id};
        });
      }),
      map(() => null)
    );
  }

  public impactTypeValueChanged(impact: Impact, id: string): void {
    let impactType: ImpactTypeRef = this.impactTypeRefs.find(impactTypeRef => impactTypeRef.id === id);

    if (!impactType) {
      impactType = new ImpactTypeRef();
    }

    impact.typeRef = impactType;
  }

  public getImpactReasonRefs(): Observable<ImpactReasonRef[]> {
    return this.workOrdersApiService.getImpactReasons().pipe(
      map(impactReasons => {
        return impactReasons.map(impactReason => {
          return new ImpactReasonRef(impactReason);
        });
      })
    );
  }

  public loadImpactReasonOptions(): Observable<void> {
    return this.getImpactReasonRefs().pipe(
      tap(impactReasonRefs => {
        this.impactReasonRefs = impactReasonRefs;
        this.impactReasonOptions = this.impactReasonRefs.map(impactReasonRef => {
          return {text: impactReasonRef.name, value: impactReasonRef.id};
        });
      }),
      map(() => null)
    );
  }

  public impactReasonValueChanged(impact: Impact, id: string): void {
    let impactReason: ImpactReasonRef = this.impactReasonRefs.find(impactReasonRef => impactReasonRef.id === id);

    if (!impactReason) {
      impactReason = new ImpactReasonRef();
    }

    impact.reasonRef = impactReason;
  }

  public addImpact(workOrderId: string): Observable<WorkOrder> {
    const impact: Impact = this.currentImpact;
    return this.workOrdersApiService.addImpact(workOrderId, impact);
  }

  public saveImpact(workOrderId: string): Observable<WorkOrder> {
    const impact: Impact = this.currentImpact;
    return this.workOrdersApiService.saveImpact(workOrderId, impact);
  }

  public removeImpact(workOrderId: string, impact: Impact): Observable<WorkOrder> {
    return this.workOrdersApiService.removeImpact(workOrderId, impact);
  }

  public addComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return this.workOrdersApiService.addComment(workOrderId, comment);
  }

  public saveComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return this.workOrdersApiService.saveComment(workOrderId, comment);
  }

  public removeComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return this.workOrdersApiService.removeComment(workOrderId, comment);
  }

  public getZoneRefsForCurrentWorkOrderFacility(facilityId: string): Observable<ZoneRef[]> {
    return this.getZoneRefsByFacilityId(facilityId);
  }

  public getZoneRefsByFacilityId(facilityId: string): Observable<ZoneRef[]> {
    return this.workOrdersApiService.getZoneRefsByFacilityId(facilityId);
  }

  public getZonesByFacilityId(facilityId: string): Observable<Zone[]> {
    return this.workOrdersApiService.getZonesByFacilityId(facilityId);
  }

  public getZonesByIds(zoneIds: Array<string>): Observable<Zone[]> {
    return this.workOrdersApiService.getZonesByIds(zoneIds);
  }

  public loadZones(facilityId: string): Observable<void> {
    return this.getZoneRefsForCurrentWorkOrderFacility(facilityId).pipe(
      tap(zoneRefs => {
        this.zoneRefOptions = this.utilService.sortByName(zoneRefs, 'name');
      }), map(() => null)
    );
  }

  public zoneValueChange(impactArea: ImpactArea, selectedZoneRef: ZoneRef): void {
    impactArea.zoneRef = this.zoneRefOptions.find(zoneRef => zoneRef.id === selectedZoneRef.id);
  }

  public getWorkOrderFacilityFloorsAndRooms(workOrderId: string): Observable<FloorRooms[]> {
    return this.workOrdersApiService.getWorkOrderFacilityFloorsAndRooms(workOrderId);
  }

  public getSurveyRating(): Observable<string[]> {
    return this.workOrdersApiService.getSurveyRating();
  }

  public updateWorkOrderSurvey(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateWorkOrderSurvey(this.editWorkOrder);
  }

  public addSurveyComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return this.workOrdersApiService.addSurveyComment(workOrderId, comment);
  }

  public removeSurveyComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return this.workOrdersApiService.removeSurveyComment(workOrderId, comment);
  }

  public saveSurveyComment(workOrderId: string, comment: Comment): Observable<WorkOrder> {
    return this.workOrdersApiService.saveSurveyComment(workOrderId, comment);
  }

  public workOrderTypeValueChanged(workOrder: WorkOrder, id: string) {
    workOrder.workOrderTypeRef = this.workOrderTypeRefs.find(typeRef => typeRef.id === id);
  }

  private resetWorkOrderOptionSelections(): void {
    this.classificationTypeIdSelected = null;
    this.priorityGroupIdSelected = null;
    this.severityIdSelected = null;
    this.workOrderTypeIdSelected = null;
  }

  public addActualCost(workOrderId: string, assignmentId: string, cost: ActualCost): Observable<WorkOrder> {
    return this.workOrdersApiService.addActualCost(workOrderId, assignmentId, cost);
  }

  public updateActualCost(workOrderId: string, assignmentId: string, cost: ActualCost): Observable<WorkOrder> {
    return this.workOrdersApiService.updateActualCost(workOrderId, assignmentId, cost);
  }

  public deleteActualCost(workOrderId: string, assignmentId: string, cost: ActualCost): Observable<WorkOrder> {
    return this.workOrdersApiService.deleteActualCost(workOrderId, assignmentId, cost);
  }

  public addNonCatalogPart(workOrderId: string, nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return this.workOrdersApiService.addNonCatalogPart(workOrderId, nonCatalogPart);
  }

  public updateNonCatalogPart(workOrderId: string, nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return this.workOrdersApiService.updateNonCatalogPart(workOrderId, nonCatalogPart);
  }

  public removeNonCatalogPart(workOrderId: string, nonCatalogPart: NonCatalogPart): Observable<WorkOrder> {
    return this.workOrdersApiService.removeNonCatalogPart(workOrderId, nonCatalogPart);
  }

  public findPartOptions(): Observable<PartOption[]> {
    return this.workOrdersApiService.findPartOptions();
  }

  public findSourceOptions(): Observable<string[]> {
    return this.workOrdersApiService.findSourceOptions();
  }

  public getEnvironmentalImpactOptions(): Observable<string[]> {
    return this.workOrdersApiService.getEnvironmentalImpactOptions();
  }

  public getOccupantRefsBySite(siteId: string): Observable<OccupantRef[]> {
    return this.workOrdersApiService.getOccupantRefsBySite(siteId);
  }

  public getWorkOrderFacility(facilityId: string): Observable<Facility> {
    return this.workOrdersApiService.getFacilityById(facilityId);
  }

  public addAssignment(workOrderId: string, assignment: Assignment): Observable<WorkOrder> {
    return this.workOrdersApiService.addAssignment(workOrderId, assignment);
  }

  public saveAssignment(workOrderId: string, assignment: Assignment): Observable<WorkOrder> {
    return this.workOrdersApiService.saveAssignment(workOrderId, assignment);
  }

  public removeAssignment(workOrderId: string, assignment: Assignment): Observable<WorkOrder> {
    return this.workOrdersApiService.removeAssignment(workOrderId, assignment);
  }

  public addStandard(workOrderId: string, standards: Standards): Observable<WorkOrder> {
    return this.workOrdersApiService.addStandard(workOrderId, standards);
  }

  public saveStandard(workOrderId: string, standards: Standards): Observable<WorkOrder> {
    return this.workOrdersApiService.saveStandard(workOrderId, standards);
  }

  public removeStandard(workOrderId: string, standards: Standards): Observable<WorkOrder> {
    return this.workOrdersApiService.removeStandard(workOrderId, standards);
  }

  public getStandardsForWorkOrder(workOrderId: string): Observable<Standards[]> {
    return this.workOrdersApiService.getStandardsForWorkOrder(workOrderId);
  }

  public getStandardRefs(workOrderId: string): Observable<Standards[]> {
    return this.workOrdersApiService.getStandardsForWorkOrder(workOrderId).pipe(
      map(standards => {
        return standards.map(standard => {
          return new Standards(standard);
        });
      })
    );
  }

  public getRegulatoryComplianceCodeRefs(): Observable<RegulatoryComplianceCodeRef[]> {
    return this.workOrdersApiService.getRegulatoryComplianceCodeRefs();
  }

  public getRegulatoryComplianceSubjects(): Observable<RegulatoryComplianceSubject[]> {
    return this.workOrdersApiService.getRegulatoryComplianceSubjects();
  }

  public getAllSkills(): Observable<SkillRef[]> {
    return this.workOrdersApiService.getAllSkills();
  }

  public getBusinessContacts(): Observable<BusinessContact[]> {
    return this.workOrdersApiService.getBusinessContacts();
  }

  public getBusinessContactRef(businessContactId: string): Observable<BusinessContactRef> {
    return this.workOrdersApiService.getBusinessContactRef(businessContactId);
  }

  public getAssignmentReasonOptions(): Observable<string[]> {
    return this.workOrdersApiService.getAssignmentReasonOptions();
  }

  public findIdsByScheduleIdentifier(scheduleIdentifier: string): Observable<string[]> {
    return this.workOrdersApiService.findIdsByScheduleIdentifier(scheduleIdentifier);
  }

  public getWorkLoadSummary(apiEndpoint: string, workLoadSearchCriteria: WorkLoadSearchCriteria): Observable<WorkLoadSummary[]> {
    return this.workOrdersApiService.getWorkLoadSummary(apiEndpoint, workLoadSearchCriteria);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return this.workOrdersApiService.getAssetsByIds(assetList).pipe(
      map(assets => {
        return assets.map(asset => {
          return new AssetSummary(asset);
        });
      })
    );
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return this.workOrdersApiService.getRoomSummariesByIds(roomIds).pipe(
      map(rooms => {
        return rooms.map(room => {
          return new RoomSummary(room);
        });
      })
    );
  }

  public buildAssetRefFromAssetSearchResult(assetSearchResult: AssetSearchResult): AssetRef {
    const assetRef = new AssetRef();
    assetRef.id = assetSearchResult.id;
    assetRef.identifier = assetSearchResult.identifier;
    assetRef.nomenclatureRef = assetSearchResult.nomenclatureRef;
    assetRef.facilityRef = assetSearchResult.locationInformation.facilityRef;
    return assetRef;
  }

  public getRoomSummariesByFacilityId(facilityId: string): Observable<RoomSummary[]> {
    return this.workOrdersApiService.getRoomSummariesByFacilityId(facilityId).pipe(
      map(rooms => {
        return rooms.map(room => {
          return new RoomSummary(room);
        });
      })
    );
  }

  public isRoomInList(roomSummaryToFind: RoomSummary, roomSummaries: RoomSummary[] | SpaceRef[]): boolean {
    return (roomSummaries || []).findIndex(roomSummary => roomSummary.id === roomSummaryToFind.id) > -1;
  }

  public isSectionInList(sectionSummaryToFind: SectionSummary, sectionSummaries: SectionSummary[] | SectionRef[]): boolean {
    return (sectionSummaries || []).findIndex(sectionSummary => sectionSummary.id === sectionSummaryToFind.id) > -1;
  }

  public mapRoomSummaryToSpaceRef(room: RoomSummary) {
    const ref: SpaceRef = new SpaceRef();
    ref.id = room.id;
    ref.identifier = room.roomNumber;
    ref.localName = room.roomName;
    return ref;
  }

  public isZoneInList(zoneToFind: Zone | ZoneRef, zones: Zone[] | ZoneRef[]): boolean {
    return (zones || []).findIndex(zone => zone.id === zoneToFind.id) > -1;
  }

  public mapZoneToZoneRef(zone: Zone): ZoneRef {
    const ref: ZoneRef = new ZoneRef();
    ref.id = zone.id;
    ref.name = zone.name;
    ref.description = zone.description;
    ref.zoneTypeRef = zone.zoneTypeRef;
    return ref;
  }

  public addRoomToEditWorkOrder(roomSummary: RoomSummary): void {
    if (!this.isRoomInList(roomSummary, this.editWorkOrder.spaceRefs)) {
      this.editWorkOrder.spaceRefs.push(this.mapRoomSummaryToSpaceRef(roomSummary));
    }
  }

  public removeRoomFromEditWorkOrder(roomId: string): void {
    const spaceRefIndex = this.editWorkOrder.spaceRefs.findIndex(spaceRef => spaceRef.id === roomId);
    if (spaceRefIndex > -1) {
      this.editWorkOrder.spaceRefs.splice(spaceRefIndex, 1);
    }
  }

  public getSectionById(sectionId: string): Observable<Section> {
    return this.workOrdersApiService.getSectionById(sectionId);
  }

  public getSectionSummariesByIds(sectionIds: string[]): Observable<SectionSummary[]> {
    return this.workOrdersApiService.getSectionSummariesByIds(sectionIds);
  }

  public updateWorkOrderSections(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateWorkOrderSections(this.editWorkOrder);
  }

  public getSectionSummariesByFacilityId(facilityId: string): Observable<SectionSummary[]> {
    return this.workOrdersApiService.getSectionSummariesByFacilityId(facilityId);
  }

  public addSectionToEditWorkOrder(sectionSummary: SectionSummary): void {
    if (!this.isSectionInList(sectionSummary, this.editWorkOrder.sectionRefs)) {
      this.editWorkOrder.sectionRefs.push(this.mapSectionSummaryToSectionRef(sectionSummary));
    }
  }

  public removeSectionFromEditWorkOrder(sectionId: string): void {
    const sectionRefIndex = this.editWorkOrder.sectionRefs.findIndex(sectionRef => sectionRef.id === sectionId);
    if (sectionRefIndex > -1) {
      this.editWorkOrder.sectionRefs.splice(sectionRefIndex, 1);
    }
  }

  private mapSectionSummaryToSectionRef(sectionSummary: SectionSummary): SectionRef {
    const sectionRef = new SectionRef();
    sectionRef.id = sectionSummary.id;
    sectionRef.installYear = sectionSummary.installYear;
    sectionRef.sectionName = sectionSummary.sectionName;
    sectionRef.subtype = sectionSummary.componentSubtypeRef.description;
    return sectionRef;
  }

  public getRequirementFromWorkOrderId(workOrderId: string): Observable<Requirement> {
    return this.workOrdersApiService.getRequirementFromWorkOrderId(workOrderId);
  }

  public getAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return this.workOrdersApiService.getAssociateWorkOrders(workOrderId);
  }

  public getAssociateAndNonAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return this.workOrdersApiService.getAssociateAndNonAssociateWorkOrders(workOrderId);
  }

  public isWorkOrderInList(workOrderToFind: WorkOrder, originalAssociateWorkOrders: WorkOrder[] | AssociateWorkOrder[]): boolean {
    return (originalAssociateWorkOrders || []).findIndex(associateWorkOrder => associateWorkOrder.workOrderNumber === workOrderToFind.workOrderNumber) > -1;
  }

  public addAssociateWorkOrderToEditWorkOrder(workOrder: WorkOrder): void {
    if (!this.isWorkOrderInList(workOrder, this.editWorkOrder.associateWorkOrders)) {
      this.editWorkOrder.associateWorkOrders.push(new AssociateWorkOrder(workOrder));
    }
  }

  public removeAssociateWorkOrderFromEditWorkOrder(workOrderNumber: string): void {
    const workOrderIndex = this.editWorkOrder.associateWorkOrders.findIndex(associateWorkOrder => associateWorkOrder.workOrderNumber === workOrderNumber);
    if (workOrderIndex > -1) {
      this.editWorkOrder.associateWorkOrders.splice(workOrderIndex, 1);
    }
  }

  public updateAssociateWorkOrder(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateAssociateWorkOrder(this.editWorkOrder);
  }

  public addAssetToEditWorkOrder(assetSummary: AssetSummary): void {
    if (!this.isAssetInList(assetSummary, this.editWorkOrder.assetRefs)) {
      this.editWorkOrder.assetRefs.push(assetSummary.assetRef);
    }
  }

  public removeAssetFromEditWorkOrder(assetId: string): void {
    const assetRefIndex = this.editWorkOrder.assetRefs.findIndex(assetRef => assetRef.id === assetId);
    if (assetRefIndex > -1) {
      this.editWorkOrder.assetRefs.splice(assetRefIndex, 1);
    }
  }

  public isAssetInList(assetSummaryToFind: AssetSummary, assetSummaries: AssetSummary[] | AssetRef[]): boolean {
    return (assetSummaries || []).findIndex(assetSummary => assetSummary.id === assetSummaryToFind.id) > -1;
  }

  public getAssetSummariesByFacilityId(facilityId: string, activeStatus: ActiveStatus): Observable<AssetSummary[]> {
    return this.workOrdersApiService.getAssetSummariesByFacilityId(facilityId, activeStatus);
  }

  public updateWorkOrderAssets(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateWorkOrderAssets(this.editWorkOrder);
  }

  public getParentOrganizationName(organizationId: string): Observable<string> {
    return this.workOrdersApiService.getParentOrganizationName(organizationId);
  }

  public getInstallationNameFromSiteId(siteId: string): Observable<string> {
    return this.workOrdersApiService.getInstallationNameFromSiteId(siteId);
  }

  public getWorkOrdersForPrioritization(facilityId: string, priorityGroupId: string, classificationTypeId: string): Observable<WorkOrder[]> {
    return this.workOrdersApiService.getWorkOrdersForPrioritization(facilityId, priorityGroupId, classificationTypeId);
  }

  public updateWorkOrderPriorityOrder(workOrders: WorkOrder[]): Observable<void> {
    return this.workOrdersApiService.updateWorkOrderPriorityOrder(workOrders);
  }

  public getRelatedCauses(): Observable<string[]> {
    return this.workOrdersApiService.getRelatedCauses();
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.workOrdersApiService.getDocumentTypes();
  }

  public updateWorkOrderEquipmentInspections(): Observable<WorkOrder> {
    return this.workOrdersApiService.updateWorkOrderEquipmentInspections(this.editWorkOrder);
  }

  public checkIfMaximoEnabled(): Observable<boolean> {
    return this.workOrdersApiService.checkIfMaximoEnabled();
  }

  public sendToMaximo(workOrderId: string): Observable<WorkOrder> {
    return this.workOrdersApiService.sendToMaximo(workOrderId);
  }

  public getAvailableCmmsExpenseCenterRefs(workOrderId: string, fundingFiscalYear: string): Observable<CmmsExpenseCenterRef[]> {
    return this.workOrdersApiService.getAvailableCmmsExpenseCenterRefs(workOrderId, fundingFiscalYear);
  }

  public saveCmmsExpenseCenter(): Observable<WorkOrder> {
    return this.workOrdersApiService.saveCmmsExpenseCenter(this.editWorkOrder);
  }

  public getCmmsErrors(cmmsErrorSearchCriteria: CmmsErrorSearchCriteria): Observable<CmmsError[]> {
    return this.workOrdersApiService.getCmmsErrors(cmmsErrorSearchCriteria);
  }

  public deleteCmmsError(cmmsErrorId: string): Observable<void> {
    return this.workOrdersApiService.deleteCmmsError(cmmsErrorId);
  }

  public checkIfAllowedToEditWorkOrder(workOrderId: string): Observable<boolean> {
    return this.workOrdersApiService.isAllowedToEditWorkOrder(workOrderId).pipe(
      tap(isAllowedToEditWorkOrder => {
        this.isAllowedToEditWorkOrder = isAllowedToEditWorkOrder;
        this.updatePermissions$.next(true);
      })
    );
  }

  public setRequestDateLimits(): void {
    this.minRequestDate = this.utilService.getPastDate(60);
    this.maxRequestDate = new Date();
  }
}
