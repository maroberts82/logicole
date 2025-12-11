import {Component} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {WorkOrderBulkUpdateService} from '../../services/work-order-bulk-update.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-work-order-bulk-results',
  templateUrl: './work-order-bulk-results.component.html'
})
export class WorkOrderBulkResultsComponent {

  constructor(public navigationService: StateNavigationService,
              public workOrderBulkUpdateService: WorkOrderBulkUpdateService) {
  }

  public onGoToWorkOrderSearch(): void {
    const ids = this.workOrderBulkUpdateService.workOrders.map(workOrder => workOrder.id);
    const searchType = this.workOrderBulkUpdateService.workOrderPreDefinedSearch || 8;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: searchType, ids: ids});
  }
}
