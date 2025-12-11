import {Component, Input} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-join-packaging-list-picker',
  templateUrl: './join-packaging-list-picker.component.html'
})
export class JoinPackagingListPickerComponent {

  @Input()
  public ppDestinationModel: any;
  @Input()
  public ppSourceModelList: Array<any>;

  constructor(private utilService: UtilService) {
  }

  public onAssignPackaging(sourcePackagingRecord: any): void {
    this.ppDestinationModel.packaging = this.utilService.deepCopy(sourcePackagingRecord);
  }

}
