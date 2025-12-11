import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {QualityEvent} from '../../models/quality-event.model';
import {WorkflowStepName} from '../../constants/workflow-step-name.enum';
import {UtilService} from '../../../../services/util.service';
import {Subject} from 'rxjs';
import {ElementConstants} from '../../../../constants';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-quality-events',
  templateUrl: './work-order-quality-events.component.html'
})
export class WorkOrderQualityEventsComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isQualityControlCollapsed: boolean;
  public isQualityAssuranceCollapsed: boolean;
  public qualityControlEvents: Array<QualityEvent> = [];
  public qualityAssuranceEvents: Array<QualityEvent> = [];

  public isAllowedToViewQualityControlEvents: boolean;
  public isAllowedToViewQualityAssuranceEvents: boolean;

  constructor(public workOrdersService: WorkOrdersService,
              private utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.loadQualityEvents();

    this.isAllowedToViewQualityControlEvents = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_QUALITY_CONTROL_EVENTS);
    this.isAllowedToViewQualityAssuranceEvents = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_QUALITY_ASSURANCE_EVENTS);

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.refreshWorkOrders$,
      this.loadQualityEvents.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.loadQualityEvents();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadQualityEvents(): void {
    this.qualityControlEvents = [];
    this.qualityAssuranceEvents = [];
    if (this.workOrder.qualityEvents && this.workOrder.qualityEvents.length > 0) {
      this.workOrder.qualityEvents.forEach(qualityEvent => {
        if (qualityEvent.stepName === WorkflowStepName.QUALITY_CONTROL) {
          this.qualityControlEvents.push(qualityEvent);
        } else if (qualityEvent.stepName === WorkflowStepName.QUALITY_ASSURANCE) {
          this.qualityAssuranceEvents.push(qualityEvent);
        }
      });
    }
  }
}
