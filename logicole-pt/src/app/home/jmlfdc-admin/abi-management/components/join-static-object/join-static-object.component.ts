import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-static-object',
  templateUrl: './join-static-object.component.html'
})
export class JoinStaticObjectComponent {

  @Input()
  public soLabel: string;
  @Input()
  public soDestinationModel: any;
  @Input()
  public soSourceModelList: Array<any>;
  @Input()
  public soLabelPropertyObjectArray: Array<any>;

  constructor() {
  }

}
