import {Component} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LcDataWrapperSettings} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {WorkOrdersService} from '../../services/work-orders.service';
import {RouteConstants} from '@lc-constants/*';
import {WorkLoadBulkUpdateService} from '../../services/work-load-bulk-update.service';
import {WorkLoadSummary} from '../../models/work-load-summary.model';

@Component({
  selector: 'lc-work-load-bulk-update-confirm',
  templateUrl: './work-load-bulk-update-confirm.component.html'
})
export class WorkLoadBulkUpdateConfirmComponent {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public bulkLabel = 'Bulk action to perform';

  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Work Orders to Bulk Update',
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: false, filterable: false, exportable: false},
      {name: 'requestDateDisplay', label: 'Request Date', sortable: false, filterable: false, exportable: false},
      {name: 'priorityGroupRef.name', label: 'Priority', sortable: false, filterable: false, exportable: false},
      {name: 'requesterName', label: 'Requester', sortable: false, filterable: false, exportable: false},
      {name: 'subject', label: 'Subject', sortable: false, filterable: false, exportable: false},
      {name: 'classificationTypeRef.name', label: 'Classification', sortable: false, filterable: false, exportable: false}
    ],
    paginationSettings: {
      itemsPerPage: 20
    },
    isInnerObject: true
  };

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public workLoadBulkUpdateService: WorkLoadBulkUpdateService,
              private workOrderService: WorkOrdersService) {
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public onConfirm(): void {
    this.workLoadBulkUpdateService.confirmBulkUpdates().pipe(
      takeUntil(this.destroy$)
    ).subscribe(bulkResponse => {
      this.workOrderService.refreshWorkOrders$.next(true);
      this.navigationService.navigateToState(RouteConstants.WORK_LOAD_BULK_UPDATE_RESULTS);
      this.workLoadBulkUpdateService.resetBulkUpdate();
      // if (this.navigationService.isCurrentState(RouteConstants.WORK_LOAD_BULK_UPDATE_CONFIRM.name)) {
      //   this.navigationService.navigateToState(RouteConstants.WORK_LOAD_BULK_UPDATE_RESULTS);
      // } else if (this.navigationService.isCurrentState(RouteConstants.WORK_LOAD_FOR_NEXT_MONTH_BULK_UPDATE_CONFIRM.name)) {
      //   this.navigationService.navigateToState(RouteConstants.WORK_LOAD_FOR_NEXT_MONTH);
      // } else {
      //   console.error('Unknown location');
      // }
    });
  }

  public determineEstimatedCost(workOrder: WorkLoadSummary): number {
    let costForDisplay = 0;

    if (!workOrder.isDeferred && workOrder.estimatedCostSummary && workOrder.estimatedCostSummary.total) {
      costForDisplay = workOrder.estimatedCostSummary.total;
    }

    return costForDisplay;
  }
}
