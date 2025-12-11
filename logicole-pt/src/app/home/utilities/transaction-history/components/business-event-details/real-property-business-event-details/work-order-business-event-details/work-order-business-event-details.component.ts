import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrderBusinessEvent} from '../../../../models/real-property-models/work-order-business-event.model';
import {WorkOrdersService} from '../../../../../../work-orders/services/work-orders.service';
import {takeUntil} from 'rxjs/operators';
import {WorkOrder} from '../../../../../../work-orders/models/work-order.model';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-work-order-business-event-details',
  templateUrl: './work-order-business-event-details.component.html'
})
export class WorkOrderBusinessEventDetailsComponent implements OnInit, OnDestroy {

  @Input() public workOrderBusinessEvent: WorkOrderBusinessEvent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public workOrder: WorkOrder;

  constructor(private workOrderService: WorkOrdersService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.getWorkOrder();
  }

  public getWorkOrder() {
    if (this.workOrderBusinessEvent?.workOrderRef?.id) {
      this.workOrderService.findById(this.workOrderBusinessEvent.workOrderRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(workOrder => {
          this.workOrder = new WorkOrder(workOrder);
        });
    }
  }

  public goToWorkOrder(workOrderId: string) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {
      id: workOrderId
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
