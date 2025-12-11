import {Injectable} from '@angular/core';
import {UserRequest} from '../models/user-request.model';
import {UserRequirement} from '../../models/user-requirement.model';
import {UserRequestManagementService} from './user-request-management.service';
import {UserRequestParticipant} from '../models/user-request-participant.model';
import {LoginService} from '../../../../services/core';
import {UtilService} from '../../../../services/util.service';
import {UserRequirementStatus} from '../../enums/user-requirement-status.enum';
import {UserRequirementContentType} from '../../enums/user-requirement-content-type.enum';
import {UserRequirementType} from '../../enums/user-requirement-type.enum';

@Injectable()
export class UserRequestRequirementsService {

  public editingAnyRequirement: boolean = false;
  public allRequirementsCompleted: boolean = true;
  public allRequirementsVerified: boolean = true;

  public REQUIREMENT_PENDING_COMPLETION: string = UserRequirementStatus.PENDING_COMPLETION;
  public REQUIREMENT_PENDING_VERIFICATION: string = UserRequirementStatus.PENDING_VERIFICATION;
  public REQUIREMENT_VERIFIED: string = UserRequirementStatus.VERIFIED;

  public REQUIREMENT_TYPE_TEXT_ACKNOWLEDGEMENT: string = UserRequirementType.TEXT_ACKNOWLEDGEMENT;
  public REQUIREMENT_TYPE_DOCUMENT_COMPLETION: string = UserRequirementType.DOCUMENT_COMPLETION;
  public REQUIREMENT_TYPE_FILE_UPLOAD: string = UserRequirementType.FILE_UPLOAD;

  public REQUIREMENT_CONTENT_TEXT: string = UserRequirementContentType.TEXT;
  public REQUIREMENT_CONTENT_URL: string = UserRequirementContentType.URL;
  public REQUIREMENT_CONTENT_FILE: string = UserRequirementContentType.FILE;

  constructor(private loginService: LoginService,
              public userRequestManagementService: UserRequestManagementService,
              private utilService: UtilService) {
  }

  public isCurrentUserAParticipant(): boolean {
    let isParticipant: boolean = false;
    if (this.userRequestManagementService.userRequest.participants != null && this.userRequestManagementService.userRequest.participants.length > 0) {
      for (const participant of this.userRequestManagementService.userRequest.participants) {
        if (this.loginService.getCurrentUser().profile.id === participant.userProfileRef.id) {
          isParticipant = true;
        }
      }
    }
    return isParticipant;
  }

  public editRequirementAllowed(requirement: UserRequirement, currentUserIsTheRequiringParty: boolean,
                                currentUserIsThePrimaryAccessManager: boolean, currentUserIsTheSupplyingParty: boolean): boolean {
    return (currentUserIsTheRequiringParty || currentUserIsThePrimaryAccessManager)
      && !currentUserIsTheSupplyingParty
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.CANCELLED_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.USER_DECLINED_LABEL;
  }

  public editNonExpirationFieldsAllowed(requirement: UserRequirement, currentUserIsTheRequiringParty: boolean,
                                        currentUserIsThePrimaryAccessManager: boolean, currentUserIsTheSupplyingParty: boolean): boolean {
    return (currentUserIsTheRequiringParty || currentUserIsThePrimaryAccessManager)
      && !currentUserIsTheSupplyingParty
      && requirement.status === this.REQUIREMENT_PENDING_COMPLETION
      && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState();
  }

  public canVerifyRequirement(requirement: UserRequirement, candidateMode: boolean, currentUserIsTheRequiringParty: boolean,
                              currentUserIsThePrimaryAccessManager: boolean, currentUserIsTheSupplyingParty: boolean): boolean {
    return requirement.status === this.REQUIREMENT_PENDING_VERIFICATION
      && !candidateMode
      && !currentUserIsTheSupplyingParty
      && (currentUserIsTheRequiringParty || currentUserIsThePrimaryAccessManager)
      && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState();
  }

