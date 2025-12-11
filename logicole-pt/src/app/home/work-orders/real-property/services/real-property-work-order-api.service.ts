import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {map} from 'rxjs/operators';
import {WorkOrderUtilService} from '../../core-work-orders/services/work-order-util.service';
import {WorkOrderApiService} from '../../core-work-orders/services/work-order-api.service';
import {WorkflowApiService} from '../../../../common-components/lc-workflow/models/workflow-api.service';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {WorkOrder} from '../../models/work-order.model';
import {WorkflowAction} from '../../../../common-components/lc-workflow/models/workflow-action.model';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowStepSummary} from '../../../../common-components/lc-workflow/models/workflow-step-summary.model';

@Injectable({
  providedIn: 'root'
})
export class RealPropertyWorkOrderApiService extends ApiService implements WorkOrderApiService, WorkflowApiService {

  constructor(authenticationService: AuthenticationService,
              http: HttpClient,
              logger: LoggerService,
              loaderService: LoaderService,
              private workOrderUtilService: WorkOrderUtilService) {
    super(ApiConstants.WORK_ORDERS_API, logger, http, authenticationService, loaderService);
  }

  public findById(id: string): Observable<WorkOrder> {
    return this.get(`findById?id=${id}`, true)
      .pipe(map(workOrder => this.workOrderUtilService.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public updateHeader(workOrder: WorkOrder): Observable<WorkOrder> {
    // TODO - Refactor to rename updateQuality to updateHeader
    return this.post(`updateQuality`, workOrder)
      .pipe(map(workOrder => this.workOrderUtilService.mapWorkOrderToBeWorkItem(workOrder)));
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return this.post(workflowAction.apiEndpointName, workflowItem);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return this.post('buildWorkflowStepSummary', workflowItem);
  }

  public isAllowedToEditWorkOrder(id: string): Observable<boolean> {
    return this.get(`isAllowedToEditWorkOrder?id=${id}`);
  }
}
