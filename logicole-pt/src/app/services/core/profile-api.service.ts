import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants, ContentConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {ApiService} from '../api.service';
import {AuthenticationService} from './authentication.service';
import {CurrentUserProfile, GroupInvitation, RoleRef, UserProfile} from '@lc-app-models';
import {Observable} from 'rxjs';
import {LoaderService} from '../loader.service';
import {AdminProfileUpdate} from '../../home/access/profile-management/models/admin-profile-update';
import {tap} from 'rxjs/operators';
import {UserDashboardInfo} from '../../home/dashboard/models/user-dashboard-info';
import {UtilService} from '../util.service';
import {DatePipe} from '@angular/common';
import {UserAssignableRolesUpdate} from '../../home/access/models/user-assignable-roles-update';
import {UserProfileRef} from '../../models/user-profile-ref.model';
import {AssignableRolesCleanupResponseWrapper} from '../../home/jmlfdc-admin/data-management/models/assignable-roles-cleanup-response-wrapper.model';
import {FMUserOrganizationConversionResponse} from '../../home/jmlfdc-admin/data-management/models/fm-user-organization-conversion-response.model';

// TODO: Break out Invitation API calls into its own service

@Injectable()
export class ProfileApiService extends ApiService {
  private serviceName: string = 'ProfileApiService';

