import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants, ContentConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {GroupInvitation} from '@lc-app-models';
import {UserProfile} from '@lc-app-models';
import {GroupInvitationProfileTableData} from '@lc-app-models';
import {tap} from 'rxjs/operators';
import {UtilService} from '../../../../services/util.service';
import {AdminProfileUpdate} from '../models/admin-profile-update';
import {InvitationDashboardInfo} from '../../../dashboard/models/invitation-dashboard-info';
import {DatePipe} from '@angular/common';
import {GroupInvitationAssignableRolesUpdate} from '../../models/group-invitation-assignable-roles-update';

@Injectable()
export class InvitationApiService extends ApiService {
  private serviceName: string = 'InvitationApiService';

  constructor(public datePipe: DatePipe,
              logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private utilService: UtilService,
              protected loaderService: LoaderService) {
    super(ApiConstants.INVITATION_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllGroupInvitations(): Observable<GroupInvitation[]> {
    return this.get('getAllGroupInvitations').pipe(
      tap(groupInvitations => {
        groupInvitations.forEach(invitation => {
          invitation.expirationDateFormatted =  this.datePipe.transform(invitation.expirationDate, ContentConstants.FORMAT_DATE);
          invitation.expirationDateFormatForCsv = !this.utilService.isNullOrEmpty(invitation.expirationDate)
            ? new Date(invitation.expirationDate).toString() : null;

          invitation.profileExpDate = invitation.userProfileTemplate.profileExpirationDate;
          invitation.profileExpDateFormatted = this.datePipe.transform(invitation.profileExpDate, ContentConstants.FORMAT_DATE);
          invitation.profileExpDateFormatForCsv = !this.utilService.isNullOrEmpty(invitation.profileExpDate)
            ? new Date(invitation.profileExpDate).toString() : null;

          invitation.managedByNodeRefName = invitation.userProfileTemplate.managedByNodeRef.name;
        });
      })
    );
  }

  public invitationResend(invitationId: string): Observable<UserProfile> {
    return this.get('resendInvitation?invitationId=' + invitationId);
  }

  public invitationDeniedByAdmin(invitationId: string, reason: string): Observable<boolean> {
    return this.get('denySingleInvitationByAdmin?invitationId=' + invitationId + '&reason=' + reason);
  }

  public denyGroupInvitationByManager(userProfileId: string, reason: string): Observable<boolean> {
    return this.get('denyGroupInvitationByManager?userProfileId=' + userProfileId + '&reason=' + reason);
  }

  public approveInvitationByManager(userProfile: UserProfile): Observable<UserProfile> {
    return this.post('approveInvitationByManager', userProfile);
  }

  public createGroupInvitation(groupInvitation: GroupInvitation): Observable<GroupInvitation> {
    return this.post(`createInvitation`, groupInvitation);
  }

  public getGroupInvitationUrl(invitationId: string): Observable<string> {
    return this.getText(`getGroupInvitationUrl?invitationId=` + invitationId);
  }

  public getProfilesByGroupInvitationId(groupInvitationId: string): Observable<GroupInvitationProfileTableData[]> {
    return this.get(`getProfilesByGroupInvitationId?groupInvitationId=${groupInvitationId}`).pipe(
      tap(userProfiles => {
        userProfiles.forEach(userProfile => {
          userProfile.lastLoginDateFormatForSort = !this.utilService.isNullOrEmpty(userProfile.lastLoginDate) ? this.utilService.formatDateToCompare(userProfile.lastLoginDate) : null;
          userProfile.lastLoginDateFormatted = this.datePipe.transform(userProfile.lastLoginDate, ContentConstants.FORMAT_DATE_TIME);
          userProfile.lastLoginDateFormatForCsv = !this.utilService.isNullOrEmpty(userProfile.lastLoginDate)
            ? new Date(userProfile.lastLoginDate).toString() : null;

          userProfile.updatedDateFormatForSort = !this.utilService.isNullOrEmpty(userProfile.updatedDate) ? this.utilService.formatDateToCompare(userProfile.updatedDate) : null;
          userProfile.updatedDateFormatted =  this.datePipe.transform(userProfile.updatedDate, ContentConstants.FORMAT_DATE_TIME);
          userProfile.updatedDateFormatForCsv = !this.utilService.isNullOrEmpty(userProfile.updatedDate)
            ? new Date(userProfile.updatedDate).toString() : null;
        });
      })
    );
  }

  public updateGroupInvitation(groupInvitation: GroupInvitation): Observable<GroupInvitation> {
    return this.post(`updateGroupInvitation`, groupInvitation);
  }

  public acceptInvitationByPendingUser(userProfile: UserProfile): Observable<UserProfile> {
    return this.post(`acceptInvitationByPendingUser`, userProfile);
  }

  public invitationDeniedByUser(invitationId: string): Observable<boolean> {
    return this.get('denySingleInvitationByUser?invitationId=' + invitationId);
  }

  public getProfileByInvitationId(invitationId: string): Observable<UserProfile> {
    return this.get(`getProfileByInvitationId?invitationId=${invitationId}`);
  }

  public getProfileByGroupInvitationId(invitationId: string): Observable<UserProfile> {
    return this.get(`getProfileByGroupInvitationId?invitationId=${invitationId}`);
  }

  public acceptGroupInvitation(userProfile: UserProfile): Observable<UserProfile> {
    return this.post(`acceptGroupInvitation`, userProfile);
  }

  public groupInvitationDeniedByUser(userProfileId): Observable<boolean> {
    return this.get('denyGroupInvitationByUser?userProfileId=' + userProfileId);
  }

  public sendUserInvitationDecisionEmail(userProfileId: string, isSingleInvite: boolean): Observable<boolean> {
    return this.get('sendUserInvitationDecisionEmail?userProfileId=' + userProfileId + '&isSingleInvite=' + isSingleInvite);
  }

  public sendActivatedByManagerEmail(userProfileId: string): Observable<boolean> {
    return this.get('sendActivatedByManagerEmail?userProfileId=' + userProfileId);
  }

  public sendManagerDeniedEmail(userProfileId: string): Observable<boolean> {
    return this.get('sendManagerDeniedEmail?userProfileId=' + userProfileId);
  }

  public sendManagerApprovedEmail(userProfileId: string): Observable<boolean> {
    return this.get('sendManagerApprovedEmail?userProfileId=' + userProfileId);
  }

  public updateProfileInvitationByAdmin(profileUpdate: AdminProfileUpdate): Observable<UserProfile> {
    return this.post(`updateProfileInvitationByAdmin`, profileUpdate);
  }

  public getInvitationDashboardStats(): Observable<InvitationDashboardInfo> {
    return this.get(`getInvitationDashboardStats`);
  }

  public saveGroupInvitationAssignableRoles(groupInvitationAssignableRolesUpdate: GroupInvitationAssignableRolesUpdate): Observable<GroupInvitation> {
    return this.post(`saveGroupInvitationAssignableRoles`, groupInvitationAssignableRolesUpdate);
  }

}
