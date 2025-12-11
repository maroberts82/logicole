import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LcCustomFieldValuesComponent} from '../../../../common-components/lc-custom-field-values/lc-custom-field-values.component';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-detail-tab-content',
  templateUrl: './work-order-detail-tab-content.component.html'
})
export class WorkOrderDetailTabContentComponent implements OnInit, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public refreshNeeded: EventEmitter<void> = new EventEmitter<void>();

  @ViewChild('workOrderCustomFieldValues') public workOrderCustomFieldValues: LcCustomFieldValuesComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public detailsCollapsed: boolean;
  public requesterCollapsed: boolean;
  public isDetailsEditMode: boolean;
  public isRequesterEditMode: boolean;
  public isCustomFieldsEditMode: boolean;
  public scheduleIds: string[] = [];

  public isAllowedToEditDetailsElement: boolean;
  public isAllowedToEditRequesterElement: boolean;
  public isAllowedToEditCustomFieldsElement: boolean;

  public editCustomFieldsElement = ElementConstants.WORK_ORDERS_CUSTOM_FIELDS_EDIT;
  public hasViewSelectedSchedulesPermission: boolean;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public workOrderService: WorkOrdersService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.loadData();
    this.workOrderService.isAllowedToEditWorkOrder = false;
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public loadData(): void {
    this.workOrderService.loadPriorityGroupOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.workOrderService.loadSeverityOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.workOrderService.loadClassificationOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.workOrderService.loadWorkOrderTypeOptions().pipe(
      takeUntil(this.destroy$)
    ).subscribe();
    this.updatePermissions();
  }

  public onDetailsEdit(): void {
    this.workOrderService.startWorkOrderEdit(this.workOrder);
    this.workOrderService.setPrioritySelection();
    this.workOrderService.setSeveritySelection();
    this.workOrderService.setClassificationTypeSelection();
    this.workOrderService.setWorkOrderTypeSelection();
    this.isDetailsEditMode = true;
    this.editTriggered.emit(true);
  }

  public onUpdateWorkOrderDetails(): void {
    if (this.isValid()) {
      this.workOrderService.updateWorkOrderDetails().pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder = workOrder;
        this.isDetailsEditMode = false;
        this.notificationService.successMsg('Work Order Details saved successfully');
        this.editTriggered.emit(false);
        this.refreshNeeded.emit();
      });
    }
  }

  private isValid(): boolean {
    const isValid = true;
    if (!this.utilService.isNullOrUndefined(this.workOrderService.editWorkOrder.estimatedStartDate) &&
        !this.utilService.isNullOrUndefined(this.workOrderService.editWorkOrder.estimatedCompletionDate)){
      const estimatedStartDate = this.utilService.formatDateToCompare(new Date(this.workOrderService.editWorkOrder.estimatedStartDate));
      const estimatedCompletionDate = this.utilService.formatDateToCompare(new Date(this.workOrderService.editWorkOrder.estimatedCompletionDate));
      if (estimatedStartDate > estimatedCompletionDate) {
        this.notificationService.errorMsg('Estimated Start Date may not be after Estimated Completion Date');
        return false;
      }
    }
    return isValid;
  }

  public onCancelDetailsEdit(): void {
    this.workOrderService.cancelWorkOrderEdit();
    this.isDetailsEditMode = false;
    this.editTriggered.emit(false);
  }

  public onRequesterEdit(): void {
    this.workOrderService.setRequestDateLimits();
    this.workOrderService.startWorkOrderEdit(this.workOrder);
    this.isRequesterEditMode = true;
    this.editTriggered.emit(true);
  }

  public onUpdateWorkOrderRequester(): void {
    this.workOrderService.updateWorkOrderRequester().pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.isRequesterEditMode = false;
      this.notificationService.successMsg('Work Order Requester saved successfully');
      this.editTriggered.emit(false);
    });
  }

  public onCancelRequesterEdit(): void {
    this.isRequesterEditMode = false;
    this.workOrderService.cancelWorkOrderEdit();
    this.editTriggered.emit(false);
  }

  public onViewMaintenanceScheduleDetails(event): void {
    event.preventDefault();
    this.workOrderService.findIdsByScheduleIdentifier(this.workOrder.scheduleRef.scheduleIdentifier).pipe(
      takeUntil(this.destroy$)
    ).subscribe(result => {
      this.scheduleIds = result;
      if (this.scheduleIds.length > 0) {
        this.navigateToScheduleDetailRoute();
      }
    });
  }

  private navigateToScheduleDetailRoute(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_DETAIL, {id: this.scheduleIds});
  }

  public setCustomFieldsEditing(value: boolean) {
    if (value) {
      this.workOrderService.startWorkOrderEdit(this.workOrder);
      this.editTriggered.emit(true);
    } else {
      this.workOrderService.cancelWorkOrderEdit();
      this.editTriggered.emit(false);
    }
  }

  public getAllCustomFieldValues(): void {
    this.workOrderService.getAllCustomFieldValues(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((getAllCustomFieldValuesResults: CustomFieldValue[]) => {
        if (this.workOrderService.editWorkOrder != null) {
          this.workOrderService.editWorkOrder.customFieldValues = getAllCustomFieldValuesResults;
        }
      });
  }

  public saveCustomFieldValues(customFieldValues: CustomFieldValue[]): void {
    this.workOrderService.saveCustomFieldValues(this.workOrder.id, customFieldValues)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isCustomFieldsEditMode = false;
        this.editTriggered.emit(false);
      }))
      .subscribe((customFieldValueResults: CustomFieldValue[]) => {
        this.workOrder.customFieldValues = customFieldValueResults;
        this.notificationService.successMsg('Custom Field Values saved');
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private updatePermissions(): void {
    this.hasViewSelectedSchedulesPermission = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_SCHEDULES);
    this.isAllowedToEditDetailsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_DETAILS_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.isAllowedToEditRequesterElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_REQUESTER_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.isAllowedToEditCustomFieldsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_CUSTOM_FIELDS_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
  }

  private resetComponent(): void {
    this.isDetailsEditMode = false;
    this.isCustomFieldsEditMode = false;
  }

  public isEditTriggered($event: boolean): void {
    this.isEditDisabled = $event;
    this.editTriggered.emit(this.isEditDisabled);
  }
}
