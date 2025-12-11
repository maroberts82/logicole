import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-object-picker',
  templateUrl: './join-object-picker.component.html'
})
export class JoinObjectPickerComponent {

  @Input()
  public opId: string;
  @Input()
  public opLabel: string;
  @Input()
  public opDestinationModel: any;
  @Input()
  public opSourceModelList: Array<any>;
  @Input()
  public opDestinationReadonly: boolean;
  @Input()
  public opLabelPropertyObjectArray: Array<any>;

  constructor() {
  }

  public assignProperties(record: any): void {
    for (let i = 0; i < this.opLabelPropertyObjectArray.length; i++) {
      const propertyName = this.opLabelPropertyObjectArray[i].property;
      this.opDestinationModel[propertyName] = record[propertyName];
    }
  }

}
