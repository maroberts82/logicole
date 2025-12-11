import {Component, OnDestroy, OnInit} from '@angular/core';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {Transition} from '@uirouter/core';
import {LoggerService} from '@lc-logger-service';
import {catchError, takeUntil} from 'rxjs/operators';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {Observable, of, Subject} from 'rxjs';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-details',
  templateUrl: './medical-equipment-work-order-details.component.html'
})
export class MedicalEquipmentWorkOrderDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public selectedWorkOrderIds: string[];
  public workOrder: WorkOrder;
  public isChildInEdit: boolean = false;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private transition: Transition,
              public workOrderService: MedicalEquipmentWorkOrderService) {
  }

  public ngOnInit(): void {
    if (this.transition.params()) {
      let idParam = this.transition.params().id;
      if (idParam === 'multi') {
        this.selectedWorkOrderIds = this.workOrderService.pagedWorkOrderIds;
        idParam = this.selectedWorkOrderIds[0];
      }
      this.loadWorkOrder(idParam);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadWorkOrder(id: string): void {
    this.workOrderService.findById(id).pipe(
      takeUntil(this.destroy$),
      catchError(error => this.processLoadError(error))
    ).subscribe(workOrder => this.workOrder = workOrder);
  }

  public loadPagedWorkOrder(page: number) {
    const id = this.getPagedWorkOrderId(page);
    this.loadWorkOrder(id);
  }

  private getPagedWorkOrderId(pageNumber: number): string {
    const index = pageNumber - 1;
    if (index < this.selectedWorkOrderIds.length) {
      return this.selectedWorkOrderIds[index];
    } else {
      this.logger.error('Invalid work order id index');
      return null;
    }
  }

  private processLoadError(error: any): Observable<any> {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_SEARCH);
    return of(null);
  }

  public onBack(): void {
    this.navigationService.back();
  }
}
