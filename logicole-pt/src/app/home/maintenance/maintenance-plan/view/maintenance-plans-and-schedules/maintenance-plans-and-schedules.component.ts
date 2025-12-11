import {Component, OnInit} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-maintenance-plans-and-schedules',
  templateUrl: './maintenance-plans-and-schedules.component.html'
})
export class MaintenancePlansAndSchedulesComponent implements OnInit {

  constructor(private permissionService: PermissionService,
              private navigationService: StateNavigationService) { }

  public ngOnInit(): void {
    const isAllowedToViewMaintenanceSchedules = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_SCHEDULES);
    const options = {location: 'replace'};

    if (isAllowedToViewMaintenanceSchedules) {
      this.navigationService.navigateToStateWithOptions(RouteConstants.ASSET_MAINTENANCE_SCHEDULES, options);
    } else {
      this.navigationService.navigateToStateWithOptions(RouteConstants.MAINTENANCE_PLANS, options);
    }
  }

}
