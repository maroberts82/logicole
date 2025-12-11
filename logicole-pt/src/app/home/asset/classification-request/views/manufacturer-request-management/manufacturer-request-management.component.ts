import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-manufacturer-request-management',
  templateUrl: './manufacturer-request-management.component.html'
})
export class ManufacturerRequestManagementComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public canAcceptRequest: boolean = false;
  public canCancelRequest: boolean = false;
  public canRejectRequest: boolean = false;
  public canRetractRequest: boolean = false;
  public canReworkRequest: boolean = false;
  public canSubmitRequest: boolean = false;
  public isBeingReviewed: boolean = false;
  public isSiteOwned: boolean = false;

  public editingCard: string = null;
  public reworkReason: string = null;
  public reworkMessageBoxTitle: string = null;

  @ViewChild('cancelManufacturerMessageBox', { static: true }) public cancelManufacturerMessageBox: LcMessageBoxComponent;
  public cancelManufacturerMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showCloseButton: false,
    showOkCancelButtons: true,
    showLargeModal: false
  };

  @ViewChild('rejectManufacturerMessageBox', {static: true}) public rejectManufacturerMessageBox: LcMessageBoxComponent;
  public rejectManufacturerMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showCloseButton: false,
    showOkCancelButtons: true,
    showLargeModal: false
  };

  @ViewChild('reworkManufacturerMessageBox', {static: true}) public reworkManufacturerMessageBox: LcMessageBoxComponent;
  public reworkManufacturerMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showCloseButton: false,
    showOkCancelButtons: true,
    showLargeModal: false
  };

  constructor(private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public classificationRequestService: ClassificationRequestService) {
  }

  public ngOnInit() {
    this.classificationRequestService.isEditingRequestDetails = false;
    this.checkIfSiteOwned();
    this.checkButtonPermissions();
    this.setReworkMessageBoxTitle();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditCard(editing: string | null): void {
    this.editingCard = editing;
  }

  public accept() {
    this.classificationRequestService.acceptManufacturerRequest(this.classificationRequestService.selectedManufacturerRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Manufacturer accepted');
        this.navigationService.back();
      });
  }

  public cancel(value) {
    if (value === 'OK') {
      if (!this.utilService.isStringNullOrEmpty(this.classificationRequestService.selectedManufacturerRequest.cancelReason)) {
        this.classificationRequestService.cancelManufacturerRequest(this.classificationRequestService.selectedManufacturerRequest.id,
          this.classificationRequestService.selectedManufacturerRequest.cancelReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Manufacturer cancelled');
            this.navigationService.back();
          });
      } else {
        this.notificationService.errorMsg('Enter a cancellation reason');
      }
    }
  }

  public goBack() {
    this.navigationService.back();
  }

  public submit() {
    this.classificationRequestService.submitManufacturerRequestForReview(this.classificationRequestService.selectedManufacturerRequest)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.notificationService.successMsg('Manufacturer request successfully submitted for review');
        this.navigationService.navigateToState(RouteConstants.EQUIPMENT_MANUFACTURER_REQUEST_MANAGEMENT, true);
      });
  }

  public reject(value) {
    if (value === 'OK') {
      if (!this.utilService.isStringNullOrEmpty(this.classificationRequestService.selectedManufacturerRequest.rejectReason)) {
        this.classificationRequestService.rejectManufacturerRequest(this.classificationRequestService.selectedManufacturerRequest.id,
          this.classificationRequestService.selectedManufacturerRequest.rejectReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Manufacturer rejected');
            this.navigationService.back();
          });
      } else {
        this.notificationService.errorMsg('Enter a rejection reason');
      }
    }
  }

  public rework(value) {
    if (value === 'OK') {
      if (!this.utilService.isStringNullOrEmpty(this.reworkReason)) {
        this.classificationRequestService.reworkManufacturerRequest(this.classificationRequestService.selectedManufacturerRequest.id, this.reworkReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Manufacturer sent back for rework');
            this.navigationService.navigateToState(RouteConstants.EQUIPMENT_MANUFACTURER_REQUEST_MANAGEMENT, true);
          });
      } else {
        this.notificationService.errorMsg(this.reworkMessageBoxTitle);
      }
    }
  }

  public showCancelMessageBox(): void {
    this.classificationRequestService.selectedManufacturerRequest.cancelReason = '';
    this.cancelManufacturerMessageBox.showDialog();
  }

  public showRejectMessageBox() {
    this.classificationRequestService.selectedManufacturerRequest.rejectReason = '';
    this.rejectManufacturerMessageBox.showDialog();
  }

  public showReworkMessageBox() {
    this.reworkReason = '';
    this.reworkManufacturerMessageBox.showDialog();
  }

  private canEditRequest(): boolean {
    return this.isSiteOwned && this.classificationRequestService.isRequestor;
  }

  private checkButtonPermissions(): void {
    this.canRetractRequest = this.canEditRequest()
      && (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
    this.canReworkRequest = this.classificationRequestService.isReviewer
      && (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
    this.canSubmitRequest = this.canEditRequest()
      && (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.REWORK);
    this.canRejectRequest = this.classificationRequestService.isReviewer && !this.classificationRequestService.isManufacturerReviewDone();
    this.canCancelRequest = this.canEditRequest() && !this.classificationRequestService.isManufacturerReviewDone();
    this.canAcceptRequest = this.classificationRequestService.isReviewer
      && (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
  }

  public setReworkMessageBoxTitle(): void {
    this.reworkMessageBoxTitle = this.classificationRequestService.isReviewer
      ? 'Enter a rework note' : 'Enter a retract note';
  }

  private checkIfSiteOwned() {
    this.isSiteOwned = this.classificationRequestService.selectedManufacturerRequest.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }
}
