import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-static-label-value',
  templateUrl: './join-static-label-value.component.html'
})
export class JoinStaticLabelValueComponent {

  @Input()
  public slvLabel: string;
  @Input()
  public slvDestinationModel: any;
  @Input()
  public slvSourceModelList: Array<any>;
  @Input()
  public slvPropertyName: string;

  constructor() {
  }

  public getPropertyText(record): string {
    return record[this.slvPropertyName];
  }

}
