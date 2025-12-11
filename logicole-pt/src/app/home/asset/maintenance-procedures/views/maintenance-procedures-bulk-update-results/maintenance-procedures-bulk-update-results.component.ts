import {Component, OnInit} from '@angular/core';
import {MaintenanceProcedureBulkUpdateService} from '../../services/maintenance-procedure-bulk-update.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteConstants} from '../../../../../constants';

@Component({
  selector: 'lc-maintenance-procedures-bulk-update-results',
  templateUrl: './maintenance-procedures-bulk-update-results.component.html'
})
export class MaintenanceProceduresBulkUpdateResultsComponent implements OnInit {

  constructor(public maintenanceProcedureBulkUpdateService: MaintenanceProcedureBulkUpdateService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
  }

  public onGoToMaintenanceProcedures(): void {
    this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_PROCEDURES);
  }
}
