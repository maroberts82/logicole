import {BehaviorSubject, Observable, of} from 'rxjs';
import {UserRequest} from '../models/user-request.model';
import {UserRequestIdentificationUpdate} from '../models/user-request-identification-update';
import {UserRequestIdentificationComponent} from '../components/user-request-identification/user-request-identification.component';
import {UserRequestParticipantDetails} from '../models/user-request-participant-details.model';
import {LcDataWrapperComponent} from '@lc-common-components';
import {ProgressTimelineStep} from '../components/progress-timeline/progress-timeline-step.model';
import {UserRequestStatus} from '../enums/user-request-status.enum';
import {UserRequestParticipantTypes} from '../enums/user-request-participant-types.enum';
import {OrganizationTypeReference} from '@lc-app-models';

export class UserRequestManagementServiceMock {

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
        this.USER_DECLINED_LABEL]}
  ];

  public refreshUserRequestScope$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshUserRequestManagementTableData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public clickedOnDashboardStat: boolean;
  public clickedOnDashboardStatStatus: string;

  constructor() {
    this.userRequest = new UserRequest();
    this.userRequest.profileName = 'Test User Request';
    this.userRequest.profileExpirationDate = new Date();
    this.userRequest.firstName = 'Oprah';
    this.userRequest.lastName = 'Winfrey';
    this.userRequest.email = 'oprah.g.winfrey.ctr@mail.mil';
    this.userRequest.phoneNumbers[0] = {
      value: '301-619-1234',
      phoneNumberType: 'WORK'
    };
    this.userRequest.pkiDn = 'Unregistered Profile';
    this.userRequest.managedByNodeRef = {
      'ancestry' : ',58d0581bdf121dce611b7170,',
      'hashValue' : 0,
      'id' : '58d0581bdf121dce611b7170',
      'name' : 'LogiCole',
      'organizationIdentifier' : 'W3D123',
      'orgIdAndName': 'W3D123 - LogiCole',
    };
    this.userRequest.nodeTypeRef = {
      'hashValue': 0,
      'id': '58efd64244c0a5e103d6f38a',
      'level': 0,
      'name': 'Root',
      'text': 'Root',
      'value': new OrganizationTypeReference()
    };
    this.userRequest.roleRefs = [
      {
        'id' : '59ef88f3630cfb2cf0f94bde',
        'name' : 'Read-only User Profile Management'
      }
    ];
    this.userRequest.scopeNodeRefs = [
      {
        'ancestry' : ',58d0581bdf121dce611b7170,',
        'hashValue' : 0,
        'id' : '58d0581bdf121dce611b7170',
        'name' : 'LogiCole',
        'organizationIdentifier' : 'W3D123',
        'orgIdAndName': 'W3D123 - LogiCole',
      }
    ];
  }

  public isWithSupervisorInitially(): boolean {
    return this.userRequest.state === this.PRESUBMITTAL_LABEL
      || this.userRequest.state === this.SUPERVISOR_FOR_REWORK_LABEL
      || this.userRequest.state === this.WITHDRAWN_FROM_ACCESS_MANAGER_LABEL;
  }

  public isWithAccessManagerInitially(): boolean {
    return this.userRequest.state === this.ACCESS_MANAGER_REVIEW_LABEL
      || this.userRequest.state === this.WITHDRAWN_FROM_CANDIDATE_LABEL;
  }

  public isWithCandidate(): boolean {
    return this.userRequest.state === this.SENT_TO_CANDIDATE_LABEL;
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
    return of(new UserRequest());
  }

  public saveUserRequestIdentification(userRequestIdentification: UserRequestIdentificationUpdate): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public getParticipantDetails() {
    return of([new UserRequestParticipantDetails()]);
  }

  private createAdminUserRequestUpdate(userRequest: UserRequest): any {
    const adminUpdate: UserRequestIdentificationUpdate = <UserRequestIdentificationUpdate>{};
    adminUpdate.id = userRequest.id;
    adminUpdate.pkiDn = userRequest.pkiDn;
    adminUpdate.email = userRequest.email;
    adminUpdate.firstName = userRequest.firstName;
    adminUpdate.lastName = userRequest.lastName;
    adminUpdate.profileName = userRequest.profileName;
    adminUpdate.phoneNumbers = userRequest.phoneNumbers;
    adminUpdate.expirationDate = userRequest.expirationDate;
    adminUpdate.profileExpirationDate = userRequest.profileExpirationDate;
    return adminUpdate;
  }

  public isIdentificationPanelValid(userRequestIdentificationComponent: UserRequestIdentificationComponent, isInEditMode: boolean): boolean {
    return true;
  }

  public formatDates(userRequest: UserRequest): UserRequest {
    return new UserRequest();
  }
}
