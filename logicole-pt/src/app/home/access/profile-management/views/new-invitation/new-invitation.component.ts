import {Component, OnInit, ViewChild} from '@angular/core';
import {
  LoggerService,
  LoginService,
  NotificationService,
  ProfileApiService,
  StateNavigationService
} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent} from '../../../../../common-components/lc-data-wrapper/lc-data-wrapper.component';
import {LcDataWrapperSettings} from '../../../../../common-components/lc-data-wrapper/model';
import {UserProfile} from '../../../../../models/user-profile.model';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {ProfileIdentificationComponent} from '../../components/profile-identification/profile-identification.component';
import {ProfileManagementService} from '../../services/profile-management.service';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {RoleRef} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-new-invitation',
  templateUrl: './new-invitation.component.html'
})
export class NewInvitationComponent implements OnInit {

  @ViewChild('profilesWrapper', { static: true })
  public dataWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'profilesWrapper',
    title: 'Profiles',
    sortSettings: {
      sortFields: [
        {name: 'profileName', label: 'Profile Name'},
        {name: 'firstName', label: 'First Name'},
        {name: 'lastName', label: 'Last Name'},
        {name: 'email', label: 'Email'},
        {name: 'phoneNumbers', label: 'Work Phone Number'}
      ],
      sortDirection: '-',
      defaultSortField: 'profileName'
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public searchExecuted: boolean;
  private newUserProfile: UserProfile;
  public userProfiles: UserProfile [] = [];
  public emailSearchInput: string = '';
  private isProfileSelected: boolean;

  private currentUser: CurrentUserProfile;
  private currentOrganizationRefId: string;
  private currentOrganizationRefName: string;

  @ViewChild(ProfileIdentificationComponent, { static: true })
  public profileIdentificationComponent: ProfileIdentificationComponent;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private profileApiService: ProfileApiService,
              private userProfileManagementService: ProfileManagementService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.setupNewUserProfile();
    this.setupCurrentUser();
  }

  private setupNewUserProfile(): void {
    this.newUserProfile = this.userProfileManagementService.userProfile;
    this.isProfileSelected = false;
  }

  private setupCurrentUser(): void {
    this.currentUser = this.loginService.getCurrentUser();
    this.currentOrganizationRefId = this.currentUser.profile.currentNodeRef.id;
    this.currentOrganizationRefName = this.currentUser.profile.currentNodeRef.name;
  }

  public lookupEmailAddress(): void {
    // Don't perform search unless user has typed something in the search input
    if (this.emailSearchInput.length <= 0) {
      return;
    }

    this.profileApiService.getProfilesByEmail(this.emailSearchInput).subscribe(profiles => {
      this.userProfiles = profiles;
      this.dataWrapperComponent.populateDataList(this.userProfiles);
      this.searchExecuted = true;
    });
  }

  public selectLookupUserProfile(userProfile: UserProfile): void {
    this.newUserProfile.profileName = userProfile.profileName;
    this.newUserProfile.firstName = userProfile.firstName;
    this.newUserProfile.lastName = userProfile.lastName;
    this.newUserProfile.email = userProfile.email;
    this.newUserProfile.phoneNumbers[0].value = userProfile.phoneNumbers;
    if (userProfile.profileExpirationDate !== null) {
      this.newUserProfile.profileExpirationDate = userProfile.profileExpirationDate;
    }
    this.profileApiService.getUserProfileById(userProfile.id).subscribe(profile => {
      if (profile.managedByNodeRef.id === this.currentUser.profile.currentNodeRef.id) {
        this.newUserProfile.currentNodeRef = profile.currentNodeRef;
        this.newUserProfile.managedByNodeRef = profile.managedByNodeRef;
        this.newUserProfile.nodeTypeRef = profile.nodeTypeRef;
        this.newUserProfile.scopeNodeRefs = profile.scopeNodeRefs;
        this.newUserProfile.roleRefs = this.setRoles(profile.roleRefs);
        if (this.currentUser.profile.isAllAssignableRoles) {
          this.newUserProfile.isAllAssignableRoles = profile.isAllAssignableRoles;
        } else {
          this.newUserProfile.isAllAssignableRoles = false;
        }
        this.newUserProfile.assignableRoleRefs = this.setRoles(profile.assignableRoleRefs);
        this.isProfileSelected = true;

        this.profileIdentificationComponent.userProfileEdit = this.newUserProfile;
      }
    });
  }

  public setRoles(roleRefs?: RoleRef[]): RoleRef[] {
    if (this.utilService.isArrayNullOrEmpty(roleRefs)) {
      return [];
    }

    if (this.currentUser.profile.isAllAssignableRoles) {
      return roleRefs;
    }

    const roleRefsInCurrentUsersAssignableRoles: RoleRef[] = [];
    for (const roleRef of roleRefs) {
      if (!this.utilService.isNullOrEmpty(this.currentUser.profile)) {
        const currentUserAssignableRoleRefs: Array<RoleRef> = this.currentUser.profile.assignableRoleRefs;
        const currentUserAssignableRoleIds = currentUserAssignableRoleRefs.map(roleRef => roleRef.id);
        if (currentUserAssignableRoleIds.indexOf(roleRef.id) > -1) {
          roleRefsInCurrentUsersAssignableRoles.push(roleRef);
        }
      }
    }
    return roleRefsInCurrentUsersAssignableRoles;
  }

  public goToUserProfileManagement(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }

  public goToAccessPage(): void {
    this.newUserProfile = this.profileIdentificationComponent.userProfileEdit;

    if (!this.isProfileSelected) {
      this.newUserProfile.currentNodeRef = new OrganizationRef();
      this.newUserProfile.currentNodeRef.id = this.currentOrganizationRefId;
      this.newUserProfile.currentNodeRef.name = this.currentOrganizationRefName;
      this.newUserProfile.managedByNodeRef = new OrganizationRef();
      this.newUserProfile.managedByNodeRef.id = this.currentOrganizationRefId;
      this.newUserProfile.managedByNodeRef.name = this.currentOrganizationRefName;
      this.newUserProfile.nodeTypeRef = this.currentUser.profile.nodeTypeRef;
    }

    this.userProfileManagementService.userProfile = this.newUserProfile;
    this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_INVITATION_ACCESS);
  }

  public trackProfile(index: number, profile: UserProfile) {
    return profile.id;
  }

  public profilesDataDisplayUpdated(data: any): void {
    this.userProfiles = data.length ? data : [];
  }

}
