import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {WorkOrder} from '../../../models/work-order.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {UnscheduledWorkRequestForm} from '../../../models/unscheduled-work-request-form.model';

@Component({
  selector: 'lc-unscheduled-work-request-form',
  templateUrl: './unscheduled-work-request-form.component.html'
})
export class UnscheduledWorkRequestFormComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrders: WorkOrder[];
  @Input()
  public isWithActions: boolean;
  @Input()
  public isWithEquipment: boolean;
  @Output()
  public loadComplete: EventEmitter<boolean> = new EventEmitter<boolean>();
  public isLoadComplete: boolean;
  public reportData: UnscheduledWorkRequestForm[];

  constructor(private workOrdersApiService: WorkOrdersApiService) {
  }

  public ngOnInit(): void {
    const workOrderIds = [];
    this.workOrders.forEach(workOrder => workOrderIds.push(workOrder.id));

    this.workOrdersApiService.generateUnscheduledWorkRequestForm(workOrderIds, this.isWithActions, this.isWithEquipment).pipe(
      takeUntil(this.destroy$)
    ).subscribe((reportData) => {
      this.reportData = reportData;
      this.loadForm();
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadForm(): void {
    this.loadComplete.emit(true);
    this.isLoadComplete = true;
  }
}
