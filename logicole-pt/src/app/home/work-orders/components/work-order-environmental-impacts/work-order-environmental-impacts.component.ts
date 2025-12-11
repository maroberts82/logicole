import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrdersService} from '../../services/work-orders.service';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {EnvironmentalImpactSummary} from '../../models/environmental-impact-summary.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-environmental-impacts',
  templateUrl: './work-order-environmental-impacts.component.html'
})
export class WorkOrderEnvironmentalImpactsComponent implements OnInit, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public environmentalImpactSummaryCollapsed: boolean;
  public isEnvironmentalImpactEditMode: boolean;
  public environmentalImpactOptions: string[] = [];
  private environmentalImpactSummaryCopy: EnvironmentalImpactSummary;
  public loadingEnvironmentalImpactOptions: boolean = false;
  public hasEnvImpactPermission: boolean = false;

  @ViewChild('workOrderEnvironmentalImpactsEditForm')
  public workOrderEnvironmentalImpactsEditForm: NgForm;

  public isDataLoaded: boolean = false;

  constructor(
    private notificationService: NotificationService,
    private permissionService: PermissionService,
    private utilService: UtilService,
    public workOrderService: WorkOrdersService
  ) {
  }

  public ngOnInit(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.updatePermissions();
  }

  public onUpdateEnvironmentalImpacts(): void {
    if (this.workOrderEnvironmentalImpactsEditForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.workOrderEnvironmentalImpactsEditForm));
    } else {
      this.workOrderService.updateEnvironmentalImpacts().pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder = workOrder;
        this.isEnvironmentalImpactEditMode = false;
        this.notificationService.successMsg('Work Order Environmental Impacts saved successfully');
        this.editTriggered.emit(false);
      });
    }
  }

  public onEnvironmentalImpactsEdit(): void {
    this.workOrderService.startWorkOrderEdit(this.workOrder);
    this.isEnvironmentalImpactEditMode = true;
    this.environmentalImpactSummaryCopy =
      new EnvironmentalImpactSummary(this.workOrder.environmentalImpactSummary);
    this.editTriggered.emit(true);
  }

  public onCancelEnvironmentalImpactsEdit(): void {
    this.workOrder.environmentalImpactSummary = this.environmentalImpactSummaryCopy;
    this.environmentalImpactSummaryCopy = null;
    this.isEnvironmentalImpactEditMode = false;
    this.workOrderService.cancelWorkOrderEdit();
    this.editTriggered.emit(false);
  }

  private loadEnvironmentalImpactOptions() {
    this.loadingEnvironmentalImpactOptions = true;
    const enviroImpactOptsSubscription = this.workOrderService.getEnvironmentalImpactOptions()
      .pipe(takeUntil(this.destroy$))
      .subscribe((options: string[]) => {
        this.environmentalImpactOptions = options;
      });
    enviroImpactOptsSubscription.add(() => this.loadingEnvironmentalImpactOptions = false);
  }

  private updatePermissions(): void {
    this.hasEnvImpactPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ENV_IMPACT_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;

    if (this.hasEnvImpactPermission) {
      this.loadEnvironmentalImpactOptions();
    }
  }
}
