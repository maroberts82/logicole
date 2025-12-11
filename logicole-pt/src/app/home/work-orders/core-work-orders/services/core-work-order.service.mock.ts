import {Injectable} from '@angular/core';
import {WorkOrderService} from './work-order.service';
import {WorkOrder} from '../../models/work-order.model';
import {Observable, of} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CoreWorkOrderServiceMock implements WorkOrderService {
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
    return of(true);
  }

}
