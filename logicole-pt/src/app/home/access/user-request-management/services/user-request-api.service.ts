import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {UserRequestDashboardInfo} from '../../../dashboard/models/user-request-dashboard-info';
import {UserRequestIdentificationUpdate} from '../../user-request-management/models/user-request-identification-update';
import {UserRequest} from '../models/user-request.model';
import {UserRequestParticipantDetails} from '../models/user-request-participant-details.model';
import {UserRequirement} from '../../models/user-requirement.model';
import {UserRequestAccessUpdate} from '../models/user-request-access-update';
import {UserRequestRolesUpdate} from '../models/user-request-roles-update';
import {UserAssignableRolesUpdate} from '../../models/user-assignable-roles-update';

@Injectable()
export class UserRequestApiService extends ApiService {
  private serviceName: string = 'UserRequestApiService';

  constructor(public logger: LoggerService,
              http: HttpClient,
              public authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.USER_REQUEST_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public generateUserRequestId(): Observable<string> {
    return this.getText(`generateUserRequestId`);
  }

  public saveNewUserRequest(userRequestIdentification: UserRequestIdentificationUpdate): Observable<UserRequest> {
    return this.post(`saveNewUserRequest?userRequestId=${userRequestIdentification.id}`, userRequestIdentification);
  }

  public saveUserRequestIdentification(userRequestIdentification: UserRequestIdentificationUpdate): Observable<UserRequest> {
    return this.post(`saveUserRequestIdentification?userRequestId=${userRequestIdentification.id}`, userRequestIdentification);
  }

  public saveUserRequestIdentificationForCandidate(userRequestIdentification: UserRequestIdentificationUpdate): Observable<UserRequest> {
    return this.post(`saveUserRequestIdentificationForCandidate?userRequestId=${userRequestIdentification.id}`, userRequestIdentification);
  }

  public saveUserRequestExpirationDate(userRequestId: string, expirationDate: Date): Observable<UserRequest> {
    return this.post(`saveUserRequestExpirationDate?userRequestId=${userRequestId}`, expirationDate);
  }

  public assignPrimaryAccessManager(userRequestId: string): Observable<UserRequest> {
    return this.get(`assignPrimaryAccessManager?userRequestId=${userRequestId}`);
  }

  public unassignPrimaryAccessManager(userRequestId: string): Observable<UserRequest> {
    return this.get(`unassignPrimaryAccessManager?userRequestId=${userRequestId}`);
  }

  public sendToAccessManagerForReview(userRequestId: string): Observable<UserRequest> {
    return this.get(`sendToAccessManagerForReview?userRequestId=${userRequestId}`);
  }

  public sendToSupervisorForRework(userRequestId: string): Observable<UserRequest> {
    return this.get(`sendToSupervisorForRework?userRequestId=${userRequestId}`);
  }

  public withdrawFromAccessManagerForSupervisorRework(userRequestId: string): Observable<UserRequest> {
    return this.get(`withdrawFromAccessManagerForSupervisorRework?userRequestId=${userRequestId}`);
  }

  public sendToCandidateForCompletion(userRequestId: string): Observable<UserRequest> {
    return this.get(`sendToCandidateForCompletion?userRequestId=${userRequestId}`);
  }

  public withdrawFromCandidate(userRequestId: string): Observable<UserRequest> {
    return this.get(`withdrawFromCandidate?userRequestId=${userRequestId}`);
  }

  public sendToAccessManagerForRequirementVerification(userRequestId: string): Observable<UserRequest> {
    return this.get(`sendToAccessManagerForRequirementVerification?userRequestId=${userRequestId}`);
  }

  public approveByAccessManager(userRequestId: string): Observable<UserRequest> {
    return this.get(`approveByAccessManager?userRequestId=${userRequestId}`);
  }

  public sendBackToRequirementVerification(userRequestId: string): Observable<UserRequest> {
    return this.get(`sendBackToRequirementVerification?userRequestId=${userRequestId}`);
  }

  public rejectByAccessManager(userRequestId: string, reason: string): Observable<UserRequest> {
    return this.get(`rejectByAccessManager?userRequestId=${userRequestId}&reason=${encodeURIComponent(reason)}`);
  }

  public activateBySupervisor(userRequestId: string): Observable<UserRequest> {
    return this.get(`activateBySupervisor?userRequestId=${userRequestId}`);
  }

  public cancelUserRequest(userRequestId: string, reason: string): Observable<UserRequest> {
    return this.get(`cancelUserRequest?userRequestId=${userRequestId}&reason=${encodeURIComponent(reason)}`);
  }

  public declineUserRequestByCandidate(userRequestId: string, reason: string): Observable<UserRequest> {
    return this.get(`declineUserRequestByCandidate?userRequestId=${userRequestId}&reason=${encodeURIComponent(reason)}`);
  }

  public getUserRequestDashboardStats(): Observable<UserRequestDashboardInfo> {
    return this.get(`getUserRequestDashboardStats`);
  }

  public getUserRequests(state: string): Observable<UserRequest[]> {
    return this.get(`getAllUserRequests?userRequestState=${encodeURIComponent(state)}`);
  }

  public getUserRequestDetailsById(userRequestId: string): Observable<UserRequest> {
    return this.get(`getUserRequestDetailsById?userRequestId=${userRequestId}`);
  }

  public getUserRequestDetailsByIdForCandidate(userRequestId: string): Observable<UserRequest> {
    return this.get(`getUserRequestDetailsByIdForCandidate?userRequestId=${userRequestId}`);
  }

  public setUserRequestPkiDn(userRequestId: string): Observable<UserRequest> {
    return this.get(`setUserRequestPkiDn?userRequestId=${userRequestId}`);
  }

  public saveUserRequestAccess(userRequestAccess: UserRequestAccessUpdate): Observable<UserRequest> {
    return this.post(`saveUserRequestAccess?userRequestId=${userRequestAccess.id}`, userRequestAccess);
  }

  public saveUserRequestRoles(userRequestRolesUpdate: UserRequestRolesUpdate): Observable<UserRequest> {
    return this.post(`saveUserRequestRoles?userRequestId=${userRequestRolesUpdate.id}`, userRequestRolesUpdate);
  }

  public saveUserRequestAssignableRoles(userRequestAssignableRolesUpdate: UserAssignableRolesUpdate): Observable<UserRequest> {
    return this.post(`saveUserRequestAssignableRoles?userRequestId=${userRequestAssignableRolesUpdate.id}`, userRequestAssignableRolesUpdate);
  }

  public getUserRequestParticipantDetails(userRequestId: string): Observable<UserRequestParticipantDetails[]> {
    return this.get(`getParticipantsForUserRequest?userRequestId=${userRequestId}`);
  }

  public getAvailableParticipants(userRequestId: string, participantType: string): Observable<UserRequestParticipantDetails[]> {
    return this.get(`getAvailableParticipants?userRequestId=${userRequestId}&participantType=${participantType}`);
  }

  public saveNewParticipant(userRequestId: string, participantType: string, participantId: string): Observable<UserRequest> {
    return this.get(`saveNewParticipant?userRequestId=${userRequestId}&participantType=${participantType}&userProfileId=${participantId}`);
  }

  public removeParticipant(userRequestId: string, participantId: string): Observable<UserRequirement[]> {
    return this.get(`removeParticipant?userRequestId=${userRequestId}&userProfileId=${participantId}`);
  }

  public reassignRequirementsToPrimaryAccessManager(userRequestId: string, participantId: string): Observable<UserRequirement[]> {
    return this.get(`reassignRequirementsToPrimaryAccessManager?userRequestId=${userRequestId}&userProfileId=${participantId}`);
  }

  public deleteRequirementsAssignedToParticipant(userRequestId: string, participantId: string): Observable<UserRequirement[]> {
    return this.get(`deleteRequirementsAssignedToParticipant?userRequestId=${userRequestId}&userProfileId=${participantId}`);
  }

  public addComment(userRequestId: string, comment: string): Observable<UserRequest> {
    return this.post(`addUserRequestComment?userRequestId=${userRequestId}`, comment);
  }

  public removeComment(userRequestId: string, commentId: string): Observable<UserRequest> {
    return this.get(`removeUserRequestComment?userRequestId=${userRequestId}&commentId=${commentId}`);
  }

  public saveUserRequestRequirementAttachment(userRequestId: string, requirement: UserRequirement): Observable<UserRequirement> {
    return this.post(`saveUserRequestRequirementAttachment?userRequestId=${userRequestId}`, requirement);
  }

  public saveUserRequestRequirementAttachmentForCandidate(userRequestId: string, requirement: UserRequirement): Observable<UserRequirement> {
    return this.post(`saveUserRequestRequirementAttachmentForCandidate?userRequestId=${userRequestId}`, requirement);
  }

  public removeUserRequestRequirementAttachment(userRequestId: string, requirementId: string, fileId: string): Observable<UserRequirement> {
    return this.get(`removeUserRequestRequirementAttachment?userRequestId=${userRequestId}&requirementId=${requirementId}&fileId=${fileId}`);
  }

  public removeUserRequestRequirementAttachmentForCandidate(userRequestId: string, requirementId: string, fileId: string): Observable<UserRequirement> {
    return this.get(`removeUserRequestRequirementAttachmentForCandidate?userRequestId=${userRequestId}&requirementId=${requirementId}&fileId=${fileId}`);
  }

  public saveUserRequestRequirement(userRequestId: string, requirement: UserRequirement): Observable<UserRequirement> {
    return this.post(`saveUserRequestRequirement?userRequestId=${userRequestId}`, requirement);
  }

  public deleteUserRequestRequirement(userRequestId: string, requirementId: string): Observable<UserRequest> {
    return this.get(`deleteUserRequestRequirement?userRequestId=${userRequestId}&requirementId=${requirementId}`);
  }

  public acknowledgeTextRequirement(requirementId: string, acknowledge: boolean): Observable<UserRequirement> {
    return this.get(`acknowledgeTextRequirement?requirementId=${requirementId}&acknowledge=${acknowledge}`);
  }

  public acknowledgeTextRequirementForCandidate(userRequestId: string, requirementId: string, acknowledge: boolean): Observable<UserRequirement> {
    return this.get(`acknowledgeTextRequirementForCandidate?userRequestId=${userRequestId}&requirementId=${requirementId}&acknowledge=${acknowledge}`);
  }

  public completeUserRequestRequirement(userRequestId: string, requirementId: string): Observable<UserRequirement> {
    return this.get(`completeUserRequestRequirement?userRequestId=${userRequestId}&requirementId=${requirementId}`);
  }

  public completeUserRequestRequirementForCandidate(userRequestId: string, requirementId: string): Observable<UserRequirement> {
    return this.get(`completeUserRequestRequirementForCandidate?userRequestId=${userRequestId}&requirementId=${requirementId}`);
  }

  public reworkUserRequestRequirement(userRequestId: string, requirementId: string): Observable<UserRequirement> {
    return this.get(`reworkUserRequestRequirement?userRequestId=${userRequestId}&requirementId=${requirementId}`);
  }

  public reworkUserRequestRequirementForCandidate(userRequestId: string, requirementId: string): Observable<UserRequirement> {
    return this.get(`reworkUserRequestRequirementForCandidate?userRequestId=${userRequestId}&requirementId=${requirementId}`);
  }

  public verifyUserRequestRequirement(userRequestId: string, requirementId: string): Observable<UserRequirement> {
    return this.get(`verifyUserRequestRequirement?userRequestId=${userRequestId}&requirementId=${requirementId}`);
  }

  public addUserRequestRequirementComment(userRequestRequirementId: string, comment: string): Observable<UserRequirement> {
    return this.post(`addUserRequestRequirementComment?userRequestRequirementId=${userRequestRequirementId}`, comment);
  }

  public removeUserRequestRequirementComment(userRequestRequirementId: string, commentId: string): Observable<UserRequirement> {
    return this.get(`removeUserRequestRequirementComment?userRequestRequirementId=${userRequestRequirementId}&commentId=${commentId}`);
  }

  public addUserRequestRequirementCommentForCandidate(userRequestRequirementId: string, comment: string): Observable<UserRequirement> {
    return this.post(`addUserRequestRequirementCommentForCandidate?userRequestRequirementId=${userRequestRequirementId}`, comment);
  }

  public removeUserRequestRequirementCommentForCandidate(userRequestRequirementId: string, commentId: string): Observable<UserRequirement> {
    return this.get(`removeUserRequestRequirementCommentForCandidate?userRequestRequirementId=${userRequestRequirementId}&commentId=${commentId}`);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.get('getMaxUploadSize');
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }
}
