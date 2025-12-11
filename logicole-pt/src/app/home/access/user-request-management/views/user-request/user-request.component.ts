import {ChangeDetectorRef, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {UserRequestApiService} from '../../services/user-request-api.service';
import {UserRequestIdentificationComponent} from '../../components/user-request-identification/user-request-identification.component';
import {ProfileAccessComponent} from '../../../profile-management/views/profile-access/profile-access.component';
import {ProfileRolesComponent} from '../../../profile-management/views/profile-roles/profile-roles.component';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {CurrentUserProfile, MessageBoxConfiguration, Organization} from '@lc-app-models';
import {UserRequestRequirementsComponent} from '../../components/user-request-requirements/user-request-requirements.component';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {UtilService} from '../../../../../services/util.service';
import {UserRequestParticipant} from '../../models/user-request-participant.model';
import {NgControl, NgForm} from '@angular/forms';
import {NotificationMessages} from '../../../../equipment/equipment-requests/constants/notification-messages';
import {UserRequestRequirementsService} from '../../services/user-request-requirements.service';
import {UserRequirement} from '../../../models/user-requirement.model';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UserRequestComment} from '../../models/user-request-comment.model';
import {UserRequest} from '../../models/user-request.model';
import {UserRequestParticipantDetails} from '../../models/user-request-participant-details.model';
import {PermissionService} from '../../../../../services/permission.service';
import {DatePipe} from '@angular/common';
import {ProfileManagementService} from '../../../profile-management/services/profile-management.service';

@Component({
  selector: 'lc-user-request',
  templateUrl: './user-request.component.html'
})
export class UserRequestComponent implements OnInit, OnDestroy {

  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public constantDatePlaceholder: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;

  public canAssignPrimaryAccessManager: boolean = false;
  public canEditPanels: boolean = false;
  public canManageParticipants: boolean = false;
  public canComment: boolean = false;
  public canSendForRework: boolean = false;
  public canWithdrawForRework: boolean = false;
  public canSendForReview: boolean = false;
  public canWithdrawFromCandidate: boolean = false;
  public canSendToCandidate: boolean = false;
  public canSendBackToRequirementVerification: boolean = false;
  public canApproveUserRequest: boolean = false;
  public canActivateUserRequest: boolean = false;
  public canRejectUserRequest: boolean = false;
  public canCancelUserRequest: boolean = false;

  public currentUserIsTheSupervisor: boolean = false;
  public currentUserIsThePrimaryAccessManager: boolean = false;

  public newUserRequest: boolean = false; // true only when a User Request is brand new and has not been saved in mongo yet
  public existingUserRequest: boolean = false; // true only when a User Request was clicked in the User Mgmt table
  public isAllExpanded: boolean = false;
  public submitting: boolean = false;
  public saving: boolean = false;
  public cancelling: boolean = false;
  public nextPanel: string = 'orgAccess';
  public activeTab: string = 'comments';
  public cancellationReason: string = null;
  public rejectionReason: string = null;
  public commentToBeAdded: string = null;

  public currentUser: CurrentUserProfile;
  public supervisor: UserRequestParticipant;
  public primaryAccessManager: UserRequestParticipant;

  public isLoadingAccessTo: boolean;
  public accessTo: Organization[] = [];

  public identificationPanelCollapsed: boolean = false;
  public orgAccessPanelCollapsed: boolean = true;
  public rolesPanelCollapsed: boolean = true;
  public assignableRolesPanelCollapsed: boolean = true;
  public requirementsPanelCollapsed: boolean = true;

  public identificationNextClicked: boolean;
  public orgAccessNextClicked: boolean;
  public rolesNextClicked: boolean;
  public assignableRolesNextClicked: boolean;

  public editPanelsIsAllowed: boolean = false;

  public editingIdentification: boolean = false;
  public editingAccess: boolean = false;
  public editingRoles: boolean = false;
  public editingAssignableRoles: boolean = false;
  public isAllAssignableRoles: boolean = false;

  public editingExpirationDate: boolean = false;
  public minDate: Date = new Date();
  public expirationDateEdit: Date;

  public newParticipant: boolean = false;
  public savingNewParticipant: boolean = false;
  public loadingAvailableParticipants: boolean = false;
  public participantTypeOptions: string[] = [
    this.userRequestManagementService.PARTICIPANT_ACCESS_MANAGER,
    this.userRequestManagementService.PARTICIPANT_ACCESS_REVIEWER
  ];
  public availableParticipantsOptions: { text: string, value: string }[] = [];
  public selectedNewParticipantType: string;
  public selectedNewParticipantId: string;
  @ViewChild('newUserRequestParticipantForm')
  public newUserRequestParticipantForm: NgForm;

  public loadingTransitions: boolean = false;
  public transitionsRecordCount: number;
  public previousState: string = null;

  @ViewChild('confirmCancelBox')
  public cancelConfirmMessageBoxComponent: LcMessageBoxComponent;

