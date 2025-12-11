import {Schedule} from '../models/schedule.model';
import {MaintenanceProcedureRef} from '../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {EventEmitter} from '@angular/core';
import {Observable, of} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {ScheduleSummary} from '../models/schedule-summary.model';
import {Review} from '../models/review.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';
import {Asset} from '../../asset-management/models/asset.model';
import {AssetGroup} from '../../asset-management/models/asset-group.model';
import {WorkOrderSummary} from '../../../work-orders/models/work-order-summary.model';

export class MaintenanceScheduleServiceMock {

  public selectedAssetId: string;
  public selectedAssetRef: AssetRef = new AssetRef({
    id: '5ddeb2e24741567603934ddb',
    identifier: 'This is an Excellent MOCK Asset',
    nomenclatureRef: {
      id: '5ddc2400bc193ab68fde8529',
      nomenclatureCode: 'A101001499J',
      nomenclatureText: 'MOCK FOUNDATION',
      managedByNodeRef: {
        id: '1234ccccddddffff112d',
        name: 'Arthur Two Sheds Jackson, Ltd.',
        organizationIdentifier: 'MockOrgId',
        ancestry: '',
        hashValue: 0,
        label: 'Mock Organization',
        orgIdAndName: 'Mock Organization Id and Name',
      },
    },
    facilityRef: {
      id: '5f16f77a1d5c14d118823dd1',
      name: 'Mock Facility',
      facilityNumber: '999',
      siteDodaac: 'MockDodaac',
      hashValue: 999
    },
    riskFactor: 'CAT_2'
  });

  public schedules: Schedule[] = [];
  public selectedScheduleId: string;

  public minDate: Date = new Date(1750, 0, 1);
  public maxDate: Date = new Date(2030, 12, 31);
  public searchInput: SearchInput = new SearchInput();
  public displayData: ScheduleSummary[] = [];

  public maintenanceProcedureRefsList: Array<MaintenanceProcedureRef> = [];
  public maintenanceProcedureDropdownList: Array<any> = [];
  public isNewScheduleInProcess: boolean;
  public schedulesUpdated: EventEmitter<void> = new EventEmitter<void>();

  constructor() {
    const schedule = new Schedule();
    schedule.maintenanceProcedureRef = new MaintenanceProcedureRef();
    schedule.maintenanceProcedureRef.procedureIdentifier = 'Procedure Identifier';
    this.schedules.push(schedule);
  }

  public loadProcedureOptions(assetRef: Asset): void {

  }

  public setSelectedAssetId(assetId: string) {
    this.selectedAssetId = assetId;
    this.schedules = new Array<Schedule>();
    const sched: Schedule = new Schedule();
    this.schedules.push(sched);
    this.selectedAssetRef = new AssetRef();
  }

  public deleteSchedule(scheduleId: string) {
    this.selectedScheduleId = scheduleId;
  }

  public loadMaintenanceProcedureDropdownList() {

  }

  public loadAssetSchedules(assetRef: AssetRef): void {

  }

  public removeSchedule(schedule: Schedule): void {

  }

  public getSchedule(index: number) {
    return this.schedules[0];
  }

  public openNextScheduledWorkOrder(): Observable<Schedule> {
    return of(new Schedule());
  }

  public getOpenWorkOrderFutureDaysThresholdConfig(): Observable<number> {
    return of(90);
  }

  public saveReview(id: string, review: Review): Observable<Schedule> {
    return of(new Schedule());
  }

  public updateScheduleDetail(schedule: Schedule, isAssetRequired?: boolean): Observable<Schedule> {
    return of(new Schedule());
  }

  public saveScheduleDetail(schedule: Schedule): Observable<Schedule> {
    return of(new Schedule());
  }

  public loadSchedules(assetRef: Asset | AssetGroup): void {
    this.schedules = [];
  }

  public getWorkOrderSummariesBySchedule(scheduleId: string): Observable<WorkOrderSummary[]> {
    return of([]);
  }

  public getMaintenanceProcedureRefs() {
    return of([]);
  }

}
