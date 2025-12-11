import {Component, OnDestroy, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {WorkOrderBulkUpdateService} from '../../services/work-order-bulk-update.service';
import {RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-work-order-bulk-update',
  templateUrl: './work-order-bulk-update.component.html'
})
export class WorkOrderBulkUpdateComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public fieldOptions: any[];

  constructor(private navigationService: StateNavigationService,
              public workOrderBulkUpdateService: WorkOrderBulkUpdateService) {
  }

  public ngOnInit(): void {
    this.workOrderBulkUpdateService.resetBulkUpdate();
    this.fieldOptions = this.workOrderBulkUpdateService.getAvailableUpdateFieldOptions();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onNext(): void {
    this.navigationService.navigateToState(RouteConstants.WORK_ORDER_BULK_UPDATE_CONFIRM);
  }

}
