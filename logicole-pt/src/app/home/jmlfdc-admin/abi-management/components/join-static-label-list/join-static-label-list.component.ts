import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-static-label-list',
  templateUrl: './join-static-label-list.component.html'
})
export class JoinStaticLabelListComponent {

  @Input()
  public sllLabel: string;
  @Input()
  public sllDestinationModel: any;
  @Input()
  public sllSourceModelList: Array<any>;
  @Input()
  public sllPropertyName: string;
  @Input()
  public printFunction: Function;

  constructor() {
  }

  public printUsingCallback(row: any): string {
    if (this.printFunction) {
      return this.printFunction(row);
    } else {
      return '';
    }
  }

}
