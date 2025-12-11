import {Component} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {WorkLoadBulkUpdateService} from '../../services/work-load-bulk-update.service';

@Component({
  selector: 'lc-work-load-bulk-results',
  templateUrl: './work-load-bulk-results.component.html'
})
export class WorkLoadBulkResultsComponent {

  constructor(public navigationService: StateNavigationService,
              public workLoadBulkUpdateService: WorkLoadBulkUpdateService) {
  }

  public onGoToWorkLoadSummary(): void {
      this.navigationService.navigateTo(RouteConstants.WORK_LOAD_SUMMARY);
  }

  public onGoToWorkOrderSearch(): void {
    const workOrderNumbers = this.workLoadBulkUpdateService.workOrders.map(workOrder => workOrder.workOrderNumber);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 11, workOrderNumbers: workOrderNumbers});
  }
}
