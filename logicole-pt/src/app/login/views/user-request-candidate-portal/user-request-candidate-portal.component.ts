import {ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {Transition} from '@uirouter/core';
import {OrganizationRef} from '../../../models/organization-ref.model';
import {RoleRef} from '../../../models/role-ref.model';
import {Organization} from '../../../models/organization.model';
import {UserRequestApiService} from '../../../home/access/user-request-management/services/user-request-api.service';
import {UserRequestManagementService} from '../../../home/access/user-request-management/services/user-request-management.service';
import {UserRequestIdentificationComponent} from '../../../home/access/user-request-management/components/user-request-identification/user-request-identification.component';
import {UserRequestRequirementsComponent} from '../../../home/access/user-request-management/components/user-request-requirements/user-request-requirements.component';
import {ScopeCoversService} from '../../../services/scope-covers.service';
import {UserRequest} from '../../../home/access/user-request-management/models/user-request.model';
import {UserRequestParticipant} from '../../../home/access/user-request-management/models/user-request-participant.model';
import {UserRequestRequirementsService} from '../../../home/access/user-request-management/services/user-request-requirements.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'lc-user-request-candidate-portal',
  templateUrl: './user-request-candidate-portal.component.html'
})
export class UserRequestCandidatePortalComponent implements OnInit, OnDestroy {

  public userRequestId: string;
  public supervisor: UserRequestParticipant;
  public scopedOrganizationRefs: OrganizationRef[];
  public assignedRoles: RoleRef[];
  public scopeCovers: Organization[];
  public levelName: string;
  public isLoadingAccessTo: boolean;
  public identificationPanelCollapsed: boolean = false;
  public editingIdentification: boolean = false;
  public editIdentificationIsAllowed: boolean = false;
  public requirementsPanelCollapsed: boolean = false;
  public accessRolesPanelCollapsed: boolean = false;
  public saving: boolean = false;
  public submitting: boolean = false;
  public declining: boolean = false;
  public declineReason: string = null;

  @ViewChild(UserRequestIdentificationComponent)
  public userRequestIdentificationComponent: UserRequestIdentificationComponent;
  @ViewChild(UserRequestRequirementsComponent)
  public userRequestRequirementsComponent: UserRequestRequirementsComponent;

  @ViewChild('confirmDeclineBox')
  public declineConfirmMessageBoxComponent: LcMessageBoxComponent;

