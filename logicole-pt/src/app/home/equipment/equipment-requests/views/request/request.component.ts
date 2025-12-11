import {AfterContentChecked, ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {CurrentUserProfile, MessageBoxConfiguration, Note} from '@lc-app-models';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcMessageBoxComponent,
  LcNotesComponent
} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {RequestService} from '../../services/request.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {WorkflowLevelStatus} from '../../constants/workflow-level-status';
import {ReviewStatus} from '../../constants/review-status';
import {ReviewResult} from '../../models/review-result.model';
import {WorkflowProcessHistory} from '../../models/workflow-process-history.model';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';
import {UtilService} from '../../../../../services/util.service';
import {RequestApiService} from '../../services/request-api.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Transition} from '@uirouter/core';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {EquipmentRequestPrioritization} from '../../../equipment-request-prioritization/models/equipment-request-prioritization.model';

@Component({
  selector: 'lc-request',
  templateUrl: './request.component.html'
})
export class RequestComponent implements OnInit, AfterContentChecked, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private currentUser: CurrentUserProfile = new CurrentUserProfile();
  public EQUIP_REQUESTS_FACILITIES = ElementConstants.EQUIP_REQUESTS_FACILITIES;
  public EQUIP_REQUESTS_MAINTENANCE = ElementConstants.EQUIP_REQUESTS_MAINTENANCE;
  public EQUIP_REQUESTS_SAFETY = ElementConstants.EQUIP_REQUESTS_SAFETY;
  public EQUIP_REQUESTS_TECHNOLOGY = ElementConstants.EQUIP_REQUESTS_TECHNOLOGY;
  public EQUIP_REQUESTS_CONSULTANT = ElementConstants.EQUIP_REQUESTS_CONSULTANT;
  public activeTab: string;
  public submittingFormValid: boolean;
  public reviewResult: ReviewResult;
  public reviewResultText: string;
  private referer: RouteInfo;

  @ViewChild('notesBox', { static: true })
  public notesBox: LcMessageBoxComponent;
  public notesBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: true
  };
  @ViewChild('allNotesComponent', { static: true })
  public allNotesComponent: LcNotesComponent;

  @ViewChild('attachmentsBox', { static: true }) public attachmentsBox: LcMessageBoxComponent;
  public attachmentsBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: true
  };

  @ViewChild('historyBox', { static: true })
  public historyBox: LcMessageBoxComponent;
  public historyBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: true
  };
  @ViewChild('workflowHistoryDataWrapper', { static: true })
  public workflowHistoryDataWrapper: LcDataWrapperComponent;
  public workflowHistory: WorkflowProcessHistory[] = [];
  public workflowHistoryDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workflowHistoryWrapper',
    filterSettings: {
      placeholder: 'Filter...',
      fields: [
        'whenFormatted',
        'action',
        'user',
        'level'
      ]
    },
    sortSettings: {
      sortFields: [
        {name: 'when', label: 'When', isDisabled: false},
        {name: 'action', label: 'Action', isDisabled: false},
        {name: 'user', label: 'User', isDisabled: false},
        {name: 'level', label: 'Level', isDisabled: false}
      ],
      defaultSortField: 'when',
      sortDirection: '-'
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  @ViewChild('holdReviewMessageBox', { static: true })
  public holdReviewMessageBox: LcMessageBoxComponent;
  public holdReviewMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };
  public modalHoldReviewTitle: string = 'Place Review on Hold';
  public modalHoldReviewContent1: string = 'This acknowledges that you\'ve seen this review but are not going to take action on it at this time.';
  public modalHoldReviewContent2: string = 'Are you sure you want to put this review on hold?';
  public modalHoldReviewCommentTooltip: string = 'Explanation for hold';

  @ViewChild('cancelMessageBox', { static: true })
  public cancelMessageBox: LcMessageBoxComponent;
  public cancelMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };
  public modalCancelTitle: string = 'Cancel Request';
  public modalCancelContent1: string = 'Are you sure you want to cancel this request?';
  public modalCancelContent2: string = 'This action cannot be undone.';
  public modalCancelCommentTooltip: string = 'Explanation for cancel';

  @ViewChild('submitReviewMessageBox', { static: true })
  public submitReviewMessageBox: LcMessageBoxComponent;
  public submitReviewMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };

  public facComplete: boolean;
  public maintComplete: boolean;
  public safetyComplete: boolean;
  public techComplete: boolean;
  public acquisitionComplete: boolean;

  constructor(private arraySortPipe: ArraySortPipePipe,
              private changeDetectorRef: ChangeDetectorRef,
              private dateTimePipe: DmlesDateTimePipe,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public permissionService: PermissionService,
              private requestApiService: RequestApiService,
              public requestService: RequestService,
              public sidePanelService: SidePanelService,
              private transition: Transition,
              private utilService: UtilService) {
    this.currentUser = this.loginService.getCurrentUser();
  }

  public ngOnInit(): void {
    this.requestService.isRequestBeingEdited = false;

    this.getTransitionParams(this.transition.params());
    if (!this.requestService.request) {
      this.navigationService.navigateToState(RouteConstants.EQUIPMENT_REQUESTS);
    } else {
      if (this.requestService.workflowProcessing &&
        this.requestService.hasManageEquipRequests && !this.requestService.workflowProcessing.isCompleted) {
        this.activeTab = 'manage';
      } else {
        this.activeTab = 'request';
      }
      if (this.requestService.maxFileSize == null || this.requestService.maxFileSize === 0) {
        this.requestApiService.getMaxUploadSize()
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => this.requestService.maxFileSize = result);
      }
      if (this.utilService.isArrayNullOrEmpty(this.requestService.documentTypes)) {
        this.requestApiService.getDocumentTypes()
          .pipe(takeUntil(this.destroy$))
          .subscribe((result) => {
          this.requestService.documentTypes = result;
          if (!this.utilService.isArrayNullOrEmpty(this.requestService.documentTypes)) {
            this.requestService.documentTypes.sort();
          }
        });
      }
      this.getRequestPrioritizationByRequestId();
      this.requestService.verifyRequest();
    }
  }

  public ngAfterContentChecked(): void {
    this.facComplete = this.showTabComplete(this.requestService.isFacilitiesCompleted, this.EQUIP_REQUESTS_FACILITIES);
    this.maintComplete = this.showTabComplete(this.requestService.isMaintenanceFormCompleted, this.EQUIP_REQUESTS_MAINTENANCE);
    this.safetyComplete = this.showTabComplete(this.requestService.isSafetyCompleted, this.EQUIP_REQUESTS_SAFETY);
    this.techComplete = this.showTabComplete(this.requestService.isTechnologiesComplete, this.EQUIP_REQUESTS_TECHNOLOGY);
    this.acquisitionComplete = this.showTabComplete(this.requestService.isAcquisitionCompleted, this.EQUIP_REQUESTS_CONSULTANT);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getTransitionParams(params): void {
    this.referer = (params?.referer)
      ? params.referer
      : RouteConstants.EQUIPMENT_REQUESTS;
  }

  private setupWorkflowHistory() {
    this.requestService.processWorkflowHistory();
    this.workflowHistory = this.requestService.workflowProcessing.history;
    this.workflowHistoryDataWrapper.populateDataList(this.workflowHistory);
  }

  public getStatusClass(levelId: number): string {
    if (!!this.requestService.workflowProcessing) {
      if (this.requestService.workflowProcessing.levels[levelId].status === WorkflowLevelStatus.ACTIVE ||
        this.requestService.workflowProcessing.levels[levelId].status === WorkflowLevelStatus.HOLD) {
        return 'active fas fa-map-marker';
      } else if (this.requestService.workflowProcessing.levels[levelId].status === WorkflowLevelStatus.FORCEDUP) {
        return 'active fas fa-circle';
      } else if (this.requestService.workflowProcessing.levels[levelId].status === WorkflowLevelStatus.APPROVED ) {
        return 'green fas fa-check-circle';
      } else if (this.requestService.workflowProcessing.levels[levelId].status === WorkflowLevelStatus.REJECTED) {
        return 'red fas fa-times-circle';
      } else if (this.requestService.workflowProcessing.levels[levelId].status === WorkflowLevelStatus.CANCELLED) {
        return 'gray fas fa-circle';
      } else {
        return 'far fa-circle';
      }
    }
  }

  public getRequestPrioritizationByRequestId(): void {
    this.requestService.isLocalPriorityValid = false;
    this.requestService.localPriority = '';

    if (this.utilService.isStringNullOrEmpty(this.requestService.request.id)) {
      this.requestService.localPriority = 'Unprioritized';
    } else {
      this.requestService.getRequestPrioritizationByRequestId(this.requestService.request.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((requestPrioritization: EquipmentRequestPrioritization) => {
          if (requestPrioritization == null
            || this.utilService.isStringNullOrEmpty(requestPrioritization.id)) {
            this.requestService.localPriority = 'Unprioritized';
            this.requestService.isLocalPriorityValid = true;
          } else {
            this.requestService.localPriority = requestPrioritization.sequence != null ? (requestPrioritization.sequence+1).toString() : 'Unprioritized'
            if (requestPrioritization.sequence != null) {
              this.requestService.localPriority = (requestPrioritization.sequence+1).toString();
              this.requestService.isLocalPriorityValid = true;
            } else {
              this.requestService.localPriority = 'Unprioritized';

              if (this.requestService?.workflowProcessing?.isCompleted) {
                this.requestService.isLocalPriorityValid = true;
              }
            }
          }
        });
    }
  }

  public getVisitedStatusClass(levelId: number): string {
    if (!!this.requestService.workflowProcessing && this.requestService.workflowProcessing.levels[levelId].status !== null &&
      this.requestService.workflowProcessing.levels[levelId].status !== WorkflowLevelStatus.REWORK) {
      return 'active';
    } else {
      return '';
    }
  }

  public openAttachmentsDialog(): void {
    this.attachmentsBox.showDialog();
  }

  public goToBuildRequest(): void {
    this.requestService.buildRequestFromHistory(this.requestService.request);
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_REQUEST);
    this.activeTab = 'request';
  }

  public openNotesDialog(): void {
    this.allNotesComponent.updateNotes(this.requestService.request.notes);
    this.notesBox.showDialog();
  }

  public goToPrintView(): void {
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_REQUEST_PRINT);
  }

  public openHistoryDialog(): void {
    this.setupWorkflowHistory();
    this.historyBox.showDialog();
  }

  public refreshDmlssStatus(): void {
    this.requestService.refreshNer();
  }

  public showIcon(reviewTabName: string): boolean {
    return this.requestService.workflowProcessing &&
      !this.requestService.workflowProcessing.isCompleted &&
      this.requestService.doesReviewExist(reviewTabName);
  }

  private showTabComplete(dataComplete: boolean, reviewTabName: string): boolean {
    return dataComplete &&
      (this.requestService.getReviewResultText(reviewTabName) !== '' ||
        this.requestService.getReviewStatus(reviewTabName) === ReviewStatus.SKIPPED);
  }

  public saveNote(note: Note): void {
    this.requestService.saveNote(note)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
      this.allNotesComponent.updateNotes(this.requestService.request.notes);
    });
  }

  public removeNote(noteToBeDeleted): void {
    this.requestService.removeNote(noteToBeDeleted)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
      this.allNotesComponent.updateNotes(this.requestService.request.notes);
    });
  }

  public openHoldReviewDialog(): void {
    this.requestService.comment = null;
    this.holdReviewMessageBox.showDialog();
  }

  public openCancelDialog(): void {
    this.cancelMessageBox.showDialog();
  }

  public holdReviewMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      if (this.utilService.isNullOrEmpty(this.requestService.comment)) {
        this.notificationService.errorMsg('A comment is required.');
        return;
      }
      this.requestService.setReviewStatus(ReviewStatus.HOLD);
    }
    this.holdReviewMessageBox.hideDialog();
  }

  public cancelMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      if (this.utilService.isNullOrEmpty(this.requestService.comment)) {
        this.notificationService.errorMsg('A comment is required.');
        return;
      }
      this.requestService.submitCancel()
        .pipe(takeUntil(this.destroy$))
        .subscribe(successful => {
        if (successful) {
          this.navigationService.navigateToState(RouteConstants.EQUIPMENT_REQUESTS);
        }
      });
    }
    this.cancelMessageBox.hideDialog();
  }

  public openSubmitReview(formValid: boolean): void {
    this.submittingFormValid = formValid;
    this.reviewResult = null;
    this.reviewResultText = '';
    this.requestService.comment = '';
    this.submitReviewMessageBox.showDialog();
  }

  public updateReviewResult(value: any): void {
    this.reviewResult = this.requestService.workflowDefinition.reviewResponses.find(response => response.text === value);
  }

  public submitReviewMessageBoxButtonClicked(value: string) {
    if (value === 'OK') {
      if (!this.reviewResultText ||
        (this.reviewResult.code === -1 && this.utilService.isNullOrEmpty(this.requestService.comment))) {
        this.notificationService.errorMsg('Please fill out the required fields before submitting review.');
        return;
      }
      this.requestService.setReviewResult(this.reviewResult.code, this.reviewResult.text, this.requestService.comment);
    }
    this.submitReviewMessageBox.hideDialog();
  }

  public workflowHistoryUpdated(data: WorkflowProcessHistory[]) {
    this.workflowHistory = data.length ? data : [];
  }

  public onGoBack(): void {
    this.navigationService.navigateTo(this.referer);
  }
}
