import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-delta-update-overridden-fields',
  templateUrl: './delta-update-overridden-fields.component.html',
  styleUrls: ['./delta-update-overridden-fields.component.scss']
})
export class DeltaUpdateOverriddenFieldsComponent {

  @Input()
  public duoFieldList: Array<any>;

  constructor() {
  }

  public getValue(value: any): string {
    return JSON.stringify(value, null, 3);
  }

}
