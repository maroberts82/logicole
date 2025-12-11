import {Injectable} from '@angular/core';
import {UserProfile} from '../../../../models/user-profile.model';
import {GroupInvitation} from '../../../../models/group-invitation.model';
import {LoggerService, LoginService, NotificationService, ProfileApiService, ProfileService} from '@lc-services/*';
import {BehaviorSubject, Observable} from 'rxjs';
import {AdminProfileUpdate} from '../models/admin-profile-update';
import {UserProfileTemplate} from '../../../../models/user-profile-template.model';
import {InvitationApiService} from './invitation-api.service';
import {RoleRef} from '@lc-app-models';
import {UserAssignableRolesUpdate} from '../../models/user-assignable-roles-update';
import {GroupInvitationAssignableRolesUpdate} from '../../models/group-invitation-assignable-roles-update';

@Injectable()
export class ProfileManagementService {

  public profileData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public DAYS_TO_PROFILE_EXPIRATION: string = '30';

  public refresh: boolean;
  public refreshProfile: boolean;
  public refreshGroupInvitation: boolean;
  public reloadProfileManagementComponent: boolean;
  public reloadProfileComponent: boolean;
  public scrollToUserProfilesTable: boolean;
  public scrollToUserProfilesTableStatus: string;
  public scrollToUserProfilesTableManagedBy: string;

  public userProfile: UserProfile;
  public groupInvitation: GroupInvitation;
  public newInvitationMode: boolean;
  public isRoleWithAssignableRolesAssigned: boolean = false;
  public roleIdsWithAssignableRoles: string[] = [];

  constructor(private currentProfileService: ProfileService,
              private logger: LoggerService,
              private loginService: LoginService,
              private invitationApiService: InvitationApiService,
              private notificationService: NotificationService,
              private profileApiService: ProfileApiService) {
  }

  public startNewInvitation(): void {
    this.isRoleWithAssignableRolesAssigned = false;
    this.newInvitationMode = true;
    this.userProfile = new UserProfile();
    this.userProfile.phoneNumbers[0] = {
      value: '',
      phoneNumberType: 'WORK'
    };
    this.groupInvitation = null;
  }

  public startNewGroupInvitation(): void {
    this.isRoleWithAssignableRolesAssigned = false;
    this.newInvitationMode = true;
    this.groupInvitation = new GroupInvitation();
    this.groupInvitation.userProfileTemplate = new UserProfileTemplate();
    this.userProfile = null;
  }

  public isNewInvitation(): boolean {
    return this.newInvitationMode;
  }

  public isInvitationDeclined(): boolean {
    return (this.userProfile.invitation &&
      (this.userProfile.invitation.status === 'Manager Declined' || this.userProfile.invitation.status === 'User Declined'));
  }

  public viewUserProfile(userProfile: UserProfile) {
    this.userProfile = userProfile;
    this.newInvitationMode = false;
  }

  public viewGroupInvitation(groupInvitation: GroupInvitation) {
    this.groupInvitation = groupInvitation;
    this.newInvitationMode = false;
    this.userProfile = null;
  }

  public setGroupInvitation(groupInvitation: GroupInvitation): void {
    this.groupInvitation = groupInvitation;
  }

  public updateProfileByAdmin(profileUpdate: UserProfile): Observable<UserProfile> {
    const adminUpdate: AdminProfileUpdate = this.createAdminProfileUpdate(profileUpdate);
    return this.profileApiService.updateProfileByAdmin(adminUpdate);
  }

  public updateProfileInvitationByAdmin(profileUpdate: UserProfile): Observable<UserProfile> {
    const adminUpdate: AdminProfileUpdate = this.createAdminProfileUpdate(profileUpdate);
    return this.invitationApiService.updateProfileInvitationByAdmin(adminUpdate);
  }

  public deleteUserProfile(id, reason) {
    return this.profileApiService.deleteUserProfile(id, reason);
  }

  public expireUserProfile(id, newExpirationDate): Observable<UserProfile> {
    return this.profileApiService.expireUserProfile(id, newExpirationDate);
  }

  public lockUserProfile(id: string): Observable<UserProfile> {
    return this.profileApiService.lockUserProfile(id);
  }

  public unlockUserProfile(id: string): Observable<UserProfile> {
    return this.profileApiService.unlockUserProfile(id);
  }

  public suspendUserProfile(id: string, startDate: Date, endDate: Date): Observable<UserProfile> {
    if (!startDate) {
      startDate = new Date();
    } else if (typeof startDate === 'string') {
      startDate = new Date(startDate);
    }

    if (!endDate) {
      endDate = new Date();
      endDate.setFullYear(endDate.getFullYear() + 50);
    } else if (typeof endDate === 'string') {
      endDate = new Date(endDate);
    }

    return this.profileApiService.suspendUserProfile(id, startDate, endDate);
  }