  public canReworkRequirement(requirement: UserRequirement, candidateMode: boolean, currentUserIsTheRequiringParty: boolean,
                              currentUserIsThePrimaryAccessManager: boolean, currentUserIsTheSupplyingParty: boolean): boolean {
    return requirement.status === this.REQUIREMENT_VERIFIED
      && !candidateMode
      && !currentUserIsTheSupplyingParty
      && (currentUserIsTheRequiringParty || currentUserIsThePrimaryAccessManager)
      && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState();
  }

  public showNotVerifiedStatus(requirement: UserRequirement, candidateMode: boolean, currentUserIsTheRequiringParty: boolean,
                               currentUserIsThePrimaryAccessManager: boolean, currentUserIsTheSupplyingParty: boolean): boolean {
    return (requirement.status === this.REQUIREMENT_PENDING_COMPLETION || requirement.status === this.REQUIREMENT_PENDING_VERIFICATION)
      && (candidateMode
        || (requirement.requiringParty != null
          && (!currentUserIsTheRequiringParty && (!currentUserIsThePrimaryAccessManager || currentUserIsTheSupplyingParty)))
        || (requirement.status === this.REQUIREMENT_PENDING_COMPLETION
          && (currentUserIsTheRequiringParty || (currentUserIsThePrimaryAccessManager && !currentUserIsTheSupplyingParty)))
        || this.userRequestManagementService.userRequestIsInApprovedOrTerminalState());
  }

  public showVerifiedStatus(requirement: UserRequirement, candidateMode: boolean, currentUserIsTheRequiringParty: boolean,
                            currentUserIsThePrimaryAccessManager: boolean, currentUserIsTheSupplyingParty: boolean): boolean {
    return requirement.status === this.REQUIREMENT_VERIFIED
      && (candidateMode
        || (!currentUserIsTheRequiringParty && (!currentUserIsThePrimaryAccessManager || currentUserIsTheSupplyingParty))
        || this.userRequestManagementService.userRequestIsInApprovedOrTerminalState());
  }

  public canCompleteRequirement(requirement: UserRequirement, candidateMode: boolean,
                                currentUserIsTheSupplyingParty: boolean): boolean {
    return requirement.status === this.REQUIREMENT_PENDING_COMPLETION
      && ((candidateMode &&
        (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL
          || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL))
        || (!candidateMode && currentUserIsTheSupplyingParty && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState()
          && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.PRESUBMITTAL_LABEL));
  }

  public showNotCompletedStatus(requirement: UserRequirement, candidateMode: boolean,
                                currentUserIsTheSupplyingParty: boolean): boolean {
    return requirement.status === this.REQUIREMENT_PENDING_COMPLETION
      && ((candidateMode &&
        (this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL
          && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL))
        || (!candidateMode && !currentUserIsTheSupplyingParty));
  }

  public canUncompleteRequirement(requirement: UserRequirement, candidateMode: boolean,
                                  currentUserIsTheSupplyingParty: boolean): boolean {
    return requirement.status === this.REQUIREMENT_PENDING_VERIFICATION
      && ((candidateMode &&
        (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL
          || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL))
        || (!candidateMode && currentUserIsTheSupplyingParty && !this.userRequestManagementService.userRequestIsInApprovedOrTerminalState()));
  }

  public showCompletedStatus(requirement: UserRequirement, candidateMode: boolean,
                             currentUserIsTheSupplyingParty: boolean): boolean {
    return requirement.status === this.REQUIREMENT_VERIFIED
      || (requirement.status === this.REQUIREMENT_PENDING_VERIFICATION
      && ((candidateMode &&
          (this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL
            && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL))
        || (!candidateMode && !currentUserIsTheSupplyingParty)));
  }

