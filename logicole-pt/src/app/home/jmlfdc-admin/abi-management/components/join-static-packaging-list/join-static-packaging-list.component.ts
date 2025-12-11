import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-static-packaging-list',
  templateUrl: './join-static-packaging-list.component.html'
})
export class JoinStaticPackagingListComponent {

  @Input()
  public spDestinationModel: any;
  @Input()
  public spSourceModelList: Array<any>;

  constructor() {
  }

}
