import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {EquipmentBusinessEvent} from '../../../models/equipment-models/equipment-business-event.model';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-equipment-business-event-details',
  templateUrl: './equipment-business-event-details.component.html'
})
export class EquipmentBusinessEventDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public equipmentBusinessEvent: EquipmentBusinessEvent;

  constructor() {
  }

  public ngOnInit(): void {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
