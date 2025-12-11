import {WorkOrder} from '../../models/work-order.model';
import {Observable} from 'rxjs';

export interface WorkOrderService {
  isQualityControlReadOnly(workOrder: WorkOrder): boolean;

  isQualityAssuranceReadOnly(workOrder: WorkOrder): boolean;

  isHeaderReadOnly(workOrder: WorkOrder): boolean;

  checkIfAllowedToEditWorkOrder(workOrderId: string): Observable<boolean>;
}
