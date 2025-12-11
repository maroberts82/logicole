import {WorkOrder} from '../../models/work-order.model';
import {Observable} from 'rxjs';

export interface WorkOrderApiService {
  findById(id: string): Observable<WorkOrder>;

  updateHeader(workOrder: WorkOrder): Observable<WorkOrder>;

  isAllowedToEditWorkOrder(id: string): Observable<boolean>;
}
