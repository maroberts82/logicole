import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-delta-update-string',
  templateUrl: './delta-update-string.component.html'
})
export class DeltaUpdateStringComponent {

  @Input()
  public dusId: string;
  @Input()
  public dusDeltaRecord: any;
  @Input()
  public dusStagingRecord: any;
  @Input()
  public dusSelectedRecord: any;
  @Input()
  public dusAllowEdit: boolean;
  @Input()
  public dusLabel: string;
  @Input()
  public dusPropertyName: string;

  constructor() {
  }

  public isReadonly(): boolean {
    let isReadonly = true;
    if ((this.dusAllowEdit !== null) && (this.dusAllowEdit !== undefined)) {
      isReadonly = !this.dusAllowEdit;
    }
    return isReadonly;
  }

}
