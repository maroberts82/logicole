import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Schedule} from '../../models/schedule.model';
import {WorkOrderRef} from '../../models/work-order-ref.model';
import {Calendar} from '../../models/calendar.model';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkOrderSummaryContextWrapperModel} from '../../models/work-order-summary-context-wrapper.model';
import {ScheduleCalendarService} from '../../services/schedule-calendar.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {WorkOrderSummary} from '../../../../work-orders/models/work-order-summary.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {WorkflowStepName} from '../../../../work-orders/constants/workflow-step-name.enum';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-work-order-schedule',
  templateUrl: './work-order-schedule.component.html'
})
export class WorkOrderScheduleComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public schedule: Schedule;
  @Input() public calendar: Calendar;
  @Input() public showHeader: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public isTable: boolean;
  @Input() public workOrderSummaries: WorkOrderSummary[];

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public readonly SCHEDULED_STEP_NAME = WorkflowStepName.SCHEDULED;
  public readonly DEFER_CONTEXT = 'Defer';
  public readonly REMOVE_DEFERRAL_CONTEXT = 'Remove Deferral';
  public readonly SECTION_INSPECTION_CONTEXT = 'Section Inspection';
  public readonly REMOVE_SECTION_INSPECTION_CONTEXT = 'Remove Section Inspection';
  public readonly GO_TO_MONTH = 'Go To Month';
  public readonly GO_TO_WEEK = 'Go To Week';

  public workOrdersToDisplay: boolean;
  public canViewWorkOrder: boolean;
  public canViewContextMenu: boolean;

  public projectedWorkOrders: WorkOrderSummaryContextWrapperModel[] = new Array<WorkOrderSummaryContextWrapperModel>();
  public deferredWorkOrders: WorkOrderSummaryContextWrapperModel[] = new Array<WorkOrderSummaryContextWrapperModel>();
  public workedWorkOrders: Array<WorkOrderRef[]> = new Array<WorkOrderRef[]>();
  public projectedCosts: Array<number> = new Array<number>();
  public deferredCosts: Array<number> = new Array<number>();


  @ViewChild(NgForm)
  public deferReasonForm: NgForm;
  public workOrderToDefer: WorkOrderSummary;
  public workOrderIsDeferred: boolean;
  public deferReason: string;

  public columns: string[];

  constructor(public maintenanceScheduleService: MaintenanceScheduleService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private scheduleCalendarService: ScheduleCalendarService,
              private utilService: UtilService,
              public permissionService: PermissionService,
              public loggerService: LoggerService) {
  }

  public ngOnInit(): void {
    this.updateCalendar();
    this.canViewWorkOrder = this.permissionService.checkElements(ElementConstants.WORK_ORDERS);
    this.canViewContextMenu = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SCHEDULE_CONTEXT_MENU_VIEW);
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes) {
      if ((changes.calendar && !changes.calendar.isFirstChange())
        || (changes.schedule && !changes.schedule.isFirstChange())
        || (changes.workOrderSummaries && !changes.workOrderSummaries.isFirstChange())) {
        this.updateCalendar();
      }

      if (changes.workOrderSummaries && !changes.workOrderSummaries.isFirstChange()) {
        if (changes.workOrderSummaries.currentValue.length > 0) {
          this.calendar.startDate = changes.workOrderSummaries.currentValue[0].estimatedStartDate;
          this.scheduleCalendarService.updateCalendar(this.calendar);
        }
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private updateCalendar(): void {
    this.columns = [];
    this.projectedWorkOrders = new Array<WorkOrderSummaryContextWrapperModel>();
    this.deferredWorkOrders = new Array<WorkOrderSummaryContextWrapperModel>();
    this.workedWorkOrders = new Array<WorkOrderRef[]>();
    this.projectedCosts = new Array<number>();
    this.deferredCosts = new Array<number>();
    this.workOrdersToDisplay = false;

    if (this.calendar.view === this.scheduleCalendarService.YEAR_VIEW) {
      this.initializeCalendarColumns(12);
    } else if (this.calendar.view === this.scheduleCalendarService.MONTH_VIEW) {
      this.initializeCalendarColumns(this.calendar.weeksToDisplay.length);
    } else {
      this.initializeCalendarColumns(7);
    }

    this.loadCalendar();
  }

  private initializeCalendarColumns(numberOfColumns: number): void {
    for (let i = 0; i < numberOfColumns; i++) {
      this.columns.push('');
      this.deferredWorkOrders = new Array<WorkOrderSummaryContextWrapperModel>();
      this.projectedWorkOrders = new Array<WorkOrderSummaryContextWrapperModel>();
      this.workedWorkOrders.push([]);
      this.deferredCosts.push(0);
      this.projectedCosts.push(0);
    }
  }

  private loadCalendar(): void {
    if (this.workOrderSummaries && this.workOrderSummaries.length > 0) {
      for (const workOrder of this.workOrderSummaries) {
        const index = this.scheduleCalendarService.isOnCalendar(this.calendar, workOrder.estimatedStartDate);
        if (index >= 0) {
          this.workOrdersToDisplay = true;
          this.placeWorkOrderOnCalendar(index, workOrder);
        }
      }
    }
  }

  private placeWorkOrderOnCalendar(index: number, workOrder: WorkOrderSummary) {
    let workOrderGroup = workOrder.isDeferred ? this.deferredWorkOrders[index] : this.projectedWorkOrders[index];

    if (!workOrderGroup) {
      workOrderGroup = new WorkOrderSummaryContextWrapperModel();
    }

    if (this.calendar.view === this.scheduleCalendarService.YEAR_VIEW && workOrderGroup.contexts.length === 0) {
      workOrderGroup.contexts.push(this.GO_TO_MONTH);
    } else if (this.calendar.view === this.scheduleCalendarService.MONTH_VIEW && workOrderGroup.contexts.length === 0) {
      workOrderGroup.contexts.push(this.GO_TO_WEEK);
    } else if (this.calendar.view === this.scheduleCalendarService.WEEK_VIEW) {
      if (workOrder.isSectionInspection) {
        workOrderGroup.contexts.push(this.REMOVE_SECTION_INSPECTION_CONTEXT);
      } else if (workOrder.isSectionInspectionAllowed) {
        workOrderGroup.contexts.push(this.SECTION_INSPECTION_CONTEXT);
      }

      if (workOrder.isDeferred) {
        workOrderGroup.contexts.push(this.REMOVE_DEFERRAL_CONTEXT);
      } else if (workOrder.workflowCurrentStepName !== WorkflowStepName.IN_PROGRESS) {
        workOrderGroup.contexts.push(this.DEFER_CONTEXT);
      }
    }

    if (workOrder.isDeferred) {
      this.deferredWorkOrders[index] = workOrderGroup;
    } else {
      this.projectedWorkOrders[index] = workOrderGroup;
      this.projectedCosts[index] += workOrder.estimatedCostSummary ? workOrder.estimatedCostSummary.total : 0;
    }

    workOrderGroup.workOrderSummaries.push(workOrder);
  }

  public onUpdateWorkOrderIsDeferred(): void {
    if (this.isDeferralValid()) {
      this.maintenanceScheduleService.updateWorkOrderIsDeferred(this.workOrderToDefer.id, this.workOrderIsDeferred, this.deferReason)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.workOrderToDefer.isDeferred = this.workOrderIsDeferred;
          this.onCancelUpdateWorkOrderIsDeferred();
          this.updateCalendar();
          this.notificationService.successMsg('Work orders saved successfully');
        });
    }
  }

  public isDeferralValid(): boolean {
    if (this.deferReasonForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.deferReasonForm));
    }

    return this.deferReasonForm.valid;
  }

  public onCancelUpdateWorkOrderIsDeferred(): void {
    this.workOrderIsDeferred = false;
    this.workOrderToDefer = null;
    this.deferReason = null;
  }

  private showReasonRequired(workOrder: WorkOrderSummary, isDeferred: boolean): void {
    this.workOrderToDefer = workOrder;
    this.workOrderIsDeferred = isDeferred;
    this.deferReason = null;
  }

  private updateIsSectionInspection(workOrder: WorkOrderSummary, isSectionInspection: boolean): void {
    this.maintenanceScheduleService.updateSectionInspectionForWorkOrders([workOrder.id], isSectionInspection)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        workOrder.isSectionInspection = isSectionInspection;
        this.updateCalendar();
        this.notificationService.successMsg('Work orders saved successfully');
      });
  }

  public onContextMenu(selectedItem: any, workOrderSummaries: WorkOrderSummary[]) {
    switch (selectedItem.contextMenuValue) {
      case this.DEFER_CONTEXT:
        this.showReasonRequired(workOrderSummaries[0], true);
        break;
      case this.REMOVE_DEFERRAL_CONTEXT:
        this.showReasonRequired(workOrderSummaries[0], false);
        break;
      case this.SECTION_INSPECTION_CONTEXT:
        this.updateIsSectionInspection(workOrderSummaries[0], true);
        break;
      case this.REMOVE_SECTION_INSPECTION_CONTEXT:
        this.updateIsSectionInspection(workOrderSummaries[0], false);
        break;
      case this.GO_TO_MONTH:
        this.scheduleCalendarService.updateCalendarToMonth(this.calendar, workOrderSummaries[0].estimatedStartDate);
        break;
      case this.GO_TO_WEEK:
        this.scheduleCalendarService.updateCalendarToWeek(this.calendar, workOrderSummaries[0].estimatedStartDate);
        break;
      default:
        console.error('unknown context menu option');
    }
  }

  public viewWorkOrder($event, workOrderSummary: WorkOrderSummary): void {
    $event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: workOrderSummary.id});
  }
}
