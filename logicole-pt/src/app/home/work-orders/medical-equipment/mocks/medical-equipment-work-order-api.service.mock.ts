import {Injectable} from '@angular/core';
import {WorkflowApiService} from '../../../../common-components/lc-workflow/models/workflow-api.service';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {Observable, of} from 'rxjs';
import {WorkflowStepSummary} from '../../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowAction} from '../../../../common-components/lc-workflow/models/workflow-action.model';
import {SearchResult} from '../../../../models/search-result.model';
import {SearchInput} from '../../../../models/search-input.model';
import {OrganizationRef} from '@lc-app-models';
import {AssetRef} from '../../../asset/asset-management/models/asset-ref.model';
import {MedicalEquipmentLocation} from '../../../asset/medical-equipment/models/medical-equipment-location.model';
import {MedicalEquipmentGeneralInformation} from '../../../asset/medical-equipment/models/medical-equipment-general-information.model';
import {WorkflowState} from '../../../../common-components/lc-workflow/models/workflow-state.model';
import {MedicalEquipmentWrapper} from '../models/medical-equipment-wrapper.model';
import {PriorityGroupRef} from '../../models/priority-group-ref.model';
import {WorkOrderTypeRef} from '../../models/work-order-type-ref.model';
import {ClassificationTypeRef} from '../../models/classification-type-ref.model';
import {WorkOrder} from '../../models/work-order.model';
import {CustodianRef} from '../../../asset/custodian/models/custodian-ref.model';
import {Asset} from '../../../asset/asset-management/models/asset.model';
import {TechnicianRef} from '@lc-maintenance-technician-models';

@Injectable({
  providedIn: 'root'
})
export class MedicalEquipmentWorkOrderApiServiceMock implements WorkflowApiService {

  public static mockWorkOrders: WorkOrder[] = [
    new WorkOrder({
      id: 1,
      workOrderTypeRef: new WorkOrderTypeRef(),
      classificationTypeRef: new ClassificationTypeRef(),
      priorityGroupRef: new PriorityGroupRef(),
      medicalEquipmentWrapper: {
        customerRef: new OrganizationRef(),
        assetRef: new AssetRef(),
        location: new MedicalEquipmentLocation(),
        generalInformation: new MedicalEquipmentGeneralInformation(),
        custodianRef: new CustodianRef(),
        subCustodianRef: new CustodianRef(),
        risk: '',
        commonModel: '',
        enterpriseProductIdentifier: '',
        isLifeSupport: false,
        veteransAffairsIdentifier: '',
        technicianRef: new TechnicianRef()
      } as MedicalEquipmentWrapper,
      workflowState: new WorkflowState()
    } as unknown as WorkOrder),
    new WorkOrder({
      id: 2,
      workOrderTypeRef: new WorkOrderTypeRef(),
      classificationTypeRef: new ClassificationTypeRef(),
      priorityGroupRef: new PriorityGroupRef(),
      medicalEquipmentWrapper: {
        customerRef: new OrganizationRef(),
        assetRef: new AssetRef(),
        location: new MedicalEquipmentLocation(),
        generalInformation: new MedicalEquipmentGeneralInformation(),
        custodianRef: new CustodianRef(),
        subCustodianRef: new CustodianRef(),
        risk: '',
        commonModel: '',
        enterpriseProductIdentifier: '',
        isLifeSupport: false,
        veteransAffairsIdentifier: '',
        technicianRef: new TechnicianRef()
      } as MedicalEquipmentWrapper,
      workflowState: new WorkflowState()
    } as unknown as WorkOrder)
  ];

  constructor() {
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return of([]);
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return of();
  }

  public getWorkOrders(searchInput: SearchInput): Observable<SearchResult<WorkOrder>> {
    const searchResult = new SearchResult({
      total: MedicalEquipmentWorkOrderApiServiceMock.mockWorkOrders.length,
      aggregations: [],
      limit: 1000,
      results: MedicalEquipmentWorkOrderApiServiceMock.mockWorkOrders
    });
    return of(searchResult);
  }

  public findById(id: string): Observable<WorkOrder> {
    return of(MedicalEquipmentWorkOrderApiServiceMock.mockWorkOrders.find(me => me.id === id));
  }

  public getMaxPostSize(): Observable<number> {
    return of(1000);
  }

  public getPriorityGroupRefs(): Observable<PriorityGroupRef[]> {
    return of([new PriorityGroupRef()]);
  }

  public getWorkLocationOptions(): Observable<string[]> {
    return of(['one']);
  }

  public saveServiceInformation(workOrder: WorkOrder): Observable<WorkOrder> {
    return of();
  }

  public getOpenWorkOrders(customerId: string, ecn: string): Observable<WorkOrder[]> {
    return of([]);
  }

  public getAssetById(assetId: string): Observable<Asset> {
    return of(new Asset());
  }

  public getUnscheduledWorkOrderTypeRefs(): Observable<WorkOrderTypeRef[]> {
    return of([new WorkOrderTypeRef()]);
  }

  public getCustomerRefs(): Observable<OrganizationRef[]> {
    return of([new OrganizationRef()]);
  }

  public getAvailableAssets(customerId: string): Observable<Asset[]> {
    return of([new Asset()]);
  }

  public getAvailableTechniciansByOrganizationId(organizationId: string): Observable<TechnicianRef[]> {
    return of([new TechnicianRef()]);
  }

  public savePersonnel(workOrder: WorkOrder): Observable<WorkOrder> {
    return of(new WorkOrder());
  }

  public createWorkOrder(workOrder: WorkOrder): Observable<WorkOrder> {
    return of(new WorkOrder());
  }
}
