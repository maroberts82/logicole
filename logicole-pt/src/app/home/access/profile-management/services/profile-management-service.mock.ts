import {GroupInvitation, Invitation, RoleRef, UserProfile, UserProfileTemplate} from '@lc-app-models';
import {Observable, of} from 'rxjs';
import {AdminProfileUpdate} from '../models/admin-profile-update';

export class ProfileManagementServiceMock {

  public refresh: boolean;
  public refreshProfile: boolean;
  public refreshGroupInvitation: boolean;
  public reloadProfileManagementComponent: boolean;
  public reloadProfileComponent: boolean;

  public userProfile: UserProfile;
  public groupInvitation: GroupInvitation;
  public newInvitationMode: boolean;
  public isRoleWithAssignableRolesAssigned: boolean = false;

  constructor() {
    this.userProfile = new UserProfile();
    this.userProfile.profileName = 'Test Profile';
    this.userProfile.profileExpirationDate = new Date();
    this.userProfile.firstName = 'Oprah';
    this.userProfile.lastName = 'Winfrey';
    this.userProfile.email = 'oprah.g.winfrey.ctr@mail.mil';
    this.userProfile.phoneNumbers[0] = {
      value: '',
      phoneNumberType: 'WORK'
    };
    this.userProfile.phoneNumbers[0].value = '301-619-1234';
    this.userProfile.pkiDn = 'Unregistered Profile';
    this.userProfile.reasonForAccess = 'Dev and test';
    this.userProfile.invitation = new Invitation();
    this.userProfile.invitation.acceptedDate = new Date();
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
    return of();
  }

  public updateProfileInvitationByAdmin(profileUpdate: UserProfile): Observable<UserProfile> {
    return of();
  }

  public deleteUserProfile(id, reason) {
    return of();
  }

  public expireUserProfile(id, newExpirationDate): Observable<UserProfile> {
    return of();
  }

  public lockUserProfile(id: string): Observable<UserProfile> {
    return of();
  }

  public unlockUserProfile(id: string): Observable<UserProfile> {
    return of();
  }

  public suspendUserProfile(id: string, startDate: Date, endDate: Date): Observable<UserProfile> {
    if (!startDate) {
      startDate = new Date();
    }

    if (!endDate) {
      endDate = new Date();
      endDate.setFullYear(endDate.getFullYear() + 50);
    }

    return of();
  }

  public checkCurrentUser(){
    return of();
  }

  public clickedLockProfile(): Observable<string> {
    return of('Profile locked');
  }

  public clickedUnlockProfile(): Observable<string> {
    return of('Profile unlocked');
  }

  public determineIfRoleWithAssignableRolesAssigned(roleRefs: RoleRef[]): void {}

}
