import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Facility} from '../../../models/facility.model';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-facility-related-records',
  templateUrl: './facility-related-records.component.html',
  styles: []
})
export class FacilityRelatedRecordsComponent implements OnInit, OnDestroy {

  @Input() public facility: Facility;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor() {
  }

  public ngOnInit() {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
