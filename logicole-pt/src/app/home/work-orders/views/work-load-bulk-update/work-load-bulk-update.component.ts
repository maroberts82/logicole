import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {NotificationService} from '@lc-services/*';
import {WorkLoadBulkUpdateService} from '../../services/work-load-bulk-update.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-work-load-bulk-update',
  templateUrl: './work-load-bulk-update.component.html'
})
export class WorkLoadBulkUpdateComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('bulkUpdateForm')
  public bulkUpdateForm: NgForm;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public workLoadBulkUpdateService: WorkLoadBulkUpdateService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.workLoadBulkUpdateService.resetBulkUpdate();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onNext(): void {
    if (this.bulkUpdateForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.bulkUpdateForm));
      return;
    }

    if (this.navigationService.isCurrentState(RouteConstants.WORK_LOAD_BULK_UPDATE.name)) {
      this.navigationService.navigateToState(RouteConstants.WORK_LOAD_BULK_UPDATE_CONFIRM);
    } else if (this.navigationService.isCurrentState(RouteConstants.WORK_LOAD_FOR_NEXT_MONTH_BULK_UPDATE.name)) {
      this.navigationService.navigateToState(RouteConstants.WORK_LOAD_FOR_NEXT_MONTH_BULK_UPDATE_CONFIRM);
    } else {
      console.error('Unknown location');
    }

  }

}