  public declineConfirmMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true,
    showBackdrop: false
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cdr: ChangeDetectorRef, private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              public userRequestRequirementsService: UserRequestRequirementsService,
              private logger: LoggerService,
              public loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private scopeCoversService: ScopeCoversService,
              private transition: Transition,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.userRequestManagementService.candidateUserRequestNotFoundError = false;
    this.userRequestManagementService.userRequest = new UserRequest();
    this.userRequestManagementService.userRequest.phoneNumbers[0] = {
      value: '',
      phoneNumberType: 'WORK'
    };
    this.checkUserRequest();
  }

  private checkUserRequest(): void {
    this.userRequestId = this.transition.params().userRequestId;
    if (!this.userRequestId) {
      this.userRequestNotFoundError();
    } else {
      this.userRequestApiService.getUserRequestDetailsByIdForCandidate(this.userRequestId)
        .pipe(takeUntil(this.destroy$))
        .subscribe((userRequest: UserRequest) => {
          this.userRequestManagementService.userRequest = userRequest;
          if (this.userRequestIdentificationComponent != null) {
            this.userRequestIdentificationComponent.syncUserRequestEdit();
          }

          if (this.userRequestManagementService.userRequest == null) {
            this.userRequestManagementService.candidateUserRequestNotFoundError = true;
            this.goToUserRequestInfo();
            return;
          } else if (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL) {
            this.userRequestManagementService.candidateUserRequestRejected = true;
            this.goToUserRequestInfo();
            return;
          } else if (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.USER_DECLINED_LABEL) {
            this.userRequestManagementService.candidateUserRequestDeclined = true;
            this.goToUserRequestInfo();
            return;
          } else if (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.CANCELLED_LABEL) {
            this.userRequestManagementService.candidateUserRequestCancelled = true;
            this.goToUserRequestInfo();
            return;
          } else if (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.ACTIVATED_LABEL) {
            this.userRequestManagementService.candidateUserRequestActivated = true;
            this.goToUserRequestInfo();
            return;
          } else {
            this.isEditIdentificationAllowed();
            this.determineSupervisor();
            this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
            this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
            this.scopedOrganizationRefs = this.userRequestManagementService.userRequest.scopeNodeRefs;
            this.assignedRoles = this.userRequestManagementService.userRequest.roleRefs;
            this.levelName = this.userRequestManagementService.userRequest.nodeTypeRef.name;
            this.getScopeCovers();
          }

          this.userRequestApiService.setUserRequestPkiDn(this.userRequestManagementService.userRequest.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe((userRequest: UserRequest) => {
            this.userRequestManagementService.userRequest.pkiDn = userRequest.pkiDn;
            if (this.userRequestIdentificationComponent != null) {
              this.userRequestIdentificationComponent.syncUserRequestEdit();
            }
          });
        }, () => {
          this.userRequestManagementService.candidateUserRequestNotFoundError = true;
          this.goToUserRequestInfo();
        });
    }
  }

  private determineSupervisor(): void {
    if (!this.utilService.isArrayNullOrEmpty(this.userRequestManagementService.userRequest.participants)) {
      for (const participant of this.userRequestManagementService.userRequest.participants) {
        if (participant.participantType === this.userRequestManagementService.PARTICIPANT_SUPERVISOR) {
          this.supervisor = participant;
        }
      }
    }
  }

  private getScopeCovers(): void {
    this.scopeCoversService.getScopeCoversByOrganizationRefs(this.userRequestManagementService.userRequest.nodeTypeRef.id,
      this.userRequestManagementService.userRequest.scopeNodeRefs)
      .pipe(takeUntil(this.destroy$))
      .subscribe((organizations: Organization[]) => {
        this.scopeCovers = organizations;
      });
  }

  public editIdentification(): void {
    this.editingIdentification = true;
    // This is needed to prevent ExpressionChangedAfterItHasBeenCheckedError
    // when checking nested form's validity
    this.cdr.detectChanges();
    this.identificationPanelCollapsed = false;
  }

  public cancelIdentificationEdit(): void {
    this.editingIdentification = false;
  }

  public saveUserRequestIdentification(): void {
    if (this.userRequestIdentificationComponent.userRequestIdentificationForm.valid) {
      this.saving = true;
      this.userRequestManagementService.saveUserRequestIdentificationForCandidate(this.userRequestIdentificationComponent.userRequestEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe((userRequest: UserRequest) => {
          this.userRequestManagementService.userRequest.id = userRequest.id;
          this.userRequestManagementService.userRequest.profileName = userRequest.profileName;
          this.userRequestManagementService.userRequest.expirationDate = userRequest.expirationDate;
          this.userRequestManagementService.userRequest.firstName = userRequest.firstName;
          this.userRequestManagementService.userRequest.lastName = userRequest.lastName;
          this.userRequestManagementService.userRequest.email = userRequest.email;
          this.userRequestManagementService.userRequest.phoneNumbers = userRequest.phoneNumbers;
          this.userRequestManagementService.userRequest.pkiDn = userRequest.pkiDn;
          this.userRequestManagementService.userRequest.profileExpirationDate = userRequest.profileExpirationDate;
          this.userRequestManagementService.userRequest.reasonForAccess = userRequest.reasonForAccess;

          if (this.userRequestIdentificationComponent != null) {
            this.userRequestIdentificationComponent.syncUserRequestEdit();
          }
          this.notificationService.successMsg('User Request Identification saved successfully.');
          this.saving = false;
          this.editingIdentification = false;
          this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        }, () => {
          this.saving = false;
          this.editingIdentification = false;
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.userRequestIdentificationComponent.userRequestIdentificationForm));
    }
  }

  public sendToAccessManagerForRequirementVerification(): void {
    this.submitting = true;
    if (this.userRequestRequirementsService.allRequirementsCompleted ||
      this.utilService.isArrayNullOrEmpty(this.userRequestManagementService.userRequest.requirements)) {
      this.userRequestApiService.sendToAccessManagerForRequirementVerification(this.userRequestManagementService.userRequest.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((userRequest: UserRequest) => {
          this.userRequestManagementService.userRequest = userRequest;
          if (this.userRequestIdentificationComponent != null) {
            this.userRequestIdentificationComponent.syncUserRequestEdit();
          }
          this.notificationService.successMsg('Successfully sent to the Access Manager for requirement verification.');
          this.userRequestManagementService.sentForRequirementVerification = true;
          this.goToUserRequestInfo();
          this.submitting = false;
        }, () => {
          this.submitting = false;
        });
    } else {
      this.notificationService.errorMsg('You must complete all requirements.');
      this.submitting = false;
    }
  }

  public isEditIdentificationAllowed(): void {
    this.editIdentificationIsAllowed = this.userRequestManagementService.isWithCandidate();
  }

  public goToLogin(): void {
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

  public goToUserRequestInfo(): void {
    this.navigationService.navigateTo(RouteConstants.USER_REQUEST_INFO);
  }

  private userRequestNotFoundError(): void {
    this.notificationService.errorMsg('The User Request was not found or has expired, please contact your Access Manager.');
    this.userRequestManagementService.candidateUserRequestNotFoundError = true;
    this.goToUserRequestInfo();
  }

  public showDeclineButton(): boolean {
    return this.userRequestManagementService.userRequest.state === this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL
      || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL;
  }

  public openConfirmDecline(): void {
    this.declineConfirmMessageBoxComponent.showDialog();
  }

  public declineUserRequestConfirm(value: string): void {
    if (value === 'Yes') {
      this.declineByCandidate();
    } else {
      this.declineConfirmMessageBoxComponent.hideDialog();
    }
  }

  public declineByCandidate(): void {
    this.userRequestManagementService.userRequest.userDeclineReason = !this.utilService.isNullOrEmpty(this.declineReason) ? this.declineReason : '';
    this.declining = true;
    this.userRequestApiService.declineUserRequestByCandidate(this.userRequestManagementService.userRequest.id, this.userRequestManagementService.userRequest.userDeclineReason)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
        this.userRequestManagementService.userRequest = userRequest;
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
        this.notificationService.successMsg('Successfully declined.');
        this.declining = false;
        this.userRequestManagementService.candidateUserRequestDeclined = true;
        this.goToUserRequestInfo();
      }, () => {
        this.declining = false;
      });

    this.declineConfirmMessageBoxComponent.hideDialog();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
