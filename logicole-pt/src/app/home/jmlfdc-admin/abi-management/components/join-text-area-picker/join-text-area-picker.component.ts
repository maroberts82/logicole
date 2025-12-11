import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-text-area-picker',
  templateUrl: './join-text-area-picker.component.html'
})
export class JoinTextAreaPickerComponent {

  @Input()
  public tapId: string;
  @Input()
  public tapRows: number;
  @Input()
  public tapLabel: string;
  @Input()
  public tapDestinationModel: any;
  @Input()
  public tapSourceModelList: Array<any>;
  @Input()
  public tapPropertyName: string;

  constructor() {
  }

  public getPropertyText(record) {
    return record[this.tapPropertyName];
  }

}
