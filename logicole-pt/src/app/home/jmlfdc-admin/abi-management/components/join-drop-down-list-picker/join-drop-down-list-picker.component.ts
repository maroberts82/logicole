import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-drop-down-list-picker',
  templateUrl: './join-drop-down-list-picker.component.html'
})
export class JoinDropDownListPickerComponent {

  @Input()
  public ddlId: string;
  @Input()
  public ddlLabel: string;
  @Input()
  public ddlDestinationModel: any;
  @Input()
  public ddlSourceModelList: Array<any>;
  @Input()
  public ddlPropertyName: string;
  @Input()
  public ddlValueList: Array<any>;

  constructor() {
  }

  public getPropertyText(record) {
    return record[this.ddlPropertyName];
  }
}
