import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {Attachment, Note} from '@lc-app-models';
import {ApiService} from '../../../services/api.service';
import {LoaderService} from '../../../services/loader.service';
import {ServiceRequest} from '../../../models/service-request.model';
import {ClassificationType} from '../../work-orders/models/classification-type.model';
import {PriorityGroup} from '../../work-orders/models/priority-group.model';
import {RoomSummary} from '../../real-property/space/models/room-summary.model';
import {Site} from '../../real-property/models/site.model';
import {FacilitySummary} from '../../real-property/models/facility-summary.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {ServiceRequestSearchCriteria} from '../models/service-request-search-criteria.model';

@Injectable({
  providedIn: 'root'
})
export class ServiceRequestApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.SERVICE_REQUESTS_API, logger, http, authenticationService, loaderService);
  }

  public getServiceRequests(serviceRequestSearchCriteria: ServiceRequestSearchCriteria): Observable<ServiceRequest[]> {
    return this.post(`getServiceRequests`, serviceRequestSearchCriteria);
  }

  public findById(serviceRequestId: string): Observable<ServiceRequest> {
    return this.get(`findById?id=${serviceRequestId}`);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.get('getMaxUploadSize');
  }

  public saveAttachment(id: string, attachment: Attachment) {
    return this.post(`saveAttachment?id=${id}`, attachment);
  }

  public removeAttachment(id: string, attachmentId: string): Observable<Attachment[]> {
    return this.get(`removeAttachment?id=${id}&fileId=${attachmentId}`);
  }

  public addNote(id: string, note: Note): Observable<ServiceRequest> {
    return this.post(`addNote?id=${id}`, note);
  }

  public saveNote(id: string, note: Note): Observable<ServiceRequest> {
    return this.post(`saveNote?id=${id}`, note);
  }

  public removeNote(id: string, note: Note): Observable<ServiceRequest> {
    return this.post(`removeNote?id=${id}`, note);
  }

  public getNotes(id: string) {
    return this.get(`getNotes?id=` + id);
  }

  public createServiceRequest(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.post('createServiceRequest', serviceRequest);
  }

  public getClassificationTypes(): Observable<ClassificationType[]> {
    return this.get('getActiveClassificationTypes');
  }

  public getPriorityGroups(): Observable<PriorityGroup[]> {
    return this.get('getActiveServiceRequestPriorityGroups');
  }

  public getRequestTypes(): Observable<string[]> {
    return this.get('getRequestTypes');
  }

  public getAllSites(): Observable<Site[]> {
    return this.get('getAllSites');
  }

  public getActiveFacilitiesBySiteUid(rpsuid: string): Observable<FacilitySummary[]> {
    return this.get('getActiveFacilitiesBySiteUid?rpsuid=' + rpsuid);
  }

  public getRoomSummariesByFacilityId(facilityId: string): Observable<RoomSummary[]> {
    return this.get(`getRoomSummariesByFacilityId?facilityId=${facilityId}`);
  }

  public updateDetails(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.post(`updateDetails`, serviceRequest);
  }

  public updateLocation(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.post(`updateLocation`, serviceRequest);
  }

  public cloneServiceRequest(serviceRequestId: string): Observable<ServiceRequest> {
    return this.post(`cloneServiceRequest?id=${serviceRequestId}`, {});
  }

  public getAssetsByIds(assetRefs: AssetRef[]): Observable<AssetSummary[]> {
    return this.post(`getAssetsByIds`, assetRefs);
  }

  public getAssetSummariesByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return this.get(`getAssetSummariesByFacilityId?facilityId=${facilityId}`);
  }

  public updateAssets(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return this.post(`updateAssets`, serviceRequest);
  }

  public requestCancel(serviceRequest: ServiceRequest) {
    return this.post(`requestCancel`, serviceRequest);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get(`getDocumentTypes`);
  }

  public removeAttachments(fileIds: string[]): Observable<void> {
    return this.post(`removeAttachments`, fileIds);
  }
}
