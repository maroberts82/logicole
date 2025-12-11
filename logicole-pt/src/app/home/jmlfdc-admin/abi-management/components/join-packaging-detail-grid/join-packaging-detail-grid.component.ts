import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-join-packaging-detail-grid',
  templateUrl: './join-packaging-detail-grid.component.html'
})
export class JoinPackagingDetailGridComponent {

  @Input()
  public pgId: string;
  @Input()
  public pgTitle: string;
  @Input()
  public pgModel: Array<any>;
  public showDetailsPane: boolean = false;
  public detailObject: any = false;
  public selectedElement: number = -1;

  constructor() {
  }

  public onShowDetailsClick(index: number) {
    this.selectedElement = index;
    this.detailObject = this.pgModel[index];
    this.showDetailsPane = true;
  }

  public onCloseDetailsClick() {
    this.showDetailsPane = false;
    this.detailObject = null;
    this.selectedElement = -1;
  }

}
