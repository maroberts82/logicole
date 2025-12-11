import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {GroupInvitation} from '../../../../../models/group-invitation.model';
import {RoleRef} from '../../../../../models/role-ref.model';
import {RoleCollectionsComponent} from '../../components/role-collections/role-collections.component';
import {InvitationApiService} from '../../services/invitation-api.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UserRequestManagementService} from '../../../user-request-management/services/user-request-management.service';
import {UserRequestApiService} from '../../../user-request-management/services/user-request-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {CurrentUserProfile} from '@lc-app-models';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-profile-roles',
  templateUrl: './profile-roles.component.html'
})
export class ProfileRolesComponent implements OnInit, OnDestroy {

  public groupInvitation: GroupInvitation;
  public newProfileMode: boolean;
  public roleRefs: RoleRef[];
  public isAllAssignableRoles: boolean = false;
  public currentUser: CurrentUserProfile;
  public isGroupProfile: boolean = false;
  public isLoading: boolean = false;

  @ViewChild('roleCollections')
  public roleCollections: RoleCollectionsComponent;

  @ViewChild('assignableRoleCollections')
  public assignableRoleCollections: RoleCollectionsComponent;

  @ViewChild('groupAssignableRoleCollections')
  public groupAssignableRoleCollections: RoleCollectionsComponent;

