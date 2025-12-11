import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {Observable, of} from 'rxjs';
import {WorkflowStepSummary} from '../../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowAction} from '../../../../common-components/lc-workflow/models/workflow-action.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {map} from 'rxjs/operators';
import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {WorkOrder} from '../../models/work-order.model';
import {PriorityGroupRef} from '../../models/priority-group-ref.model';
import {MedicalEquipmentWorkOrderDashboardInfo} from '../../../dashboard/models/medical-equipment-work-order-dashboard-info';
import {WorkOrderApiService} from '../../core-work-orders/services/work-order-api.service';
import {ApiService} from '../../../../services/api.service';
import {WorkflowApiService} from '../../../../common-components/lc-workflow/models/workflow-api.service';
import {WorkOrderTypeRef} from '../../models/work-order-type-ref.model';
import {Asset} from '../../../asset/asset-management/models/asset.model';
import {TechnicianRef} from '@lc-maintenance-technician-models';

@Injectable({
  providedIn: 'root'
})
export class MedicalEquipmentWorkOrderApiService extends ApiService implements WorkOrderApiService, WorkflowApiService {

  constructor(authenticationService: AuthenticationService,
              http: HttpClient,
              logger: LoggerService,
              loaderService: LoaderService) {
    super(ApiConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_API, logger, http, authenticationService, loaderService);
  }

  private static mapWorkOrderToBeWorkItem(workOrder: WorkOrder): WorkOrder {
    return Object.assign(new WorkOrder(), workOrder);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return this.post('buildWorkflowStepSummary', workflowItem);
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return this.post(workflowAction.apiEndpointName, workflowItem);
  }

  public getWorkOrders(searchInput: SearchInput): Observable<SearchResult<WorkOrder>> {
    return this.post('getWorkOrders', searchInput);
  }

  public findById(id: string): Observable<WorkOrder> {
    return this.get(`findById?id=${id}`, true).pipe(
      map(workOrder => MedicalEquipmentWorkOrderApiService.mapWorkOrderToBeWorkItem(workOrder))
    );
  }

  public addNote(id: string, note: Note): Observable<WorkOrder> {
    return this.post(`addNote?id=${id}`, note).pipe(
      map(workOrder => MedicalEquipmentWorkOrderApiService.mapWorkOrderToBeWorkItem(workOrder))
    );
  }

  public saveNote(id: string, note: Note): Observable<WorkOrder> {
    return this.post(`saveNote?id=${id}`, note).pipe(
      map(workOrder => MedicalEquipmentWorkOrderApiService.mapWorkOrderToBeWorkItem(workOrder))
    );
  }

  public removeNote(id: string, note: Note): Observable<WorkOrder> {
    return this.post(`removeNote?id=${id}`, note).pipe(
      map(workOrder => MedicalEquipmentWorkOrderApiService.mapWorkOrderToBeWorkItem(workOrder))
    );
  }

  public getMaxPostSize(): Observable<number> {
    return this.get('getMaxUploadSize');
  }

  public saveAttachment(id: string, attachment: Attachment): Observable<Attachment> {
    return this.post(`saveAttachment?id=${id}`, attachment);
  }

  public removeAttachment(id: string, attachmentId: string): Observable<Attachment[]> {
    return this.get(`removeAttachment?id=${id}&fileId=${attachmentId}`);
  }

  public getUnscheduledWorkOrderTypeRefs(): Observable<WorkOrderTypeRef[]> {
    return this.get(`getUnscheduledWorkOrderTypes`).pipe(
      map(workOrderTypes => workOrderTypes.map(workOrderType => new WorkOrderTypeRef(workOrderType)))
    );
  }

  public getPriorityGroupRefs(): Observable<PriorityGroupRef[]> {
    return this.get(`getPriorityGroups`).pipe(
      map(priorityGroups => priorityGroups.map(priorityGroup => new PriorityGroupRef(priorityGroup)))
    );
  }

  public getAvailableTechniciansByOrganizationId(organizationId: string): Observable<TechnicianRef[]> {
    return this.get(`getAvailableTechniciansByOrganizationId?organizationId=${organizationId}`);
  }

  public getWorkLocationOptions(): Observable<string[]> {
    return this.get(`getWorkLocationOptions`);
  }

  public getCustomerRefs(): Observable<OrganizationRef[]> {
    return this.get(`getEquipmentCustomers`);
  }

  public saveGeneralInformation(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`saveGeneralInformation`, workOrder);
  }

  public savePersonnel(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`savePersonnel`, workOrder);
  }

  public saveServiceInformation(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`saveServiceInformation`, workOrder);
  }

  public getMedicalEquipmentWorkOrderDashboardStats(): Observable<MedicalEquipmentWorkOrderDashboardInfo> {
    return this.get('getWorkOrderDashboardStats');
  }

  public updateHeader(workOrder: WorkOrder): Observable<WorkOrder> {
    throw new Error('Method not implemented.');
  }

  public isAllowedToEditWorkOrder(id: string): Observable<boolean> {
    return this.get(`isAllowedToEditWorkOrder?id=${id}`);
  }

  public createWorkOrder(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.post(`createWorkOrder`, workOrder);
  }

  public getAvailableEquipment(customerId: string): Observable<Asset[]> {
    return this.get(`getAvailableEquipment?customerId=${customerId}`);
  }

  public getOpenWorkOrders(customerId: string, ecn: string): Observable<WorkOrder[]> {
    return this.get(`getOpenWorkOrders?customerId=${customerId}&ecn=${ecn}`);
  }

  public getAssetById(assetId: string): Observable<Asset> {
    return this.get(`getAssetById?assetId=${assetId}`);
  }
}
