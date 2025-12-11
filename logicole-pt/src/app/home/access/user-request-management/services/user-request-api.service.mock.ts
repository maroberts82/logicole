import {Observable, of} from 'rxjs';
import {UserRequestDashboardInfo} from '../../../dashboard/models/user-request-dashboard-info';
import {UserRequest} from '../models/user-request.model';
import {UserRequestParticipantDetails} from '../models/user-request-participant-details.model';
import {UserRequestIdentificationUpdate} from '../models/user-request-identification-update';
import {Attachment, FileRef} from '@lc-app-models';
import {UserRequestAccessUpdate} from '../models/user-request-access-update';
import {UserRequestRolesUpdate} from '../models/user-request-roles-update';

export class UserRequestApiServiceMock {
  constructor() {
  }

  public generateUserRequestId(): Observable<string> {
    return of('12324345');
  }

  public saveNewUserRequest(userRequestIdentification: UserRequestIdentificationUpdate): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public saveUserRequest(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public assignPrimaryAccessManager(userRequestId: string): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public unassignPrimaryAccessManager(userRequestId: string): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public sendToAccessManagerForReview(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public sendToSupervisorForRework(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public withdrawFromAccessManagerForSupervisorRework(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public sendToCandidateForCompletion(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public withdrawFromCandidate(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public approveByAccessManager(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public rejectByAccessManager(userRequest: UserRequest, reason: string): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public activateBySupervisor(userRequest: UserRequest): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public cancelUserRequest(userRequestId: string, reason: string): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public getUserRequestDashboardStats(): Observable<UserRequestDashboardInfo> {
    return of(new UserRequestDashboardInfo());
  }

  public getUserRequests(state: String): Observable<UserRequest[]> {
      return of([new UserRequest()]);
  }

  public getUserRequestParticipantDetails(userRequestId: string) {
    return of([new UserRequestParticipantDetails()]);
  }

  public saveUserRequestAccess(userRequestAccess: UserRequestAccessUpdate): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public saveUserRequestRoles(userRequestAccess: UserRequestRolesUpdate): Observable<UserRequest> {
    return of(new UserRequest());
  }

  public saveUserRequestRequirementAttachment(userRequestId: string, attachment: Attachment): Observable<FileRef> {
    return of(new FileRef());
  }

  public removeUserRequestRequirementAttachment(userRequestId: string, requirementId: string) {
    return true;
  }

  public getMaxUploadSize(): Observable<number> {
    return of(1000000);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of([]);
  }
}