  @Input() public editProfileMode: boolean;
  @Input() public editGroupInvitationMode: boolean;
  @Input() public userRequestMode: boolean;
  @Input() public allAssignableRolesMode: boolean;
  @Input() public isAssignableRoles: boolean;
  @Input() public editingRoles: boolean;
  @Output() public editingRolesChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('rolesForm', {static: false})
  public rolesForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private profileApiService: ProfileApiService,
              public userProfileManagementService: ProfileManagementService,
              private userRequestApiService: UserRequestApiService,
              private userRequestManagementService: UserRequestManagementService) {
  }

  public ngOnInit(): void {
    this.currentUser = this.loginService.getCurrentUser();
    this.groupInvitation = this.userProfileManagementService.groupInvitation;
    this.newProfileMode = !this.userRequestMode ? this.userProfileManagementService.isNewInvitation() : false;

    if (this.userRequestMode) {
      this.isAllAssignableRoles = this.userRequestManagementService.userRequest.isAllAssignableRoles;
      if (this.isAssignableRoles) {
        this.roleRefs = this.userRequestManagementService.userRequest.assignableRoleRefs;
      } else {
        this.roleRefs = this.userRequestManagementService.userRequest.roleRefs;
      }
    } else if (this.userProfileManagementService.userProfile) {
      this.isAllAssignableRoles = this.userProfileManagementService.userProfile.isAllAssignableRoles;
      if (this.isAssignableRoles) {
        this.roleRefs = this.userProfileManagementService.userProfile.assignableRoleRefs;
      } else {
        this.roleRefs = this.userProfileManagementService.userProfile.roleRefs;
      }

    } else if (this.groupInvitation) {
      this.isAllAssignableRoles = this.groupInvitation.userProfileTemplate.isAllAssignableRoles;
      if (this.isAssignableRoles) {
        this.roleRefs = this.groupInvitation.userProfileTemplate.assignableRoleRefs;
      } else {
        this.roleRefs = this.groupInvitation.userProfileTemplate.roleRefs;
      }
      this.isGroupProfile = true;
    } else {
      this.goToUserProfileManagement();
    }

    if (this.newProfileMode) {
      this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.roleRefs);
    }
  }

  public saveRoles(): void {
    if (this.rolesForm.valid) {
      this.userProfileManagementService.refresh = true;
      if (this.userProfileManagementService.userProfile) {
        this.saveUserProfileRoles();
      } else {
        this.saveGroupInvitationRoles();
      }
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.rolesForm));
    }
  }

  private saveUserProfileRoles(): void {
    this.userProfileManagementService.userProfile.roleRefs = this.getRoles();
    this.profileApiService.saveUserProfileRoles(this.userProfileManagementService.userProfile).subscribe(userProfile => {
      this.userProfileManagementService.profileData$.next(true);
      this.userProfileManagementService.userProfile = userProfile;
      this.userProfileManagementService.refreshProfile = true;
      if (this.userProfileManagementService.userProfile != null) {
        this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.userProfileManagementService.userProfile.roleRefs);
        this.notificationService.successMsg('Profile Roles saved successfully.');
        this.userProfileManagementService.reloadProfileComponent = true;
        this.userProfileManagementService.reloadProfileManagementComponent = true;
        if (this.editProfileMode) {
          this.editingRoles = false;
          this.editingRolesChange.emit(this.editingRoles);
        } else {
          this.goBack();
        }
      }
    });
  }

  private saveGroupInvitationRoles(): void {
    this.groupInvitation.userProfileTemplate.roleRefs = this.getRoles();

    const invitationUrl = this.groupInvitation.invitationUrl;
    this.invitationApiService.updateGroupInvitation(this.groupInvitation).subscribe((groupInvitation) => {
      this.userProfileManagementService.setGroupInvitation(groupInvitation);
      this.groupInvitation = this.userProfileManagementService.groupInvitation;
      this.groupInvitation.invitationUrl = invitationUrl;
      this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.userProfileManagementService.groupInvitation.userProfileTemplate.roleRefs);
      this.userProfileManagementService.refreshGroupInvitation = true;
      this.notificationService.successMsg('Roles saved successfully.');
      this.userProfileManagementService.reloadProfileComponent = true;
      this.userProfileManagementService.reloadProfileManagementComponent = true;
      if (this.editGroupInvitationMode) {
        this.editingRoles = false;
        this.editingRolesChange.emit(this.editingRoles);
      } else {
        this.goBack();
      }
    });
  }

  public goBack(): void {
    if (this.newProfileMode) {
      this.goToAccess();
    } else {
      this.navigationService.back();
    }
  }

  private goToUserProfileManagement(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }

  private goToAccess(): void {
    if (this.userProfileManagementService.userProfile) {
      this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_INVITATION_ACCESS);
    } else {
      this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION_ACCESS);
    }
  }

  public goToConfirm(): void {
    if (this.userProfileManagementService.userProfile) {
      this.userProfileManagementService.userProfile.roleRefs = this.getRoles();
      this.userProfileManagementService.userProfile.assignableRoleRefs = this.getAssignableRoles();
      this.userProfileManagementService.userProfile.isAllAssignableRoles = this.isAllAssignableRoles;

      if (this.userProfileManagementService.userProfile.isAllAssignableRoles) {
        this.userProfileManagementService.userProfile.assignableRoleRefs = [];
      }

      this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_INVITATION_CONFIRM);
    } else {
      this.groupInvitation.userProfileTemplate.roleRefs = this.getRoles();
      this.groupInvitation.userProfileTemplate.assignableRoleRefs = this.getGroupAssignableRoles();
      this.groupInvitation.userProfileTemplate.isAllAssignableRoles = this.isAllAssignableRoles;
      this.userProfileManagementService.setGroupInvitation(this.groupInvitation);
      if (this.groupInvitation.userProfileTemplate.isAllAssignableRoles) {
        this.groupInvitation.userProfileTemplate.assignableRoleRefs = [];
      }

      this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION_CONFIRM);
    }
  }

  public getRoles(): RoleRef[] {
    const roleRefs: RoleRef[] = [];
    this.roleCollections.roleCollections.forEach(roleCollection => {
      roleCollection.allOpts.filter(roleOpt => (roleOpt.allowed || roleOpt.systemRole) && !roleOpt.disabled).forEach(roleOpt => {
        const assignedRole = new RoleRef();
        assignedRole.id = roleOpt.id;
        assignedRole.name = roleOpt.name;
        roleRefs.push(assignedRole);
      });
    });
    return roleRefs;
  }

  public getAssignableRoles(): RoleRef[] {
    const assignableRoleRefs: RoleRef[] = [];
    if (this.userProfileManagementService.isRoleWithAssignableRolesAssigned
      && this.assignableRoleCollections != null
      && this.assignableRoleCollections.roleCollections != null
      && this.assignableRoleCollections.roleCollections.length > 0) {
      this.assignableRoleCollections.roleCollections.forEach(assignableRoleCollection => {
        assignableRoleCollection.allOpts.filter(roleOpt => roleOpt.allowed && !roleOpt.disabled).forEach(roleOpt => {
          const assignableRole = new RoleRef();
          assignableRole.id = roleOpt.id;
          assignableRole.name = roleOpt.name;
          assignableRoleRefs.push(assignableRole);
        });
      });
    }
    return assignableRoleRefs;
  }

  public getGroupAssignableRoles(): RoleRef[] {
    const groupAssignableRoleRefs: RoleRef[] = [];
    if (this.userProfileManagementService.isRoleWithAssignableRolesAssigned
      && this.groupAssignableRoleCollections != null
      && this.groupAssignableRoleCollections.roleCollections != null
      && this.groupAssignableRoleCollections.roleCollections.length > 0) {
      this.groupAssignableRoleCollections.roleCollections.forEach(groupAssignableRoleCollection => {
        groupAssignableRoleCollection.allOpts.filter(roleOpt => roleOpt.allowed && !roleOpt.disabled).forEach(roleOpt => {
          const groupAssignableRole = new RoleRef();
          groupAssignableRole.id = roleOpt.id;
          groupAssignableRole.name = roleOpt.name;
          groupAssignableRoleRefs.push(groupAssignableRole);
        });
      });
    }
    return groupAssignableRoleRefs;
  }

  public determineIfRoleWithAssignableRolesAssigned($event): void {
    if (!this.newProfileMode) {
      return;
    }

    if (!this.userProfileManagementService.roleIdsWithAssignableRoles.length) {
      this.isLoading = true;
      this.profileApiService.getRoleIdsWithAssignableRoles()
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(roleIds => {
          this.userProfileManagementService.roleIdsWithAssignableRoles = roleIds;
          this.checkIfRoleAssigned(this.getRoles());
        });
    } else {
      this.checkIfRoleAssigned(this.getRoles());
    }
  }

  private checkIfRoleAssigned(roleRefs: RoleRef[]): void {
    let isRoleWithAssignableRolesAssigned = false;
    for (const id of this.userProfileManagementService.roleIdsWithAssignableRoles) {
      const roleRefsWithAssignableRoles = roleRefs.filter((role) => role.id === id);
      if (roleRefsWithAssignableRoles != null && roleRefsWithAssignableRoles.length > 0) {
        isRoleWithAssignableRolesAssigned = true;
      }
    }
    this.userProfileManagementService.isRoleWithAssignableRolesAssigned = isRoleWithAssignableRolesAssigned;

    if (!this.userProfileManagementService.isRoleWithAssignableRolesAssigned) {
      this.clearOutAssignableRoles();
    }
  }

  public clearOutAssignableRoles(): void {
    if (this.userProfileManagementService.userProfile) {
      this.userProfileManagementService.userProfile.assignableRoleRefs = [];
      this.userProfileManagementService.userProfile.isAllAssignableRoles = false;
    }
    if (this.groupInvitation) {
      this.groupInvitation.userProfileTemplate.assignableRoleRefs = [];
      this.groupInvitation.userProfileTemplate.isAllAssignableRoles = false;
    }
  }

  public isLoadingRoles($event: boolean) {
    this.isLoading = $event;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
