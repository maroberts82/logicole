import {Component, OnDestroy, OnInit} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Subject} from 'rxjs';
import {switchMap, takeUntil, tap} from 'rxjs/operators';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {FloorRooms} from '../../models/floor-rooms.model';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'lc-work-order-facility-drawings',
  templateUrl: './work-order-facility-drawings.component.html'
})
export class WorkOrderFacilityDrawingsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public facilityRef: FacilityRef;
  public floorRooms: FloorRooms[];

  constructor(private navigationService: StateNavigationService,
              private transition: Transition,
              public workOrderService: WorkOrdersService) {
  }

  public ngOnInit(): void {
    this.workOrderService.findById(this.transition.params().id).pipe(
      takeUntil(this.destroy$),
      tap(workOrder => this.facilityRef = workOrder.facilityRef),
      switchMap(workOrder => this.workOrderService.getWorkOrderFacilityFloorsAndRooms(workOrder.id))
    ).subscribe(floorRooms => this.floorRooms = floorRooms);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onBack(): void {
    this.navigationService.back();
  }

}