  public getAvailableRequiredForOptions(): { text: string, value: string }[] {
    const participantsInUserRequest: UserRequestParticipant[] = [];
    let availableRequiredForOptions: { text: string, value: string }[];

    this.userRequestManagementService.userRequest.participants.forEach((participant: UserRequestParticipant) => {
      if (this.loginService.getCurrentUser().profile.id !== participant.userProfileRef.id) {
        participantsInUserRequest.push(participant);
      }
    });

    availableRequiredForOptions = participantsInUserRequest.map(participant => {
      return {
        text: participant.userProfileRef.fullName + ' - ' + participant.participantType,
        value: participant.userProfileRef.id
      };
    });

    if (!this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.firstName)
      && !this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.lastName)) {
      availableRequiredForOptions.push({
        text: this.userRequestManagementService.userRequest.lastName + ', '
          + this.userRequestManagementService.userRequest.firstName + ' - '
          + this.userRequestManagementService.PARTICIPANT_CANDIDATE,
        value: this.userRequestManagementService.PARTICIPANT_CANDIDATE
      });
    }
    return availableRequiredForOptions;
  }

  public determineIfAllRequirementsAreCompleted(): void {
    if (this.userRequestManagementService.userRequest.requirements != null && this.userRequestManagementService.userRequest.requirements.length > 0) {
      this.allRequirementsCompleted = true;
      for (const requirement of this.userRequestManagementService.userRequest.requirements) {
        if (requirement.status !== this.REQUIREMENT_PENDING_VERIFICATION) {
          this.allRequirementsCompleted = false;
          break;
        }
      }
    } else {
      this.allRequirementsCompleted = false;
    }
  }

  public determineIfAllRequirementsAreVerified(): void {
    if (this.userRequestManagementService.userRequest.requirements != null && this.userRequestManagementService.userRequest.requirements.length > 0) {
      this.allRequirementsVerified = true;
      for (const requirement of this.userRequestManagementService.userRequest.requirements) {
        if (requirement.status !== this.REQUIREMENT_VERIFIED) {
          this.allRequirementsVerified = false;
          break;
        }
      }
    } else {
      this.allRequirementsVerified = false;
    }
  }

  public setRequirementFields(newRequirement: UserRequirement, index: number): void {
    this.userRequestManagementService.userRequest.requirements[index].id = newRequirement.id;
    this.userRequestManagementService.userRequest.requirements[index].name = newRequirement.name;
    this.userRequestManagementService.userRequest.requirements[index].requirementType = newRequirement.requirementType;
    this.userRequestManagementService.userRequest.requirements[index].acceptanceText = newRequirement.acceptanceText;
    this.userRequestManagementService.userRequest.requirements[index].acceptanceUrl = newRequirement.acceptanceUrl;
    this.userRequestManagementService.userRequest.requirements[index].attachment = newRequirement.attachment;
    this.userRequestManagementService.userRequest.requirements[index].completionTemplateAttachment = newRequirement.completionTemplateAttachment;
    this.userRequestManagementService.userRequest.requirements[index].status = newRequirement.status;
    this.userRequestManagementService.userRequest.requirements[index].instructions = newRequirement.instructions;
    this.userRequestManagementService.userRequest.requirements[index].comments = newRequirement.comments;
    this.userRequestManagementService.userRequest.requirements[index].completedDate = newRequirement.completedDate;
    this.userRequestManagementService.userRequest.requirements[index].verifiedDate = newRequirement.verifiedDate;
    this.userRequestManagementService.userRequest.requirements[index]._metadata.createdDate = newRequirement._metadata.createdDate;
    this.userRequestManagementService.userRequest.requirements[index].requiringParty = newRequirement.requiringParty;
    this.userRequestManagementService.userRequest.requirements[index].supplyingParty = newRequirement.supplyingParty;
    this.userRequestManagementService.userRequest.requirements[index].isAcknowledged = newRequirement.isAcknowledged;
    this.userRequestManagementService.userRequest.requirements[index].acknowledgementContentType = newRequirement.acknowledgementContentType;
    this.userRequestManagementService.userRequest.requirements[index].isExpiringRequirement = newRequirement.isExpiringRequirement;
    this.userRequestManagementService.userRequest.requirements[index].expirationDate = newRequirement.expirationDate;
  }
}
