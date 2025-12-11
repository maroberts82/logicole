import {Injectable} from '@angular/core';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {Observable, of} from 'rxjs';
import {WorkflowStepSummary} from '../../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowAction} from '../../../../common-components/lc-workflow/models/workflow-action.model';
import {SearchResult} from '../../../../models/search-result.model';
import {SearchInput} from '../../../../models/search-input.model';
import {WorkOrder} from '../../models/work-order.model';
import {WorkOrderApiService} from './work-order-api.service';

@Injectable({
  providedIn: 'root'
})
export class CoreWorkOrderApiServiceMock implements WorkOrderApiService {

  public getWorkOrders(searchInput: SearchInput): Observable<SearchResult<WorkOrder>> {
    return of();
  }

  public findById(id: string): Observable<WorkOrder> {
    return of();
  }

  public getAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return of();
  }

  public getAssociateAndNonAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return of();
  }

  public updateAssociateWorkOrder(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return of();
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return of();
  }

  public isAllowedToEditWorkOrder(id: string): Observable<boolean> {
    return of();
  }

  public updateHeader(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
  }
}
