import {Observable, of} from 'rxjs';
import {GroupInvitation, GroupInvitationProfileTableData, OrganizationRef, PermissionDetailed, UserProfile} from '@lc-app-models';
import {AdminProfileUpdate} from '../models/admin-profile-update';

export class InvitationApiServiceMock {
  private userProfile: UserProfile = new UserProfile();

  constructor() {
    this.userProfile.id = '123456';
    this.userProfile.profileName = 'profileName';
    this.userProfile.pkiDn = 'pkiDn';
    this.userProfile.managedByNodeRef = new OrganizationRef();
  }

  public getAllGroupInvitations(): Observable<GroupInvitation[]> {
    return of([new GroupInvitation()]);
  }

  public invitationResend(invitationId: string): Observable<UserProfile> {
    return of();
  }

  public invitationDeniedByAdmin(invitationId: string, reason: string): Observable<boolean> {
    return of();
  }

  public denyGroupInvitationByManager(userProfileId: string, reason: string): Observable<boolean> {
    return of();
  }

  public approveInvitationByManager(userProfile: UserProfile): Observable<UserProfile> {
    return of();
  }

  public createGroupInvitation(groupInvitation: GroupInvitation): Observable<GroupInvitation> {
    return of();
  }

  public getGroupInvitationUrl(invitationId: string): Observable<string> {
    return of();
  }

  public getProfilesByGroupInvitationId(groupInvitationId: string): Observable<GroupInvitationProfileTableData[]> {
    return of();
  }

  public updateGroupInvitation(groupInvitation: GroupInvitation): Observable<GroupInvitation> {
    return of();
  }

  public acceptInvitationByPendingUser(userProfile: UserProfile): Observable<UserProfile> {
    return of();
  }

  public invitationDeniedByUser(invitationId: string): Observable<boolean> {
    return of();
  }

  public getProfileByInvitationId(invitationId: string): Observable<UserProfile> {
    return of();
  }

  public getProfileByGroupInvitationId(invitationId: string): Observable<UserProfile> {
    return of();
  }

  public acceptGroupInvitation(userProfile: UserProfile): Observable<UserProfile> {
    return of();
  }

  public groupInvitationDeniedByUser(userProfileId): Observable<boolean> {
    return of();
  }

  public sendUserInvitationDecisionEmail(userProfileId: string, isSingleInvite: boolean): Observable<boolean> {
    return of();
  }

  public sendActivatedByManagerEmail(userProfileId: string): Observable<boolean> {
    return of();
  }

  public sendManagerDeniedEmail(userProfileId: string): Observable<boolean> {
    return of();
  }

  public sendManagerApprovedEmail(userProfileId: string): Observable<boolean> {
    return of();
  }

  public updateProfileInvitationByAdmin(profileUpdate: AdminProfileUpdate): Observable<UserProfile> {
    return of(this.userProfile);
  }

}
