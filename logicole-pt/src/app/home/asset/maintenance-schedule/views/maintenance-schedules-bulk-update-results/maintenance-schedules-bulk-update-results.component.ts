import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {MaintenanceScheduleBulkUpdateService} from '../../services/maintenance-schedule-bulk-update.service';

@Component({
  selector: 'lc-maintenance-schedules-bulk-update-results',
  templateUrl: './maintenance-schedules-bulk-update-results.component.html'
})
export class MaintenanceSchedulesBulkUpdateResultsComponent implements OnInit {

  public successCount: number;
  public failureCount: number;
  public isFundUpdate: boolean;

  constructor(public maintenanceScheduleBulkUpdateService: MaintenanceScheduleBulkUpdateService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    switch (this.maintenanceScheduleBulkUpdateService.fieldToUpdate) {
      case this.maintenanceScheduleBulkUpdateService.FUNDING_SOURCE_OPTION:
      case this.maintenanceScheduleBulkUpdateService.DELETE_MATERIAL_FUNDING_SOURCE_OPTION:
        this.successCount = (this.maintenanceScheduleBulkUpdateService.bulkUpdateResults?.succeedItems?.length || 0);
        this.failureCount = (this.maintenanceScheduleBulkUpdateService.bulkUpdateResults?.failedItems?.length || 0);
        this.isFundUpdate = true;
        break;
      default:
        this.successCount = (this.maintenanceScheduleBulkUpdateService.bulkResults?.successfulItems?.length || 0);
        this.failureCount = (this.maintenanceScheduleBulkUpdateService.bulkResults?.failedItems?.length || 0);
        this.isFundUpdate = false;
    }
  }

  public onGoToMaintenanceSchedules(): void {
    this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_SCHEDULES);
  }
}
