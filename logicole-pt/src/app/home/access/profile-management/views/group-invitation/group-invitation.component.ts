import {AfterContentChecked, Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent} from '../../../../../common-components/lc-data-wrapper/lc-data-wrapper.component';
import {LcDataWrapperSettings} from '../../../../../common-components/lc-data-wrapper/model';
import {GroupInvitationProfileTableData} from '../../../../../models/group-invitation-profile-table-data';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {RoleRef} from '../../../../../models/role-ref.model';
import {InvitationApiService} from '../../services/invitation-api.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UserProfile} from '../../../../../models/user-profile.model';
import {GroupInvitationInformationComponent} from '../group-invitation-information/group-invitation-information.component';
import {ProfileAccessComponent} from '../profile-access/profile-access.component';
import {ProfileRolesComponent} from '../profile-roles/profile-roles.component';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {GroupInvitation} from '@lc-app-models';

@Component({
  selector: 'lc-group-invitation',
  templateUrl: './group-invitation.component.html'
})
export class GroupInvitationComponent implements OnInit, AfterContentChecked {

  @ViewChild('profilesWrapper', { static: true })
  public dataWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'profilesWrapper',
    title: 'User Profiles',
    filterSettings: {
      fields: [
        'invitationStatus',
        'pkiDn',
        'profileName',
        'lastName',
        'firstName',
        'email',
        'managedByNodeRefName',
        'lastLoginDateFormatted',
        'updatedDateFormatted'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'invitationStatus', label: 'Invitation Status'},
        {name: 'pkiDn', label: 'PKI DN'},
        {name: 'profileName', label: 'Profile Name'},
        {name: 'lastName', label: 'Last Name'},
        {name: 'firstName', label: 'First Name'},
        {name: 'email', label: 'Email'},
        {name: 'managedByNodeRefName', label: 'Managed By'},
        {name: 'lastLoginDateFormatForSort', label: 'Last Login'},
        {name: 'updatedDateFormatForSort', label: 'Update'}
      ],
      sortDirection: '-',
      defaultSortField: 'invitationStatus'
    },
    exportSettings: {
      columns: [
        {
          header: 'Invitation Status',
          fieldName: 'invitationStatus'
        },
        {
          header: 'PKI DN',
          fieldName: 'pkiDn'
        },
        {
          header: 'Profile Name',
          fieldName: 'profileName'
        },
        {
          header: 'Last Name',
          fieldName: 'lastName'
        },
        {
          header: 'First Name',
          fieldName: 'firstName'
        },
        {
          header: 'Email',
          fieldName: 'email'
        },
        {
          header: 'Managed By',
          fieldName: 'managedByNodeRefName'
        },
        {
          header: 'Last Login',
          fieldName: 'lastLoginDateFormatForCsv'
        },
        {
          header: 'Update',
          fieldName: 'updatedDateFormatForCsv'
        }
      ],
      generateHeaders: true,
      fileName: 'groupInvitationUserProfiles',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public groupInvitationUserProfiles: GroupInvitationProfileTableData [] = [];

  public currentUser: CurrentUserProfile = new CurrentUserProfile();
  private groupInvitationId: string;
  private isGlobalAccessManager: boolean = false;
  public scopeCovers: Array<OrganizationRef>;
  public accessTo: Array<any> = [];
  public isLoadingAccessTo: boolean;
  public roleRefs: RoleRef[];
  private hasEditProfilePermission: boolean;
  public editAllowed: boolean;
  public editingGroupInvitation: boolean = false;
  public editingAccess: boolean = false;
  public editingRoles: boolean = false;
  public editingAssignableRoles: boolean = false;
  public isAllAssignableRoles: boolean = false;

  @ViewChild(GroupInvitationInformationComponent)
  public groupInvitationInformationComponent: GroupInvitationInformationComponent;
  @ViewChild(ProfileAccessComponent)
  public profileAccessComponent: ProfileAccessComponent;
  @ViewChild(ProfileRolesComponent)
  public profileRolesComponent: ProfileRolesComponent;
  @ViewChild('assignableRolesComponent')
  public assignableRolesComponent: ProfileRolesComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private organizationService: OrganizationService,
              private permissionService: PermissionService,
              private profileApiService: ProfileApiService,
              private scopeCoversService: ScopeCoversService,
              public userProfileManagementService: ProfileManagementService) {
  }

  public ngOnInit(): void {
    if (this.userProfileManagementService.groupInvitation) {
      this.groupInvitationId = this.userProfileManagementService.groupInvitation.id;
      this.currentUser = this.loginService.getCurrentUser();
      this.roleRefs = this.userProfileManagementService.groupInvitation.userProfileTemplate.roleRefs;
      this.isAllAssignableRoles = this.userProfileManagementService.groupInvitation.userProfileTemplate.isAllAssignableRoles;
      this.invitationApiService.getGroupInvitationUrl(this.groupInvitationId).subscribe(url => this.userProfileManagementService.groupInvitation.invitationUrl = url);
      this.getScopeCovers();
      this.loadUserProfiles();
      this.isGlobalAccessManager = this.permissionService.checkElements(ElementConstants.GLOBAL_ACCESS);
      this.hasEditProfilePermission = this.permissionService.checkElements('user-profile-edit');
      this.determineIfEditAllowed();
      this.userProfileManagementService.determineIfRoleWithAssignableRolesAssigned(this.userProfileManagementService.groupInvitation.userProfileTemplate.roleRefs);
    } else {
      this.goToUserProfileManagement();
    }
  }

  public ngAfterContentChecked(): void {
    if (this.userProfileManagementService.refreshGroupInvitation) {
      this.userProfileManagementService.refreshGroupInvitation = false;
      this.roleRefs = this.userProfileManagementService.groupInvitation.userProfileTemplate.roleRefs;
    }
  }

  public loadUserProfiles(): void {
    this.invitationApiService.getProfilesByGroupInvitationId(this.groupInvitationId).subscribe(userProfiles => {
      this.groupInvitationUserProfiles = userProfiles;
      this.dataWrapperComponent.populateDataList(this.groupInvitationUserProfiles);
    });
  }

  private getScopeCovers(): void {
    this.isLoadingAccessTo = true;
    const nodeTypeRefId = this.userProfileManagementService.groupInvitation.userProfileTemplate.nodeTypeRef.id;
    const scopeNodeRefs = this.userProfileManagementService.groupInvitation.userProfileTemplate.scopeNodeRefs;
    this.scopeCoversService.getScopeCoversByOrganizationRefs(nodeTypeRefId, scopeNodeRefs).subscribe(organizations => {
      this.accessTo = organizations;
      this.isLoadingAccessTo = false;
    });
  }

  public goToUserProfileManagement(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }

  private determineIfEditAllowed(): void {
    this.editAllowed = this.hasEditProfilePermission &&
      (this.userProfileManagementService.groupInvitation != null &&
        (this.currentUser.profile.currentNodeRef.id === this.userProfileManagementService.groupInvitation.userProfileTemplate.managedByNodeRef.id ||
          this.isGlobalAccessManager));
  }

  public viewUserProfile(userProfile: GroupInvitationProfileTableData): void {
    this.profileApiService.getUserProfileById(userProfile.profileId).subscribe(userProfile => {
      this.userProfileManagementService.viewUserProfile(userProfile);
      this.navigationService.navigateTo(RouteConstants.ACCESS_GROUP_PROFILE);
    });
  }

  public onGridSizeChanged(params): void {
    params.api.sizeColumnsToFit();
  }

  public trackProfile(index: number, profile: UserProfile) {
    return profile.id;
  }

  public profilesDataDisplayUpdated(data: any): void {
    this.groupInvitationUserProfiles = data.length ? data : [];
  }

  public editInvitationInformation() {
    this.editingGroupInvitation = true;
  }

  public editAccessInformation() {
    this.editingAccess = true;
  }

  public editRolesInformation() {
    this.editingRoles = true;
  }

  public editAssignableRoles() {
    this.editingAssignableRoles = true;
  }

  public saveInvitation(): void {
    this.groupInvitationInformationComponent.saveInvitation();
  }

  public saveAccess(): void {
    this.profileAccessComponent.saveAccess();
  }

  public saveRoles(): void {
    this.profileRolesComponent.saveRoles();
  }

  public saveAssignableRoles(): void {
    this.userProfileManagementService.saveGroupInvitationAssignableRoles(this.userProfileManagementService.groupInvitation.id, this.isAllAssignableRoles, this.assignableRolesComponent.getRoles())
      .pipe(takeUntil(this.destroy$))
      .subscribe((groupInvitation: GroupInvitation) => {
        this.userProfileManagementService.groupInvitation.userProfileTemplate.assignableRoleRefs = groupInvitation.userProfileTemplate.assignableRoleRefs;
        this.userProfileManagementService.groupInvitation.userProfileTemplate.isAllAssignableRoles = groupInvitation.userProfileTemplate.isAllAssignableRoles;
        this.notificationService.successMsg('Assignable Roles saved successfully.');
        this.userProfileManagementService.reloadProfileManagementComponent = true;
        this.editingAssignableRoles = false;
      }, () => {
        this.editingAssignableRoles = false;
      });
  }

  public cancelInvitationEdit() {
    this.editingGroupInvitation = false;
  }

  public cancelAccessEdit() {
    this.editingAccess = false;
  }

  public cancelRolesEdit() {
    this.editingRoles = false;
  }

  public cancelAssignableRolesEdit() {
    this.editingAssignableRoles = false;
    this.isAllAssignableRoles = this.userProfileManagementService.groupInvitation.userProfileTemplate.isAllAssignableRoles;
  }

  public isAccessFormValid() {
    if (this.profileAccessComponent != null) {
      return this.profileAccessComponent.isValid();
    } else {
      return false;
    }
  }
}
