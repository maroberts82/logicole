import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrder} from '../../../models/work-order.model';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {takeUntil} from 'rxjs/operators';
import {CustomerComplaintRecordForm} from '../../../models/customer-complaint-record-form.model';

@Component({
  selector: 'lc-customer-complaint-record-form',
  templateUrl: './customer-complaint-record-form.component.html',
  styleUrls: ['./customer-complaint-record-form.component.scss']
})
export class CustomerComplaintRecordFormComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrders: WorkOrder[];
  @Output()
  public loadComplete: EventEmitter<boolean> = new EventEmitter<boolean>();
  public isLoadComplete: boolean;
  public reportData: CustomerComplaintRecordForm[];

  constructor(private workOrdersApiService: WorkOrdersApiService) {
  }

  public ngOnInit(): void {
    const workOrderIds = [];
    this.workOrders.forEach(workOrder => workOrderIds.push(workOrder.id));

    this.workOrdersApiService.generateCustomerComplaintRecordForm(workOrderIds).pipe(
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
