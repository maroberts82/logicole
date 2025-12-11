import {AfterViewInit, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoginService, NotificationService} from '@lc-services/*';
import {UserRequirement} from '../../../../models/user-requirement.model';
import {NgControl, NgForm} from '@angular/forms';
import {UserRequestManagementService} from '../../../services/user-request-management.service';
import {Attachment, MessageBoxConfiguration} from '@lc-app-models';
import {UtilService} from '../../../../../../services/util.service';
import {UserRequestRequirementsService} from '../../../services/user-request-requirements.service';
import {UserRequestApiService} from '../../../services/user-request-api.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ContentConstants} from '../../../../../../constants';
import {UserRequestParticipant} from '../../../models/user-request-participant.model';

@Component({
  selector: 'lc-user-request-requirement-review-and-acknowledge',
  templateUrl: './requirement-review-and-acknowledge.component.html'
})
export class RequirementReviewAndAcknowledgeComponent implements OnInit, OnDestroy, AfterViewInit {

  @Input() public requirement: UserRequirement;
  @Input() public index: number;
  @Input() public candidateMode: boolean;
  @Input() public currentUserIsThePrimaryAccessManager: boolean;

  public requirementEdit: UserRequirement;
  public attachment: Attachment;
  public panelCollapsed: boolean = false;
  public saving: boolean = false;
  public deleting: boolean = false;
  public editingRequirement: boolean = false;
  public currentUserIsTheSupervisor: boolean = false;
  public currentUserIsTheRequiringParty: boolean = false;
  public currentUserIsTheSupplyingParty: boolean = false;
  public supervisor: UserRequestParticipant;
  public selectedRequiredForId: string;
  public availableRequiredForOptions: { text: string, value: string }[] = [];

  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public constantDatePlaceholder: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;
  public minDate: Date = new Date();

