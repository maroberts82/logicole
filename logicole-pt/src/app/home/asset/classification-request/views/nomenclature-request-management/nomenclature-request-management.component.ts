import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {NomenclatureRequestDetailsComponent} from '../../components/nomenclature-request-details/nomenclature-request-details.component';
import {LoginService, NotificationService} from '@lc-services/*';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-nomenclature-request-management',
  templateUrl: './nomenclature-request-management.component.html'
})
export class NomenclatureRequestManagementComponent implements OnInit , OnDestroy {
  public canRetractRequest: boolean = false;
  public canSubmitRequest: boolean = false;
  public canRejectRequest: boolean = false;
  public canCancelRequest: boolean = false;
  public canReworkRequest: boolean = false;
  public canAcceptRequest: boolean = false;
  public isSiteOwned: boolean = false;

  public isEditing: string = null;
  public reworkReason: string = null;
  public reworkMessageBoxTitle: string = null;

  @ViewChild(NomenclatureRequestDetailsComponent, { static: true })
  public nomenclatureRequestDetailsComponent: NomenclatureRequestDetailsComponent;

  @ViewChild('cancelNomenclatureMessageBox', { static: true })
  public cancelNomenclatureMessageBox: LcMessageBoxComponent;
  public cancelNomenclatureMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showCloseButton: false,
    showOkCancelButtons: true,
    showLargeModal: false
  };

  @ViewChild('rejectNomenclatureMessageBox', { static: true })
  public rejectNomenclatureMessageBox: LcMessageBoxComponent;
  public rejectNomenclatureMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showCloseButton: false,
    showOkCancelButtons: true,
    showLargeModal: false
  };

  @ViewChild('reworkNomenclatureMessageBox', { static: true })
  public reworkNomenclatureMessageBox: LcMessageBoxComponent;
  public reworkNomenclatureMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showCloseButton: false,
    showOkCancelButtons: true,
    showLargeModal: false
  };

  @ViewChild('nomenclatureRequestDetails', { static: false })
  public nomenclatureRequestDetails: NomenclatureRequestDetailsComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public classificationRequestService: ClassificationRequestService) { }

  public ngOnInit() {
    this.classificationRequestService.isEditingRequestDetails = false;
    this.checkIfSiteOwned();
    this.checkButtonPermissions();
    this.setReworkMessageBoxTitle();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editing(editing: string | null): void {
    this.isEditing = editing;
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public showReworkMessageBox(): void {
    this.reworkReason = '';
    this.reworkNomenclatureMessageBox.showDialog();
  }

  public rework(value): void {
    if (value === 'OK') {
      if (!this.utilService.isStringNullOrEmpty(this.reworkReason)) {
        this.classificationRequestService.reworkNomenclatureRequest(this.classificationRequestService.selectedNomenclatureRequest.id, this.reworkReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Nomenclature sent back for rework');
            this.navigationService.navigateToState(RouteConstants.EQUIPMENT_NOMENCLATURE_REQUEST_MANAGEMENT, true);
          });
      } else {
        this.notificationService.errorMsg(this.reworkMessageBoxTitle);
      }
    }
  }

  public accept(): void {
    this.classificationRequestService.acceptNomenclatureRequest(this.classificationRequestService.selectedNomenclatureRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Nomenclature accepted');
        this.navigationService.back();
      });
  }

  public cancel(value) {
    if (value === 'OK') {
      if (!this.utilService.isStringNullOrEmpty(this.classificationRequestService.selectedNomenclatureRequest.cancelReason)) {
        this.classificationRequestService.cancelNomenclatureRequest(this.classificationRequestService.selectedNomenclatureRequest.id,
          this.classificationRequestService.selectedNomenclatureRequest.cancelReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Nomenclature cancelled');
            this.navigationService.back();
          });
      } else {
        this.notificationService.errorMsg('Enter a cancellation reason');
      }
    }
  }

  public showCancelMessageBox(): void {
    this.classificationRequestService.selectedNomenclatureRequest.cancelReason = '';
    this.cancelNomenclatureMessageBox.showDialog();
  }

  public showRejectMessageBox(): void {
    this.classificationRequestService.selectedNomenclatureRequest.rejectReason = '';
    this.rejectNomenclatureMessageBox.showDialog();
  }

  public reject(value): void {
    if (value === 'OK') {
      if (!this.utilService.isStringNullOrEmpty(this.classificationRequestService.selectedNomenclatureRequest.rejectReason)) {
        this.classificationRequestService.rejectNomenclatureRequest(this.classificationRequestService.selectedNomenclatureRequest.id,
          this.classificationRequestService.selectedNomenclatureRequest.rejectReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Nomenclature rejected');
            this.navigationService.back();
          });
      } else {
        this.notificationService.errorMsg('Enter a rejection reason');
      }
    }
  }

  public submit() {
    this.classificationRequestService.submitNomenclatureRequestForReview(this.classificationRequestService.selectedNomenclatureRequest)
      .pipe(takeUntil(this.destroy$))
      .subscribe((request) => {
        this.notificationService.successMsg('Nomenclature request successfully submitted for review');
        this.navigationService.navigateToState(RouteConstants.EQUIPMENT_NOMENCLATURE_REQUEST_MANAGEMENT, true);
      });
  }

  private checkIfSiteOwned() {
    this.isSiteOwned = this.classificationRequestService.selectedNomenclatureRequest.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  private canEditRequest(): boolean {
    return this.isSiteOwned && this.classificationRequestService.isRequestor;
  }

  private checkButtonPermissions(): void {
    this.canRetractRequest = this.canEditRequest()
      && (this.classificationRequestService.selectedNomenclatureRequest.status === ClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
    this.canReworkRequest = this.classificationRequestService.isReviewer
      && (this.classificationRequestService.selectedNomenclatureRequest.status === ClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
    this.canSubmitRequest = this.canEditRequest()
      && (this.classificationRequestService.selectedNomenclatureRequest.status === ClassificationRequestStatus.REWORK);
    this.canRejectRequest = this.classificationRequestService.isReviewer && !this.classificationRequestService.isNomenclatureReviewDone();
    this.canCancelRequest = this.canEditRequest() && !this.classificationRequestService.isNomenclatureReviewDone();
    this.canAcceptRequest = this.classificationRequestService.isReviewer
      && (this.classificationRequestService.selectedNomenclatureRequest.status === ClassificationRequestStatus.SUBMITTED_FOR_REVIEW);
  }

  public setReworkMessageBoxTitle(): void {
    this.reworkMessageBoxTitle = this.classificationRequestService.isReviewer
      ? 'Enter a rework note' : 'Enter a retract note';
  }
}