  constructor(public datePipe: DatePipe,
              logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private utilService: UtilService,
              protected loaderService: LoaderService) {
    super(ApiConstants.USER_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public addProfile(userProfile: UserProfile): Observable<UserProfile> {
    return this.post(`addProfile`, userProfile);
  }

  public cancelPkiDnUpdate(updateId: string): Observable<UserProfile> {
    return this.post(`cancelPkiDnUpdate`, updateId);
  }

  public checkUserEmail(checkEmail: string): Observable<boolean> {
    return this.get(`checkUserEmail?email=${checkEmail}`);
  }

  public deleteUserProfile(userProfileId: string, reason: string): Observable<UserProfile> {
    return this.get(`deleteUserProfile?userProfileId=${userProfileId}&reason=${reason}`);
  }

  public expireUserProfile(userProfileId: string, newExpirationDate: Date): Observable<UserProfile> {
    return this.get(`renewUserProfile?userProfileId=${userProfileId}&newExpirationDate=${newExpirationDate}`);
  }

  public getActiveUserProfiles(): Observable<UserProfile[]> {
    return this.get(`getActiveUserProfiles`);
  }

  public getApprovedUserProfiles(status: string, managedBy: string): Observable<UserProfile[]> {
    const statusParameter = status ? status.toUpperCase() : '';
    const managedByParameter = managedBy ? managedBy.toUpperCase() : '';
    return this.get(`getApprovedUserProfiles?userStatus=${statusParameter}&managedByOption=${managedByParameter}`).pipe(
      tap(userProfiles => {
        userProfiles.forEach(userProfile => {
          userProfile.lastLoginDateFormatForSort = !this.utilService.isNullOrEmpty(userProfile.lastLoginDate) ? this.utilService.formatDateToCompare(userProfile.lastLoginDate) : null;
          userProfile.lastLoginDateFormatted = this.datePipe.transform(userProfile.lastLoginDate, ContentConstants.FORMAT_DATE_TIME);
          userProfile.lastLoginDateFormatForCsv = !this.utilService.isNullOrEmpty(userProfile.lastLoginDate)
            ? new Date(userProfile.lastLoginDate).toString() : null;

          userProfile.profileExpirationDateFormatted =  this.utilService.formatDate(userProfile.profileExpirationDate);
          userProfile.profileExpirationDateFormatForCsv = !this.utilService.isNullOrEmpty(userProfile.profileExpirationDate)
            ? new Date(userProfile.profileExpirationDate).toString() : null;

          userProfile.managedByNodeRefName = userProfile.managedByNodeRef.name;
        });
      })
    );
  }

  public getCntActiveUserProfiles(pkiDn: string): Observable<number> {
    return this.get(`getCntActiveUserProfiles?pkiDn=${pkiDn}`);
  }

  public getCntPendingMgrApprovalProfiles(groupInvitationId: string): Observable<number> {
    return this.get(`getCntPendingMgrApprovalProfiles?invitationId=${groupInvitationId}`);
  }

  public getCurrentProfile(): Observable<CurrentUserProfile> {
    return this.get(`getCurrentProfile`);
  }
  public getCurrentUserProfileByUpdateId(updateId: string): Observable<UserProfile> {

    return this.get(`getCurrentUserProfileByUpdateId?updateId=${updateId}`);
  }

  public getCurrentProfileRoleRefs(): Observable<RoleRef[]> {
    return this.get(`getCurrentProfileRoleRefs`);
  }

  public getCurrentProfileAssignableRoleRefs(): Observable<RoleRef[]> {
    return this.get(`getCurrentProfileAssignableRoleRefs`);
  }

  public getGroupInvitation(invitationId: string): Observable<GroupInvitation> {
    return this.get(`getGroupInvitation?invitationId=${invitationId}`);
  }

  public getPendingUserProfiles(): Observable<UserProfile[]> {
    return this.get('getPendingUserProfiles').pipe(
      tap(userProfiles => {
        const currentDateOnly = this.utilService.formatDateToCompare(new Date());
        userProfiles.forEach(userProfile => {
          userProfile.invitationExpired = 'No';

          userProfile.invitationSentDateFormatForSort = !this.utilService.isNullOrEmpty(userProfile.invitation.sentDate)
            ? this.utilService.formatDateToCompare(userProfile.invitation.sentDate) : null;
          userProfile.invitationSentDateFormatted = this.datePipe.transform(userProfile.invitation.sentDate, ContentConstants.FORMAT_DATE_TIME);
          userProfile.invitationSentDateFormatForCsv = !this.utilService.isNullOrEmpty(userProfile.invitation.sentDate)
            ? new Date(userProfile.invitation.sentDate).toString() : null;

          userProfile.invitationStatus = userProfile.invitation.status;
          userProfile.managedByNodeRefName = userProfile.managedByNodeRef.name;
          const invitationExpirationDate = this.utilService.formatDateToCompare(userProfile.invitation.expirationDate);
          if (invitationExpirationDate < currentDateOnly) {
            userProfile.invitationExpired = 'Yes';
          }
        });
      })
    );
  }

  public getProfilesByEmail(id: string): Observable<UserProfile[]> {
    return this.get(`getProfilesByEmail?email=${id}`).pipe(
      tap(profiles => {
        profiles.forEach(profile => {
          // date is coming over as number
          profile.profileExpirationDate = new Date(profile.profileExpirationDate);
          profile.phoneNumbers = profile.phoneNumbers[0].value;
        });
      })
    );
  }

  public getUserProfile(): Observable<UserProfile> {
    return this.get(`getUserProfile`);
  }

  public getUserProfileById(id: string): Observable<UserProfile> {
    return this.get(`getUserProfileById?id=${id}`);
  }

  public getBackupUserProfileById(id: string): Observable<UserProfile> {
    return this.get(`getBackupUserProfileById?id=${id}`);
  }

  // TODO: Remove, you should NEVER return more than ONE current user profile
  public getUserByPkiDn(pkiDn: string): Observable<CurrentUserProfile[]> {
    return this.get(`getUserByPkiDn?pkiDn=${pkiDn}`);
  }

  public getUserProfilesByPkiDn(pkiDn: string): Observable<UserProfile[]> {
    return this.get(`getUserProfilesByPkiDn?pkiDn=${pkiDn}`);
  }

  public getTotalPendingUserProfiles(): number {
    // const pendingUserProfiles: UserProfile[] = this.get(`getPendingUserProfiles');
    // TODO: Move count to DAO call, this is very inefficient...
    return 0;
  }

  public lockUserProfile(userProfileId: string): Observable<UserProfile> {
    return this.get(`lockUserProfile?userProfileId=${userProfileId}`);
  }

  public logout(): Observable<boolean> {
    return this.get(`logout`);
  }

  public requestPkiDnUpdate(userEmail: string): Observable<UserProfile> {
    return this.get(`requestPkiDnUpdate?userEmail=${userEmail}`);
  }

  public saveUserProfilePermissions(userProfile: UserProfile): Observable<UserProfile> {
    return this.post(`saveUserPermissions`, userProfile);
  }

  public saveUserProfileRoles(userProfile: UserProfile): Observable<UserProfile> {
    return this.post(`saveUserRoles`, userProfile);
  }

  public saveUserProfileAssignableRoles(userProfileAssignableRolesUpdate: UserAssignableRolesUpdate): Observable<UserProfile> {
    return this.post(`saveUserAssignableRoles`, userProfileAssignableRolesUpdate);
  }

  // TODO rename
  public setCurrentNodeRef(id: string): Observable<CurrentUserProfile> {
    return this.get(`setCurrentOrganizationRef?id=${id}`);
  }

  public setCurrentProfile(id: string): Observable<CurrentUserProfile> {
    return this.get(`setCurrentProfile?id=${id}`);
  }

  public suspendUserProfile(userProfileId: string, startDate: Date, endDate: Date): Observable<UserProfile> {
    return this.get(`suspendUserProfile?userProfileId=${userProfileId}&startDate=${startDate}&endDate=${endDate}`);
  }

  public unlockUserProfile(userProfileId: string): Observable<UserProfile> {
    return this.get(`unlockUserProfile?userProfileId=${userProfileId}`);
  }

  public updateMyProfileInfo(profileUpdate: UserProfile): Observable<UserProfile> {
    // TODO the bt is defining and mapping to a 'MyProfileUpdate' object should be a UserProfile object
    const myProfileUpdate = {
      id: profileUpdate.id, profileName: profileUpdate.profileName,
      firstName: profileUpdate.firstName, lastName: profileUpdate.lastName,
      email: profileUpdate.email,
      phoneNumbers: profileUpdate.phoneNumbers,
      dashboardConfiguration: profileUpdate.dashboardConfiguration
    };
    return this.post(`updateMyProfileInfo`, myProfileUpdate);
  }

  public updatePkiDnForUser(updateId: string): Observable<UserProfile> {
    return this.post(`updatePkiDnForUser`, updateId);
  }

  public updateProfileAccess(userProfile: UserProfile): Observable<UserProfile> {
    return this.post(`updateProfileAccess`, userProfile);
  }

  public updateProfileByAdmin(profileUpdate: AdminProfileUpdate): Observable<UserProfile> {
    return this.post(`updateProfileByAdmin`, profileUpdate);
  }

  public getUserDashboardStats(managedBy: string): Observable<UserDashboardInfo> {
    return this.get(`getUserDashboardStats?managedBy=${managedBy}`);
  }

  public isOwnProfileEditingAllowed(): Observable<boolean> {
    return this.get(`isOwnProfileEditingAllowed`);
  }

  public getRoleIdsWithAssignableRoles(): Observable<string[]> {
    return this.get(`getRoleIdsWithAssignableRoles`);
  }

  public getUserExpirationWarningMessage(): Observable<Array<string>> {
    return this.get(`getUserExpirationWarningMessage`);
  }

  public getAssignableRolesCleanupResponse(isRunBackup: boolean): Observable<AssignableRolesCleanupResponseWrapper> {
    return this.get(`cleanupAssignableRoles?isRunBackup=${isRunBackup}`);
  }

  public revertAppUserProfileCollection(): Observable<boolean> {
    return this.get(`revertAppUserProfileCollection`);
  }

  public cleanUpDevProfiles(): Observable<boolean> {
    return this.get(`cleanUpDevProfiles`);
  }

  public updateFMSiteUserOrganizations() {
    return this.get(`updateFMSiteUserOrganizations?makeBackup=${false}`);
  }

  public updateFMUserOrganizations() {
    return this.get(`updateFMUserOrganizations?makeBackup=${false}`);
  }

  public getFMUserOrganizationConversions(): Observable<FMUserOrganizationConversionResponse[]> {
    return this.get(`getFMUserOrganizationConversions`);
  }

  public clearConversionResults(): Observable<boolean> {
    return this.get(`clearConversionResults`);
  }

  public clearUserBackup() {
    return this.get(`clearUserBackup`);
  }
}
