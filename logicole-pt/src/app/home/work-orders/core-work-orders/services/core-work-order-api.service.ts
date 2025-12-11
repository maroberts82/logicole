import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable, of} from 'rxjs';
import {WorkOrder} from '../../models/work-order.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowStepSummary} from '../../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowAction} from '../../../../common-components/lc-workflow/models/workflow-action.model';
import {map} from 'rxjs/operators';
import {ApiService} from '../../../../services/api.service';
import {WorkOrderApiService} from './work-order-api.service';
import {WorkflowApiService} from '../../../../common-components/lc-workflow/models/workflow-api.service';
import {WorkOrderUtilService} from './work-order-util.service';

@Injectable({
  providedIn: 'root'
})
export class CoreWorkOrderApiService extends ApiService implements WorkOrderApiService, WorkflowApiService {

  constructor(authenticationService: AuthenticationService,
              http: HttpClient,
              logger: LoggerService,
              loaderService: LoaderService,
              private workOrderUtilService: WorkOrderUtilService) {
    super(ApiConstants.CORE_WORK_ORDERS_API, logger, http, authenticationService, loaderService);
  }

  public getWorkOrders(searchInput: SearchInput): Observable<SearchResult<WorkOrder>> {
    return this.post('getWorkOrders', searchInput);
  }

  public findById(id: string): Observable<WorkOrder> {
    return this.get(`findById?id=${id}`, true).pipe(
      map(workOrder => this.workOrderUtilService.mapWorkOrderToBeWorkItem(workOrder))
    );
  }

  public getAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return this.get(`getAssociateWorkOrders?workOrderId=${workOrderId}`);
  }

  public getAssociateAndNonAssociateWorkOrders(workOrderId: string): Observable<WorkOrder[]> {
    return this.get(`getAssociateAndNonAssociateWorkOrders?workOrderId=${workOrderId}`);
  }

  public updateAssociateWorkOrder(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post('updateAssociateWorkOrder', workOrder);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    throw new Error('Method not implemented.');
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    throw new Error('Method not implemented.');
  }

  public updateHeader(workOrder: WorkOrder): Observable<WorkOrder> {
    throw new Error('Method not implemented.');
  }

  public isAllowedToEditWorkOrder(id: string): Observable<boolean> {
    return of(true);
  }
}