  @ViewChild('reviewAcknowledgeRequirementForm')
  public reviewAcknowledgeRequirementForm: NgForm;
  @ViewChild('requirementName')
  public requirementName: NgControl;
  @ViewChild('requiredFor')
  public requiredFor: NgControl;
  @ViewChild('requirementInstructions')
  public requirementInstructions: NgControl;
  @ViewChild('removeConfirmMessageBox', { static: true })
  public removeConfirmMessageBox: LcMessageBoxComponent;
  public removeConfirmMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public loginService: LoginService,
              private notificationService: NotificationService,
              private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              public userRequestRequirementsService: UserRequestRequirementsService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.determineSupervisor();
    this.determineIfCurrentUserIsSupplyingOrRequiringParty();
    this.syncRequirements();
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.availableRequiredForOptions = this.userRequestRequirementsService.getAvailableRequiredForOptions();
    } else {
      if (this.requirement.supplyingParty.participantType === this.userRequestManagementService.PARTICIPANT_CANDIDATE) {
        this.selectedRequiredForId = this.userRequestManagementService.PARTICIPANT_CANDIDATE;
      } else {
        this.selectedRequiredForId = this.requirement.supplyingParty.userProfileRef.id;
      }

      if (this.requirement.attachment) {
        this.attachment = this.utilService.deepCopy(this.requirement.attachment);
      }
    }
  }

  public ngAfterViewInit() {
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      setTimeout(() => {
        this.editingRequirement = true;
        this.userRequestRequirementsService.editingAnyRequirement = true;
      });
    }
  }

  private syncRequirements(newRequirement?: UserRequirement): void {
    if (!this.utilService.isNullOrEmpty(newRequirement)) {
      this.requirement = newRequirement;
      if (!this.requirement.attachment) {
        this.attachment = null;
      } else {
        this.attachment = this.utilService.deepCopy(this.requirement.attachment);
      }
      this.userRequestRequirementsService.setRequirementFields(this.requirement, this.index);
      this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
    }
    this.requirementEdit = this.utilService.deepCopy(this.requirement);
  }

  private determineIfCurrentUserIsSupplyingOrRequiringParty(): void {
    if (this.candidateMode) {
      this.currentUserIsTheRequiringParty = false;
      this.currentUserIsTheSupplyingParty = true;
    } else {
      this.currentUserIsTheRequiringParty = (this.requirement.requiringParty != null
        && this.requirement.requiringParty.userProfileRef.id === this.loginService.getCurrentUser().profile.id)
        || this.utilService.isNullOrEmpty(this.requirement.requiringParty.userProfileRef.id);

      this.currentUserIsTheSupplyingParty = this.requirement.supplyingParty != null
        && this.requirement.supplyingParty.userProfileRef.id === this.loginService.getCurrentUser().profile.id;
    }
  }

  private determineSupervisor(): void {
    for (const participant of this.userRequestManagementService.userRequest.participants) {
      if (participant.participantType === this.userRequestManagementService.PARTICIPANT_SUPERVISOR) {
        this.supervisor = participant;
      }
    }
    this.isCurrentUserSupervisor();
  }

  private isCurrentUserSupervisor(): void {
    this.currentUserIsTheSupervisor = this.supervisor != null
      && this.loginService.getCurrentUser() != null
      && this.loginService.getCurrentUser().profile != null
      && this.loginService.getCurrentUser().profile.id === this.supervisor.userProfileRef.id;
  }

  public editRequirement(): void {
    this.syncRequirements();
    this.availableRequiredForOptions = this.userRequestRequirementsService.getAvailableRequiredForOptions();
    this.editingRequirement = true;
    this.userRequestRequirementsService.editingAnyRequirement = true;
    this.panelCollapsed = false;
  }

  public cancelRequirementEdit(): void {
    if (this.requirementEdit.acknowledgementContentType === this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
      && !this.requirement.attachment) {
      this.notificationService.errorMsg('File is required. Please upload a file.');
    } else if (this.requirement.acknowledgementContentType === this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
      && this.requirementEdit.acknowledgementContentType !== this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
      && !this.requirement.attachment) {
      this.notificationService.errorMsg('File is required. Please upload a file or save to change Content type.');
    } else {
      this.editingRequirement = false;
      this.userRequestRequirementsService.editingAnyRequirement = false;
      this.syncRequirements();
    }
  }

  public getUrl() {
    const url: string = this.requirement.acceptanceUrl.toUpperCase();
    if (url.search('HTTP') === -1) {
      return 'https://' + this.requirement.acceptanceUrl;
    } else {
      return this.requirement.acceptanceUrl;
    }
  }

  public determineWhichAcknowledgementSave(): void {
    if (this.candidateMode) {
      this.requirementAcknowledgedForCandidate();
    } else {
      this.requirementAcknowledged();
    }
  }

  public requirementAcknowledged(): void {
    this.saving = true;
    this.userRequestApiService.acknowledgeTextRequirement(this.requirement.id, this.requirement.isAcknowledged)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.saving = false;
      }, () => {
        this.requirement.isAcknowledged = !this.requirement.isAcknowledged;
        this.saving = false;
      });
  }

  public requirementAcknowledgedForCandidate(): void {
    this.saving = true;
    this.userRequestApiService.acknowledgeTextRequirementForCandidate(this.userRequestManagementService.userRequest.id, this.requirement.id, this.requirement.isAcknowledged)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.saving = false;
      }, () => {
        this.requirement.isAcknowledged = !this.requirement.isAcknowledged;
        this.saving = false;
      });
  }

  public determineWhichCompletionSave(): void {
    if (this.candidateMode) {
      this.completeRequirementForCandidate();
    } else {
      this.completeRequirement();
    }
  }

  public completeRequirement(): void {
    this.saving = true;
    this.userRequestApiService.completeUserRequestRequirement(this.userRequestManagementService.userRequest.id, this.requirement.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.notificationService.successMsg('Requirement was successfully completed');
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.saving = false;
      }, () => {
        this.saving = false;
      });
  }

  public completeRequirementForCandidate(): void {
    this.saving = true;
    this.userRequestApiService.completeUserRequestRequirementForCandidate(this.userRequestManagementService.userRequest.id, this.requirement.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.notificationService.successMsg('Requirement was successfully completed');
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.saving = false;
      }, () => {
        this.saving = false;
      });
  }

  public determineWhichReworkSave(): void {
    if (this.candidateMode) {
      this.reworkRequirementForCandidate();
    } else {
      this.reworkRequirement();
    }
  }

  public reworkRequirement(): void {
    this.saving = true;
    this.userRequestApiService.reworkUserRequestRequirement(this.userRequestManagementService.userRequest.id, this.requirement.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.notificationService.successMsg('Requirement is now ready for rework');
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
        this.saving = false;
      }, () => {
        this.saving = false;
      });
  }

  public reworkRequirementForCandidate(): void {
    this.saving = true;
    this.userRequestApiService.reworkUserRequestRequirementForCandidate(this.userRequestManagementService.userRequest.id, this.requirement.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.notificationService.successMsg('Requirement is now ready for rework');
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
        this.saving = false;
      }, () => {
        this.saving = false;
      });
  }

  public verifyRequirement(): void {
    this.saving = true;
    if (this.requirement.isExpiringRequirement && this.utilService.isNullOrEmpty(this.requirement.expirationDate)) {
      this.notificationService.errorMsg('Expiration Date must be provided');
      this.saving = false;
    } else if (this.requirement.acknowledgementContentType === this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
      && !this.requirement.attachment) {
      this.notificationService.errorMsg('File is required. Please upload a file.');
      this.saving = false;
    } else {
      this.userRequestApiService.verifyUserRequestRequirement(this.userRequestManagementService.userRequest.id, this.requirement.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((requirement: UserRequirement) => {
          this.syncRequirements(requirement);
          this.notificationService.successMsg('Requirement was successfully verified');
          this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
          this.saving = false;
        }, () => {
          this.saving = false;
        });
    }
  }

  public saveRequirement(): void {
    this.saving = true;
    if (this.requirementEdit.acknowledgementContentType === this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
      && !this.requirement.attachment) {
      this.notificationService.errorMsg('File is required. Please upload a file.');
      this.saving = false;
    } else if (this.requirementEdit.isExpiringRequirement && this.utilService.isNullOrEmpty(this.requirementEdit.expirationDate)
      && this.requirement.status === this.userRequestRequirementsService.REQUIREMENT_VERIFIED) {
      this.notificationService.errorMsg('Expiration Date must be provided');
      this.saving = false;
    } else if (this.reviewAcknowledgeRequirementForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.reviewAcknowledgeRequirementForm));
      this.saving = false;
    } else {
      if (this.selectedRequiredForId === this.userRequestManagementService.PARTICIPANT_CANDIDATE) {
        this.requirementEdit.supplyingParty.participantType = this.selectedRequiredForId;
        this.requirementEdit.supplyingParty.userProfileRef.id = null;
      } else {
        this.requirementEdit.supplyingParty.userProfileRef.id = this.selectedRequiredForId;
        this.requirementEdit.supplyingParty.participantType = null;
      }

      this.userRequestApiService.saveUserRequestRequirement(this.userRequestManagementService.userRequest.id, this.requirementEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe((requirement: UserRequirement) => {
          this.syncRequirements(requirement);
          this.notificationService.successMsg('User Request Requirement saved successfully.');
          this.determineIfCurrentUserIsSupplyingOrRequiringParty();
          this.editingRequirement = false;
          this.userRequestRequirementsService.editingAnyRequirement = false;
          this.saving = false;
        }, () => {
          this.saving = false;
        });
    }
  }

  public deleteRequirementConfirm(): void {
    this.removeConfirmMessageBox.showDialog();
  }

  public deleteRequirement(buttonClickedValue: string): void {
    if (buttonClickedValue === 'Yes') {
      this.deleting = true;
      if (this.utilService.isNullOrEmpty(this.requirement.id)) {
        this.requirement = null;
        this.userRequestManagementService.userRequest.requirements.splice(this.index, 1);
        this.deleting = false;
        this.editingRequirement = false;
        this.userRequestRequirementsService.editingAnyRequirement = false;
      } else {
        this.userRequestApiService.deleteUserRequestRequirement(this.userRequestManagementService.userRequest.id, this.requirement.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.requirement = null;
            this.userRequestManagementService.userRequest.requirements.splice(this.index, 1);
            this.notificationService.successMsg('Requirement was successfully removed');
            this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
            this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
            this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
            this.deleting = false;
            this.editingRequirement = false;
            this.userRequestRequirementsService.editingAnyRequirement = false;
          }, () => {
            this.editingRequirement = false;
            this.userRequestRequirementsService.editingAnyRequirement = false;
            this.deleting = false;
          });
      }
    }
  }

  public canAcknowledgeOrUnacknowledge(): boolean {
    return (this.requirement.acknowledgementContentType === this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
      ? this.requirement.attachment : true)
      && (this.userRequestRequirementsService.canCompleteRequirement(this.requirement, this.candidateMode, this.currentUserIsTheSupplyingParty)
        || this.userRequestRequirementsService.canUncompleteRequirement(this.requirement, this.candidateMode, this.currentUserIsTheSupplyingParty));
  }

  public isAttachmentReadOnly(): boolean {
    return (!this.editingRequirement && !this.currentUserIsTheSupplyingParty && (!this.userRequestRequirementsService.isCurrentUserAParticipant()
            || !this.requirement.attachment))
      || (this.editingRequirement
        && ((this.requirementName != null && this.requirementName.invalid)
          || (this.requiredFor != null && this.requiredFor.invalid)
          || (this.requirementInstructions != null && this.requirementInstructions.invalid)))
      || (!this.editingRequirement
        && (this.currentUserIsTheRequiringParty || this.currentUserIsThePrimaryAccessManager)
        && !this.requirement.attachment)
      || (this.candidateMode && !this.requirement.attachment);
  }

  public allowAttachmentRemoval(): boolean {
    return (this.currentUserIsTheRequiringParty || this.currentUserIsThePrimaryAccessManager)
      && this.requirement.status !== this.userRequestRequirementsService.REQUIREMENT_PENDING_VERIFICATION
      && this.requirement.status !== this.userRequestRequirementsService.REQUIREMENT_VERIFIED
      && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState();
  }

  public saveAttachment(attachment: Attachment): void {
    this.saving = true;
    this.requirementEdit.attachment = attachment;

    if (this.selectedRequiredForId === this.userRequestManagementService.PARTICIPANT_CANDIDATE) {
      this.requirementEdit.supplyingParty.participantType = this.selectedRequiredForId;
      this.requirementEdit.supplyingParty.userProfileRef.id = null;
    } else {
      this.requirementEdit.supplyingParty.userProfileRef.id = this.selectedRequiredForId;
      this.requirementEdit.supplyingParty.participantType = null;
    }

    this.userRequestApiService.saveUserRequestRequirementAttachment(this.userRequestManagementService.userRequest.id, this.requirementEdit)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.notificationService.successMsg('Attachment was successfully saved');
        this.determineIfCurrentUserIsSupplyingOrRequiringParty();
        this.saving = false;
      }, () => {
        this.saving = false;
      });
  }

  public removeAttachment(fileId: string): void {
    this.deleting = true;
    this.userRequestApiService.removeUserRequestRequirementAttachment(this.userRequestManagementService.userRequest.id, this.requirement.id, fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirement: UserRequirement) => {
        this.syncRequirements(requirement);
        this.notificationService.successMsg('Attachment was successfully removed');
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.deleting = false;
      }, () => {
        this.deleting = false;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
