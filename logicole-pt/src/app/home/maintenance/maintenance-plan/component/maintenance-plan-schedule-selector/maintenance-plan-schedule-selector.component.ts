import {Component, Input, OnInit} from '@angular/core';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-maintenance-plan-schedule-selector',
  templateUrl: './maintenance-plan-schedule-selector.component.html'
})
export class MaintenancePlanScheduleSelectorComponent implements OnInit {
  @Input()
  public activeFilter: string;
  public isDisplayed: boolean;

  public readonly MAINTENANCE_PLANS = ElementConstants.ASSET_MAINTENANCE_PLANS;
  public readonly MAINTENANCE_SCHEDULES = ElementConstants.ASSET_MAINTENANCE_SCHEDULES;

  constructor(private permissionService: PermissionService,
              private navigationService: StateNavigationService) { }

  public ngOnInit(): void {
    const isAllowedToViewMaintenanceSchedules = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_SCHEDULES);
    const isAllowedToViewMaintenancePlans = this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_PLANS);

    this.isDisplayed = isAllowedToViewMaintenanceSchedules && isAllowedToViewMaintenancePlans;
  }

  public onSelectType(selectedType: string): void {
    const options = {location: 'replace'};

    if (selectedType === this.MAINTENANCE_PLANS) {
      this.navigationService.navigateToStateWithOptions(RouteConstants.MAINTENANCE_PLANS, options);
    } else {
      this.navigationService.navigateToStateWithOptions(RouteConstants.ASSET_MAINTENANCE_SCHEDULES, options);
    }
  }
}