  public cancelConfirmMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };

  @ViewChild('confirmRejectBox')
  public rejectConfirmMessageBoxComponent: LcMessageBoxComponent;

  public rejectConfirmMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };

  @ViewChild(UserRequestIdentificationComponent)
  public userRequestIdentificationComponent: UserRequestIdentificationComponent;
  @ViewChild(ProfileAccessComponent)
  public profileAccessComponent: ProfileAccessComponent;
  @ViewChild('rolesComponent')
  public rolesComponent: ProfileRolesComponent;
  @ViewChild('assignableRolesComponent')
  public assignableRolesComponent: ProfileRolesComponent;
  @ViewChild(UserRequestRequirementsComponent)
  public userRequestRequirementsComponent: UserRequestRequirementsComponent;
  @ViewChild('expirationDateInput')
  public expirationDateInput: NgControl;

  @ViewChild('transitionsListWrapper')
  public transitionsListWrapperComponent: LcDataWrapperComponent;
  public transitionsListWrapperSettings: LcDataWrapperSettings = {
    id: 'transitionsListWrapper',
    title: 'Transitions',
    titleIcon: 'fas fa-exchange-alt',
    filterSettings: {
      fields: [
        'initiatorFullName',
        'transitionDateFormatted',
        'fromState',
        'toState'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'initiatorFullName', label: 'User'},
        {name: 'transitionDateFormatForSort', label: 'Transition Date'},
        {name: 'fromState', label: 'From'},
        {name: 'toState', label: 'To'}
      ],
      sortDirection: '',
      defaultSortField: 'transitionDateFormatForSort'
    },
    exportSettings: {
      columns: [
        {
          header: 'User',
          fieldName: 'initiatorFullName'
        },
        {
          header: 'Transition Date',
          fieldName: 'transitionDateFormatForCsv'
        },
        {
          header: 'From',
          fieldName: 'fromState'
        },
        {
          header: 'To',
          fieldName: 'toState'
        }
      ],
      generateHeaders: true,
      fileName: 'transitions',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 50
    },
    showRefresh: true
  };

  public transitionsListPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cdr: ChangeDetectorRef,
              private datePipe: DatePipe,
              private logger: LoggerService,
              public loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private scopeCoversService: ScopeCoversService,
              public userProfileManagementService: ProfileManagementService,
              private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              public userRequestRequirementsService: UserRequestRequirementsService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (!this.userRequestManagementService.userRequest) {
      this.navigationService.navigateToState(RouteConstants.ACCESS_USER_REQUEST_MANAGEMENT);
    } else {
      this.currentUser = this.loginService.getCurrentUser();
      this.subscribeToScopeRefresh();
      this.checkPermissions();
      if (!this.userRequestManagementService.userRequest.id) {
        /* Brand new User Request */
        this.newUserRequest = true;
        this.determineSupervisorAndPrimaryAccessManager();
        this.generateUserRequestId();
        this.userProfileManagementService.isRoleWithAssignableRolesAssigned = false;
        this.userRequestRequirementsService.allRequirementsVerified = false;
        // This is needed to prevent ExpressionChangedAfterItHasBeenCheckedError
        // when checking nested form's validity (this.userRequestIdentificationComponent.userRequestIdentificationForm)
        this.cdr.detectChanges();
      } else {
        /* Existing User Request - clicked on in User Request Management table */
        this.existingUserRequest = true;
        this.nextPanel = null;
        this.userRequestApiService.getUserRequestDetailsById(this.userRequestManagementService.userRequest.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe((userRequest: UserRequest) => {
            userRequest = this.userRequestManagementService.formatDates(userRequest);
            this.userRequestManagementService.userRequest = userRequest;
            this.isAllAssignableRoles = this.userRequestManagementService.userRequest.isAllAssignableRoles;
            if (this.userRequestIdentificationComponent != null) {
              this.userRequestIdentificationComponent.syncUserRequestEdit();
            }
            this.getScopeCovers();
            this.determineSupervisorAndPrimaryAccessManager();
            this.determineIfPanelsEditable();
            this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.userRequestManagementService.userRequest.roleRefs);
            this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
            this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
            this.cdr.detectChanges();
            if (!this.newUserRequest && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.PRESUBMITTAL_LABEL) {
              this.userRequestManagementService.getParticipantDetails();
            }
            if (!this.newUserRequest
              && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.PRESUBMITTAL_LABEL
              && this.transitionsListWrapperComponent != null) {
              this.transitionsListWrapperComponent.populateDataList(this.userRequestManagementService.userRequest.transitions);
              this.setPreviousState();
            }
          });
      }
    }
  }

  private subscribeToScopeRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.userRequestManagementService.refreshUserRequestScope$,
      this.getScopeCovers.bind(this));
  }

  public checkPermissions(): void {
    this.canAssignPrimaryAccessManager = this.permissionService.checkElements(ElementConstants.USER_REQUEST_ASSIGN_PRIMARY_ACCESS_MANAGER);
    this.canEditPanels = this.permissionService.checkElements(ElementConstants.USER_REQUEST_CREATE);
    this.canManageParticipants = this.permissionService.checkElements(ElementConstants.USER_REQUEST_MANAGE_PARTICIPANTS);
    this.canComment = this.permissionService.checkElements(ElementConstants.USER_REQUEST_MANAGE);
    this.canSendForRework = this.permissionService.checkElements(ElementConstants.USER_REQUEST_SEND_FOR_REWORK);
    this.canWithdrawForRework = this.permissionService.checkElements(ElementConstants.USER_REQUEST_WITHDRAW_FOR_REWORK);
    this.canSendForReview = this.permissionService.checkElements(ElementConstants.USER_REQUEST_SEND_FOR_REVIEW);
    this.canWithdrawFromCandidate = this.permissionService.checkElements(ElementConstants.USER_REQUEST_WITHDRAW_FROM_CANDIDATE);
    this.canSendToCandidate = this.permissionService.checkElements(ElementConstants.USER_REQUEST_SEND_TO_CANDIDATE);
    this.canSendBackToRequirementVerification = this.permissionService.checkElements(ElementConstants.USER_REQUEST_SEND_BACK_TO_REQUIREMENT_VERIFICATION);
    this.canApproveUserRequest = this.permissionService.checkElements(ElementConstants.USER_REQUEST_APPROVE);
    this.canRejectUserRequest = this.permissionService.checkElements(ElementConstants.USER_REQUEST_REJECT);
    this.canActivateUserRequest = this.permissionService.checkElements(ElementConstants.USER_REQUEST_ACTIVATE);
    this.canCancelUserRequest = this.permissionService.checkElements(ElementConstants.USER_REQUEST_CANCEL);
  }

  public setPreviousState(): void {
    this.previousState = this.userRequestManagementService.userRequest != null
    && this.userRequestManagementService.userRequest.transitions != null
    && this.userRequestManagementService.userRequest.transitions.length > 0
      ? this.userRequestManagementService.userRequest.transitions[this.userRequestManagementService.userRequest.transitions.length - 1].fromState
      : null;
  }

  private determineSupervisorAndPrimaryAccessManager(): void {
    if (this.newUserRequest) {
      this.supervisor = new UserRequestParticipant();
      this.supervisor.userProfileRef.fullName = this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;
      this.isCurrentUserSupervisor();
    } else if (this.userRequestManagementService.userRequest.participants != null && this.userRequestManagementService.userRequest.participants.length > 0) {
      for (const participant of this.userRequestManagementService.userRequest.participants) {
        if (participant.participantType === this.userRequestManagementService.PARTICIPANT_SUPERVISOR) {
          this.supervisor = participant;
        }
        if (participant.participantType === this.userRequestManagementService.PARTICIPANT_PRIMARY_ACCESS_MANAGER) {
          this.primaryAccessManager = participant;
        }
      }
      this.isCurrentUserSupervisor();
      this.isCurrentUserAccessManager();
    }
  }

  private determineIfPanelsEditable(): void {
    this.editPanelsIsAllowed = !this.newUserRequest
      && (this.existingUserRequest
        || (!this.userProfileManagementService.isRoleWithAssignableRolesAssigned && this.rolesNextClicked)
        || (this.userProfileManagementService.isRoleWithAssignableRolesAssigned && this.assignableRolesNextClicked))
      && (this.canEditPanels && this.userRequestManagementService.isWithSupervisorInitially());
  }

  private getScopeCovers(): void {
    if (this.userRequestManagementService.userRequest.nodeTypeRef != null && !this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.nodeTypeRef.id)) {
      this.isLoadingAccessTo = true;
      this.scopeCoversService.getScopeCoversByOrganizationRefs(this.userRequestManagementService.userRequest.nodeTypeRef.id, this.userRequestManagementService.userRequest.scopeNodeRefs)
        .pipe(takeUntil(this.destroy$))
        .subscribe((organizations: Organization[]) => {
          this.accessTo = organizations;
          this.isLoadingAccessTo = false;
        }, () => {
          this.isLoadingAccessTo = false;
        });
    }
  }

  private generateUserRequestId(): void {
    this.userRequestApiService.generateUserRequestId()
      .pipe(takeUntil(this.destroy$))
      .subscribe((id: string) => {
        this.userRequestManagementService.userRequest.id = id;
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
    });
  }

  private generateWarningMessage(): void {
  if (this.editingIdentification
    && this.userRequestIdentificationComponent != null
    && this.userRequestIdentificationComponent.userRequestIdentificationForm != null) {
      if (this.userRequestIdentificationComponent.userRequestIdentificationForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.userRequestIdentificationComponent.userRequestIdentificationForm));
        return;
      }
    } else {
      if (this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.profileName)) {
        this.notificationService.errorMsg('Profile Name is a required field');
        return;
      } else if (this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.profileExpirationDate)) {
        this.notificationService.errorMsg('Profile Expiration Date is a required field');
        return;
      } else if (new Date(this.userRequestManagementService.userRequest.profileExpirationDate) < new Date()) {
        this.notificationService.errorMsg('Invalid date. Date must be equal to or after ' + this.datePipe.transform(new Date(), ContentConstants.FORMAT_DATE));
        return;
      } else if (this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.firstName)) {
        this.notificationService.errorMsg('First Name is a required field');
        return;
      } else if (this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.lastName)) {
        this.notificationService.errorMsg('Last Name is a required field');
        return;
      } else if (this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.email)) {
        this.notificationService.errorMsg('Email is a required field');
        return;
      } else if (this.utilService.isArrayNullOrEmpty(this.userRequestManagementService.userRequest.phoneNumbers)
        || this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.phoneNumbers[0].value)) {
        this.notificationService.errorMsg('Work Phone Number is a required field');
        return;
      } else if (this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.reasonForAccess)) {
        this.notificationService.errorMsg('Access Reason is a required field');
        return;
      }
    }

    if ((this.accessTo == null || this.accessTo.length < 1)
      || this.userRequestManagementService.userRequest.nodeTypeRef == null
      || (this.userRequestManagementService.userRequest.scopeNodeRefs == null || this.userRequestManagementService.userRequest.scopeNodeRefs.length < 1)
      || this.userRequestManagementService.userRequest.managedByNodeRef == null) {
      this.notificationService.errorMsg('Organization Access scope is invalid.');
      return;
    }

    if (!this.utilService.isArrayNullOrEmpty(this.userRequestManagementService.userRequest.requirements)) {
      for (const requirement of this.userRequestManagementService.userRequest.requirements) {
        if (requirement.requirementType === this.userRequestRequirementsService.REQUIREMENT_TYPE_DOCUMENT_COMPLETION
          && !requirement.completionTemplateAttachment) {
          this.notificationService.errorMsg('Document To Be Completed must be provided for Document Completion requirement');
          return;
        } else if (requirement.requirementType === this.userRequestRequirementsService.REQUIREMENT_TYPE_TEXT_ACKNOWLEDGEMENT
          && requirement.acknowledgementContentType === this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
          && !requirement.attachment) {
          this.notificationService.errorMsg('Document To Be Reviewed must be provided for Text Acknowledgement requirement');
          return;
        }
      }
    }

    if (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL
      || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL
      || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.ACTIVATED_LABEL) {
      if (this.userRequestManagementService.userRequest.requirements != null
        && this.userRequestManagementService.userRequest.requirements.length > 0
        && !this.userRequestRequirementsService.allRequirementsVerified) {
        this.notificationService.errorMsg('All Requirements must be verified');
        return;
      }
    }

   this.notificationService.errorMsg('Please fix incomplete or invalid data for this User Request.');
  }

  public saveNewUserRequest(): void {
    if (this.nextPanel != null) {
      this.newUserRequest = false;
      this.identificationNextClicked = true;
      this.openNextPanel();
    }
    this.userRequestManagementService.saveNewUserRequest(this.userRequestIdentificationComponent.userRequestEdit)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
        this.userRequestManagementService.userRequest = userRequest;
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
        this.determineSupervisorAndPrimaryAccessManager();
        this.notificationService.successMsg('User Request Identification saved successfully.');
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        this.editingIdentification = false;
        this.cdr.detectChanges();
      });
  }

  public saveUserRequestIdentification(): void {
    this.saving = true;
    this.userRequestManagementService.saveUserRequestIdentification(this.userRequestIdentificationComponent.userRequestEdit)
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
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        this.saving = false;
        this.editingIdentification = false;
      }, () => {
        this.saving = false;
      });
  }

  public saveAccess(): void {
    if (this.nextPanel != null) {
      this.orgAccessNextClicked = true;
      this.openNextPanel();
    }
    if (this.profileAccessComponent.isValid()) {
      this.profileAccessComponent.processAccess();
      this.saveUserRequestAccess();
    } else {
      if (this.utilService.isNullOrEmpty(this.userRequestManagementService.userRequest.managedByNodeRef)) {
        this.userRequestManagementService.userRequest.managedByNodeRef = this.loginService.getCurrentUser().profile.currentNodeRef;
      }
      this.notificationService.errorMsg('Organization Access scope is invalid');
    }
  }

  private saveUserRequestAccess(): void {
    this.userRequestManagementService.saveUserRequestAccess(this.userRequestManagementService.userRequest)
      .pipe(takeUntil(this.destroy$))
      .subscribe(userRequest => {
        this.userRequestManagementService.userRequest.roleRefs = userRequest.roleRefs;
        this.userRequestManagementService.userRequest.assignableRoleRefs = userRequest.assignableRoleRefs;
        this.userRequestManagementService.userRequest.isAllAssignableRoles = userRequest.isAllAssignableRoles;
        this.userRequestManagementService.userRequest.nodeTypeRef = userRequest.nodeTypeRef;
        this.userRequestManagementService.userRequest.scopeNodeRefs = userRequest.scopeNodeRefs;
        this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.userRequestManagementService.userRequest.roleRefs);
        this.userRequestManagementService.refreshUserRequestScope$.next(true);
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        this.notificationService.successMsg('Access updated');
        this.editingAccess = false;
      }, () => {
        this.editingAccess = false;
      });
  }

  public saveRoles(): void {
    let triggerOpenNextPanel: boolean = false;
    if (!this.existingUserRequest
      && ((this.userProfileManagementService.isRoleWithAssignableRolesAssigned && !this.assignableRolesNextClicked))
          || (!this.userProfileManagementService.isRoleWithAssignableRolesAssigned && !this.rolesNextClicked)) {
      this.rolesNextClicked = true;
      triggerOpenNextPanel = true;
    } else {
      this.assignableRolesNextClicked = true;
    }
    this.saveUserRequestRoles(triggerOpenNextPanel);
  }

  private saveUserRequestRoles(triggerOpenNextPanel: boolean): void {
    this.userRequestManagementService.saveUserRequestRoles(this.userRequestManagementService.userRequest.id, this.rolesComponent.getRoles())
      .pipe(takeUntil(this.destroy$))
      .subscribe(userRequest => {
        this.userRequestManagementService.userRequest.roleRefs = userRequest.roleRefs;
        this.userRequestManagementService.userRequest.assignableRoleRefs = userRequest.assignableRoleRefs;
        this.userRequestManagementService.userRequest.isAllAssignableRoles = userRequest.isAllAssignableRoles;
        this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.userRequestManagementService.userRequest.roleRefs);
        if (triggerOpenNextPanel) {
          if (this.userProfileManagementService.isRoleWithAssignableRolesAssigned) {
            this.nextPanel = 'assignableRoles';
          }
          this.openNextPanel();
          this.determineIfPanelsEditable();
        }
        this.notificationService.successMsg('User Request Roles saved successfully.');
        this.userRequestManagementService.refreshUserRequestScope$.next(true);
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        this.editingRoles = false;
    }, () => {
      this.editingRoles = false;
    });
  }

  public saveAssignableRoles(): void {
    if (!this.existingUserRequest && !this.assignableRolesNextClicked) {
      this.assignableRolesNextClicked = true;
      this.openNextPanel();
      this.determineIfPanelsEditable();
    }
    this.saveUserRequestAssignableRoles();
  }

  private saveUserRequestAssignableRoles(): void {
    this.userRequestManagementService.saveUserRequestAssignableRoles(this.userRequestManagementService.userRequest.id, this.isAllAssignableRoles, this.assignableRolesComponent.getRoles())
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
      this.userRequestManagementService.userRequest.assignableRoleRefs = userRequest.assignableRoleRefs;
        this.userRequestManagementService.userRequest.isAllAssignableRoles = userRequest.isAllAssignableRoles;
      this.notificationService.successMsg('User Request Assignable Roles saved successfully.');
      this.userRequestManagementService.refreshUserRequestScope$.next(true);
      this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
      this.editingAssignableRoles = false;
    }, () => {
      this.editingAssignableRoles = false;
    });
  }

  public isValid(): boolean {
    return this.userRequestManagementService.isIdentificationPanelValid(this.userRequestIdentificationComponent, this.editingIdentification)
      && this.isOrganizationAccessPanelValid()
      && this.isRequirementsPanelValid();
  }

  public isOrganizationAccessPanelValid(): boolean {
    let isValid = false;
    if (this.isAccessViewInEditMode()) {
      if (this.profileAccessComponent != null
        && this.isAccessFormValid()) {
        isValid = true;
      }
    } else {
      isValid = (this.accessTo != null && this.accessTo.length > 0)
      && this.userRequestManagementService.userRequest.nodeTypeRef != null
      && (this.userRequestManagementService.userRequest.scopeNodeRefs != null && this.userRequestManagementService.userRequest.scopeNodeRefs.length > 0)
      && this.userRequestManagementService.userRequest.managedByNodeRef != null;
    }
    return isValid;
  }

  public isRequirementsPanelValid(): boolean {
    if (!this.utilService.isArrayNullOrEmpty(this.userRequestManagementService.userRequest.requirements)) {
      for (const requirement of this.userRequestManagementService.userRequest.requirements) {
        if (requirement.requirementType === this.userRequestRequirementsService.REQUIREMENT_TYPE_DOCUMENT_COMPLETION
          && !requirement.completionTemplateAttachment) {
          return false;
        } else if (requirement.requirementType === this.userRequestRequirementsService.REQUIREMENT_TYPE_TEXT_ACKNOWLEDGEMENT
          && requirement.acknowledgementContentType === this.userRequestRequirementsService.REQUIREMENT_CONTENT_FILE
          && !requirement.attachment) {
          return false;
        }
      }
    }

    if (this.userRequestManagementService.isWithCandidate()
      || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL
      || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL
      || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.ACTIVATED_LABEL) {
        if (this.userRequestManagementService.isWithCandidate()) {
          if (this.userRequestManagementService.userRequest.requirements != null && this.userRequestManagementService.userRequest.requirements.length > 0) {
            this.userRequestManagementService.userRequest.requirements.forEach((requirement: UserRequirement) => {
              if (requirement.supplyingParty != null
                && !this.utilService.isNullOrEmpty(requirement.supplyingParty.participantType)
                && requirement.supplyingParty.participantType === this.userRequestManagementService.PARTICIPANT_CANDIDATE) {
                if (requirement.status !== this.userRequestRequirementsService.REQUIREMENT_PENDING_VERIFICATION) {
                  return false;
                }
              } else {
                return false;
              }
            });
          }
        }

        if (this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL
          || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL
          || this.userRequestManagementService.userRequest.state === this.userRequestManagementService.ACTIVATED_LABEL) {
          if (this.userRequestManagementService.userRequest.requirements != null
            && this.userRequestManagementService.userRequest.requirements.length > 0
            && !this.userRequestRequirementsService.allRequirementsVerified) {
            return false;
          }
        }
    }
    return true;
  }

  public isAccessFormValid(): boolean {
    if (this.profileAccessComponent != null) {
      return this.profileAccessComponent.isValid();
    } else {
      return false;
    }
  }

  public syncRequirements(requirements: UserRequirement[]): void {
    this.userRequestManagementService.userRequest.requirements = requirements;
  }

  public showRequirementsPanelCheckmark(): boolean {
    return this.isRequirementsPanelValid()
      && this.userRequestRequirementsService.allRequirementsVerified;
  }

  public isIdentificationInEditMode(): boolean {
    return this.newUserRequest
      || ((this.editingIdentification || this.nextPanel === 'orgAccess')
        && this.userRequestManagementService.isWithSupervisorInitially());
  }

  public isAccessViewInEditMode(): boolean {
    return (this.editingAccess || this.nextPanel === 'roles')
        && this.userRequestManagementService.isWithSupervisorInitially();
  }

  public isRolesInEditMode(): boolean {
    return (this.editingRoles || this.showRolesNextPreviousBtn())
        && this.userRequestManagementService.isWithSupervisorInitially();
  }

  public isAssignableRolesInEditMode(): boolean {
    return (this.editingAssignableRoles || this.showAssignableRolesNextPreviousBtn())
      && this.userRequestManagementService.isWithSupervisorInitially();
  }

  public editIdentification(): void {
    this.editingIdentification = true;
    this.cdr.detectChanges();
    this.identificationPanelCollapsed = false;
  }

  public cancelIdentificationEdit(): void {
    this.editingIdentification = false;
  }

  public editAccessInformation(): void {
    this.editingAccess = true;
    this.orgAccessPanelCollapsed = false;
  }

  public cancelAccessEdit(): void {
    this.editingAccess = false;
  }

  public editRolesInformation(): void {
    this.editingRoles = true;
    this.rolesPanelCollapsed = false;
  }

  public cancelRolesEdit(): void {
    this.editingRoles = false;
  }

  public editAssignableRolesInformation(): void {
    this.editingAssignableRoles = true;
    this.assignableRolesPanelCollapsed = false;
  }

  public cancelAssignableRolesEdit(): void {
    this.editingAssignableRoles = false;
    this.isAllAssignableRoles = this.userRequestManagementService.userRequest.isAllAssignableRoles;
  }

  public editExpirationDate(): void {
    this.expirationDateEdit = new Date(this.userRequestManagementService.userRequest.expirationDate);
    this.editingExpirationDate = true;
  }

  public cancelExpirationDateEdit(): void {
    this.editingExpirationDate = false;
  }

  private isCurrentUserSupervisor(): void {
    this.currentUserIsTheSupervisor = this.supervisor != null && this.loginService.getCurrentUser().profile.id === this.supervisor.userProfileRef.id;
  }

  private isCurrentUserAccessManager(): void {
    this.currentUserIsThePrimaryAccessManager = this.primaryAccessManager != null && this.loginService.getCurrentUser().profile.id === this.primaryAccessManager.userProfileRef.id;
  }

  public showSendToSupervisorForReworkButton(): boolean {
    return this.userRequestManagementService.isWithAccessManagerInitially()
      && this.canSendForRework
      && this.currentUserIsThePrimaryAccessManager
      && this.notInEditMode();
  }

  public showWithdrawFromAccessManagerForSupervisorReworkButton(): boolean {
    return this.userRequestManagementService.isWithAccessManagerInitially()
      && this.canWithdrawForRework
      && this.currentUserIsTheSupervisor
      && this.notInEditMode();
  }

  public showSendToAccessManagerForReviewButton(): boolean {
    return ((!this.existingUserRequest && this.rolesNextClicked) || (this.existingUserRequest && this.nextPanel === null))
      && this.userRequestManagementService.isWithSupervisorInitially()
      && this.canSendForReview
      && this.currentUserIsTheSupervisor
      && this.notInEditMode();
  }

  public showWithdrawFromCandidateButton(): boolean {
    return this.userRequestManagementService.isWithCandidate()
      && this.canWithdrawFromCandidate
      && this.currentUserIsThePrimaryAccessManager
      && this.notInEditMode();
  }

  public showSendToCandidateForCompletionButton(): boolean {
    return this.userRequestManagementService.isWithAccessManagerInitially()
      && this.canSendToCandidate
      && this.currentUserIsThePrimaryAccessManager
      && this.notInEditMode();
  }

  public showApproveByAccessManagerButton(): boolean {
    return this.userRequestManagementService.userRequest.state === this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL
      && this.canApproveUserRequest
      && this.currentUserIsThePrimaryAccessManager
      && this.notInEditMode();
  }

  public showRejectByAccessManagerButton(): boolean {
    return this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.ACTIVATED_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.CANCELLED_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.USER_DECLINED_LABEL
      && this.canRejectUserRequest
      && this.currentUserIsThePrimaryAccessManager
      && this.notInEditMode();
  }

  public showMoveBackToReqVerificationButton(): boolean {
    return this.userRequestManagementService.userRequest.state === this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL
      && this.canSendBackToRequirementVerification
      && this.currentUserIsThePrimaryAccessManager
      && this.notInEditMode();
  }

  public showSendBackToAccessManagerForReqVerificationButton(): boolean {
    return this.userRequestManagementService.userRequest.state === this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL
      && this.canSendBackToRequirementVerification
      && this.currentUserIsTheSupervisor
      && this.notInEditMode();
  }

  public showActivateBySupervisorButton(): boolean {
    return this.userRequestManagementService.userRequest.state === this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL
      && this.canActivateUserRequest
      && this.currentUserIsTheSupervisor
      && this.notInEditMode();
  }

  public showCancelButton(): boolean {
    return !this.newUserRequest
      && this.canCancelUserRequest
      && this.currentUserIsTheSupervisor
      && this.notInEditMode()
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.ACTIVATED_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.CANCELLED_LABEL
      && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.USER_DECLINED_LABEL;
  }

  public showRolesNextPreviousBtn(): boolean {
    return (this.userProfileManagementService.isRoleWithAssignableRolesAssigned && this.nextPanel === 'assignableRoles')
      || (this.nextPanel === null
        && (this.identificationNextClicked && this.orgAccessNextClicked)
        && !this.rolesNextClicked);
  }

  public showAssignableRolesNextPreviousBtn(): boolean {
    return this.nextPanel === null
      && (this.identificationNextClicked && this.orgAccessNextClicked && this.rolesNextClicked)
      && !this.assignableRolesNextClicked;
  }

  private notInEditMode(): boolean {
    return !this.editingIdentification && !this.editingAccess && !this.editingRoles
      && !this.userRequestRequirementsService.editingAnyRequirement;
  }

  public saveUserRequestExpirationDate(): void {
    if (this.expirationDateInput.valid) {
      this.userRequestApiService.saveUserRequestExpirationDate(this.userRequestManagementService.userRequest.id, this.expirationDateEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe((userRequest: UserRequest) => {
          this.notificationService.successMsg('Successfully saved the User Request Expiration Date.');
          this.userRequestManagementService.userRequest.expirationDate = userRequest.expirationDate;
          this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
          this.editingExpirationDate = false;
        });
    } else {
      let currentUseErrorMsg: string = 'Invalid date';
      if (this.expirationDateInput.control.errors.hasOwnProperty('requiredFieldError')) {
        currentUseErrorMsg = this.expirationDateInput.control.errors.requiredFieldError.errorMsg;
      } else if (this.expirationDateInput.control.errors.hasOwnProperty('invalidDateError')) {
        currentUseErrorMsg = this.expirationDateInput.control.errors.invalidDateError.errorMsg;
      } else if (this.expirationDateInput.control.errors.hasOwnProperty('minDateError')) {
        currentUseErrorMsg = this.expirationDateInput.control.errors.minDateError.errorMsg;
      } else if (this.expirationDateInput.control.errors.hasOwnProperty('maxDateError')) {
        currentUseErrorMsg = this.expirationDateInput.control.errors.maxDateError.errorMsg;
      }
      this.notificationService.errorMsg(currentUseErrorMsg);
    }
  }

  public assignPrimaryAccessManager(): void {
    this.userRequestApiService.assignPrimaryAccessManager(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
        this.notificationService.successMsg('Successfully assigned yourself as Primary Access Manager.');
        this.userRequestManagementService.userRequest.participants = userRequest.participants;
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
        this.userRequestManagementService.getParticipantDetails();
        this.determineSupervisorAndPrimaryAccessManager();
      });
  }

  public unassignPrimaryAccessManager(): void {
    this.userRequestApiService.unassignPrimaryAccessManager(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
        this.notificationService.successMsg('Successfully unassigned yourself as Primary Access Manager.');
        this.userRequestManagementService.userRequest.participants = userRequest.participants;
        this.primaryAccessManager = null;
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
        this.userRequestManagementService.getParticipantDetails();
        this.determineSupervisorAndPrimaryAccessManager();
      });
  }

  public sendToAccessManagerForReview(): void {
    this.submitting = true;
    if (this.isValid()) {
      this.userRequestApiService.sendToAccessManagerForReview(this.userRequestManagementService.userRequest.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Successfully submitted the User Request to the Access Manager for review.');
          this.submitting = false;
          this.goToUserRequestManagementView();
        }, () => {
          this.submitting = false;
        });
    } else {
      this.generateWarningMessage();
      this.submitting = false;
    }
  }

  public sendToSupervisorForRework(): void {
    this.submitting = true;
    this.userRequestApiService.sendToSupervisorForRework(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Successfully sent the User Request back to the Supervisor for rework.');
        this.submitting = false;
        this.goToUserRequestManagementView();
      }, () => {
        this.submitting = false;
      });
  }

  public withdrawFromAccessManagerForSupervisorRework(): void {
    this.submitting = true;
    this.userRequestApiService.withdrawFromAccessManagerForSupervisorRework(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Successfully withdrawn from Access Manager for Supervisor rework.');
        this.submitting = false;
        this.goToUserRequestManagementView();
      }, () => {
        this.submitting = false;
      });
  }

  public sendToCandidateForCompletion(): void {
    this.submitting = true;
    if (this.isValid() && new Date(this.userRequestManagementService.userRequest.expirationDate) >= new Date()) {
      this.userRequestApiService.sendToCandidateForCompletion(this.userRequestManagementService.userRequest.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Successfully sent to the Candidate for requirements completion.');
          this.submitting = false;
          this.goToUserRequestManagementView();
        }, () => {
          this.submitting = false;
        });
    } else {
      if (!this.isValid()) {
        this.generateWarningMessage();
      } else {
        this.notificationService.errorMsg('The User Request has expired.');
      }
      this.submitting = false;
    }
  }

  public withdrawFromCandidate(): void {
    this.submitting = true;
    this.userRequestApiService.withdrawFromCandidate(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Successfully withdrawn from the Candidate.');
        this.submitting = false;
        this.goToUserRequestManagementView();
      }, () => {
        this.submitting = false;
      });
  }

  public approveByAccessManager(): void {
    this.submitting = true;
    if (this.isValid()) {
      this.userRequestApiService.approveByAccessManager(this.userRequestManagementService.userRequest.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Successfully approved.');
          this.submitting = false;
          this.goToUserRequestManagementView();
        }, () => {
          this.submitting = false;
        });
    } else {
      this.generateWarningMessage();
      this.submitting = false;
    }
  }

  public moveBackToRequirementVerification(): void {
    this.submitting = true;
    this.userRequestApiService.sendBackToRequirementVerification(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Successfully moved back to Requirement Verification.');
        this.submitting = false;
        this.goToUserRequestManagementView();
      }, () => {
        this.submitting = false;
      });
  }

  public sendBackToAccessManagerForRequirementVerification(): void {
    this.submitting = true;
    this.userRequestApiService.sendBackToRequirementVerification(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Successfully sent back to Access Manager for Requirement Verification.');
        this.submitting = false;
        this.goToUserRequestManagementView();
      }, () => {
        this.submitting = false;
      });
  }

  public rejectByAccessManager(): void {
    if (this.rejectionReason === null || this.rejectionReason.length === 0) {
      this.notificationService.errorMsg('Reason for rejecting this User Request is required.');
      return;
    } else {
      this.userRequestManagementService.userRequest.rejectReason = this.rejectionReason;
    }

    this.submitting = true;
    this.userRequestApiService.rejectByAccessManager(this.userRequestManagementService.userRequest.id, this.userRequestManagementService.userRequest.rejectReason)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Successfully rejected.');
        this.submitting = false;
        this.goToUserRequestManagementView();
      }, () => {
        this.submitting = false;
      });

    this.rejectConfirmMessageBoxComponent.hideDialog();
  }

  public activateBySupervisor(): void {
    this.submitting = true;
    if (this.isValid()) {
      this.userRequestApiService.activateBySupervisor(this.userRequestManagementService.userRequest.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Successfully activated. New User Profile created for the Candidate.');
          this.submitting = false;
          this.goToUserRequestManagementView();
        }, () => {
          this.submitting = false;
        });
    } else {
      this.generateWarningMessage();
      this.submitting = false;
    }
  }

  public openConfirmCancel(): void {
    this.cancelConfirmMessageBoxComponent.showDialog();
  }

  public cancelUserRequestConfirm(value: string): void {
    if (value === 'Yes') {
      this.clickedCancelUserRequest();
    } else {
      this.cancelConfirmMessageBoxComponent.hideDialog();
    }
  }

  private clickedCancelUserRequest(): void {
    if (this.cancellationReason === null || this.cancellationReason.length === 0) {
      this.notificationService.errorMsg('Reason for cancelling this User Request is required.');
      return;
    } else {
      this.userRequestManagementService.userRequest.cancelReason = this.cancellationReason;
    }

    this.cancelling = true;
      this.userRequestApiService.cancelUserRequest(this.userRequestManagementService.userRequest.id, this.userRequestManagementService.userRequest.cancelReason)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('User Request cancelled.');
          this.cancelling = false;
          this.goToUserRequestManagementView();
        }, () => {
          this.cancelling = false;
        });

    this.cancelConfirmMessageBoxComponent.hideDialog();
  }

  public openConfirmReject(): void {
    this.rejectConfirmMessageBoxComponent.showDialog();
  }

  public rejectUserRequestConfirm(value: string): void {
    if (value === 'Yes') {
      this.rejectByAccessManager();
    } else {
      this.rejectConfirmMessageBoxComponent.hideDialog();
    }
  }

  public goBack(): void {
    this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
    this.navigationService.back();
  }

  public goToUserRequestManagementView(): void {
    this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
    this.navigationService.navigateTo(RouteConstants.ACCESS_USER_REQUEST_MANAGEMENT);
  }

  private expandAllPanels(): void {
    this.identificationPanelCollapsed = false;
    this.orgAccessPanelCollapsed = false;
    this.rolesPanelCollapsed = false;
    this.assignableRolesPanelCollapsed = false;
    this.requirementsPanelCollapsed = false;

    if (this.userRequestRequirementsComponent != null) {
      this.userRequestRequirementsComponent.requirementReviewAndAcknowledgeComponent.forEach(reviewAckRequirementComponent => {
        if (reviewAckRequirementComponent != null) {
          reviewAckRequirementComponent.panelCollapsed = false;
        }
      });

      this.userRequestRequirementsComponent.requirementFileUploadComponent.forEach(fileUploadRequirementComponent => {
        if (fileUploadRequirementComponent != null) {
          fileUploadRequirementComponent.panelCollapsed = false;
        }
      });

      this.userRequestRequirementsComponent.requirementDocumentCompletionComponent.forEach(docCompletionRequirementComponent => {
        if (docCompletionRequirementComponent != null) {
          docCompletionRequirementComponent.panelCollapsed = false;
        }
      });
    }

    this.isAllExpanded = true;
  }

  private collapseAllPanels(): void {
    this.identificationPanelCollapsed = true;
    this.orgAccessPanelCollapsed = true;
    this.rolesPanelCollapsed = true;
    this.assignableRolesPanelCollapsed = true;
    this.requirementsPanelCollapsed = true;

    if (this.userRequestRequirementsComponent != null) {
      this.userRequestRequirementsComponent.requirementReviewAndAcknowledgeComponent.forEach(reviewAckRequirementComponent => {
        if (reviewAckRequirementComponent != null) {
          reviewAckRequirementComponent.panelCollapsed = true;
        }
      });

      this.userRequestRequirementsComponent.requirementFileUploadComponent.forEach(fileUploadRequirementComponent => {
        if (fileUploadRequirementComponent != null) {
          fileUploadRequirementComponent.panelCollapsed = true;
        }
      });

      this.userRequestRequirementsComponent.requirementDocumentCompletionComponent.forEach(docCompletionRequirementComponent => {
        if (docCompletionRequirementComponent != null) {
          docCompletionRequirementComponent.panelCollapsed = true;
        }
      });
    }

    this.isAllExpanded = false;
  }

  public updateCollapse(): void {
    if (this.isAllExpanded){
      this.collapseAllPanels();
    } else {
      this.expandAllPanels();
    }
  }

  private openNextPanel(): void {
    if (this.nextPanel === 'orgAccess') {
      this.identificationPanelCollapsed = true;
      this.rolesPanelCollapsed = true;
      this.assignableRolesPanelCollapsed = true;
      this.requirementsPanelCollapsed = true;
      this.orgAccessPanelCollapsed = false;
      this.nextPanel = 'roles';
    } else if (this.nextPanel === 'roles') {
      this.identificationPanelCollapsed = true;
      this.orgAccessPanelCollapsed = true;
      this.assignableRolesPanelCollapsed = true;
      this.requirementsPanelCollapsed = true;
      this.rolesPanelCollapsed = false;
      if (this.userProfileManagementService.isRoleWithAssignableRolesAssigned) {
        this.nextPanel = 'assignableRoles';
      } else {
        this.nextPanel = null;
      }
    } else if (this.nextPanel === 'assignableRoles') {
      this.identificationPanelCollapsed = true;
      this.orgAccessPanelCollapsed = true;
      this.rolesPanelCollapsed = true;
      this.requirementsPanelCollapsed = true;
      this.assignableRolesPanelCollapsed = false;
      this.nextPanel = null;
    } else if (this.nextPanel == null) {
      this.identificationPanelCollapsed = true;
      this.orgAccessPanelCollapsed = true;
      this.rolesPanelCollapsed = true;
      this.assignableRolesPanelCollapsed = true;
      this.requirementsPanelCollapsed = false;
    }
  }

  public openPreviousPanel(): void {
    if (this.nextPanel === 'assignableRoles') {
      this.identificationPanelCollapsed = true;
      this.rolesPanelCollapsed = true;
      this.assignableRolesPanelCollapsed = true;
      this.requirementsPanelCollapsed = true;
      this.orgAccessPanelCollapsed = false;
      this.nextPanel = 'roles';
      this.cdr.detectChanges();
    } else if (this.nextPanel === 'roles') {
      this.orgAccessPanelCollapsed = true;
      this.rolesPanelCollapsed = true;
      this.assignableRolesPanelCollapsed = true;
      this.requirementsPanelCollapsed = true;
      this.identificationPanelCollapsed = false;
      this.nextPanel = 'orgAccess';
      this.cdr.detectChanges();
    } else if (this.nextPanel == null) {
      this.identificationPanelCollapsed = true;
      this.assignableRolesPanelCollapsed = true;
      this.requirementsPanelCollapsed = true;
      if (this.userProfileManagementService.isRoleWithAssignableRolesAssigned) {
        this.orgAccessPanelCollapsed = true;
        this.rolesPanelCollapsed = false;
        this.nextPanel = 'assignableRoles';
      } else {
        this.rolesPanelCollapsed = true;
        this.orgAccessPanelCollapsed = false;
        this.nextPanel = 'roles';
      }
    }
  }

  public renderTree(): void {
    /* Tree won't render when opening collapsed Org Access panel without this
    - See 'Tree not rendered' here: https://angular2-tree.readme.io/docs/common-issues*/
    setTimeout(() => {
      if (this.profileAccessComponent != null && this.profileAccessComponent.organizationManagementComponent != null) {
        this.profileAccessComponent.organizationManagementComponent.orgTreeComponent.treeRoot.sizeChanged();
      }
    });
  }

  public setupNewParticipant(): void {
    this.newParticipant = true;
    this.selectedNewParticipantType = null;
    this.selectedNewParticipantId = null;
    this.availableParticipantsOptions = null;
  }

  public clearNewParticipant(): void {
    this.newParticipant = false;
    this.selectedNewParticipantType = null;
    this.selectedNewParticipantId = null;
    this.availableParticipantsOptions = null;
  }

  public getAvailableParticipants(): void {
    this.selectedNewParticipantId = null;

    if (!this.selectedNewParticipantType) {
      return;
    }

    this.loadingAvailableParticipants = true;
    this.userRequestApiService.getAvailableParticipants(this.userRequestManagementService.userRequest.id, this.selectedNewParticipantType)
      .pipe(takeUntil(this.destroy$))
      .subscribe((participants: UserRequestParticipantDetails[]) => {
        this.availableParticipantsOptions = participants.map(participant => {
          return {
            text: participant.fullName,
            value: participant.appUserProfileRefId
          };
        });
        this.loadingAvailableParticipants = false;
      }, () => {
        this.loadingAvailableParticipants = false;
      });
  }

  public saveNewParticipant(): void {
    for (const participant of this.userRequestManagementService.userRequest.participants) {
      if (participant.userProfileRef.id === this.selectedNewParticipantId) {
        this.notificationService.errorMsg('Participant already exists in this User Request.');
        return;
      }
    }

    this.savingNewParticipant = true;
    this.userRequestApiService.saveNewParticipant(this.userRequestManagementService.userRequest.id, this.selectedNewParticipantType, this.selectedNewParticipantId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
        this.userRequestManagementService.userRequest.participants = userRequest.participants;
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
        this.savingNewParticipant = false;
        this.clearNewParticipant();
        if (!this.newUserRequest && this.userRequestManagementService.userRequest.state !== this.userRequestManagementService.PRESUBMITTAL_LABEL) {
          this.userRequestManagementService.getParticipantDetails();
        }
        this.notificationService.successMsg('New User Request participant saved successfully.');
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
      }, () => {
        this.savingNewParticipant = false;
      }
    );
  }

  public addComment(commentStr: string): void  {
    if (commentStr) {
      this.userRequestApiService.addComment(this.userRequestManagementService.userRequest.id, commentStr)
        .pipe(takeUntil(this.destroy$))
        .subscribe((userRequest: UserRequest) => {
          this.userRequestManagementService.userRequest.comments = userRequest.comments;
          if (this.userRequestIdentificationComponent != null) {
            this.userRequestIdentificationComponent.syncUserRequestEdit();
          }
          this.commentToBeAdded = null;
          this.notificationService.successMsg(NotificationMessages.REQUEST_REVIEW_COMMENT_ADDED);
        });
    }
  }

  public removeComment(comment: UserRequestComment): void {
    this.userRequestApiService.removeComment(this.userRequestManagementService.userRequest.id, comment.commentId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
        this.userRequestManagementService.userRequest.comments = userRequest.comments;
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
        this.notificationService.successMsg(ContentConstants.COMMENT_SUCCESSFULL_DELETE);
      });
  }

  public trackByRecordId(index: number, record: any): string {
    return record._id;
  }

  public transitionsDataDisplayUpdated(data: any): void {
    this.userRequestManagementService.userRequest.transitions = data.length ? data : [];
  }

  public loadTransitions(): void  {
    this.loadingTransitions = true;
    this.userRequestApiService.getUserRequestDetailsById(this.userRequestManagementService.userRequest.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequest: UserRequest) => {
        userRequest = this.userRequestManagementService.formatDates(userRequest);
        this.userRequestManagementService.userRequest = userRequest;
        if (this.userRequestIdentificationComponent != null) {
          this.userRequestIdentificationComponent.syncUserRequestEdit();
        }
        this.transitionsListWrapperComponent.populateDataList(this.userRequestManagementService.userRequest.transitions);
        this.setPreviousState();
        this.loadingTransitions = false;
      }, () => {
        this.loadingTransitions = false;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
