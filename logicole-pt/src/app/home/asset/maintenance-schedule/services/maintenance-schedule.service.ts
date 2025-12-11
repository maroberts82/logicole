import {Injectable, OnDestroy} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {MaintenanceScheduleApiService} from './maintenance-schedule-api.service';
import {Schedule} from '../models/schedule.model';
import {BehaviorSubject, Observable, Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {tap} from 'rxjs/operators';
import {UtilService} from '../../../../services/util.service';
import {Note} from '@lc-app-models';
import {Asset} from '../../asset-management/models/asset.model';
import {SearchInput} from '../../../../models/search-input.model';
import {ScheduleSummary} from '../models/schedule-summary.model';
import {SearchResult} from '../../../../models/search-result.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {Review} from '../models/review.model';
import {AggregationElasticsearch} from '../../../../models/aggregation-elasticsearch.model';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {AssetGroup} from '../../asset-management/models/asset-group.model';
import {WorkOrderSummary} from '../../../work-orders/models/work-order-summary.model';
import {AssetSummary} from '../../asset-management/models/asset-summary.model';
import {MaintenanceProcedureRef} from '../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {WorkOrder} from '../../../work-orders/models/work-order.model';

@Injectable()
export class MaintenanceScheduleService implements OnDestroy {

  public schedulesUpdated$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public schedules: Schedule[] = [];
  public scheduleDetailIndex: number;
  public minDate: Date = new Date(1750, 0, 1);
  public maxDate: Date = new Date(2030, 12, 31);
  public searchInput: SearchInput = new SearchInput();
  public displayData: ScheduleSummary[] = [];
  public searchFilters: AggregationElasticsearch[];
  public isMultiSelectEnabled: boolean = false;
  public isAllSelected: boolean;

  public isNewScheduleInProcess: boolean; // TODO Look at eliminating this variable (doesn't seem to serve a purpose anymore)
  public scheduleCopy: Schedule = new Schedule();

  constructor(private stateNavigationService: StateNavigationService,
              private maintenanceScheduleApiService: MaintenanceScheduleApiService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private datePipe: DmlesDatePipe) {
  }

  public isDateValid(dateValue?): boolean {
    const date = dateValue;
    return date && date.toString() !== 'Invalid Date' && date >= this.minDate;
  }

  public getProcedureRefsWithSameNomenclature(nomenclatureId: string) {
    return this.maintenanceScheduleApiService.getProcedureRefsWithSameNomenclature(nomenclatureId);
  }

  public deleteSchedule(scheduleId: string): Observable<void> {
    return this.maintenanceScheduleApiService.deleteSchedule(scheduleId);
  }

  public updateScheduleDetail(schedule: Schedule): Observable<Schedule> {
    return this.maintenanceScheduleApiService.updateScheduleDetail(schedule).pipe(
      tap(updatedSchedule => {
        const index = this.schedules.findIndex(s => updatedSchedule.id === s.id);
        // Date is coming back as string for some reason
        if (typeof updatedSchedule.startDate === 'string') {
          updatedSchedule.startDate = new Date(updatedSchedule.startDate);
        }
        this.schedules[index] = updatedSchedule;
        return updatedSchedule;
      })
    );
  }

  public cancelNewScheduleCreation(): void {
    this.isNewScheduleInProcess = false;
    this.schedules.splice(0, 1);
  }

  public loadSchedules(assetRef: Asset | AssetGroup): void {
    this.maintenanceScheduleApiService.getSchedulesForAsset(assetRef.id).subscribe((schedules) => {
      this.schedules = schedules;
      this.schedules = this.schedules.map(schedule => {
        return {
          ...schedule,
          startDateDisplay: this.datePipe.transform(schedule.startDate),
          endDateDisplay: this.datePipe.transform(schedule.endDate)
        };
      });
    });
  }

  public openNextScheduledWorkOrder(scheduleId: string): Observable<WorkOrder> {
    return this.maintenanceScheduleApiService.openNextScheduledWorkOrder(scheduleId);
  }

  public removeSchedule(schedule: Schedule): void {
    const pos: number = this.schedules.indexOf(schedule);
    this.schedules.splice(pos, 1);
    this.schedulesUpdated$.next(true);
  }

  public ngOnDestroy() {
    this.schedulesUpdated$.complete();
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addNote(id: string, note: Note): Observable<Schedule> {
    return this.maintenanceScheduleApiService.addNote(id, note);
  }

  public saveNote(id: string, note: Note): Observable<Schedule> {
    return this.maintenanceScheduleApiService.saveNote(id, note);
  }

  public removeNote(id: string, note: Note): Observable<Schedule> {
    return this.maintenanceScheduleApiService.removeNote(id, note);
  }

  public findScheduleById(id: string): Observable<Schedule> {
    return this.maintenanceScheduleApiService.findScheduleById(id);
  }

  public findSchedulesByIds(ids: string[]): Observable<Schedule[]> {
    return this.maintenanceScheduleApiService.findSchedulesByIds(ids);
  }

  public getWorkOrderSummariesBySchedule(scheduleId: string): Observable<WorkOrderSummary[]> {
    return this.maintenanceScheduleApiService.getWorkOrderSummariesBySchedule(scheduleId);
  }

  public openScheduleDetail(index: number): void {
    this.scheduleDetailIndex = index;
  }

  public updateWorkOrderIsDeferred(workOrderId: string, isDeferred: boolean, reason: string) {
    return this.maintenanceScheduleApiService.updateWorkOrderIsDeferred(workOrderId, isDeferred, reason);
  }

  public getYearlyAndMonthlySchedulesByAssetAndSkill(schedule: Schedule): Observable<Schedule[]> {
    return this.maintenanceScheduleApiService.getYearlyAndMonthlySchedulesByAssetAndSkill(schedule);
  }

  public updateSectionInspectionForWorkOrders(workOrderIds: string[], isSectionInspection: boolean): Observable<void> {
    return this.maintenanceScheduleApiService.updateSectionInspectionForWorkOrders(workOrderIds, isSectionInspection);
  }

  public getOpenWorkOrderFutureDaysThresholdConfig(): Observable<number> {
    return this.maintenanceScheduleApiService.getOpenWorkOrderFutureDaysThresholdConfig();
  }

  public findSchedules(searchCriteria: SearchCriterion[]): Observable<SearchResult<ScheduleSummary>> {
    this.searchInput.searchCriteria = searchCriteria;
    return this.maintenanceScheduleApiService.findSchedules(this.searchInput);
  }

  public saveReview(id: string, review: Review): Observable<Schedule> {
    return this.maintenanceScheduleApiService.saveReview(id, review);
  }

  public getAssetSummariesByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return this.maintenanceScheduleApiService.getAssetSummariesByFacilityId(facilityId);
  }

  public getMaintenanceProcedureRefs(): Observable<MaintenanceProcedureRef[]> {
    return this.maintenanceScheduleApiService.getMaintenanceProcedureRefs();
  }

  public getAssetSummariesByFacilityIdAndProcedureId(facilityId: string, procedureId: string): Observable<AssetSummary[]> {
    return this.maintenanceScheduleApiService.getAssetSummariesByFacilityIdAndProcedureId(facilityId, procedureId);
  }

  public getAssetGroupsByFacilityIdAndProcedureId(facilityId: string, procedureId: string): Observable<AssetGroup[]> {
    return this.maintenanceScheduleApiService.getAssetGroupsByFacilityIdAndProcedureId(facilityId, procedureId);
  }

  public getAssetGroupsByFacilityId(facilityId: string): Observable<AssetGroup[]> {
    return this.maintenanceScheduleApiService.getAssetGroupsByFacilityId(facilityId);
  }

  public getAssetSummariesByAssetGroupId(assetGroupId: string): Observable<AssetSummary[]> {
    return this.maintenanceScheduleApiService.getAssetSummariesByAssetGroupId(assetGroupId);
  }
}
