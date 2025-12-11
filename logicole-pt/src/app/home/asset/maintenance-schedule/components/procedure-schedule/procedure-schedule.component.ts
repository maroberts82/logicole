import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Schedule} from '../../models/schedule.model';
import {LcMessageBoxComponent} from '@lc-common-components';
import {Contact, MessageBoxConfiguration, Note} from '@lc-app-models';
import {takeUntil, tap} from 'rxjs/operators';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {LoggerService} from '@lc-logger-service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {Subject} from 'rxjs';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureRef} from '../../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {Recurrence} from '../../../../../models/recurrence/recurrence.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {MaintenanceProcedureService} from '../../../maintenance-procedures/services/maintenance-procedure.service';
import {RecurrenceType} from '../../../../../models/recurrence/recurrence-type.model';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {Calendar} from '../../models/calendar.model';
import {BsModalRef, BsModalService} from 'ngx-bootstrap/modal';
import {SkillRef} from '../../../maintenance-procedures/models/skill-ref.model';
import {ScheduleBusinessContact} from '../../models/schedule-business-contact.model';
import {PermissionService} from '../../../../../services/permission.service';
import {MaintenanceScheduleApiService} from '../../services/maintenance-schedule-api.service';
import {Site} from '../../../../real-property/models/site.model';
import {SiteRef} from '../../../../real-property/models/site-ref.model';
import {Facility} from '../../../../real-property/models/facility.model';
import {SpaceRef} from '../../../../real-property/space/models/space-ref.model';
import {RoomSummary} from '../../../../real-property/space/models/room-summary.model';
import {FacilitySummary} from '../../../../real-property/models/facility-summary.model';
import {Personnel} from '../../../../utilities/business-contacts/models/personnel.model';
import {BusinessContactsApiService} from '../../../../utilities/business-contacts/services/business-contacts-api-service';
import {BusinessContactsService} from '../../../../utilities/business-contacts/services/business-contacts.service';
import {Service} from '../../../../utilities/business-contacts/models/service.model';
import {BusinessContact} from '../../../../utilities/business-contacts/models/business-contact.model';
import {WorkOrderSummary} from '../../../../work-orders/models/work-order-summary.model';
import {AssetRef} from '../../../asset-management/models/asset-ref.model';
import {AssetGroupRef} from '../../models/asset-group-ref.model';
import {ScheduleCalendarComponent} from '../schedule-calendar/schedule-calendar.component';
import {RealPropertyFundingNodeSummary} from '../../../../real-property/models/real-property-funding-node-summary.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {RealPropertyFunding} from '../../../../real-property/models/real-property-funding.model';
import {StringArrayConcatPipe} from '../../../../../pipes/string-array-concat.pipe';
import {Transition} from "@uirouter/core";


class PersonnelWrapper extends Personnel {
  public text?: string;
}

@Component({
  selector: 'lc-procedure-schedule',
  templateUrl: './procedure-schedule.component.html'
})
export class ProcedureScheduleComponent implements OnInit, OnDestroy, OnChanges {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public index: number;
  @Input() public componentId: string;
  @Input() public isSummary: boolean;
  @Input() public isScheduleFound: boolean;
  @Input() public calendar: Calendar;
  @Input() public isReadOnly: boolean;
  @Output() public scheduleDeleted: EventEmitter<void> = new EventEmitter<void>();
  @Output() public workOrderDateLoaded: EventEmitter<Date> = new EventEmitter<Date>();
  @Output() public nextScheduleOpened: EventEmitter<Date> = new EventEmitter<Date>();

  public readonly WORK_ORDERS_TAB = 'workOrders';
  public readonly NOTES_TAB = 'notes';
  public readonly REVIEW_TAB = 'review';
  public activeTab = this.WORK_ORDERS_TAB;

  public editMode: boolean = false;
  public selectedMaintenanceProcedureIdentifier: string = '';
  public minDate: Date;
  public maxDate: Date;

  public editElement: string = ElementConstants.ASSET_MAINTENANCE_SCHEDULE_EDIT;
  public createElement: string = ElementConstants.ASSET_MAINTENANCE_SCHEDULE_CREATE;
  public deleteElement: string = ElementConstants.ASSET_MAINTENANCE_SCHEDULE_DELETE;
  public isAdHocWorkOrderButtonShown: boolean;
  public canViewSchedules: boolean;
  public canViewRpeDetails: boolean;
  public canViewMaintProcs: boolean;

  public modalRef: BsModalRef;

  public isNotesReadonly: boolean = true;

  public isLoadingSites: boolean;
  public siteOptions: Site[];
  public selectedSite: Site | SiteRef;
  public selectedSiteName: string;

  public isLoadingFacilities: boolean;
  public facilityOptions: FacilitySummary[];
  public selectedFacility: Facility;
  public selectedFacilityName: string;

  public isLoadingRooms: boolean;
  public roomOptions: RoomSummary[];
  public selectedRooms: RoomSummary[];


  public projectCenterOptions: Array<any> = [];
  public laborProjectCenterSelectedOption: RealPropertyFundingNodeSummary;
  public materialProjectCenterSelectedOption: RealPropertyFundingNodeSummary;

  public laborExpenseCenterOptions: Array<any> = [];
  public materialExpenseCenterOptions: RealPropertyFundingNodeSummary[];
  public laborExpenseCenterSelectedOption: RealPropertyFundingNodeSummary;
  public materialExpenseCenterSelectedOption: RealPropertyFundingNodeSummary;

  public commodityCodeOptions: Array<any> = [];
  public laborCommodityCodeSelectedOption: CommodityCodeRef;
  public materialCommodityCodeSelectedOption: CommodityCodeRef;

  public otherLocation: string;