  private createAdminProfileUpdate(profile: UserProfile): any {
    const adminUpdate: AdminProfileUpdate = <AdminProfileUpdate>{};
    adminUpdate.id = profile.id;
    adminUpdate.pkiDn = profile.pkiDn;
    adminUpdate.reasonForAccess = profile.reasonForAccess;
    adminUpdate.email = profile.email;
    adminUpdate.expirationDate = profile.profileExpirationDate;
    adminUpdate.firstName = profile.firstName;
    adminUpdate.lastName = profile.lastName;
    adminUpdate.profileName = profile.profileName;
    adminUpdate.phone = profile.phoneNumbers;
    adminUpdate.invitationExpiration = profile.invitation.expirationDate;
    adminUpdate.businessIntelligenceId = profile.businessIntelligenceId;
    return adminUpdate;
  }

  public checkCurrentUser(){
    if (this.loginService.getCurrentUser().profile.pkiDn === this.userProfile.pkiDn) {
      this.currentProfileService.getProfiles().subscribe(() => {
        this.notificationService.successMsg('Your active profiles have been updated.');
      });
    }
  }

  public clickedLockProfile(): void {
    this.lockUserProfile(this.userProfile.id).subscribe(userProfile => {
      this.checkCurrentUser();
      this.userProfile = userProfile;
      this.reloadProfileManagementComponent = true;
      this.notificationService.successMsg('Profile locked');
    });
  }

  public clickedUnlockProfile(): void {
    this.unlockUserProfile(this.userProfile.id).subscribe(userProfile => {
      this.checkCurrentUser();
      this.userProfile = userProfile;
      this.reloadProfileManagementComponent = true;
      this.notificationService.successMsg('Profile unlocked');
    });
  }

  public saveUserProfileAssignableRoles(userProfileId: string, recentProfileUpdateReason: string, isAllAssignableRoles: boolean, assignableRoles: RoleRef[]): Observable<UserProfile> {
    const userProfileAssignableRolesUpdate: UserAssignableRolesUpdate = this.createUserAssignableRolesUpdate(userProfileId, recentProfileUpdateReason, isAllAssignableRoles, assignableRoles);
    return this.profileApiService.saveUserProfileAssignableRoles(userProfileAssignableRolesUpdate);
  }

  public saveGroupInvitationAssignableRoles(groupInvitationId: string, isAllAssignableRoles: boolean, assignableRoles: RoleRef[]): Observable<GroupInvitation> {
    const groupInvitationAssignableRolesUpdate: GroupInvitationAssignableRolesUpdate = this.createGroupInvitationAssignableRolesUpdate(groupInvitationId, isAllAssignableRoles, assignableRoles);
    return this.invitationApiService.saveGroupInvitationAssignableRoles(groupInvitationAssignableRolesUpdate);
  }

  private createUserAssignableRolesUpdate(id: string, recentProfileUpdateReason, isAllAssignableRoles: boolean, assignableRoles: RoleRef[]): UserAssignableRolesUpdate {
    const assignableRolesUpdate: UserAssignableRolesUpdate = <UserAssignableRolesUpdate>{};
    assignableRolesUpdate.id = id;
    assignableRolesUpdate.assignableRoleRefs = assignableRoles;
    assignableRolesUpdate.isAllAssignableRoles = isAllAssignableRoles;
    assignableRolesUpdate.recentProfileUpdateReason = recentProfileUpdateReason;
    if (assignableRolesUpdate.isAllAssignableRoles == null) {
      assignableRolesUpdate.isAllAssignableRoles = false;
    }
    return assignableRolesUpdate;
  }

  private createGroupInvitationAssignableRolesUpdate(id: string, isAllAssignableRoles: boolean, assignableRoles: RoleRef[]): GroupInvitationAssignableRolesUpdate {
    const assignableRolesUpdate: GroupInvitationAssignableRolesUpdate = <GroupInvitationAssignableRolesUpdate>{};
    assignableRolesUpdate.id = id;
    assignableRolesUpdate.userProfileTemplate = new UserProfileTemplate();
    assignableRolesUpdate.userProfileTemplate.assignableRoleRefs = assignableRoles;
    assignableRolesUpdate.userProfileTemplate.isAllAssignableRoles = isAllAssignableRoles;
    if (assignableRolesUpdate.userProfileTemplate.isAllAssignableRoles == null) {
      assignableRolesUpdate.userProfileTemplate.isAllAssignableRoles = false;
    }
    return assignableRolesUpdate;
  }

  public determineIfRoleWithAssignableRolesAssigned(roleRefs: RoleRef[]): void {
    this.isRoleWithAssignableRolesAssigned = false;

    if (!this.roleIdsWithAssignableRoles.length) {
      this.profileApiService.getRoleIdsWithAssignableRoles()
        .subscribe(roleIds => {
          this.roleIdsWithAssignableRoles = roleIds;
          this.checkIfRoleAssigned(roleRefs);
        });
    } else {
      this.checkIfRoleAssigned(roleRefs);
    }
  }

  private checkIfRoleAssigned(roleRefs): void {
    for (const id of this.roleIdsWithAssignableRoles) {
      const roleRefsWithAssignableRoles = roleRefs.filter((roleRef: RoleRef) => roleRef.id === id);
      if (roleRefsWithAssignableRoles != null && roleRefsWithAssignableRoles.length > 0) {
        this.isRoleWithAssignableRolesAssigned = true;
      }
    }
  }
}
