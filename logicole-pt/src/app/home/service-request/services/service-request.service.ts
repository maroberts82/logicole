import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {LoginService} from '@lc-services/*';
import {map, tap} from 'rxjs/operators';
import {ServiceRequestApiService} from './service-request-api.service';
import {UtilService} from '../../../services/util.service';
import {RoomSummary} from '../../real-property/space/models/room-summary.model';
import {ServiceRequest} from '../../../models/service-request.model';
import {Site} from '../../real-property/models/site.model';
import {FacilitySummary} from '../../real-property/models/facility-summary.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {ServiceRequestSearchCriteria} from '../models/service-request-search-criteria.model';
import {Attachment} from '@lc-app-models';
import {PriorityGroup} from '../../work-orders/models/priority-group.model';

@Injectable({
  providedIn: 'root'
})
export class ServiceRequestService {

  public refreshServiceRequests$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public currentServiceRequest: ServiceRequest;
  public clonedServiceRequest: ServiceRequest;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private utilService: UtilService,
              private serviceRequestApiService: ServiceRequestApiService) {
  }

  private static mapServiceRequestPtOnlyFields(serviceRequest: ServiceRequest): ServiceRequest {
    return {
      ...serviceRequest,
      isRequestCancelPending: serviceRequest.workflowState.currentStep.previousActionName === 'Request Cancel'
    };
  }

  public getServiceRequests(serviceRequestSearchCriteria: ServiceRequestSearchCriteria): Observable<ServiceRequest[]> {
    return this.serviceRequestApiService.getServiceRequests(serviceRequestSearchCriteria).pipe(
      map(serviceRequests => serviceRequests.map(serviceRequest => ServiceRequestService.mapServiceRequestPtOnlyFields(serviceRequest)))
    );
  }

  public findById(serviceRequestId: string): Observable<ServiceRequest> {
    return this.serviceRequestApiService.findById(serviceRequestId).pipe(
      map(serviceRequest => ServiceRequestService.mapServiceRequestPtOnlyFields(serviceRequest))
    );
  }

  public startNewServiceRequest(): ServiceRequest {
    const profile = this.loginService.getCurrentUser().profile;
    return new ServiceRequest({
      requesterName: `${profile.firstName} ${profile.lastName}`,
      requesterContactNumber: profile.phoneNumbers[0].value,
      requestDate: new Date()
    } as ServiceRequest);
  }

  public createServiceRequest(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.serviceRequestApiService.createServiceRequest(serviceRequest).pipe(
      tap(() => this.refreshServiceRequests$.next(true))
    );
  }

  public getAllSites(): Observable<Site[]> {
    return this.serviceRequestApiService.getAllSites();
  }

  public getActiveFacilitiesBySiteUid(rpsuid: string): Observable<FacilitySummary[]> {
    return this.serviceRequestApiService.getActiveFacilitiesBySiteUid(rpsuid);
  }

  public getRoomSummariesByFacilityId(facilityId: string): Observable<RoomSummary[]> {
    return this.serviceRequestApiService.getRoomSummariesByFacilityId(facilityId).pipe(
      map(rooms => {
        return rooms.map(room => {
          return new RoomSummary(room);
        });
      })
    );
  }

  public updateDetails(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.serviceRequestApiService.updateDetails(serviceRequest).pipe(
      tap(() => this.refreshServiceRequests$.next(true))
    );
  }

  public updateLocation(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.serviceRequestApiService.updateLocation(serviceRequest).pipe(
      tap(() => this.refreshServiceRequests$.next(true))
    );
  }

  public cloneServiceRequest(serviceRequestId: string): Observable<ServiceRequest> {
    return this.serviceRequestApiService.cloneServiceRequest(serviceRequestId);
  }

  public getAssetsByIds(assetRefs: AssetRef[]): Observable<AssetSummary[]> {
    return this.serviceRequestApiService.getAssetsByIds(assetRefs);
  }

  public getAssetSummariesByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return this.serviceRequestApiService.getAssetSummariesByFacilityId(facilityId);
  }

  public updateAssets(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.serviceRequestApiService.updateAssets(serviceRequest).pipe(
      tap(() => this.refreshServiceRequests$.next(true))
    );
  }

  public requestCancel(serviceRequest: ServiceRequest): Observable<void> {
    return this.serviceRequestApiService.requestCancel(serviceRequest).pipe(
      tap(() => this.refreshServiceRequests$.next(true))
    );
  }

  public getMaxUploadSize(): Observable<number> {
    return this.serviceRequestApiService.getMaxUploadSize();
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.serviceRequestApiService.getDocumentTypes();
  }

  public saveAttachment(serviceRequestId: string, attachment: Attachment): Observable<Attachment> {
    return this.serviceRequestApiService.saveAttachment(serviceRequestId, attachment);
  }

  public removeAttachment(serviceRequestId: string, attachmentId: string): Observable<Attachment[]> {
    return this.serviceRequestApiService.removeAttachment(serviceRequestId, attachmentId);
  }

  public removeAttachments(fileIds: string[]): Observable<void> {
    return this.serviceRequestApiService.removeAttachments(fileIds);
  }

  public getRequestTypes(): Observable<string[]> {
    return this.serviceRequestApiService.getRequestTypes();
  }

  public getPriorityGroups(): Observable<PriorityGroup[]> {
    return this.serviceRequestApiService.getPriorityGroups();
  }
}
