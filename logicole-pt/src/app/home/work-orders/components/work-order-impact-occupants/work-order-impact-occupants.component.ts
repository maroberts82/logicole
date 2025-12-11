import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {ImpactOccupant} from '../../models/impact-occupant.model';
import {map, switchMap, takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {OccupantRef} from '../../../real-property/space/models/occupant-ref.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-impact-occupants',
  templateUrl: './work-order-impact-occupants.component.html'
})
export class WorkOrderImpactOccupantsComponent implements OnInit, OnChanges, OnDestroy {
  @Input()
  public workOrder: WorkOrder;
  @Input() public isEditMode: boolean;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public departmentList: OccupantRef[] = [];
  public customerList: OccupantRef[] = [];
  public occupantRefsLoading: boolean = true;

  constructor(private notificationService: NotificationService,
              public workOrderService: WorkOrdersService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.prepare();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.prepare();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private prepare(): void {
    if (!this.workOrderService.currentImpact.impactOccupants) {
      this.workOrderService.currentImpact.impactOccupants = [];
    } else {
      this.workOrderService.currentImpact.impactOccupants = this.workOrderService.currentImpact.impactOccupants.map(impactOccupant => new ImpactOccupant(impactOccupant));
    }

    this.addBindLabelToSelectedImpactOccupants();
    this.loadDepartment();
    this.loadCustomer();
  }

  private loadData(): void {
    this.workOrderService.currentImpact.impactOccupants = this.mapDisplayFields(this.workOrderService.currentImpact.impactOccupants);
  }

  public trackById(index: number, impactOccupant: ImpactOccupant): string {
    return impactOccupant.id;
  }

  public onNew(): void {
    if (this.workOrderHasFacility()) {
      const newImpactOccupant: ImpactOccupant = new ImpactOccupant();
      newImpactOccupant.occupantRef = new OccupantRef();
      newImpactOccupant.isNewOccupant = true;
      this.workOrderService.currentImpact.impactOccupants.unshift(newImpactOccupant);
    } else {
      this.notificationService.errorMsg('Work Order does not have a Site and Facility assigned');
    }
  }

  public onRemove(index: number): void {
    this.workOrderService.currentImpact.impactOccupants.splice(index, 1);
  }

  public onOccupantDepartmentChanged(impactOccupant: ImpactOccupant, selectedOccupantRef: OccupantRef): void {
    impactOccupant.occupantRef.customerId = null;
    impactOccupant.occupantRef.customerName = null;
    if (!selectedOccupantRef){
      impactOccupant.customerList = [];
      impactOccupant.occupantRef.departmentName = null;
    } else {
      impactOccupant.customerList = this.customerList.filter(occupantRef => occupantRef.departmentId === selectedOccupantRef.departmentId);
    }
  }

  public onOccupantCustomerChanged(impactOccupant: ImpactOccupant, selectedOccupantRef: OccupantRef): void {
    if (!selectedOccupantRef){
      impactOccupant.occupantRef.customerId = null;
      impactOccupant.occupantRef.customerName = null;
    } else {
      impactOccupant.occupantRef = selectedOccupantRef;
    }

  }

  private loadDepartment(): void {
    if (this.workOrderHasFacility()) {
      this.workOrderService.getWorkOrderFacility(this.workOrder.facilityRef.id).pipe(
        switchMap(facility => this.workOrderService.getOccupantRefsBySite(facility.siteRef.id)),
        tap(() => this.occupantRefsLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(occupantsRefs => {
        occupantsRefs.forEach(occupant => {
          const foundDepartment = this.departmentList.find(occupantRef =>
            occupantRef.departmentId === occupant.departmentId);
          if (!foundDepartment) {
            const ref = new OccupantRef();
            ref.id = occupant.id;
            ref.departmentId = occupant.departmentId;
            ref.departmentName = occupant.departmentName;
            ref.customerId = occupant.customerId;
            ref.customerName = occupant.customerName;
            ref.siteDodaac = occupant.siteDodaac;
            ref.meprsCode = occupant.meprsCode;
            this.departmentList.push(ref);
          }
        });
        this.departmentList = this.addBindLabelToOccupantOptions(this.departmentList);
      });
    }
  }

  private loadCustomer(): void {
    if (this.workOrderHasFacility()) {
      this.workOrderService.getWorkOrderFacility(this.workOrder.facilityRef.id).pipe(
        switchMap(facility => this.workOrderService.getOccupantRefsBySite(facility.siteRef.id)),
        map(occupantRefs => this.addBindLabelToOccupantOptions(occupantRefs)),
        tap(() => this.occupantRefsLoading = false),
        takeUntil(this.destroy$)
      ).subscribe(occupantsRefs => {
        this.customerList = occupantsRefs;
        this.loadData();
      });
    }
  }

  private mapDisplayFields(impactOccupants: ImpactOccupant[]): ImpactOccupant[] {
    return impactOccupants.map(impactOccupant => {
      return {
        ...impactOccupant,
        departmentIdNameDisplay: this.utilService.isNullOrEmpty(impactOccupant.occupantRef?.departmentId) ?
          '' : impactOccupant.occupantRef.departmentId + ' - ' + impactOccupant.occupantRef?.departmentName,
        serviceIdNameDisplay: this.utilService.isNullOrEmpty(impactOccupant.occupantRef?.customerId) ?
          '' : impactOccupant.occupantRef.customerId + ' - ' + impactOccupant.occupantRef?.customerName,
        selectedCustomer: this.utilService.isNullOrEmpty(impactOccupant.occupantRef) ? null : impactOccupant.occupantRef,
        customerList: this.customerList.filter(occupantRef => occupantRef.departmentId === impactOccupant.occupantRef?.departmentId),
      };
    });
  }


  private addBindLabelToOccupantOptions(occupantRefs: OccupantRef[]): OccupantRef[] {
    return occupantRefs.map(occupantRef => {
      return {
        ...occupantRef,
        'customerIdCustomerName': `${occupantRef.customerId} - ${occupantRef.customerName}`,
        'departmentIdDepartmentName': `${occupantRef.departmentId} - ${occupantRef.departmentName}`
      };
    });
  }

  private addBindLabelToSelectedImpactOccupants(): void {
    this.workOrderService.currentImpact.impactOccupants.forEach(impactOccupant => {
      if (impactOccupant.occupantRef) {
        return impactOccupant.occupantRef['customerIdCustomerName'] = `${impactOccupant.occupantRef.customerId} - ${impactOccupant.occupantRef.customerName}`;
      }
    });
  }

  public workOrderHasFacility(): boolean {
    return this.workOrder.facilityRef && !!this.workOrder.facilityRef.id;
  }
}
