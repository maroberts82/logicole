import {Injectable} from '@angular/core';
import {UserRequest} from '../models/user-request.model';
import {UserRequestApiService} from './user-request-api.service';
import {UserRequestIdentificationUpdate} from '../models/user-request-identification-update';
import {ProfileService} from '@lc-services/*';
import {UserRequestParticipantDetails} from '../models/user-request-participant-details.model';
import {UtilService} from '../../../../services/util.service';
import {DatePipe} from '@angular/common';
import {LcDataWrapperComponent} from '@lc-common-components';
import {BehaviorSubject, Observable} from 'rxjs';
import {ProgressTimelineStep} from '../components/progress-timeline/progress-timeline-step.model';
import {UserRequestIdentificationComponent} from '../components/user-request-identification/user-request-identification.component';
import {ContentConstants} from '../../../../constants';
import {UserRequestAccessUpdate} from '../models/user-request-access-update';
import {UserRequestRolesUpdate} from '../models/user-request-roles-update';
import {UserRequestStatus} from '../enums/user-request-status.enum';
import {UserRequestParticipantTypes} from '../enums/user-request-participant-types.enum';
import {RoleRef} from '@lc-app-models';
import {UserAssignableRolesUpdate} from '../../models/user-assignable-roles-update';

@Injectable()
export class UserRequestManagementService {
  public userRequest: UserRequest;
  public userRequests: UserRequest[] = [];
  public participantDetails: UserRequestParticipantDetails [] = [];
  public loadingParticipantDetails: boolean = false;
  public userRequestsWrapperComponent: LcDataWrapperComponent;
  public participantListWrapperComponent: LcDataWrapperComponent;
  public candidateUserRequestNotFoundError: boolean = false;
  public candidateUserRequestCancelled: boolean = false;
  public candidateUserRequestRejected: boolean = false;
  public candidateUserRequestDeclined: boolean = false;
  public candidateUserRequestActivated: boolean = false;
  public sentForRequirementVerification: boolean = false;
  public documentTypes: string[] = [];
  public maxFileSize: number = 0;

  public PRESUBMITTAL_LABEL: string = UserRequestStatus.PRESUBMITTAL;
  public SUPERVISOR_FOR_REWORK_LABEL: string = UserRequestStatus.SENT_TO_SUPERVISOR_FOR_REWORK;
  public WITHDRAWN_FROM_ACCESS_MANAGER_LABEL: string = UserRequestStatus.WITHDRAWN_FROM_ACCESS_MANAGER;
  public ACCESS_MANAGER_REVIEW_LABEL: string = UserRequestStatus.SENT_TO_ACCESS_MANAGER_FOR_REVIEW;
  public WITHDRAWN_FROM_CANDIDATE_LABEL: string = UserRequestStatus.WITHDRAWN_FROM_CANDIDATE;
  public SENT_TO_CANDIDATE_LABEL: string = UserRequestStatus.SENT_TO_CANDIDATE_FOR_COMPLETION;
  public REQUIREMENT_VERIFICATION_LABEL: string = UserRequestStatus.REQUIREMENT_VERIFICATION;
  public APPROVED_BY_ACCESS_MANAGER_LABEL: string = UserRequestStatus.ACCESS_MANAGERS_APPROVED;
  public REJECTED_BY_ACCESS_MANAGER_LABEL: string = UserRequestStatus.ACCESS_MANAGERS_REJECTED;
  public ACTIVATED_LABEL: string = UserRequestStatus.ACTIVATED;
  public CANCELLED_LABEL: string = UserRequestStatus.CANCELLED;
  public USER_DECLINED_LABEL: string = UserRequestStatus.USER_DECLINED;

  public PARTICIPANT_CANDIDATE: string = UserRequestParticipantTypes.PARTICIPANT_CANDIDATE;
  public PARTICIPANT_SUPERVISOR: string = UserRequestParticipantTypes.PARTICIPANT_SUPERVISOR;
  public PARTICIPANT_PRIMARY_ACCESS_MANAGER: string = UserRequestParticipantTypes.PARTICIPANT_PRIMARY_ACCESS_MANAGER;
  public PARTICIPANT_ACCESS_MANAGER: string = UserRequestParticipantTypes.PARTICIPANT_ACCESS_MANAGER;
  public PARTICIPANT_ACCESS_REVIEWER: string = UserRequestParticipantTypes.PARTICIPANT_ACCESS_REVIEWER;

