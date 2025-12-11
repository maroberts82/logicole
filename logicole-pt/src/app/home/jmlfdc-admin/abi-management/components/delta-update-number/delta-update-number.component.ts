import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-delta-update-number',
  templateUrl: './delta-update-number.component.html'
})
export class DeltaUpdateNumberComponent {

  @Input()
  public dunDeltaRecord: any;
  @Input()
  public dunStagingRecord: any;
  @Input()
  public dunSelectedRecord: any;
  @Input()
  public dunLabel: string;
  @Input()
  public dunPropertyName: string;

  constructor() {
  }

}
