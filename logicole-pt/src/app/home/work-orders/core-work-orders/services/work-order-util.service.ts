import {Injectable} from '@angular/core';
import {WorkOrder} from '../../models/work-order.model';

@Injectable({
  providedIn: 'root'
})
export class WorkOrderUtilService {
  public mapWorkOrderToBeWorkItem(workOrder: WorkOrder): WorkOrder {
    return Object.assign(new WorkOrder(), workOrder);
  }
}
