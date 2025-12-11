import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowStepSummary} from '../../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {MedicalEquipmentWorkOrderApiServiceMock} from './medical-equipment-work-order-api.service.mock';
import {WorkOrder} from '../../models/work-order.model';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {WorkOrderTypeRef} from '../../models/work-order-type-ref.model';
import {PriorityGroupRef} from '../../models/priority-group-ref.model';
import {Asset} from '../../../asset/asset-management/models/asset.model';

@Injectable({
  providedIn: 'root'
})
export class MedicalEquipmentWorkOrderServiceMock {
  public unscheduledWorkOrderTypeRefs: WorkOrderTypeRef[] = [new WorkOrderTypeRef()];
  public priorityGroupRefs: PriorityGroupRef[] = [new PriorityGroupRef];
  public workLocations: string[] = ['one'];
  public customerRefs: OrganizationRef[] = [new OrganizationRef()];

  constructor(public workOrderApiService: MedicalEquipmentWorkOrderApiServiceMock) {
  }

  public getWorkOrders(searchInput: SearchInput): Observable<SearchResult<WorkOrder>> {
    return of();
  }

  public findById(id: string): Observable<WorkOrder> {
    return of();
  }

  public addNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return of();
  }

  public saveNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return of();
  }

  public removeNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return of();
  }

  public getMaxPostSize(): Observable<number> {
    return of();
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return of();
  }

  public saveAttachment(workOrderId: string, attachment: Attachment): Observable<Attachment> {
    return of();
  }

  public removeAttachment(workOrderId: string, attachmentId: string): Observable<Attachment[]> {
    return of();
  }

  public loadUnscheduledWorkOrderTypeRefs(): Observable<WorkOrderTypeRef[]> {
    return of();
  }

  public loadPriorityGroupRefs(): Observable<PriorityGroupRef[]> {
    return of();
  }

  public loadWorkLocations(): Observable<string[]> {
    return of();
  }

  public loadCustomerRefs(): Observable<OrganizationRef[]> {
    return of();
  }

  public getAvailableAssets(customerRef: OrganizationRef): Observable<Asset[]> {
    return of();
  }

  public saveGeneralInformation(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
  }

  public savePersonnel(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
  }

  public saveServiceInformation(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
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
    return of();
  }
}
