import {Observable, of} from 'rxjs';
import {Schedule} from '../models/schedule.model';
import {MaintenanceProcedureRef} from '../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {Review} from '../models/review.model';
import {Site} from '../../../real-property/models/site.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {Facility} from '../../../real-property/models/facility.model';
import {RoomSummary} from '../../../real-property/space/models/room-summary.model';
import {WorkOrderSummary} from '../../../work-orders/models/work-order-summary.model';
import {NomenclatureForDropdown} from '../../classification/nomenclature/models/nomenclature-for-dropdown.model';
import {BusinessContact} from '../../../utilities/business-contacts/models/business-contact.model';
import {RealPropertyFundingNodeSummary} from '../../../real-property/models/real-property-funding-node-summary.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';

export class MaintenanceScheduleApiServiceMock {

  constructor() {
  }

  public getSchedulesForAsset(assetId: string): Observable<Schedule[]> {
    return of([]);
  }

  public getProcedureRefsWithSameNomenclature(maintenanceProcedureId: string): Observable<MaintenanceProcedureRef[]> {
    return of([]);
  }

  public getWorkOrderSummariesBySchedule(scheduleId: string): Observable<WorkOrderSummary[]> {
    return of([]);
  }

  public updateSchedule(schedule): Observable<Schedule> {
    return of(new Schedule());
  }

  public deleteSchedule(id: string): Observable<void> {
    return of();
  }

  public saveNewSchedule(schedule: Schedule): Observable<Schedule> {
    return of(schedule);
  }

  public createAdHocWorkOrder(scheduleId: string): Observable<string> {
    return of('');
  }

  public openNextScheduledWorkOrder(): Observable<Schedule> {
    return of(new Schedule());
  }

  public getAdHocWorkOrderFutureDaysThreshold(): Observable<number> {
    return of(90);
  }

  public saveReview(id: string, review: Review): Observable<Schedule> {
    return of(new Schedule());
  }

  public getNomenclaturesForDropdown(): Observable<NomenclatureForDropdown[]> {
    return of([]);
  }

  public getProcedureRefsForNomenclature(nomenclatureId: string): Observable<MaintenanceProcedureRef[]> {
    return of([]);
  }

  public getRegulatoryComplianceProcedureRefs(): Observable<MaintenanceProcedureRef[]> {
    return of([]);
  }

  public getNomenclatureById(nomenclatureId: string): Observable<any> {
    return of([]);
  }

  public getAllSites(): Observable<Site[]> {
    return of([]);
  }

  public getActiveFacilitiesBySiteUid(rpsuid: string): Observable<FacilitySummary[]> {
    return of([]);
  }

  public getFacilityById(facilityId: string): Observable<Facility> {
    return of(new Facility());
  }

  public getRoomSummariesByFacilityId(facilityId: string, selectedStatus: string): Observable<RoomSummary[]> {
    return of([]);
  }

  public getMaintenanceBusinessContactsBySkill(skillId: string): Observable<BusinessContact[]> {
    return of([]);
  }

  public getProjectFundingNodeSummaries(organization: string): Observable<RealPropertyFundingNodeSummary[]> {
    return of([]);
  }

  public getExpenseFundingNodeSummaries(projectId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return of([]);
  }

  public getCommodityCodeRefs(organization: string): Observable<CommodityCodeRef[]> {
    return of([]);
  }
}
