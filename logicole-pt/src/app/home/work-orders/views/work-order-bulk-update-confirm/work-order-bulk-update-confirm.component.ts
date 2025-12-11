import {Component} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {WorkOrderBulkUpdateService} from '../../services/work-order-bulk-update.service';
import {LcDataWrapperSettings} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {WorkOrdersService} from '../../services/work-orders.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-work-order-bulk-update-confirm',
  templateUrl: './work-order-bulk-update-confirm.component.html'
})
export class WorkOrderBulkUpdateConfirmComponent {

  private destroy$: Subject<boolean> = new Subject<boolean>();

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
              public workOrderBulkUpdateService: WorkOrderBulkUpdateService,
              private workOrderService: WorkOrdersService) {
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public onConfirm(): void {
    this.workOrderBulkUpdateService.confirmBulkUpdates().pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.workOrderService.refreshWorkOrders$.next(true);
      this.navigationService.navigateToState(RouteConstants.WORK_ORDER_BULK_UPDATE_RESULTS);
      this.workOrderBulkUpdateService.resetBulkUpdate();
    });
  }

}
