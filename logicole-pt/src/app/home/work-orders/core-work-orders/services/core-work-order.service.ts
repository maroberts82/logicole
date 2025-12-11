import {WorkOrder} from '../../models/work-order.model';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {WorkOrderService} from './work-order.service';
import {CoreWorkOrderApiService} from './core-work-order-api.service';

@Injectable({
  providedIn: 'root'
})
export class CoreWorkOrderService implements WorkOrderService {
  public pagedWorkOrderIds: string[];
  public currentPage: number;

  constructor(private workOrderApiService: CoreWorkOrderApiService) {
  }

  public isQualityControlReadOnly(workOrder: WorkOrder): boolean {
    return true;
  }

  public isQualityAssuranceReadOnly(workOrder: WorkOrder): boolean {
    return true;
  }

  public isHeaderReadOnly(workOrder: WorkOrder): boolean {
    return true;
  }

  public checkIfAllowedToEditWorkOrder(workOrderId: string): Observable<boolean> {
    return this.workOrderApiService.isAllowedToEditWorkOrder(workOrderId);
  }
}
