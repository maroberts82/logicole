import {UserProfile} from '../../models/user-profile.model';
import {Observable, of} from 'rxjs';
import {RoleRef} from '../../models/role-ref.model';
import {CurrentUserProfile} from '../../models/current-user-profile.model';
import {GroupInvitation} from '../../models/group-invitation.model';
import {AdminProfileUpdate} from '../../home/access/profile-management/models/admin-profile-update';
import {UserDashboardInfo} from '../../home/dashboard/models/user-dashboard-info';
import {OrganizationRef} from '@lc-app-models';

export class ProfileApiServiceMock {
    private serviceName: string = 'ProfileApiService';
    private userProfile: UserProfile = new UserProfile();
    private currentUserProfile: CurrentUserProfile = new CurrentUserProfile();
    private roleRef: RoleRef = new RoleRef();
    private groupInvitation: GroupInvitation = new GroupInvitation();
    private userDashboardInfo: UserDashboardInfo = new UserDashboardInfo();

    constructor() {
        this.userProfile.id = '123456';
        this.userProfile.profileName = 'profileName';
        this.userProfile.pkiDn = 'pkiDn';
        this.userProfile.managedByNodeRef = new OrganizationRef();
    }

    public get(action: string, callerHandlesError?: boolean): Observable<any> {
        return of(this.userProfile);
    }

    public addProfile(userProfile: UserProfile): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public cancelPkiDnUpdate(updateId: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public checkUserEmail(checkEmail: string): Observable<boolean> {
        return of(true);
    }

    public deleteUserProfile(userProfileId: string, reason: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public expireUserProfile(userProfileId: string, newExpirationDate: Date): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public getActiveUserProfiles(): Observable<UserProfile[]> {
        return of([this.userProfile]);
    }

    public getApprovedUserProfiles(): Observable<UserProfile[]> {
        return of([this.userProfile]);
    }

    public getCntActiveUserProfiles(pkiDn: string): Observable<number> {
        return of(10);
    }

    public getCntPendingMgrApprovalProfiles(groupInvitationId: string): Observable<number> {
        return of(10);
    }

    public getCurrentProfile(): Observable<CurrentUserProfile> {
        return of(this.currentUserProfile);
    }

    public getCurrentUserProfileByUpdateId(updateId: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public getCurrentProfileRoleRefs(): Observable<RoleRef[]> {
        return of([this.roleRef]);
    }

    public getGroupInvitation(invitationId: string): Observable<GroupInvitation> {
        return of(this.groupInvitation);
    }

    public getPendingUserProfiles(): Observable<UserProfile[]> {
        return of([this.userProfile]);
    }

    public getProfilesByEmail(id: string): Observable<UserProfile[]> {
        return of([this.userProfile]);
    }

    public getUserProfile(): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public getUserProfileById(id: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    // TODO: Remove, you should NEVER return more than ONE current user profile
    public getUserByPkiDn(pkiDn: string): Observable<CurrentUserProfile[]> {
        return of([this.currentUserProfile]);
    }

    public getUserProfilesByPkiDn(pkiDn: string): Observable<UserProfile[]> {
        return of([this.userProfile]);
    }

    public getTotalPendingUserProfiles(): number {
        // const pendingUserProfiles: UserProfile[] = this.get(`getPendingUserProfiles');
        // TODO: Move count to DAO call, this is very inefficient...
        return 0;
    }

    public lockUserProfile(userProfileId: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public logout(): Observable<boolean> {
        return of(true);
    }

    public requestPkiDnUpdate(userEmail: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public saveUserProfilePermissions(userProfile: UserProfile): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public saveUserProfileRoles(userProfile: UserProfile): Observable<UserProfile> {
        return of(this.userProfile);
    }

    // TODO rename
    public setCurrentNodeRef(id: string): Observable<CurrentUserProfile> {
        return of(this.currentUserProfile);
    }

    public setCurrentProfile(id: string): Observable<CurrentUserProfile> {
        return of(this.currentUserProfile);
    }

    public suspendUserProfile(userProfileId: string, startDate: Date, endDate: Date): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public unlockUserProfile(userProfileId: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public updateMyProfileInfo(profileUpdate: UserProfile): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public updatePkiDnForUser(updateId: string): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public updateProfileAccess(userProfile: UserProfile): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public updateProfileByAdmin(profileUpdate: AdminProfileUpdate): Observable<UserProfile> {
        return of(this.userProfile);
    }

    public getUserDashboardStats(): Observable<UserDashboardInfo> {
        return of(this.userDashboardInfo);
    }

  public getRoleIdsWithAssignableRoles(): Observable<string[]> {
    return of([]);
  }

  public getUserExpirationWarningMessage(): Observable<Array<string>> {
    return of([]);
  }

}
