import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-delta-update-packaging-details-table',
  templateUrl: './delta-update-packaging-details-table.component.html'
})
export class DeltaUpdatePackagingDetailsTableComponent {

  @Input()
  public dupdtPackagingRecord: any;

  @Input()
  public idPrefix: string;

  constructor() {
  }

}
