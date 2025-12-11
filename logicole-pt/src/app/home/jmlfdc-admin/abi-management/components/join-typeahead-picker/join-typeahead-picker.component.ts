import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-typeahead-picker',
  templateUrl: './join-typeahead-picker.component.html'
})
export class JoinTypeaheadPickerComponent {

  @Input()
  public tapId: string;
  @Input()
  public tapLabel: string;
  @Input()
  public tapDestinationModel: any;
  @Input()
  public tapSourceModelList: Array<any>;
  @Input()
  public tapPropertyName: string;
  @Input()
  public typeaheadList: Array<string> = [];

  constructor() {
  }

  public getPropertyText(record) {
    return record[this.tapPropertyName];
  }

}
