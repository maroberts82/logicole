import {AfterViewInit, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Attachment, MessageBoxConfiguration} from '@lc-app-models';
import {LoginService, NotificationService} from '@lc-services/*';
import {UserRequestManagementService} from '../../../services/user-request-management.service';
import {UserRequirement} from '../../../../models/user-requirement.model';
import {NgControl, NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {UserRequestRequirementsService} from '../../../services/user-request-requirements.service';
import {UserRequestApiService} from '../../../services/user-request-api.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {UserRequestParticipant} from '../../../models/user-request-participant.model';
import {ContentConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-user-request-requirement-document-completion',
  templateUrl: './requirement-document-completion.component.html'
})
export class RequirementDocumentCompletionComponent implements OnInit, OnDestroy, AfterViewInit {

  @Input() public requirement: UserRequirement;
  @Input() public index: number;
  @Input() public candidateMode: boolean;
  @Input() public currentUserIsThePrimaryAccessManager: boolean;

  public requirementEdit: UserRequirement;
  public fileCompletionTemplate: Attachment;
  public attachedFile: Attachment;
  public panelCollapsed: boolean = false;
  public saving: boolean = false;
  public deleting: boolean = false;
  public editingRequirement: boolean = false;
  public currentUserIsTheSupervisor: boolean = false;
  public currentUserIsTheRequiringParty: boolean = false;
  public currentUserIsTheSupplyingParty: boolean = false;
  public selectedRequiredForId: string;
  public availableRequiredForOptions: { text: string, value: string }[] = [];
  public supervisor: UserRequestParticipant;

  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public constantDatePlaceholder: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;
  public minDate: Date = new Date();

  @ViewChild('documentCompletionRequirementForm')
  public documentCompletionRequirementForm: NgForm;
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
      if (this.requirement.completionTemplateAttachment) {
        this.fileCompletionTemplate = this.utilService.deepCopy(this.requirement.completionTemplateAttachment);
      }
      if (this.requirement.attachment) {
        this.attachedFile = this.utilService.deepCopy(this.requirement.attachment);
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
        this.attachedFile = null;
      } else {
        this.attachedFile = this.utilService.deepCopy(this.requirement.attachment);
      }
      if (!this.requirement.completionTemplateAttachment) {
        this.fileCompletionTemplate = null;
      } else {
        this.fileCompletionTemplate = this.utilService.deepCopy(this.requirement.completionTemplateAttachment);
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

  public editRequirement(): void {
    this.syncRequirements();
    this.availableRequiredForOptions = this.userRequestRequirementsService.getAvailableRequiredForOptions();
    this.editingRequirement = true;
    this.userRequestRequirementsService.editingAnyRequirement = true;
    this.panelCollapsed = false;
  }

  public cancelRequirementEdit(): void {
    if (!this.requirement.completionTemplateAttachment) {
      this.notificationService.errorMsg('Document to be Completed is required. Please upload a file.');
    } else {
      this.editingRequirement = false;
      this.userRequestRequirementsService.editingAnyRequirement = false;
      this.syncRequirements();
    }
  }

  public saveTemplateAttachment(attachment: Attachment): void {
    this.saving = true;
    this.requirementEdit.completionTemplateAttachment = attachment;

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

  public removeTemplateAttachment(fileId: string): void {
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

  public determineWhichAttachmentSave(attachment: Attachment): void {
    if (this.candidateMode) {
      this.saveAttachmentForCandidate(attachment);
    } else {
      this.saveAttachment(attachment);
    }
  }

  public saveAttachment(attachment: Attachment): void {
    this.saving = true;
    this.requirementEdit.attachment = attachment;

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

  public saveAttachmentForCandidate(attachment: Attachment): void {
    this.saving = true;
    this.requirementEdit.attachment = attachment;

    this.userRequestApiService.saveUserRequestRequirementAttachmentForCandidate(this.userRequestManagementService.userRequest.id, this.requirementEdit)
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

  public determineWhichAttachmentRemove(fileId: string): void {
    if (this.candidateMode) {
      this.removeAttachmentForCandidate(fileId);
    } else {
      this.removeAttachment(fileId);
    }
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

  public removeAttachmentForCandidate(fileId: string): void {
    this.deleting = true;
    this.userRequestApiService.removeUserRequestRequirementAttachmentForCandidate(this.userRequestManagementService.userRequest.id, this.requirement.id, fileId)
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

  public saveRequirement(): void {
    this.saving = true;
    if (!this.requirement.completionTemplateAttachment) {
      this.notificationService.errorMsg('Document to be Completed is required. Please upload a file.');
      this.saving = false;
    } else if (this.requirementEdit.isExpiringRequirement && this.utilService.isNullOrEmpty(this.requirementEdit.expirationDate)
      && this.requirement.status === this.userRequestRequirementsService.REQUIREMENT_VERIFIED) {
      this.notificationService.errorMsg('Expiration Date must be provided');
      this.saving = false;
    } else if (this.documentCompletionRequirementForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.documentCompletionRequirementForm));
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
    } else if (!this.requirement.attachment) {
      this.notificationService.errorMsg('Completed Document is required.');
      this.saving = false;
    } else if (!this.requirement.completionTemplateAttachment) {
      this.notificationService.errorMsg('Document to be Completed is required.');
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

  public isTemplateAttachmentReadOnly(): boolean {
    return (!this.editingRequirement && !this.currentUserIsTheSupplyingParty && (!this.userRequestRequirementsService.isCurrentUserAParticipant()
            || !this.requirement.completionTemplateAttachment))
      || (this.editingRequirement
        && ((this.requirementName != null && this.requirementName.invalid)
          || (this.requiredFor != null && this.requiredFor.invalid)
          || (this.requirementInstructions != null && this.requirementInstructions.invalid)))
      || (!this.editingRequirement && !this.requirement.completionTemplateAttachment
        && (this.currentUserIsTheRequiringParty || this.currentUserIsThePrimaryAccessManager))
      || (this.candidateMode && !this.requirement.completionTemplateAttachment);
  }

  public allowTemplateAttachmentRemoval(): boolean {
    return (this.currentUserIsTheRequiringParty || this.currentUserIsThePrimaryAccessManager)
      && this.requirement.status !== this.userRequestRequirementsService.REQUIREMENT_PENDING_VERIFICATION
      && this.requirement.status !== this.userRequestRequirementsService.REQUIREMENT_VERIFIED
      && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState();
  }

  public isAttachmentReadOnly(): boolean {
    return (!this.currentUserIsTheSupplyingParty && (!this.userRequestRequirementsService.isCurrentUserAParticipant()
            || !this.requirement.attachment))
      || (!this.candidateMode
        && ((this.currentUserIsTheRequiringParty || this.currentUserIsThePrimaryAccessManager || this.currentUserIsTheSupervisor)
          && !this.currentUserIsTheSupplyingParty
          && !this.requirement.attachment))
      || (this.candidateMode && (this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL
        && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL))
      || !this.requirement.completionTemplateAttachment
      || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.PRESUBMITTAL_LABEL;
  }

  public allowAttachmentRemoval(): boolean {
    return this.currentUserIsTheSupplyingParty
      && this.requirement.status !== this.userRequestRequirementsService.REQUIREMENT_PENDING_VERIFICATION
      && this.requirement.status !== this.userRequestRequirementsService.REQUIREMENT_VERIFIED
      && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState()
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.PRESUBMITTAL_LABEL;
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

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
