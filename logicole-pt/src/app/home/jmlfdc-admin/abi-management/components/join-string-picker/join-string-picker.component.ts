import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-string-picker',
  templateUrl: './join-string-picker.component.html'
})
export class JoinStringPickerComponent {

  @Input()
  public spId: string;
  @Input()
  public spLabel: string;
  @Input()
  public spDestinationModel: any;
  @Input()
  public spSourceModelList: Array<any>;
  @Input()
  public spPropertyName: string;

  constructor() {
  }

  public getPropertyText(record) {
    return record[this.spPropertyName];
  }
}
