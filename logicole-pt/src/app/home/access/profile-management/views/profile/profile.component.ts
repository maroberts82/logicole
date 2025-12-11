import {AfterContentChecked, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {ContentConstants, ElementConstants, ProfileStatusConstants, RouteConstants} from '@lc-constants/*';
import {RoleRef} from '../../../../../models/role-ref.model';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {MessageBoxConfiguration} from '../../../../../models/message-box-configuration';
import {LcMessageBoxComponent} from '../../../../../common-components/panels/lc-message-box/lc-message-box.component';
import {InvitationApiService} from '../../services/invitation-api.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {ProfileIdentificationComponent} from '../../components/profile-identification/profile-identification.component';
import {ProfileAccessComponent} from '../profile-access/profile-access.component';
import {ProfileRolesComponent} from '../profile-roles/profile-roles.component';
import {ProfileStatusComponent} from '../profile-status/profile-status.component';
import {ProfileInvitationComponent} from '../profile-invitation/profile-invitation.component';
import {BreadcrumbService} from '../../../../../services/breadcrumb.service';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {UserProfile} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {ProfileUpdateReason} from '../../../../../models/profile-update-reason';

@Component({
  selector: 'lc-profile',
  templateUrl: './profile.component.html'
})
export class ProfileComponent implements OnInit, AfterContentChecked, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public roleRefs: RoleRef[];
  public currentUser: CurrentUserProfile;
  private isGlobalAccessManager: boolean;
  private hasEditProfilePermission: boolean;
  private hasEditAccess: boolean;
  private hasSystemProfileEditPermission: boolean;
  public isPendingUserProfile: boolean;
  public deletionReason: string = null;
  public editAllowed: boolean;
  public isOwnProfile: boolean = false;
  public editOwnProfileAllowed: boolean = false;
  public editingIdentification: boolean = false;
  public editingAccess: boolean = false;
  public editingRoles: boolean = false;
  public editingAssignableRoles: boolean = false;
  public editingStatus: boolean = false;
  public editingInvitation: boolean = false;
  public isAllAssignableRoles: boolean = false;
  public accessTo: Array<any> = [];
  public isLoadingAccessTo: boolean;
  public isLoading: boolean;
  public confirmCancelMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };
  @ViewChild('confirmCancelBox', {static: true})
  public confirmCancelBox: LcMessageBoxComponent;
  public cancelReason: string;

  public confirmDenyMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };
  @ViewChild('confirmDenyBox', {static: true})
  public confirmDenyBox: LcMessageBoxComponent;
  public denyReason: string;

  @ViewChild('confirmDeleteBox', {static: true})
  public deleteConfirmMessageBoxComponent: LcMessageBoxComponent;

  @ViewChild('assignableRolesForm', {static: false})
  public assignableRolesForm: NgForm;

  public deleteConfirmMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };

  @ViewChild(ProfileIdentificationComponent)
  public profileIdentificationComponent: ProfileIdentificationComponent;
  @ViewChild(ProfileAccessComponent)
  public profileAccessComponent: ProfileAccessComponent;
  @ViewChild('rolesComponent')
  public rolesComponent: ProfileRolesComponent;
  @ViewChild('assignableRolesComponent')
  public assignableRolesComponent: ProfileRolesComponent;
  @ViewChild(ProfileStatusComponent)
  public profileStatusComponent: ProfileStatusComponent;
  @ViewChild(ProfileInvitationComponent)
  public profileInvitationComponent: ProfileInvitationComponent;

  @ViewChild('profileUpdateReasonsDataWrapper', {static: true})
  public profileUpdateReasonsDataWrapper: LcDataWrapperComponent;
  public profileUpdateReasonsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'profileUpdateReasonsDataWrapper',
    title: 'Profile Update Reasons',
    showRefresh: true,
    sortSettings: {
      defaultSortField: 'updatedDate',
      sortDirection: '-'
    },
    dataFields: [
      {name: 'updatedDate', label: 'Updated Date', filterable: true, sortable: true, dataType: 'dateTime'},
      {name: 'fullName', label: 'Updated By', filterable: true, sortable: true},
      {name: 'profileSection', label: 'Section', filterable: true, sortable: true},
      {name: 'reason', label: 'Reason', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 25
    },
    isInnerObject: true,
    isCollapsible: true,
    isCollapsed: true,
    showExport: false
  };
  public displayProfileUpdateReasons: ProfileUpdateReason[];

  constructor(private breadcrumbService: BreadcrumbService,
              private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private organizationService: OrganizationService,
              private permissionService: PermissionService,
              private profileApiService: ProfileApiService,
              private scopeCoversService: ScopeCoversService,
              public userProfileManagementService: ProfileManagementService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {

    this.subscribeToRefresh();

    this.profileUpdateReasonsDataWrapper.populateDataList([]);

    this.currentUser = this.loginService.getCurrentUser();
    this.isGlobalAccessManager = this.permissionService.checkElements(ElementConstants.GLOBAL_ACCESS);

    this.hasSystemProfileEditPermission = this.permissionService.checkElements(ElementConstants.SYS_PROFILE_EDIT) &&
      this.userProfileManagementService.userProfile.isSystemProfile === true;

    this.hasEditProfilePermission = this.permissionService.checkElements(ElementConstants.USER_PROFILE_EDIT);

    if (this.userProfileManagementService.userProfile) {
      if (!this.utilService.isNullOrEmpty(this.currentUser.profile)
        && !this.utilService.isNullOrEmpty(this.userProfileManagementService.userProfile.pkiDn)
        && this.currentUser.profile.pkiDn === this.userProfileManagementService.userProfile.pkiDn) {
        this.isOwnProfile = true;
        this.checkIfAllowOwnProfileEditing();
      }
      this.roleRefs = this.userProfileManagementService.userProfile.roleRefs;
      this.isAllAssignableRoles = this.userProfileManagementService.userProfile.isAllAssignableRoles;
      this.isPendingUserProfile = this.userProfileManagementService.userProfile.invitation.acceptedDate === null;
      this.getScopeCovers();
      this.hasEditAccess = (this.loginService.getCurrentUserProfileNodeRefId() === this.userProfileManagementService.userProfile.managedByNodeRef.id || this.isGlobalAccessManager);
      this.editAllowed = (this.hasSystemProfileEditPermission || (this.hasEditProfilePermission && this.hasEditAccess))
        && (!this.isOwnProfile || (this.isOwnProfile && this.editOwnProfileAllowed));
      this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.userProfileManagementService.userProfile.roleRefs);

      this.loadProfileUpdateReasons();

    } else {
      this.goBack();
    }

  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.userProfileManagementService.profileData$,
      this.loadProfileUpdateReasons.bind(this));
  }

  private loadProfileUpdateReasons(): void {
    this.isLoading = true;
    this.profileApiService.getUserProfileById(this.userProfileManagementService.userProfile.id).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe((response: UserProfile) => {
      if (this.userProfileManagementService.userProfile.profileUpdateReasons) {
        this.profileUpdateReasonsDataWrapper.populateDataList(this.mapExtraFields(response.profileUpdateReasons));
      } else {
        this.profileUpdateReasonsDataWrapper.populateDataList([]);
      }
    });
  }

  private mapExtraFields(profileUpdateReasons: ProfileUpdateReason[]): ProfileUpdateReason[] {
    return profileUpdateReasons.map(profileUpdateReason => {
      return {
        ...profileUpdateReason,
        fullName: profileUpdateReason.updatedBy.fullName || ''
      };
    });
  }

  public onReasonsRefresh() {
    this.loadProfileUpdateReasons();
  }

  public ngAfterContentChecked(): void {
    if (this.userProfileManagementService.refreshProfile || this.userProfileManagementService.reloadProfileComponent) {
      this.userProfileManagementService.refreshProfile = false;
      this.userProfileManagementService.reloadProfileComponent = false;
      this.roleRefs = this.userProfileManagementService.userProfile.roleRefs;
      if (!this.utilService.isNullOrEmpty(this.currentUser.profile)
        && !this.utilService.isNullOrEmpty(this.userProfileManagementService.userProfile.pkiDn)
        && this.currentUser.profile.pkiDn === this.userProfileManagementService.userProfile.pkiDn) {
        this.isOwnProfile = true;
        this.checkIfAllowOwnProfileEditing();
      }
      this.getScopeCovers();
    }
  }

  private getScopeCovers(): void {
    this.isLoadingAccessTo = true;
    this.scopeCoversService.getScopeCoversByOrganizationRefs(this.userProfileManagementService.userProfile.nodeTypeRef.id, this.userProfileManagementService.userProfile.scopeNodeRefs)
      .pipe(takeUntil(this.destroy$))
      .subscribe(organizations => {
        this.accessTo = organizations;
        this.isLoadingAccessTo = false;
      });
  }

  private checkIfAllowOwnProfileEditing(): void {
    if (!this.isGlobalAccessManager && !this.hasSystemProfileEditPermission && !this.hasEditProfilePermission) {
      return;
    }

    this.profileApiService.isOwnProfileEditingAllowed()
      .pipe(takeUntil(this.destroy$))
      .subscribe(editOwnProfileAllowed => {
        this.editOwnProfileAllowed = editOwnProfileAllowed;
        this.editAllowed = (this.hasSystemProfileEditPermission || (this.hasEditProfilePermission && this.hasEditAccess))
          && (!this.isOwnProfile || (this.isOwnProfile && this.editOwnProfileAllowed));
      });
  }

  public approveInvitation(): void {
    this.userProfileManagementService.userProfile.userProfileStatus = ProfileStatusConstants.STATUS_ACTIVE;
    const invitationId = this.userProfileManagementService.userProfile.invitation.id;
    if (!invitationId) {
      this.notificationService.errorMsg('Invitation Id is null');
    } else {
      if (!this.userProfileManagementService.userProfile.pkiDn) {
        this.notificationService.errorMsg('PKI DN is required.');
      } else {
        this.invitationApiService.approveInvitationByManager(this.userProfileManagementService.userProfile)
          .pipe(takeUntil(this.destroy$))
          .subscribe(userProfile => {
            this.userProfileManagementService.userProfile = userProfile;
            this.userProfileManagementService.refresh = true;
            this.notificationService.successMsg('Successfully accepted the invitation.');
            this.sendActivatedByManagerEmail();
            this.goBack();
          });
      }
    }
  }

  public approveGroupInvitation() {
    this.invitationApiService.approveInvitationByManager(this.userProfileManagementService.userProfile)
      .pipe(takeUntil(this.destroy$))
      .subscribe(userProfile => {
        this.userProfileManagementService.userProfile = userProfile;
        this.userProfileManagementService.refresh = true;
        this.notificationService.successMsg('Successfully approved the group invitation.');
        this.sendManagerApprovedEmail();
        this.goBack();
      });
  }

  public goBack(): void {
    if (this.breadcrumbService.getPreviousRoute() != null && this.breadcrumbService.getPreviousRoute().name === RouteConstants.ACCESS_GROUP_INVITATION.name) {
      this.navigationService.navigateTo(RouteConstants.ACCESS_GROUP_INVITATION);
    } else {
      this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
    }
  }

  private isInvitationReady(): boolean {
    return this.userProfileManagementService.userProfile !== null &&
      this.userProfileManagementService.userProfile.invitation.id !== null &&
      this.userProfileManagementService.userProfile.invitation.acceptedDate == null &&
      this.userProfileManagementService.userProfile.invitation.deniedDate == null;
  }

  public showSingleInvitationButtons(): boolean {
    return this.isInvitationReady() && this.hasEditAccess && this.hasEditProfilePermission;
  }

  public showEditInvitationButton(): boolean {
    return this.isInvitationReady() && this.hasEditAccess && this.hasEditProfilePermission;
  }

  public showGroupInvitationButtons(): boolean {
    let showButton: boolean = false;

    if (this.userProfileManagementService.userProfile.invitation.id !== null &&
      this.userProfileManagementService.userProfile.userProfileStatus === ProfileStatusConstants.STATUS_PENDING &&
      this.hasEditAccess &&
      this.userProfileManagementService.userProfile.invitation.status === 'Pending Manager Approval') {

      if (this.hasEditProfilePermission) {
        showButton = true;
      }
    }

    return showButton;
  }

  public resendInvitation(): void {
    const invitationId = this.userProfileManagementService.userProfile.invitation.id;
    if (invitationId === null) {
      this.notificationService.errorMsg('Invitation Id is null.');
    } else {
      this.invitationApiService.invitationResend(invitationId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(userProfile => {
          if (userProfile && userProfile.invitation && userProfile.invitation.sentDate) {
            this.userProfileManagementService.userProfile = userProfile;
            this.userProfileManagementService.refresh = true;
            this.notificationService.successMsg('Application invitation resent.');
          } else {
            this.notificationService.warningMsg('Unable to resend the application invitation.');
          }
        });
    }
  }

  public openCancelInvitationModal(): void {
    this.cancelReason = null;
    this.confirmCancelBox.showDialog();
  }

  public cancelInvitation(value: string): void {
    if (value === 'Yes') {
      const invitationId = this.userProfileManagementService.userProfile.invitation.id;
      if (invitationId === null) {
        this.notificationService.errorMsg('Invitation Id is null');
        return;
      } else if (!this.cancelReason) {
        this.notificationService.errorMsg('Reason for cancelling is required.');
        return;
      } else {
        this.invitationApiService.invitationDeniedByAdmin(invitationId, this.cancelReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(response => {
            this.userProfileManagementService.refresh = true;
            this.notificationService.successMsg('Successfully canceled the invitation.');
            this.goBack();
          });
      }
    }
    this.confirmCancelBox.hideDialog();
  }

  public openDenyGroupInvitationModal(): void {
    this.denyReason = null;
    this.confirmDenyBox.showDialog();
  }

  public denyGroupInvitation(value: string): void {
    if (value === 'Yes') {
      if (!this.denyReason) {
        this.notificationService.errorMsg('Reason for denying is required.');
        return;
      } else {
        this.invitationApiService.denyGroupInvitationByManager(this.userProfileManagementService.userProfile.id, this.denyReason)
          .pipe(takeUntil(this.destroy$))
          .subscribe(response => {
            this.userProfileManagementService.refresh = true;
            this.notificationService.successMsg('Successfully declined the group invitation.');
            this.sendManagerDeniedEmail();
            this.goBack();
          });
      }
    }
    this.confirmDenyBox.hideDialog();
  }

  public openConfirmDelete(): void {
    this.deleteConfirmMessageBoxComponent.showDialog();
  }

  public deleteProfileConfirm(value: string): void {
    if (value === 'Yes') {
      this.clickedDeleteProfile();
    } else {
      this.deleteConfirmMessageBoxComponent.hideDialog();
    }
  }

  private clickedDeleteProfile(): void {
    if (this.deletionReason === null || this.deletionReason.length === 0) {
      this.notificationService.errorMsg('Reason for deleting this profile is required.');
      return;
    } else {
      this.userProfileManagementService.userProfile.deleteReason = this.deletionReason;
    }

    this.userProfileManagementService.deleteUserProfile(this.userProfileManagementService.userProfile.id, this.userProfileManagementService.userProfile.deleteReason)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.notificationService.successMsg('Profile deleted');
        this.userProfileManagementService.refresh = true;
        this.userProfileManagementService.reloadProfileComponent = true;
        this.userProfileManagementService.reloadProfileManagementComponent = true;
        this.editingStatus = false;
        this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
      });

    this.deleteConfirmMessageBoxComponent.hideDialog();
  }

  public showStatusActions(): boolean {
    return this.userProfileManagementService.userProfile.userProfileStatus !== ProfileStatusConstants.STATUS_PENDING;
  }

  private sendActivatedByManagerEmail() {
    this.invitationApiService.sendActivatedByManagerEmail(this.userProfileManagementService.userProfile.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.notificationService.successMsg(ContentConstants.EMAIL_SENT_TO_USER);
      }, error => {
        this.notificationService.warningMsg(ContentConstants.UNABLE_TO_EMAIL_USER);
        this.logger.error(`Error sending email: ${error.statusText}`);
      });
  }

  private sendManagerDeniedEmail() {
    this.invitationApiService.sendManagerDeniedEmail(this.userProfileManagementService.userProfile.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.notificationService.successMsg(ContentConstants.EMAIL_SENT_TO_USER);
      }, error => {
        this.notificationService.warningMsg(ContentConstants.UNABLE_TO_EMAIL_USER);
        this.logger.error(`Error sending email: ${error.statusText}`);
      });
  }

  private sendManagerApprovedEmail() {
    this.invitationApiService.sendManagerApprovedEmail(this.userProfileManagementService.userProfile.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(userProfile => {
        this.notificationService.successMsg(ContentConstants.EMAIL_SENT_TO_USER);
      }, error => {
        this.notificationService.warningMsg(ContentConstants.UNABLE_TO_EMAIL_USER);
        this.logger.error(`Error sending email: ${error.statusText}`);
      });
  }

  public editIdentificationInformation() {
    this.editingIdentification = true;
  }

  public editAccessInformation() {
    this.editingAccess = true;
  }

  public editRolesInformation() {
    this.editingRoles = true;
    this.userProfileManagementService.userProfile.recentProfileUpdateReason = null;
  }

  public editAssignableRoles() {
    this.editingAssignableRoles = true;
    this.userProfileManagementService.userProfile.recentProfileUpdateReason = null;
  }

  public editStatusInformation() {
    this.editingStatus = true;
  }

  public editInvitationInformation() {
    this.editingInvitation = true;
  }

  public saveIdentification(): void {
    this.profileIdentificationComponent.saveIdentification();
  }

  public saveAccess(): void {
    this.profileAccessComponent.saveAccess();
  }

  public saveRoles(): void {
    this.rolesComponent.saveRoles();
  }

  public saveAssignableRoles(): void {
    if (this.assignableRolesForm.valid) {
      this.userProfileManagementService.saveUserProfileAssignableRoles(this.userProfileManagementService.userProfile.id,
        this.userProfileManagementService.userProfile.recentProfileUpdateReason,
        this.isAllAssignableRoles,
        this.assignableRolesComponent.getRoles())
        .pipe(takeUntil(this.destroy$))
        .subscribe((userProfile: UserProfile) => {
          this.userProfileManagementService.profileData$.next(true);
          this.userProfileManagementService.userProfile.assignableRoleRefs = userProfile.assignableRoleRefs;
          this.userProfileManagementService.userProfile.isAllAssignableRoles = userProfile.isAllAssignableRoles;
          this.notificationService.successMsg('Assignable Roles saved successfully');
          this.userProfileManagementService.refreshProfile = true;
          this.userProfileManagementService.reloadProfileComponent = true;
          this.userProfileManagementService.reloadProfileManagementComponent = true;
          this.editingAssignableRoles = false;
        }, () => {
          this.editingAssignableRoles = false;
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.assignableRolesForm));
    }
  }

  public saveStatus(): void {
    this.profileStatusComponent.submitRenewal();
  }

  public saveInvitation(): void {
    this.profileInvitationComponent.saveInvitation();
  }

  public cancelIdentificationEdit() {
    this.editingIdentification = false;
  }

  public cancelAccessEdit() {
    this.editingAccess = false;
  }

  public cancelRolesEdit() {
    this.editingRoles = false;
  }

  public cancelAssignableRolesEdit() {
    this.editingAssignableRoles = false;
    this.isAllAssignableRoles = this.userProfileManagementService.userProfile.isAllAssignableRoles;
  }

  public cancelStatusEdit() {
    this.editingStatus = false;
  }

  public cancelInvitationEdit() {
    this.editingInvitation = false;
  }

  public isAccessFormValid() {
    if (this.profileAccessComponent != null) {
      return this.profileAccessComponent.isValid();
    } else {
      return false;
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


}