  @ViewChild('saveModifiedScheduleMessageBox', {static: true})
  public saveModifiedScheduleMessageBox: LcMessageBoxComponent;
  public modifiedScheduleMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false
  };

  public overrideSchedules: Schedule[] = new Array<Schedule>();
  @ViewChild('overrideStartDateMessageBox', {static: true})
  public overrideStartDateMessageBox: LcMessageBoxComponent;
  public overrideStartDateMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };
  private acceptStartDateOverride: boolean;
  public overrideStartDateMessage: string;
  private originalNewStartDate: Date;
  public workOrderFutureDaysThreshold: number;

  public businessContactOptions: BusinessContact[] = [];
  public isLoadingBusinessContactOptions: boolean;

  public personnelOptions: Personnel[] = [];
  public isLoadingPersonnelOptions: boolean;

  public maintenanceProcedureRefOptions: MaintenanceProcedureRef[] = [];
  public isLoadingMaintenanceProcedureRefOptions: boolean;

  public workOrderSummaries: WorkOrderSummary[] = [];

  public selectedSchedule: Schedule;

  @ViewChild('workOrderScheduleCalendar')
  public workOrderScheduleCalendar: ScheduleCalendarComponent;

  @Output() public toggleNavEvent = new EventEmitter<boolean>();
  public navEnabled = true;

  constructor(private maintenanceProcedureApiService: MaintenanceProceduresApiService,
              private maintenanceProcedureService: MaintenanceProcedureService,
              public maintenanceScheduleService: MaintenanceScheduleService,
              public permissionService: PermissionService,
              public maintenanceScheduleApiService: MaintenanceScheduleApiService,
              private modalService: BsModalService,
              private navigationService: StateNavigationService,
              private datePipe: DatePipe,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private businessContactApiService: BusinessContactsApiService,
              private utilService: UtilService,
              private stringArrayConcatPipe: StringArrayConcatPipe,
              private transition: Transition,
              private currencyPipe: CurrencyPipe) {
  }

  public ngOnInit(): void {
    if (!this.isScheduleFound && this.transition.params()
      && this.transition.params().id) {
        this.maintenanceScheduleService.findSchedulesByIds([this.transition.params().id]).pipe(
          takeUntil(this.destroy$)
        ).subscribe(schedules => {
          this.maintenanceScheduleService.schedules = schedules;
          this.index = 0;
          this.maintenanceScheduleService.openScheduleDetail(this.index);
          this.initializeData();
        });
    } else {
      if (!this.getSchedule()) {
        this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_SCHEDULES);
      } else {
        this.initializeData();
      }
    }
  }

  public initializeData(): void {
    if (this.permissionService.checkElements(this.editElement) && (!this.isReadOnly || !this.isEditMode())) {
      this.isNotesReadonly = false;
    }

    if (this.permissionService.checkElements(this.createElement) && !this.maintenanceScheduleService.isNewScheduleInProcess && !this.isReadOnly) {
      this.isAdHocWorkOrderButtonShown = true;
    }

    this.canViewSchedules = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_SCHEDULE);
    this.canViewRpeDetails = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_SEARCH);
    this.canViewMaintProcs = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_PROCEDURES);

    if (this.canViewSchedules) {
      this.loadSiteOptions();
      this.populateSitesAndFacilities();
      this.getFutureDaysThreshold();
      this.populateFundingSources();
    }
    this.populateWorkOrderSummaries();
    this.subscribeToRefresh();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && changes.index && !changes.index.isFirstChange()) {
      if (this.canViewSchedules) {
        this.populateSitesAndFacilities();
      }
      this.refreshCurrentSchedule();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshMaintenanceProcedures$,
      this.refreshCurrentSchedule.bind(this));
  }

  private refreshCurrentSchedule(): void {
    this.maintenanceScheduleService.findScheduleById(this.getSchedule().id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(schedule => {
      this.setSchedule(schedule);
      this.populateWorkOrderSummaries();
    });
  }

  public onViewMaintenanceProcedureDetails(event): void {
    event.preventDefault();
    this.maintenanceProcedureService.newMaintenanceProcedure = false;
    this.maintenanceProcedureService.populateSelectedMaintenanceProcedures([this.getSchedule().maintenanceProcedureRef.id]).pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.navigateToProcedureDetailRoute();
    });
  }

  public getSchedule(): Schedule {
    return this.maintenanceScheduleService.schedules[this.index];
  }

  public setSchedule(schedule: Schedule) {
    this.maintenanceScheduleService.schedules[this.index] = schedule;
  }

  public onViewSchedule(event): void {
    event.preventDefault();
    this.maintenanceScheduleService.openScheduleDetail(this.index);
    this.navigateToScheduleDetailRoute();
  }

  public onEditSchedule(): void {
    this.editMode = true;
    this.toggleNav(false);
    this.loadMaintenanceProcedures();
    this.loadBusinessContacts();
    this.maintenanceScheduleService.scheduleCopy = new Schedule(this.getSchedule());
    this.maintenanceScheduleService.openScheduleDetail(this.index);
    this.selectedMaintenanceProcedureIdentifier = this.getSchedule().maintenanceProcedureRef.procedureIdentifier;
    this.minDate = this.maintenanceScheduleService.minDate;
    this.maxDate = this.maintenanceScheduleService.maxDate;
    this.resetOverrideVariables();
    this.wrapSelectedPersonnel();
    this.convertScheduleSpaceRefsToSelectedRooms();
    this.loadRoomOptions(this.selectedFacility.id);
  }

  public onCancelEdit(): void {
    this.toggleNav(true);
    if (this.maintenanceScheduleService.isNewScheduleInProcess) {
      this.maintenanceScheduleService.cancelNewScheduleCreation();
      this.navigationService.back();
    } else {
      this.editMode = false;
      this.setSchedule(this.maintenanceScheduleService.scheduleCopy);
      if (this.canViewSchedules) {
        this.loadSiteOptions();
        this.populateSitesAndFacilities();
        this.populateFundingSources();
      }
    }
    this.resetOverrideVariables();
  }

  public toggleNav(_navEnabled: boolean) {
    this.navEnabled = _navEnabled;
    this.toggleNavEvent.emit(this.navEnabled);
  }

  public onConfirmSaveModifiedSchedule(): void {
    if (this.fundingSourceCheck()) {
      if (!this.utilService.isDateOrderCorrect(this.getSchedule().startDate, this.getSchedule().endDate)) {
        this.notificationService.errorMsg('Dates are not valid. End Date cannot be prior to Start Date.');
      } else if (this.areScheduleOverridesNeeded()) {
        this.overrideStartDateMessage = 'Changing the start date will change the start date on all other schedules included in the '
          + 'subordinate roll-up process for this combination of Equipment / Equipment Group and skill. Do you want to continue?';
        this.overrideStartDateMessageBox.showDialog();
      } else if (!this.maintenanceScheduleService.isNewScheduleInProcess && this.startDateOrEndDateChanged()) {
        // Existing Schedule, no overrides needed, but startDate and/or endDate has changed; must notify user about WorkOrders being deleted/re-created
        this.saveModifiedScheduleMessageBox.showDialog();
      } else { // Either a new Schedule with no overrides needed, or existing Schedule with no overrides needed and dates have not changed; press ahead
        this.onSaveSchedule('OK');
      }
    }
  }
  private fundingSourceCheck(): boolean {
    let projectCenterMatch: boolean = false;
    let expenseCenterMatch: boolean = false;
    let commodityCodeMatch: boolean = false;

    if ((this.laborProjectCenterSelectedOption.id !== null && (this.laborExpenseCenterSelectedOption.id === null || this.laborCommodityCodeSelectedOption.id === null)) ||
      (this.laborExpenseCenterSelectedOption.id !== null && (this.laborProjectCenterSelectedOption.id === null || this.laborCommodityCodeSelectedOption.id === null)) ||
      (this.laborCommodityCodeSelectedOption.id !== null && (this.laborExpenseCenterSelectedOption.id === null || this.laborProjectCenterSelectedOption.id === null))) {
      this.notificationService.errorMsg('If one Labor field (Project/Expense/Commodity) is entered, all three Labor fields must be entered');
      return false;
    }

    if ((this.materialProjectCenterSelectedOption.id !== null && (this.materialExpenseCenterSelectedOption.id === null || this.materialCommodityCodeSelectedOption.id === '')) ||
      (this.materialExpenseCenterSelectedOption.id !== null && (this.materialProjectCenterSelectedOption.id === null || this.materialCommodityCodeSelectedOption.id === '')) ||
      (this.materialCommodityCodeSelectedOption.id !== '' && (this.materialExpenseCenterSelectedOption.id === null || this.materialProjectCenterSelectedOption.id === null))){
      this.notificationService.errorMsg('If one Material field (Project/Expense/Commodity) is entered, all three Material fields must be entered');
      return false;
    }

    if (this.laborProjectCenterSelectedOption.id !== null && this.materialProjectCenterSelectedOption.id !== null) {
      if (this.laborProjectCenterSelectedOption.id.match(this.materialProjectCenterSelectedOption.id)) {
        projectCenterMatch = true;
      }
    }

    if (this.laborExpenseCenterSelectedOption.id !== null && this.materialExpenseCenterSelectedOption.id !== null) {
      if (this.laborExpenseCenterSelectedOption.id.match(this.materialExpenseCenterSelectedOption.id)) {
        expenseCenterMatch = true;
      }
    }

    if (this.laborCommodityCodeSelectedOption !== null && this.materialCommodityCodeSelectedOption !== null) {
      if (this.laborCommodityCodeSelectedOption.id.match(this.materialCommodityCodeSelectedOption.id)) {
        commodityCodeMatch = true;
      }
    }

    if (projectCenterMatch && expenseCenterMatch && commodityCodeMatch) {
      this.notificationService.errorMsg('Labor Project/Expense/Commodity and Material Project/Expense/Commodity must be different');
      return false;
    }

    return true;
  }

  public setFundingSources(){
    if (this.laborProjectCenterSelectedOption.id !== null){
      this.getSchedule().laborFunding = new RealPropertyFunding();
      this.getSchedule().laborFunding.projectFundingNodeRef = new FundingNodeRef();
      this.getSchedule().laborFunding.projectFundingNodeRef.id = this.laborProjectCenterSelectedOption.id;
      this.getSchedule().laborFunding.expenseFundingNodeRef = new FundingNodeRef();
      this.getSchedule().laborFunding.expenseFundingNodeRef.id = this.laborExpenseCenterSelectedOption.id;
      this.getSchedule().laborFunding.commodityCodeRef = new CommodityCodeRef();
      this.getSchedule().laborFunding.commodityCodeRef.id = this.laborCommodityCodeSelectedOption.id;
    } else if (this.getSchedule().laborFunding !== null) {
      this.getSchedule().laborFunding = new RealPropertyFunding();
    }

    if (this.materialProjectCenterSelectedOption.id !== null){
      this.getSchedule().materialFunding = new RealPropertyFunding();
      this.getSchedule().materialFunding.projectFundingNodeRef = new FundingNodeRef();
      this.getSchedule().materialFunding.projectFundingNodeRef.id = this.materialProjectCenterSelectedOption.id;
      this.getSchedule().materialFunding.expenseFundingNodeRef = new FundingNodeRef();
      this.getSchedule().materialFunding.expenseFundingNodeRef.id = this.materialExpenseCenterSelectedOption.id;
      this.getSchedule().materialFunding.commodityCodeRef = new CommodityCodeRef();
      this.getSchedule().materialFunding.commodityCodeRef.id = this.materialCommodityCodeSelectedOption.id;
    } else if (this.getSchedule().materialFunding !== null) {
      this.getSchedule().materialFunding = new RealPropertyFunding();
    }
  }

  public onConfirmOverrideStartDate(value: string): void {
    if (value === 'Yes') {
      this.acceptStartDateOverride = true;
      this.onSaveSchedule('OK');
    } else {
      this.onSaveSchedule('Cancel');
    }
  }

  public onSaveSchedule(value): void {
    if (value === 'OK') {
      this.setFundingSources();
      this.convertSelectedRoomsToScheduleSpaceRefs();
      this.maintenanceScheduleService.updateScheduleDetail(this.getSchedule()).pipe(
        takeUntil(this.destroy$)
      ).subscribe(updatedSchedule => {
        this.editMode = false;
        this.setSchedule(updatedSchedule);
        this.notificationService.successMsg('Schedule saved successfully');
        this.saveOverrideSchedules();
        this.resetOverrideVariables();
        this.maintenanceScheduleService.schedulesUpdated$.next(true);
        this.populateWorkOrderSummaries();
      });
    } else {
      if (this.maintenanceScheduleService.isNewScheduleInProcess && this.originalNewStartDate) {
        this.getSchedule().startDate = this.originalNewStartDate;
      } else if (!this.maintenanceScheduleService.isNewScheduleInProcess) {
        this.getSchedule().startDate = this.maintenanceScheduleService.scheduleCopy.startDate;
        this.getSchedule().endDate = this.maintenanceScheduleService.scheduleCopy.endDate;
      }
      this.resetOverrideVariables();
    }
  }

  private saveOverrideSchedules(): void {
    if (this.acceptStartDateOverride && this.overrideSchedules && this.overrideSchedules.length) {
      const newStartDate = this.getSchedule().startDate;
      this.overrideSchedules.forEach(overrideSchedule => {
        // Before overriding, make sure that changing the startDate of the "override Schedule" does not result in having startDate > endDate
        let okToOverrideStartDate = false;
        if (overrideSchedule.endDate == null) {
          okToOverrideStartDate = true;
        } else {
          const overrideScheduleEndDate = new Date(overrideSchedule.endDate);
          if (overrideScheduleEndDate >= newStartDate) {
            okToOverrideStartDate = true;
          }
        }
        if (okToOverrideStartDate) {
          overrideSchedule.startDate = newStartDate;
          this.maintenanceScheduleService.updateScheduleDetail(overrideSchedule).subscribe();
        }
      });
    }
  }

  public setStartDate(newValue?): void {
    if (newValue) {
      newValue.setHours(0, 0, 0, 0);
    }
    if (this.maintenanceScheduleService.isDateValid(newValue)) {
      if (this.isMaintenanceProcedureSet() && (!this.overrideSchedulesExist())) {
        this.fetchOverrideSchedules();
      }
      this.getSchedule().startDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
      this.utilService.setTimeToZero(this.getSchedule().startDate);
    } else {
      this.getSchedule().startDate = null;
    }
  }

  public setEndDate(newValue?): void {
    if (newValue) {
      newValue.setHours(0, 0, 0, 0);
    }
    if (this.maintenanceScheduleService.isDateValid(newValue)) {
      this.getSchedule().endDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
      this.utilService.setTimeToZero(this.getSchedule().endDate);
    } else {
      this.getSchedule().endDate = null;
    }
  }

  public onMaintenanceProcedureChange(maintenanceProcedureRef: MaintenanceProcedureRef) {
    if (this.utilService.isNullOrEmpty(maintenanceProcedureRef)) {
      this.getSchedule().maintenanceProcedureRef = new MaintenanceProcedureRef();
    }
    this.setScheduleRecurrence();
    this.loadBusinessContacts();
  }

  public setScheduleRecurrence(): void {
    if (!this.utilService.isNullOrEmpty(this.getSchedule().maintenanceProcedureRef.frequencyRef)) {
      this.getSchedule().recurrence = new Recurrence({
        recurrenceType: this.getSchedule().maintenanceProcedureRef.frequencyRef.recurrenceType,
        recurEvery: this.getSchedule().maintenanceProcedureRef.frequencyRef.recurEvery
      });
    } else {
      this.getSchedule().recurrence = new Recurrence();
    }

    this.fetchOverrideSchedules();
  }

  public onConfirmDeleteSchedule(template): void {
    this.modalRef = this.modalService.show(template);
  }

  public deleteSchedule(): void {
    this.modalRef.hide();
    this.maintenanceScheduleService.deleteSchedule(this.getSchedule().id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.notificationService.successMsg('Schedule deleted successfully');
      this.maintenanceScheduleService.removeSchedule(this.getSchedule());
      this.scheduleDeleted.emit();
      if (!this.isSummary) {
        this.maintenanceScheduleService.schedulesUpdated$.next(true);
        this.navigationService.back();
      }
    });
  }

  public isEditMode(): boolean {
    return this.editMode || (this.maintenanceScheduleService.isNewScheduleInProcess && this.index === 0);
  }

  public onAddNote(note: Note): void {
    this.maintenanceScheduleService.addNote(this.getSchedule().id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.getSchedule().notes = response.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public onSaveNote(note: Note): void {
    this.maintenanceScheduleService.saveNote(this.getSchedule().id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.getSchedule().notes = response.notes;
      this.notificationService.successMsg('Note saved successfully');
    });
  }

  public onRemoveNote(note: Note): void {
    this.maintenanceScheduleService.removeNote(this.getSchedule().id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.getSchedule().notes = response.notes;
      this.notificationService.successMsg('Note removed successfully');
    });
  }

  private isMaintenanceProcedureSet(): boolean {
    return !!this.getSchedule().maintenanceProcedureRef.id;
  }

  private isRecurrenceMonthlyOrEveryYear(schedule: Schedule): boolean {
    return schedule.recurrence.recurrenceType === RecurrenceType.MONTHLY
      || (schedule.recurrence.recurrenceType === RecurrenceType.ANNUALLY && schedule.recurrence.recurEvery === 1);
  }

  public openNextScheduledWorkOrder(): void {
    const nextScheduledWorkOrderDate = this.getNextScheduledWorkOrderDate();
    if (nextScheduledWorkOrderDate == null) {
      this.notificationService.warningMsg('This Schedule currently has no scheduled Work Orders');
    } else if (!this.utilService.dateIsLessThanNNDaysFromToday(nextScheduledWorkOrderDate, this.workOrderFutureDaysThreshold)) {
      this.notificationService.warningMsg('This Schedule does not have any Work Orders scheduled within ' + this.workOrderFutureDaysThreshold + ' days');
    } else {
      this.maintenanceScheduleService.openNextScheduledWorkOrder(this.getSchedule().id).subscribe(workOrder => {
        this.refreshCurrentSchedule();
        this.notificationService.successMsg(`Work Order ${workOrder.workOrderNumber} opened`);
        this.nextScheduleOpened.emit();
      }, error => {
        if (error.error.indexOf('already been opened') > 0) {
          this.notificationService.infoMsg('The next scheduled work order has already been opened');
        } else {
          this.notificationService.errorMsg('An unexpected error occurred');
        }
      });
    }
  }

  private getNextScheduledWorkOrderDate(): Date {
    let minDate = null;
    if (!this.utilService.isArrayNullOrEmpty(this.workOrderSummaries)) {
      const today = new Date();
      this.utilService.setTimeToZero(today);
      for (const woSummary of this.workOrderSummaries) {
        const actualEstimatedStartDate: Date = new Date(woSummary.estimatedStartDate);
        if (actualEstimatedStartDate.getTime() >= today.getTime()) {
          if (minDate == null || actualEstimatedStartDate < minDate.getTime()) {
            minDate = actualEstimatedStartDate;
          }
        }
      }
    }
    return minDate;
  }

  private overrideSchedulesExist(): boolean {
    let retVal = false;
    if (this.overrideSchedules && this.overrideSchedules.length) {
      retVal = true;
    }
    return retVal;
  }

  private startDateOrEndDateChanged(): boolean {
    let retVal = false;
    const schedule = this.getSchedule();
    const oldSchedule = this.maintenanceScheduleService.scheduleCopy;

    if (oldSchedule) {
      if ((schedule.endDate && !oldSchedule.endDate)) {
        retVal = true;
      } else if ((!schedule.endDate && oldSchedule.endDate)) {
        retVal = true;
      } else if (!this.utilService.areDatesEqual(schedule.startDate, oldSchedule.startDate)) {
        retVal = true;
      } else if (!this.utilService.areDatesEqual(schedule.endDate, oldSchedule.endDate)) {
        retVal = true;
      }
    }
    return retVal;
  }

  private areScheduleOverridesNeeded(): boolean {
    let retVal: boolean;
    if (!this.overrideSchedulesExist()) {
      retVal = false;
    } else {
      const schedule = this.getSchedule();
      if (this.maintenanceScheduleService.isNewScheduleInProcess) {
        for (const overrideSchedule of this.overrideSchedules) {
          if (!this.utilService.areDatesEqual(overrideSchedule.startDate, schedule.startDate)) {
            this.originalNewStartDate = overrideSchedule.startDate;
            retVal = true;
            break;
          }
        }
      } else {
        const oldSchedule = this.maintenanceScheduleService.scheduleCopy;
        if (oldSchedule) { // Should always be true
          if (!this.utilService.areDatesEqual(oldSchedule.startDate, schedule.startDate)) {
            retVal = true;
          } else if (oldSchedule.maintenanceProcedureRef.id !== schedule.maintenanceProcedureRef.id) {
            for (const overrideSchedule of this.overrideSchedules) {
              if (!this.utilService.areDatesEqual(overrideSchedule.startDate, schedule.startDate)) {
                retVal = true;
                break;
              }
            }
          }
        }
      }
    }
    return retVal;
  }

  private fetchOverrideSchedules(): void {
    this.overrideSchedules = new Array<Schedule>();
    if (this.isRecurrenceMonthlyOrEveryYear(this.getSchedule())
      && this.getSchedule().assetRefs && this.getSchedule().assetRefs.length > 0) {
      this.maintenanceScheduleService.getYearlyAndMonthlySchedulesByAssetAndSkill(this.getSchedule()).pipe(
        takeUntil(this.destroy$)
      ).subscribe((response) => {
        this.overrideSchedules = response;
      });
    }
  }

  private resetOverrideVariables(): void {
    this.overrideSchedules = new Array<Schedule>();
    this.acceptStartDateOverride = false;
    this.overrideStartDateMessage = null;
    this.originalNewStartDate = null;
  }

  private getFutureDaysThreshold() {
    this.maintenanceScheduleService.getOpenWorkOrderFutureDaysThresholdConfig().pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.workOrderFutureDaysThreshold = response;
    });
  }

  private navigateToProcedureDetailRoute(): void {
    const procedureId = this.getSchedule().maintenanceProcedureRef.id;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_MAINTENANCE_PROCEDURE_DETAIL, {id: procedureId});
  }

  private navigateToScheduleDetailRoute(): void {
    const scheduleId = this.getSchedule().id;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_DETAIL, {id: scheduleId});
  }

  public loadMaintenanceProcedures(): void {
    const assetRefs = this.getSchedule().assetRefs;
    if (assetRefs && assetRefs.length) {
      const nomenclatureId = assetRefs[0].nomenclatureRef.id;
      this.maintenanceScheduleService.getProcedureRefsWithSameNomenclature(nomenclatureId).subscribe(refs => {
        this.maintenanceProcedureRefOptions = refs;
      });
    }
  }

  private loadBusinessContacts(): void {
    const maintenanceProcedureRef = this.getSchedule().maintenanceProcedureRef;
    if (maintenanceProcedureRef && maintenanceProcedureRef.skillRef && maintenanceProcedureRef.skillRef.id) {
      this.isLoadingBusinessContactOptions = true;
      this.maintenanceScheduleApiService.getMaintenanceBusinessContactsBySkill(maintenanceProcedureRef.skillRef.id).pipe(
        tap(() => {
          this.isLoadingBusinessContactOptions = false;
        }),
        takeUntil(this.destroy$)
      ).subscribe((businessContacts: BusinessContact[]) => {
        this.businessContactOptions = this.utilService.sortByName(businessContacts, 'name');
        this.loadPersonnelOptions();
      });
    } else {
      this.clearBusinessContacts();
      this.clearPersonnel();
    }
  }

  private loadPersonnelOptions(): void {
    this.personnelOptions = [];
    let businessContactId: string;

    if (this.getSchedule().scheduleBusinessContact && this.getSchedule().scheduleBusinessContact.businessContactRef) {
      businessContactId = this.getSchedule().scheduleBusinessContact.businessContactRef.id;
    }

    if (businessContactId && this.businessContactOptions && this.businessContactOptions.length > 0) {
      const businessContact = this.businessContactOptions.find(businessContact => businessContact.id === businessContactId);

      if (businessContact) {
        const skillRef = this.getSchedule().maintenanceProcedureRef.skillRef;
        const serviceForSkill = this.getServiceForSkill(businessContact, skillRef);
        this.buildPersonnelOptions(businessContact.services);
        this.personnelOptions.push(...this.getContactPersonnel(businessContact))
      }
    }
  }

  private clearBusinessContacts(): void {
    this.businessContactOptions = [];
    this.getSchedule().scheduleBusinessContact = new ScheduleBusinessContact();
  }

  private clearPersonnel(): void {
    this.personnelOptions = [];
    this.getSchedule().scheduleBusinessContact.personnel = new Personnel();
  }

  public onBusinessContactChange(businessContact: BusinessContact): void {
    this.clearPersonnel();
    if (!this.utilService.isNullOrEmpty(businessContact) && !this.utilService.isStringNullOrEmpty(businessContact.id)) {
      this.maintenanceScheduleApiService.getBusinessContactRef(businessContact.id).subscribe(businessContactRef => {
        const skillRef = this.getSchedule().maintenanceProcedureRef.skillRef;
        const serviceForSkill = this.getServiceForSkill(businessContact, skillRef);
        const primaryContact = BusinessContactsService.getPrimaryContact(businessContact);
        this.getSchedule().scheduleBusinessContact = new ScheduleBusinessContact({
          businessContactRef: businessContactRef,
          contactName: `${primaryContact.firstName} ${primaryContact.lastName}`,
          services: serviceForSkill
        });
        this.buildPersonnelOptions(businessContact.services);
        this.personnelOptions.push(...this.getContactPersonnel(businessContact));
      });
    } else {
      this.getSchedule().scheduleBusinessContact = new ScheduleBusinessContact();
    }
  }

  private getContactPersonnel(businessContact: BusinessContact): Personnel[] {
    return businessContact.contacts.filter(r => !r.isDeleted).map(contact => {
      const newPersonnel = new Personnel();
      newPersonnel.contact = contact;
      newPersonnel.address = businessContact.address;
      return {
        ...newPersonnel,
        text: `${contact.firstName} ${contact.lastName}`
      };
    })
  }
  private getServiceForSkill(businessContact: BusinessContact, skillRef: SkillRef) {
    return businessContact.services.find(contact => contact.skillRef.id === skillRef.id);
  }

  private buildPersonnelOptions(services: Service[]): void {
    if (!this.utilService.isNullOrEmpty(services)) {
      services.forEach(service => {
        const unsortedPersonnelOptions = service.personnel.filter(personnel => personnel.contact && !personnel.contact.isDeleted)
          .map(personnel => this.getPersonnelWrapper(personnel));
        this.personnelOptions.push(...unsortedPersonnelOptions);
      })
      this.personnelOptions = this.utilService.sortByName(this.personnelOptions, 'text');
    } else {
      this.personnelOptions = [];
    }
  }

  private getPersonnelWrapper(personnel: Personnel): PersonnelWrapper {
    let text = `${personnel.contact.firstName} ${personnel.contact.lastName}`;
    if (personnel.laborRate) {
      text += ` - ${this.currencyPipe.transform(personnel.laborRate)}`;
    }
    return {
      ...personnel,
      text
    } as PersonnelWrapper;
  }

  private wrapSelectedPersonnel() {
    const personnel = this.getSchedule().scheduleBusinessContact.personnel;
    if (personnel) {
      this.getSchedule().scheduleBusinessContact.personnel = this.getPersonnelWrapper(personnel);
    }
  }

  public onSiteSelected(site: Site): void {
    this.selectedSite = site;

    if (!this.utilService.isNullOrEmpty(this.selectedSite)) {
      if (this.selectedSiteName === null || this.selectedSiteName !== this.selectedSite.name) {
        this.selectedSiteName = this.selectedSite.rpsuid + ' - ' + this.selectedSite.name;
        this.selectedFacility = null;
        this.selectedFacilityName = null;
        this.loadFacilityOptions(site.rpsuid);
      }
    } else {
      this.clearSiteAndFacilitySelections();
      this.loadFacilityOptions(null);
    }
  }

  private clearSiteAndFacilitySelections(): void {
    this.selectedSite = null;
    this.selectedSiteName = null;
    this.selectedFacility = null;
    this.selectedFacilityName = null;
  }

  public onFacilitySelected($event: any): void {
    if ($event && $event.name && $event.facilityNumber) {
      this.selectedFacility = new Facility($event);
      this.selectedFacilityName = `${this.selectedFacility.facilityNumber} - ${this.selectedFacility.name}`;
      this.selectedRooms = [];
    }
  }

  private populateSitesAndFacilities(): void {
    const facilityRef = this.maintenanceScheduleService.schedules[this.index].facilityRef;
    if (facilityRef && facilityRef.id) {
      this.maintenanceScheduleApiService.getFacilityById(facilityRef.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(facility => {
        if (facility) {
          this.selectedFacility = facility;
          this.selectedFacilityName = `${facility.facilityNumber} - ${facility.name}`;
          this.selectedSite = facility.siteRef;
          this.selectedSiteName = `${facility.siteRef.rpsuid} - ${facility.siteRef.name}`;
        }
        this.loadFacilityOptions(this.selectedSite.rpsuid);
      });
    } else {
      this.selectedSiteName = null;
      this.selectedFacilityName = null;
    }
  }

  private populateWorkOrderSummaries(): void {
    this.workOrderSummaries = [];
    this.maintenanceScheduleService.getWorkOrderSummariesBySchedule(this.getSchedule().id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(woSummaries => {
      if (woSummaries && !this.utilService.isArrayNullOrEmpty(woSummaries)) {
        this.workOrderSummaries = woSummaries;
        this.getSchedule().firstWorkOrderDate = this.workOrderSummaries[0].estimatedStartDate;
        if (this.workOrderScheduleCalendar) {
          this.workOrderScheduleCalendar.updateFirstDate(this.getSchedule().firstWorkOrderDate);
        }
        this.workOrderDateLoaded.emit(this.getSchedule().firstWorkOrderDate);
      }
    });
  }

  private loadSiteOptions(): void {
    this.isLoadingSites = true;
    this.siteOptions = [];
    this.maintenanceScheduleApiService.getAllSites().pipe(
      takeUntil(this.destroy$)
    ).subscribe(sites => {
      if (!this.utilService.isArrayNullOrEmpty(sites)) {
        this.siteOptions = this.utilService
          .sortResults(sites.filter(site => site.isRecordActive), 'name', true)
          .map(site => {
            return {
              ...site,
              displayName: site.rpsuid + ' - ' + site.name
            };
          });
      }
      this.isLoadingSites = false;
    });
  }

  private loadFacilityOptions(rpsuid: string): void {
    this.isLoadingFacilities = true;
    this.facilityOptions = [];
    this.roomOptions = [];

    if (!this.utilService.isStringNullOrEmpty(rpsuid)) {
      this.maintenanceScheduleApiService.getActiveFacilitiesBySiteUid(rpsuid).pipe(
        takeUntil(this.destroy$)
      ).subscribe(facilities => {
        this.facilityOptions = this.utilService
          .sortResults(facilities, 'name', true)
          .map(facility => {
            return {
              ...facility,
              displayName: facility.facilityNumber + ' - ' + facility.name
            };
          });
        this.isLoadingFacilities = false;
      });
    } else {
      this.isLoadingFacilities = false;
    }
  }

  private loadRoomOptions(facilityId: string): void {
    this.isLoadingRooms = true;
    this.roomOptions = [];
    this.maintenanceScheduleApiService.getRoomSummariesByFacilityId(facilityId, 'ACTIVE')
      .pipe(takeUntil(this.destroy$))
      .subscribe(rooms => {
        if (!this.utilService.isArrayNullOrEmpty(rooms)) {
          this.roomOptions
            = this.utilService.sortResults(rooms, 'roomDropdownText', true);
        }
        this.isLoadingRooms = false;
      });
  }

  private convertScheduleSpaceRefsToSelectedRooms(): void {
    if (!this.utilService.isNullOrEmpty(this.getSchedule().spaceRefs)) {
      this.selectedRooms = [];
      for (let i = 0; i < this.getSchedule().spaceRefs.length; i++) {
        const spaceRef = this.getSchedule().spaceRefs[i];
        const roomSummary = this.convertSpaceRefToRoomSummary(spaceRef);
        this.selectedRooms.push(roomSummary);
      }
    }
  }

  private convertSelectedRoomsToScheduleSpaceRefs(): void {
    this.getSchedule().spaceRefs = [];
    if (!this.utilService.isArrayNullOrEmpty(this.selectedRooms)) {
      // Use map to remove any dupes
      const roomIds = new Map();
      for (let i = 0; i < this.selectedRooms.length; i++) {
        const selectedRoom = this.selectedRooms[i];
        if (!roomIds.has(selectedRoom.id)) {
          const spaceRef = this.convertRoomSummaryToSpaceRef(selectedRoom);
          this.getSchedule().spaceRefs.push(spaceRef);
          roomIds.set(selectedRoom.id, 'Y');
        }
      }
    }
  }

  private convertSpaceRefToRoomSummary(spaceRef: SpaceRef): RoomSummary {
    const roomSummary = new RoomSummary();
    if (!this.utilService.isNullOrUndefined(spaceRef)) {
      roomSummary.id = spaceRef.id;
      roomSummary.roomNumber = spaceRef.identifier;
      roomSummary.roomName = spaceRef.localName;
      roomSummary.roomDropdownText = spaceRef.identifier + ' -- ' + spaceRef.localName;
    }
    return roomSummary;
  }

  private convertRoomSummaryToSpaceRef(roomSummary: RoomSummary): SpaceRef {
    const spaceRef = new SpaceRef();
    if (!this.utilService.isNullOrUndefined(roomSummary)) {
      spaceRef.id = roomSummary.id;
      spaceRef.identifier = roomSummary.roomNumber;
      spaceRef.localName = roomSummary.roomName;
    }
    return spaceRef;
  }

  public onOpenEquipment(assetRef: AssetRef): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_DETAILS, {id: assetRef.id});
  }

  public onOpenEquipmentGroup(assetGroupRef: AssetGroupRef): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_GROUPS_DETAIL, {id: assetGroupRef.id});
  }

  public populateFundingSources(){
    const currentSchedule = this.getSchedule();
    this.laborProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.materialProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    this.laborCommodityCodeSelectedOption = new CommodityCodeRef();
    this.materialCommodityCodeSelectedOption = new CommodityCodeRef();

    this.loadProjectCenters(currentSchedule.managedByOrganizationRef.id);
    if (currentSchedule.laborFunding) {
      if (currentSchedule.laborFunding.projectFundingNodeRef) {
        this.loadLaborExpenseCenters(currentSchedule.laborFunding.projectFundingNodeRef.id);
        this.laborProjectCenterSelectedOption.id = currentSchedule.laborFunding.projectFundingNodeRef.id;
        this.laborExpenseCenterSelectedOption.id = currentSchedule.laborFunding.expenseFundingNodeRef.id;
        this.laborCommodityCodeSelectedOption.id = currentSchedule.laborFunding.commodityCodeRef.id;
      }
    }
    if (currentSchedule.materialFunding) {
      if (currentSchedule.materialFunding.projectFundingNodeRef) {
        this.loadMaterialExpenseCenters(currentSchedule.materialFunding.projectFundingNodeRef.id);
        this.materialProjectCenterSelectedOption.id = currentSchedule.materialFunding.projectFundingNodeRef.id;
        this.materialExpenseCenterSelectedOption.id = currentSchedule.materialFunding.expenseFundingNodeRef.id;
        this.materialCommodityCodeSelectedOption.id = currentSchedule.materialFunding.commodityCodeRef.id;
      }
    }
    this.loadCommodityCodes(currentSchedule.managedByOrganizationRef.id);
  }

  public loadProjectCenters(organizationId: string) {
    this.maintenanceScheduleApiService.getProjectFundingNodeSummaries(organizationId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.projectCenterOptions = this.utilService
        .sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node,
            optionValue: this.stringArrayConcatPipe.transform([node.name, node.description], ' - ')
          };
        });
    });
  }

  private loadLaborExpenseCenters(expenseId: string)  {
    this.maintenanceScheduleApiService.getExpenseFundingNodeSummaries(expenseId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.laborExpenseCenterOptions = this.utilService.sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node,
            optionValue: node.name + ' - ' + node.description
          };
        });
       });
  }

  private loadMaterialExpenseCenters(expenseId: string)  {
    this.maintenanceScheduleApiService.getExpenseFundingNodeSummaries(expenseId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(fundingNodes => {
      this.materialExpenseCenterOptions = this.utilService.sortByName(fundingNodes, 'name')
        .map(node => {
          return {
            ...node,
            optionValue: node.name + ' - ' + node.description
          };
        });
      });
  }

  public loadCommodityCodes(organizationId: string) {
    this.maintenanceScheduleApiService.getCommodityCodeRefs(organizationId)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(result => {
      this.commodityCodeOptions = this.utilService
        .sortByName(result, 'code')
        .map(code => {
          return {
            ...code,
            optionValue: code.code + ' - ' + code.name
          };
        });
    });
  }

  public laborProjectCenterValueChanged(projectCenter: RealPropertyFundingNodeSummary) {
    if (projectCenter) {
      this.loadLaborExpenseCenters(projectCenter.id);
      this.laborProjectCenterSelectedOption.id = projectCenter.id;
      this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    } else {
      this.laborProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.laborCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  public laborExpenseCenterValueChanged(expenseCenter: FundingNodeRef) {
    if (expenseCenter){
      this.laborExpenseCenterSelectedOption.id = expenseCenter.id;
    } else {
      this.laborExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    }
  }

  public laborCommodityCodeValueChanged(commodityCode: CommodityCodeRef){
    if (commodityCode) {
      this.laborCommodityCodeSelectedOption = new CommodityCodeRef(commodityCode);
    }
  }

  public materialProjectCenterValueChanged(projectCenter: RealPropertyFundingNodeSummary) {
    if (projectCenter) {
      this.loadMaterialExpenseCenters(projectCenter.id);
      this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.materialProjectCenterSelectedOption.id = projectCenter.id;
    } else {
      this.materialProjectCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
      this.materialCommodityCodeSelectedOption = new CommodityCodeRef();
    }
  }

  public materialExpenseCenterValueChanged(expenseCenter: FundingNodeRef) {
    if (expenseCenter) {
      this.materialExpenseCenterSelectedOption.id = expenseCenter.id;
    } else {
      this.materialExpenseCenterSelectedOption = new RealPropertyFundingNodeSummary();
    }
  }

  public materialCommodityCodeValueChanged(commodityCode: CommodityCodeRef){
    if (commodityCode) {
      this.materialCommodityCodeSelectedOption = new CommodityCodeRef(commodityCode);
    }
  }
}
