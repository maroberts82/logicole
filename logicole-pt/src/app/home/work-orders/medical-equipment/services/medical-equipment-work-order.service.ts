import {Injectable, OnDestroy} from '@angular/core';
import {MedicalEquipmentWorkOrderApiService} from './medical-equipment-work-order-api.service';
import {BehaviorSubject, Observable, of, Subject} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {WorkOrder} from '../../models/work-order.model';
import {PriorityGroupRef} from '../../models/priority-group-ref.model';
import {tap} from 'rxjs/operators';
import {WorkOrderService} from '../../core-work-orders/services/work-order.service';
import {WorkOrderTypeRef} from '../../models/work-order-type-ref.model';
import {Asset} from '../../../asset/asset-management/models/asset.model';
import {UtilService} from '../../../../services/util.service';

@Injectable({
  providedIn: 'root'
})
export class MedicalEquipmentWorkOrderService implements WorkOrderService, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public refreshWorkOrders$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public pagedWorkOrderIds: string[];
  public isComingFromDashboard: boolean;

  public unscheduledWorkOrderTypeRefs: WorkOrderTypeRef[];
  public priorityGroupRefs: PriorityGroupRef[];
  public workLocations: string[];
  public customerRefs: OrganizationRef[];

  constructor(public workOrderApiService: MedicalEquipmentWorkOrderApiService,
              public utilService: UtilService) {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getWorkOrders(searchInput: SearchInput): Observable<SearchResult<WorkOrder>> {
    return this.workOrderApiService.getWorkOrders(searchInput);
  }

  public findById(id: string): Observable<WorkOrder> {
    return this.workOrderApiService.findById(id);
  }

  public addNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return this.workOrderApiService.addNote(workOrderId, note);
  }

  public saveNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return this.workOrderApiService.saveNote(workOrderId, note);
  }

  public removeNote(workOrderId: string, note: Note): Observable<WorkOrder> {
    return this.workOrderApiService.removeNote(workOrderId, note);
  }

  public getMaxPostSize(): Observable<number> {
    return this.workOrderApiService.getMaxPostSize();
  }

  public saveAttachment(workOrderId: string, attachment: Attachment): Observable<Attachment> {
    return this.workOrderApiService.saveAttachment(workOrderId, attachment);
  }

  public removeAttachment(workOrderId: string, attachmentId: string): Observable<Attachment[]> {
    return this.workOrderApiService.removeAttachment(workOrderId, attachmentId);
  }

  public loadUnscheduledWorkOrderTypeRefs(): Observable<WorkOrderTypeRef[]> {
    return this.unscheduledWorkOrderTypeRefs ? of(this.unscheduledWorkOrderTypeRefs) :
      this.workOrderApiService.getUnscheduledWorkOrderTypeRefs()
        .pipe(tap((refs) => this.unscheduledWorkOrderTypeRefs = refs));
  }

  public loadPriorityGroupRefs(): Observable<PriorityGroupRef[]> {
    return this.priorityGroupRefs ? of(this.priorityGroupRefs) :
      this.workOrderApiService.getPriorityGroupRefs()
        .pipe(tap(refs => this.priorityGroupRefs = refs));
  }

  public loadWorkLocations(): Observable<string[]> {
    return this.workLocations ? of(this.workLocations) :
      this.workOrderApiService.getWorkLocationOptions()
        .pipe(tap(options => this.workLocations = options));
  }

  public loadCustomerRefs(): Observable<OrganizationRef[]> {
    return this.customerRefs ? of(this.customerRefs) :
      this.workOrderApiService.getCustomerRefs()
        .pipe(tap(refs => this.customerRefs = refs));
  }

  public getAvailableAssets(customerRef: OrganizationRef): Observable<Asset[]> {
    const customerId = !!customerRef ? customerRef.id : '';
    return this.workOrderApiService.getAvailableEquipment(customerId);
  }

  public saveGeneralInformation(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.workOrderApiService.saveGeneralInformation(workOrder).pipe(
      tap(() => this.refreshWorkOrders$.next(true))
    );
  }

  public savePersonnel(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.workOrderApiService.savePersonnel(workOrder).pipe(
      tap(() => this.refreshWorkOrders$.next(true))
    );
  }

  public saveServiceInformation(workOrder: WorkOrder): Observable<WorkOrder> {
    return this.workOrderApiService.saveServiceInformation(workOrder).pipe(
      tap(() => this.refreshWorkOrders$.next(true))
    );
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
    return this.workOrderApiService.isAllowedToEditWorkOrder(workOrderId);
  }
}
