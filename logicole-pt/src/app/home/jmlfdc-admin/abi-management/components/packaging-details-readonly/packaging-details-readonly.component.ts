import {Component} from '@angular/core';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';

@Component({
  selector: 'lc-packaging-details-readonly',
  templateUrl: './packaging-details-readonly.component.html'
})
export class PackagingDetailsReadonlyComponent {

  public showDetailedPackagingInfo: boolean = false;

  constructor(public abiRecordNavigationService: AbiRecordNavigationService) {
  }

}