  public progressTimelineSteps: Array<ProgressTimelineStep> = [
    { name: 'created',
      label: 'Created',
      title: this.PRESUBMITTAL_LABEL,
      subTitles: [this.SUPERVISOR_FOR_REWORK_LABEL,
        this.WITHDRAWN_FROM_ACCESS_MANAGER_LABEL,
        this.REJECTED_BY_ACCESS_MANAGER_LABEL,
        this.CANCELLED_LABEL,
        this.USER_DECLINED_LABEL]},
    { name: 'submitted',
      label: 'Submitted',
      title: this.ACCESS_MANAGER_REVIEW_LABEL,
      subTitles: [this.WITHDRAWN_FROM_CANDIDATE_LABEL,
        this.REJECTED_BY_ACCESS_MANAGER_LABEL,
        this.CANCELLED_LABEL,
        this.USER_DECLINED_LABEL]},
    { name: 'candidate',
      label: 'With Candidate',
      title: this.SENT_TO_CANDIDATE_LABEL,
      subTitles: [this.REJECTED_BY_ACCESS_MANAGER_LABEL,
        this.CANCELLED_LABEL,
        this.USER_DECLINED_LABEL]},
    { name: 'verification',
      label: 'Verification',
      title: this.REQUIREMENT_VERIFICATION_LABEL,
      subTitles: [this.REJECTED_BY_ACCESS_MANAGER_LABEL,
        this.CANCELLED_LABEL,
        this.USER_DECLINED_LABEL]},
    { name: 'approved',
      label: 'Approved',
      title: this.APPROVED_BY_ACCESS_MANAGER_LABEL,
      subTitles: [this.REJECTED_BY_ACCESS_MANAGER_LABEL,
        this.CANCELLED_LABEL,
        this.USER_DECLINED_LABEL]},
    { name: 'activated',
      label: 'Activated',
      title: this.ACTIVATED_LABEL,
      subTitles: []}
  ];

  public refreshUserRequestScope$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshUserRequestManagementTableData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public clickedOnDashboardStat: boolean;
  public clickedOnDashboardStatStatus: string;

  constructor(private datePipe: DatePipe,
              private profileService: ProfileService,
              private userRequestApiService: UserRequestApiService,
              private utilService: UtilService) {
  }

  public isWithSupervisorInitially(): boolean {
    return this.userRequest == null ? false : this.userRequest.state === this.PRESUBMITTAL_LABEL
      || this.userRequest.state === this.SUPERVISOR_FOR_REWORK_LABEL
      || this.userRequest.state === this.WITHDRAWN_FROM_ACCESS_MANAGER_LABEL;
  }

  public isWithAccessManagerInitially(): boolean {
    return this.userRequest == null ? false : this.userRequest.state === this.ACCESS_MANAGER_REVIEW_LABEL
      || this.userRequest.state === this.WITHDRAWN_FROM_CANDIDATE_LABEL;
  }

  public isWithCandidate(): boolean {
    return this.userRequest == null ? false : this.userRequest.state === this.SENT_TO_CANDIDATE_LABEL;
  }

  public userRequestIsInApprovedOrTerminalState(): boolean {
    return this.userRequest == null
      || this.userRequest.state === this.APPROVED_BY_ACCESS_MANAGER_LABEL
      || this.userRequest.state === this.ACTIVATED_LABEL
      || this.userRequest.state === this.REJECTED_BY_ACCESS_MANAGER_LABEL
      || this.userRequest.state === this.CANCELLED_LABEL
      || this.userRequest.state === this.USER_DECLINED_LABEL;
  }

  public viewUserRequest(userRequest: UserRequest): void {
    this.userRequest = userRequest;
  }

  public saveNewUserRequest(userRequestUpdate: UserRequest): Observable<UserRequest> {
    const userRequestIdentificationUpdate: UserRequestIdentificationUpdate = this.createUserRequestIdentificationUpdate(userRequestUpdate);
    return this.userRequestApiService.saveNewUserRequest(userRequestIdentificationUpdate);
  }

  public saveUserRequestIdentification(userRequestUpdate: UserRequest): Observable<UserRequest> {
    const userRequestIdentificationUpdate: UserRequestIdentificationUpdate = this.createUserRequestIdentificationUpdate(userRequestUpdate);
    return this.userRequestApiService.saveUserRequestIdentification(userRequestIdentificationUpdate);
  }

