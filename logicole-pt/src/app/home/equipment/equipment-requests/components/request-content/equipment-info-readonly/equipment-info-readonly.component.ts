import {Component, OnInit} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-equipment-info-readonly',
  templateUrl: './equipment-info-readonly.component.html'
})
export class EquipmentInfoReadonlyComponent implements OnInit {

  public showMecRef: boolean;
  public hasViewSelected1691Permission: boolean;

  constructor(private permissionService: PermissionService,
              public requestService: RequestService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.hasViewSelected1691Permission = this.permissionService.checkElements(ElementConstants.ASSET_REFERENCE_DATA_VIEW);
    if (!this.utilService.isNullOrEmpty(this.requestService.request.requestInformation.equipment.mecRef)) {
      this.showMecRef = true;
    }
  }

  public onView1691Details(event, jsn: string): void {
    event.preventDefault();
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_REQUEST_1691_DETAILS, {jsn: jsn});
  }
}
