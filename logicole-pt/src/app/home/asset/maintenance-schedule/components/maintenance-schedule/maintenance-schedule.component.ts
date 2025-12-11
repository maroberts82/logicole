import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {Observable, Subject} from 'rxjs';
import {Calendar} from '../../models/calendar.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureService} from '../../../maintenance-procedures/services/maintenance-procedure.service';
import {Asset} from '../../../asset-management/models/asset.model';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {AssetGroup} from '../../../asset-management/models/asset-group.model';
import {ScheduleCalendarComponent} from '../schedule-calendar/schedule-calendar.component';
import {LoggerService} from '@lc-logger-service';
import {NewScheduleComponent} from '../new-schedule/new-schedule.component';

@Component({
  selector: 'lc-maintenance-schedule',
  templateUrl: './maintenance-schedule.component.html'
})
export class MaintenanceScheduleComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public asset: Asset;
  // assetGroup and assets[] are used together
  @Input() public assetGroup: AssetGroup;
  @Input() public assets: Asset[];
  @Input() public isReadOnly: boolean;
  @Output() public nextScheduleOpened: EventEmitter<Date> = new EventEmitter<Date>();
  public isProcedureFound: boolean = false;
  public isScheduleFound: boolean = false;
  public assetNomenclatureAlert: string;

  public canCreate: boolean;
  public isNewScheduleOpen: boolean;
  private isNewButtonShownSubject$: Subject<boolean> = new Subject<boolean>();
  public isNewButtonShown$: Observable<boolean> = this.isNewButtonShownSubject$.asObservable();

  public calendar: Calendar = new Calendar();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('scheduleCalendar')
  public scheduleCalendar: ScheduleCalendarComponent;

  @ViewChild('newSchedule')
  public newSchedule: NewScheduleComponent;

  constructor(private maintenanceProcedureService: MaintenanceProcedureService,
              public maintenanceScheduleService: MaintenanceScheduleService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private loggerService: LoggerService) {
  }

  public ngOnInit(): void {
    this.canCreate = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_SCHEDULE_CREATE);
    this.loadData();
    this.subscribeToRefresh();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes) {
      if ( (changes.assetGroup && !changes.assetGroup.firstChange) || (changes.asset && !changes.asset.firstChange) ) {
        this.loadData();
      }
    }

    if (changes && changes.asset && !changes.asset.firstChange) {
      this.loadData();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
    this.isNewButtonShownSubject$.complete();
  }

  public loadData(): void {
    this.maintenanceScheduleService.loadSchedules(this.asset || this.assetGroup);
    this.getProcedureCount();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshMaintenanceProcedures$,
      this.loadData.bind(this));
  }

  public onNewScheduleOpen(): void {
    this.isNewScheduleOpen = true;
    this.newSchedule.setScheduleQAQCMethod();
  }

  private getProcedureCount(): void {
    const nomenclatureRef = this.asset && this.asset.nomenclatureRef || this.assetGroup && this.assetGroup.nomenclatureRef;
    if (nomenclatureRef && nomenclatureRef.id) {
      this.assetNomenclatureAlert = nomenclatureRef.nomenclatureText;
      this.maintenanceProcedureService.getProcedureCountByNomenclature(nomenclatureRef.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe((count: Number) => {
        this.isProcedureFound = count > 0;
        this.isNewButtonShownSubject$.next(this.isNewButtonAvailable());
      });
    }
  }

  private isNewButtonAvailable(): boolean {
    return !this.isReadOnly && this.isProcedureFound && !this.isNewScheduleOpen && this.canCreate;
  }

  public workOrderDateLoaded(date: Date): void {
    this.scheduleCalendar.updateFirstDate(date);
  }
}