  public saveUserRequestIdentificationForCandidate(userRequestUpdate: UserRequest): Observable<UserRequest> {
    const userRequestIdentificationUpdate: UserRequestIdentificationUpdate = this.createUserRequestIdentificationUpdate(userRequestUpdate);
    return this.userRequestApiService.saveUserRequestIdentificationForCandidate(userRequestIdentificationUpdate);
  }

  public saveUserRequestAccess(userRequestUpdate: UserRequest): Observable<UserRequest> {
    const userRequestAccessUpdate: UserRequestAccessUpdate = this.createUserRequestAccessUpdate(userRequestUpdate);
    return this.userRequestApiService.saveUserRequestAccess(userRequestAccessUpdate);
  }

  public saveUserRequestRoles(userRequestId: string, roles: RoleRef[]): Observable<UserRequest> {
    const userRequestRolesUpdate: UserRequestRolesUpdate = this.createUserRequestRolesUpdate(userRequestId, roles);
    return this.userRequestApiService.saveUserRequestRoles(userRequestRolesUpdate);
  }

  public saveUserRequestAssignableRoles(userRequestId: string, isAllAssignableRoles: boolean, assignableRoles: RoleRef[]): Observable<UserRequest> {
    const userRequestAssignableRolesUpdate: UserAssignableRolesUpdate = this.createUserRequestAssignableRolesUpdate(userRequestId, isAllAssignableRoles, assignableRoles);
    return this.userRequestApiService.saveUserRequestAssignableRoles(userRequestAssignableRolesUpdate);
  }

  public getParticipantDetails(): void  {
    this.loadingParticipantDetails = true;
    this.userRequestApiService.getUserRequestParticipantDetails(this.userRequest.id)
      .subscribe((participants: UserRequestParticipantDetails[]) => {
      this.participantDetails = participants;
      this.participantDetails.forEach(participant => {
        if (participant.participantType === this.PARTICIPANT_PRIMARY_ACCESS_MANAGER) {
          participant.isPrimaryAccessManagerAsString = 'Primary';
        } else {
          participant.isPrimaryAccessManagerAsString = '';
        }
      });
      this.participantListWrapperComponent.populateDataList(this.participantDetails);
      this.loadingParticipantDetails = false;
    }, () => {
      this.loadingParticipantDetails = false;
    });
  }

  private createUserRequestIdentificationUpdate(userRequest: UserRequest): UserRequestIdentificationUpdate {
    const identificationUpdate: UserRequestIdentificationUpdate = <UserRequestIdentificationUpdate>{};
    identificationUpdate.id = userRequest.id;
    identificationUpdate.pkiDn = userRequest.pkiDn;
    identificationUpdate.email = userRequest.email;
    identificationUpdate.firstName = userRequest.firstName;
    identificationUpdate.lastName = userRequest.lastName;
    identificationUpdate.profileName = userRequest.profileName;
    identificationUpdate.phoneNumbers = userRequest.phoneNumbers;
    identificationUpdate.expirationDate = userRequest.expirationDate;
    identificationUpdate.profileExpirationDate = userRequest.profileExpirationDate;
    identificationUpdate.reasonForAccess = userRequest.reasonForAccess;
    return identificationUpdate;
  }

  private createUserRequestAccessUpdate(userRequest: UserRequest): UserRequestAccessUpdate {
    const accessUpdate: UserRequestAccessUpdate = <UserRequestAccessUpdate>{};
    accessUpdate.id = userRequest.id;
    accessUpdate.nodeTypeRef = userRequest.nodeTypeRef;
    accessUpdate.scopeNodeRefs = userRequest.scopeNodeRefs;
    return accessUpdate;
  }

  private createUserRequestRolesUpdate(userRequestId: string, roles: RoleRef[]): UserRequestRolesUpdate {
    const rolesUpdate: UserRequestRolesUpdate = <UserRequestRolesUpdate>{};
    rolesUpdate.id = userRequestId;
    rolesUpdate.roleRefs = roles;
    return rolesUpdate;
  }

  private createUserRequestAssignableRolesUpdate(userRequestId: string, isAllAssignableRoles: boolean, assignableRoles: RoleRef[]): UserAssignableRolesUpdate {
    const assignableRolesUpdate: UserAssignableRolesUpdate = <UserAssignableRolesUpdate>{};
    assignableRolesUpdate.id = userRequestId;
    assignableRolesUpdate.assignableRoleRefs = assignableRoles;
    assignableRolesUpdate.isAllAssignableRoles = isAllAssignableRoles;
    if (assignableRolesUpdate.isAllAssignableRoles == null) {
      assignableRolesUpdate.isAllAssignableRoles = false;
    }
    return assignableRolesUpdate;
  }

