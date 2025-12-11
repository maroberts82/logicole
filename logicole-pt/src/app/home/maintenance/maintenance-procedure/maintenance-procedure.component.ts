import {Component, OnInit} from '@angular/core';
import {PermissionService} from '../../../services/permission.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-maintenance-procedure',
  templateUrl: './maintenance-procedure.component.html'
})
export class MaintenanceProcedureComponent implements OnInit {

  constructor(private permissionService: PermissionService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    const isAllowedToViewAssetMaintProcedures = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_PROCEDURES);
    const options = {location: 'replace'};

    if (isAllowedToViewAssetMaintProcedures) {
      this.navigationService.navigateToStateWithOptions(RouteConstants.ASSET_MAINTENANCE_PROCEDURES, options);
    } else {
      this.navigationService.navigateToStateWithOptions(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES, options);
    }
  }
}
