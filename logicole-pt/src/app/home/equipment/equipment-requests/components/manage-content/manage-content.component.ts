import {Component, EventEmitter, OnInit, Output, ViewChild} from '@angular/core';
import {RequestService} from '../../services/request.service';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ReviewStatus} from '../../constants/review-status';
import {WorkflowLevelStatus} from '../../constants/workflow-level-status';
import {WorkflowLevelProcessing} from '../../models/workflow-level-processing.model';
import {MessageBoxConfiguration, OrganizationTypeReference} from '@lc-app-models';
import {ButtonTypeEnum, LcMessageBox2Component, LcMessageBoxComponent} from '@lc-common-components';
import {Review} from '../../models/review.model';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-manage-content',
  templateUrl: './manage-content.component.html'
})
export class ManageContentComponent implements OnInit {

  public REVIEW_STATUS_SKIPPED = ReviewStatus.SKIPPED;
  public CONSULTANT_REVIEW_ELEMENT = ElementConstants.EQUIP_REQUESTS_CONSULTANT;
  public DMLSS_STATUS_CANCELLED: string = 'Cancelled at Prioritization';

  public canResendToPrioritization: boolean = false;

  @ViewChild('autoApproveMessageBox')
  public autoApproveMessageBox: LcMessageBoxComponent;
  public autoApproveMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false
  };
  public modalAutoApproveTitle: string = 'Confirm Auto Approve';
  public modalAutoApproveContent1: string = 'When all the reviews have been submitted, if they have all been \'Approved\' or \'Neutral\' then request will automatically be \'Approved\'.';
  public modalAutoApproveContent2: string = 'This action will be logged.';

  @ViewChild('holdMessageBox')
  public holdMessageBox: LcMessageBoxComponent;
  public holdMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };
  public modalHoldTitle: string = 'Place Request on Hold';
  public modalHoldContent1: string = 'This acknowledges that you\'ve seen this request but are not going to take action on it at this time.';
  public modalHoldContent2: string = 'Are you sure you want to put this request on hold?';
  public modalHoldCommentTooltip: string = 'Explanation for hold';

  @ViewChild('confirmApprovalMessageBox')
  public confirmApprovalMessageBox: LcMessageBox2Component;
  public confirmApprovalMessageBoxConfiguration: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    showLargeModal: false
  };

  @ViewChild('retractMessageBox')
  public retractMessageBox: LcMessageBoxComponent;
  public retractMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false
  };
  public modalRetractTitle: string = 'Retract Request for Rework';
  public modalRetractContent1: string = 'This will pull the request back to your level for modifications.';
  public modalRetractContent2: string = 'Are you sure you want to retract this request?';
  public modalRetractCommentLabel: string = 'Comments';
  public modalRetractCommentTooltip: string = 'Comments';

  @ViewChild('sendReworkMessageBox')
  public sendReworkMessageBox: LcMessageBoxComponent;
  public sendReworkMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };
  public modalReworkTitle: string = 'Send Request for Rework';
  public modalReworkContent1: string = 'This will send the request back to the previous level for modifications.';
  public modalReworkContent2: string = 'Are you sure you want to send this request for rework?';
  public modalReworkCommentLabel: string = 'Explanation for rework';
  public modalReworkCommentTooltip: string = 'Explain what part of the request needs to be modified';

  @ViewChild('sendReviewReworkMessageBox')
  public sendReviewReworkMessageBox: LcMessageBoxComponent;
  public sendReviewReworkMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };
  public modalReviewReworkTitle: string = 'Send Review for Rework';
  public modalReviewReworkContent1: string = 'This will send the review back to the reviewer for modifications.';
  public modalReviewReworkContent2: string = 'Are you sure you want to send this review for rework?';
  public modalReviewReworkCommentLabel: string = 'Explain what needs to be modified';
  public modalReviewReworkCommentTooltip: string = 'Explanation for rework';

  @ViewChild('rejectMessageBox')
  public rejectMessageBox: LcMessageBoxComponent;
  public rejectMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: false,
    showOkCancelButtons: true,
    showCloseButton: false,
    parentCloseModal: true
  };
  public modalRejectTitle: string = 'Reject Request';
  public modalRejectContent1: string = 'Are you sure you want to reject this request?';
  public modalRejectCommentTooltip: string = 'Explanation for rejection';

  @Output() public submitReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public cancelButtonClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public holdReviewClicked: EventEmitter<void> = new EventEmitter<void>();

  constructor(public loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public requestService: RequestService,
              public permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.canResendToPrioritization = this.permissionService.checkElements(ElementConstants.EQUIP_REQUEST_RESEND_TO_PRIORITIZATION);
  }

  public getBackgroundColor(review: Review): string {
    if (review.reviewResult.code === 1) {
      return 'text-success';
    } else if (review.reviewResult.code === -1) {
      return 'text-danger';
    } else {
      return 'text-info';
    }
  }

  public getIcon(review: Review): string {
    if (review.reviewResult.code === 1) {
      return 'fas fa-check-circle';
    } else if (review.reviewResult.code === -1) {
      return 'fas fa-times-circle';
    } else {
      return 'far fa-circle';
    }
  }

  public isRequestAtUsersLevel(): boolean {
    return this.requestService.requestIsAtUsersLevel;
  }

  private isReviewTabReview(reviewElement: string): boolean {
    return reviewElement === ElementConstants.EQUIP_REQUESTS_FACILITIES ||
      reviewElement === ElementConstants.EQUIP_REQUESTS_MAINTENANCE ||
      reviewElement === ElementConstants.EQUIP_REQUESTS_SAFETY ||
      reviewElement === ElementConstants.EQUIP_REQUESTS_TECHNOLOGY ||
      reviewElement === ElementConstants.EQUIP_REQUESTS_CONSULTANT;
  }

  public submitApproval(): void {
    const currentLevel = this.requestService.workflowProcessing.currentLevelId;
    if (!this.requestService.isRequestValid()) {
      this.notificationService.errorMsg(this.requestService.missingRequiredEntryMsg);
      return;
    }
    if (!this.requestService.isTabsComplete()) {
      return;
    }
    if (!this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowReviewBypassOnApprove &&
      !this.requestService.reviewsFinished(currentLevel)) {
      this.notificationService.errorMsg('All the reviews must be completed before you can approve the request.');
      return;
    } else if (!this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowOwnerOverrideNegativeReviews &&
      !this.requestService.allReviewsApprove(currentLevel)) {
      this.notificationService.errorMsg('Please modify the request to address the Reviewer\'s concerns. Then ask the Reviewer to review the modifications and complete the review again.');
      return;
    } else if (!this.requestService.isLocalPriorityValid) {
      this.notificationService.errorMsg('Local Priority must be assigned on Equipment Request Prioritization page.');
    } else {
      this.confirmApprovalMessageBox.showDialog();
    }
  }

  public onConfirmApproval(buttonType: ButtonTypeEnum): void {
    if (buttonType === ButtonTypeEnum.Yes) {
      this.requestService.submitApproval();
    } else {
      this.confirmApprovalMessageBox.hideDialog();
    }
  }

  public submitForHigherApproval(): void {
    const currentLevel = this.requestService.workflowProcessing.currentLevelId;
    if (!this.requestService.isRequestValid()) {
      this.notificationService.errorMsg(this.requestService.missingRequiredEntryMsg);
      return;
    }
    if (!this.requestService.isTabsComplete()) {
      return;
    }
    if (!this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowReviewBypassOnApprove &&
      !this.requestService.reviewsFinished(currentLevel)) {
      this.notificationService.errorMsg('Missing Subject Matter Reviews.');
      return;
    } else if (!this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowOwnerOverrideNegativeReviews &&
      !this.requestService.allReviewsApprove(currentLevel)) {
      this.notificationService.errorMsg('Please modify the request to address the Reviewer\'s concerns. Then ask the Reviewer to review the modifications and complete the review again.');
      return;
    } else if (!this.requestService.isLocalPriorityValid) {
      this.notificationService.errorMsg('Local Priority must be assigned on Equipment Request Prioritization page.');
    } else {
      this.requestService.submitForHigherLevelApproval().subscribe();
    }
  }

  public openAutoApproveModal(): void {
    const currLevelId = this.requestService.workflowProcessing.currentLevelId;
    if (this.requestService.workflowProcessing.levels[currLevelId].autoApproveAfterReviews) {
      this.autoApproveMessageBox.showDialog();
    } else {
      this.requestService.saveWorkflowProcess().subscribe();
    }
  }

  public openCancel(): void {
    this.cancelButtonClicked.emit();
  }

  public openHold(): void {
    this.requestService.comment = null;
    this.holdMessageBox.showDialog();
  }

  public openReject(): void {
    this.requestService.comment = null;
    this.rejectMessageBox.showDialog();
  }

  public openRetract(): void {
    this.requestService.comment = null;
    this.retractMessageBox.showDialog();
  }

  public sendReviewRecall(review: Review): void {
    this.requestService.reviewSelected = review;
    this.requestService.setReviewStatus(ReviewStatus.RECALLED, review.selectedUserId);
  }

  public openReviewRework(review: Review): void {
    this.requestService.comment = null;
    this.requestService.reviewSelected = review;
    this.sendReviewReworkMessageBox.showDialog();
  }

  public openSubmitReview(review: Review): void {
    this.requestService.reviewSelected = review;
    this.submitReviewClicked.emit(true);
  }

  public sendForReview(review: Review): void {
    this.requestService.reviewSelected = review;
    if (review.selectedUserId == null) {
      review.selectedUserId = '';
    }
    this.requestService.setReviewStatus(ReviewStatus.PENDING, review.selectedUserId);
  }

  public openRework(): void {
    this.requestService.comment = null;
    this.sendReworkMessageBox.showDialog();
  }

  public holdReview(review: Review): void {
    this.requestService.reviewSelected = review;
    this.holdReviewClicked.emit();
  }

  public sendSkip(review: Review): void {
    if (!this.requestService.processing) {
      this.requestService.reviewSelected = review;
      let status = ReviewStatus.NEW;
      if (review.reviewStatus === ReviewStatus.NEW || review.reviewStatus === ReviewStatus.RECALLED) {
        status = ReviewStatus.SKIPPED;
      }

      this.requestService.setReviewStatus(status);
    }
  }

  public showApproveButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing && !this.requestService.workflowProcessing.isCompleted) {
      const status = this.requestService.workflowProcessing.currentStatus;
      if (!!this.requestService.requestCompletionOptions &&
        status !== WorkflowLevelStatus.HOLD &&
        status !== WorkflowLevelStatus.REWORK &&
        this.requestService.requestCompletionOptions.completionOptions.indexOf('APPROVE') !== -1 &&
        this.isRequestAtUsersLevel()) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showAutoApprove(): boolean {
    const showIt = false;
    if (this.requestService.workflowProcessing && this.requestService.workflowDefinition) {
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      if (this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowAutoApproveAfterReview &&
        !this.requestService.workflowProcessing.isCompleted &&
        this.isRequestAtUsersLevel() &&
        !this.requestService.reviewsFinished(currentLevel)) {
        return true;
      }
    }
    return showIt;
  }

  public showAlert(): boolean {
    return this.requestService.levelCriteriaMet && this.requestService.levelCriteriaMessage !== null && this.requestService.hasManageEquipRequests;
  }

  public showButtonBar(): boolean {
    let showIt = false;
    if (this.requestService.hasManageEquipRequests &&
      this.requestService.workflowProcessing &&
      this.requestService.workflowProcessing.currentStatus !== WorkflowLevelStatus.REWORK &&
      (this.showReactivateButton() || this.showApproveButton() ||
        this.showRejectButton() || this.showHoldButton() ||
        this.showReworkButton() || this.showCancelButton() ||
        this.showRetractButton() || this.showAlert() ||
        this.showResendToPrioritizationButton())) {
      showIt = true;
    }
    return showIt;
  }

  public showHigherApproveButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing && !this.requestService.workflowProcessing.isCompleted) {
      const status = this.requestService.workflowProcessing.currentStatus;
      if (!!this.requestService.requestCompletionOptions &&
        status !== WorkflowLevelStatus.HOLD &&
        this.requestService.requestCompletionOptions.completionOptions.indexOf('SUBMIT_FOR_HIGHER_APPROVAL') !== -1 &&
        this.isRequestAtUsersLevel()) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showButtonHoldReview(review: Review): boolean {
    return (review.reviewStatus === ReviewStatus.PENDING ||
      review.reviewStatus === ReviewStatus.REWORK) &&
      this.requestService.isUserAssignedToReview(review) &&
      !this.isReviewTabReview(review.elementName) &&
      this.permissionService.checkElements(review.elementName);
  }

  public showButtonRecall(review: Review): boolean {
    return (review.reviewStatus === ReviewStatus.PENDING ||
      review.reviewStatus === ReviewStatus.REWORK ||
      review.reviewStatus === ReviewStatus.HOLD) &&
      this.requestService.hasManageEquipRequests;
  }

  public showButtonResume(review: Review): boolean {
    return review.reviewStatus === ReviewStatus.HOLD &&
      this.requestService.isUserAssignedToReview(review) &&
      !this.isReviewTabReview(review.elementName) &&
      this.permissionService.checkElements(review.elementName);
  }

  public showButtonSendForReview(review: Review): boolean {
    return (review.reviewStatus === ReviewStatus.NEW ||
      review.reviewStatus === ReviewStatus.RECALLED) &&
      this.requestService.hasManageEquipRequests;
  }

  public showButtonSendForRework(review: Review): boolean {
    return review.reviewStatus === ReviewStatus.SUBMITTED &&
      this.requestService.hasManageEquipRequests;
  }

  public showButtonSubmitReview(review: Review): boolean {
    return (review.reviewStatus === ReviewStatus.PENDING ||
      review.reviewStatus === ReviewStatus.REWORK) &&
      this.requestService.isUserAssignedToReview(review) &&
      !this.isReviewTabReview(review.elementName) &&
      this.permissionService.checkElements(review.elementName);
  }

  public showReviewActionButtons(): boolean {
    return (this.requestService.hasReviewPermission ||
      this.requestService.hasSmeEquipRequests) &&
      this.isRequestAtUsersLevel() && !this.requestService.workflowProcessing.isCompleted &&
      this.requestService.workflowProcessing.currentStatus !== WorkflowLevelStatus.REWORK;
  }

  public showSkipCheckbox(review: Review): boolean {
    let showIt = false;
    if (review && review.reviewStatus) {
      if (review.reviewStatus !== ReviewStatus.SUBMITTED && review.reviewStatus !== ReviewStatus.PENDING &&
        review.reviewStatus !== ReviewStatus.REWORK && review.reviewStatus !== ReviewStatus.HOLD &&
        this.requestService.hasManageEquipRequests &&
        this.isRequestAtUsersLevel() &&
        this.requestService.workflowProcessing.currentStatus !== WorkflowLevelStatus.REWORK &&
        !this.requestService.workflowProcessing.isCompleted) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showReviewSelection(review: Review): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing
      && this.requestService.workflowDefinition &&
      (this.requestService.workflowProcessing.currentStatus === WorkflowLevelStatus.ACTIVE ||
        this.requestService.workflowProcessing.currentStatus === WorkflowLevelStatus.HOLD) &&
      !this.requestService.workflowProcessing.isCompleted) {
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      const levelAllowReview: boolean = this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowReviewSelection;
      if (levelAllowReview && this.isRequestAtUsersLevel() &&
        (review.reviewStatus === ReviewStatus.NEW || review.reviewStatus === ReviewStatus.RECALLED)) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showCancelButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing
      && this.requestService.workflowDefinition
      && !this.requestService.workflowProcessing.isCompleted) {
      const status = this.requestService.workflowProcessing.currentStatus;
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      const levelAllowCancel: boolean = this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowCancel;
      if (this.requestService.workflowProcessing) {
        if (levelAllowCancel && status === WorkflowLevelStatus.ACTIVE && this.isRequestAtUsersLevel()) {
          showIt = true;
        }
      }
    }
    return showIt;
  }

  public showHoldButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing
      && this.requestService.workflowDefinition
      && !this.requestService.workflowProcessing.isCompleted) {
      const status = this.requestService.workflowProcessing.currentStatus;
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      const levelAllowHold: boolean = this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowHold;
      if (levelAllowHold && status === WorkflowLevelStatus.ACTIVE && this.isRequestAtUsersLevel()) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showRejectButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing
      && this.requestService.workflowDefinition
      && !this.requestService.workflowProcessing.isCompleted) {
      const status: string = this.requestService.workflowProcessing.currentStatus;
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      const levelAllowReject: boolean = this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowReject;
      const levelNodeType: OrganizationTypeReference = this.requestService.workflowDefinition.levelDefinitions[currentLevel].nodeTypeRef;
      const userNodeType: OrganizationTypeReference = this.loginService.getCurrentUser().profile.nodeTypeRef;

      if (levelAllowReject &&
        status === WorkflowLevelStatus.ACTIVE &&
        levelNodeType.id === userNodeType.id &&
        this.isRequestAtUsersLevel()) {
        showIt = true;
      }

    }
    return showIt;
  }

  public showReactivateButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing && !this.requestService.workflowProcessing.isCompleted) {
      const status = this.requestService.workflowProcessing.currentStatus;
      if (status === WorkflowLevelStatus.HOLD && this.isRequestAtUsersLevel()) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showResendToPrioritizationButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing
      && this.requestService.workflowDefinition
      && this.requestService.workflowProcessing.isCompleted) {
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      const levelAllowResubmitToPrioritization: boolean = this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowReSendToPrioritization;
      if (this.canResendToPrioritization && this.isRequestAtUsersLevel() && levelAllowResubmitToPrioritization &&
        (this.requestService.workflowProcessing.dmlssStatus === this.DMLSS_STATUS_CANCELLED)) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showRetractButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing
      && this.requestService.workflowDefinition
      && !this.requestService.workflowProcessing.isCompleted) {
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      const usersLevel: WorkflowLevelProcessing = this.requestService.getUsersWorkflowLevel();
      const levelAllowRetract: boolean = this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowRetract;
      if (!this.isRequestAtUsersLevel() && usersLevel && levelAllowRetract &&
        (usersLevel.status === WorkflowLevelStatus.FORCEDUP)) {
        showIt = true;
      }
    }
    return showIt;
  }

  public showReworkButton(): boolean {
    let showIt: boolean = false;
    if (this.requestService.workflowProcessing
      && this.requestService.workflowDefinition
      && !this.requestService.workflowProcessing.isCompleted) {
      const currentLevel = this.requestService.workflowProcessing.currentLevelId;
      const levelAllowRework: boolean = this.requestService.workflowDefinition.levelDefinitions[currentLevel].rules.allowRework;
      const currentStatus: string = this.requestService.workflowProcessing.currentStatus;
      if (levelAllowRework &&
        currentStatus !== WorkflowLevelStatus.REWORK &&
        currentStatus !== WorkflowLevelStatus.APPROVED && this.isRequestAtUsersLevel()) {
        showIt = true;
      }
    }
    return showIt;
  }

  public submitResume(): void {
    this.requestService.submitResume().subscribe();
  }

  public autoApproveMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      this.requestService.saveWorkflowProcess().subscribe();
    } else {
      this.requestService.workflowProcessing.levels[this.requestService.workflowProcessing.currentLevelId].autoApproveAfterReviews = false;
    }
  }

  public holdMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      if (this.utilService.isNullOrEmpty(this.requestService.comment)) {
        this.notificationService.errorMsg('A comment is required.');
        return;
      }
      this.requestService.submitHold().subscribe();
    }
    this.holdMessageBox.hideDialog();
  }

  public sendReworkMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      if (this.utilService.isNullOrEmpty(this.requestService.comment)) {
        this.notificationService.errorMsg('A comment is required.');
        return;
      }
      this.requestService.submitRework().subscribe();
    }
    this.sendReworkMessageBox.hideDialog();
  }

  public rejectMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      if (this.utilService.isNullOrEmpty(this.requestService.comment)) {
        this.notificationService.errorMsg('A comment is required.');
        return;
      }
      this.requestService.submitReject().subscribe(successful => {
        if (successful) {
          this.navigationService.navigateToState(RouteConstants.EQUIPMENT_REQUESTS);
        }
      });
    }
    this.rejectMessageBox.hideDialog();
  }

  public sendReviewReworkMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      if (this.utilService.isNullOrEmpty(this.requestService.comment)) {
        this.notificationService.errorMsg('A comment is required.');
        return;
      }
      this.requestService.setReviewStatus(ReviewStatus.REWORK);
    }
    this.sendReviewReworkMessageBox.hideDialog();
  }

  public retractMessageBoxButtonClicked(value: string): void {
    if (value === 'OK') {
      this.requestService.submitRetract().subscribe();
    }
  }

}