  public isIdentificationPanelValid(userRequestIdentificationComponent: UserRequestIdentificationComponent, isInEditMode: boolean): boolean {
    let isValid = false;
    if (isInEditMode) {
      if (userRequestIdentificationComponent != null
        && userRequestIdentificationComponent.userRequestIdentificationForm != null
        && userRequestIdentificationComponent.userRequestIdentificationForm.valid) {
        isValid = true;
      }
    } else {
      if (this.userRequest == null) {
        return isValid;
      }

      isValid = !this.utilService.isNullOrEmpty(this.userRequest.profileName)
        && !this.utilService.isNullOrEmpty(this.userRequest.profileExpirationDate)
        && new Date(this.userRequest.profileExpirationDate) >= new Date()
        && !this.utilService.isNullOrEmpty(this.userRequest.firstName)
        && !this.utilService.isNullOrEmpty(this.userRequest.lastName)
        && !this.utilService.isNullOrEmpty(this.userRequest.email)
        && (!this.utilService.isNullOrEmpty(this.userRequest.phoneNumbers) && this.userRequest.phoneNumbers.length > 0 && !this.utilService.isNullOrEmpty(this.userRequest.phoneNumbers[0].value))
        && !this.utilService.isNullOrEmpty(this.userRequest.reasonForAccess);
    }
    return isValid;
  }

  public formatDates(userRequest: UserRequest): UserRequest {
    userRequest.expirationDateFormatForSort =
      !this.utilService.isNullOrEmpty(userRequest.expirationDate) ? this.utilService.formatDateToCompare(userRequest.expirationDate) : null;
    userRequest.expirationDateFormatted = this.datePipe.transform(userRequest.expirationDate, ContentConstants.FORMAT_DATE);
    userRequest.expirationDateFormatForCsv = !this.utilService.isNullOrEmpty(userRequest.expirationDate)
      ? new Date(userRequest.expirationDate).toString() : null;

    userRequest.profileExpirationDateFormatForSort =
      !this.utilService.isNullOrEmpty(userRequest.profileExpirationDate) ? this.utilService.formatDateToCompare(userRequest.profileExpirationDate) : null;
    userRequest.profileExpirationDateFormatted = this.datePipe.transform(userRequest.profileExpirationDate, ContentConstants.FORMAT_DATE);
    userRequest.profileExpirationDateFormatForCsv = !this.utilService.isNullOrEmpty(userRequest.profileExpirationDate)
      ? new Date(userRequest.profileExpirationDate).toString() : null;

    userRequest.createdDateFormatForSort = (!this.utilService.isNullOrEmpty(userRequest._metadata) && !this.utilService.isNullOrEmpty(userRequest._metadata.createdDate))
        ? this.utilService.formatDateToCompare(userRequest._metadata.createdDate) : null;
    userRequest.createdDateFormatted = (!this.utilService.isNullOrEmpty(userRequest._metadata) && !this.utilService.isNullOrEmpty(userRequest._metadata.createdDate))
      ? this.datePipe.transform(userRequest._metadata.createdDate, ContentConstants.FORMAT_DATE) : null;
    userRequest.createdDateFormatForCsv = (!this.utilService.isNullOrEmpty(userRequest._metadata) && !this.utilService.isNullOrEmpty(userRequest._metadata.createdDate))
      ? new Date(userRequest._metadata.createdDate).toString() : null;

    if (userRequest.transitions != null && userRequest.transitions.length > 0) {
      for (let i: number = 0; i < userRequest.transitions.length; i++) {
        userRequest.transitions[i].transitionDateFormatForSort =
          !this.utilService.isNullOrEmpty(userRequest.transitions[i].transitionDate) ? this.utilService.formatDateToCompare(userRequest.transitions[i].transitionDate) : null;
        userRequest.transitions[i].transitionDateFormatted = this.datePipe.transform(userRequest.transitions[i].transitionDate, ContentConstants.FORMAT_DATE_TIME);
        userRequest.transitions[i].transitionDateFormatForCsv = !this.utilService.isNullOrEmpty(userRequest.transitions[i].transitionDate)
          ? new Date(userRequest.transitions[i].transitionDate).toString() : null;
      }
    }
    return userRequest;
  }
}
