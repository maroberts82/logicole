import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-date-picker',
  templateUrl: './join-date-picker.component.html'
})
export class JoinDatePickerComponent {

  @Input()
  public dpId: string;
  @Input()
  public dpLabel: string;
  @Input()
  public dpDestinationModel: any;
  @Input()
  public dpSourceModelList: Array<any>;
  @Input()
  public dpPropertyName: string;

  constructor() {
  }

  public getPropertyText(record) {
    return record[this.dpPropertyName];
  }

}
