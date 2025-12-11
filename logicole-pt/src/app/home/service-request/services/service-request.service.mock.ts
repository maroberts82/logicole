import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable, of} from 'rxjs';
import {RoomSummary} from '../../real-property/space/models/room-summary.model';
import {ServiceRequest} from '../../../models/service-request.model';
import {Site} from '../../real-property/models/site.model';
import {FacilitySummary} from '../../real-property/models/facility-summary.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {ServiceRequestSearchCriteria} from '../models/service-request-search-criteria.model';
import {Attachment} from '@lc-app-models';
import {PriorityGroup} from '../../work-orders/models/priority-group.model';
import {SeverityRef} from '../../work-orders/models/severity-ref.model';
import {WorkflowState} from '../../../common-components/lc-workflow/models/workflow-state.model';
import {WorkflowStep} from '../../../common-components/lc-workflow/models/workflow-step.model';
import {SiteRef} from '../../real-property/models/site-ref.model';
import {FacilityRef} from '../../real-property/models/facility-ref.model';
import {UserProfileRef} from '../../../models/user-profile-ref.model';

@Injectable({
  providedIn: 'root'
})
export class ServiceRequestServiceMock {

  public refreshServiceRequests$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public currentServiceRequest: ServiceRequest = new ServiceRequest();
  public clonedServiceRequest: ServiceRequest;

  constructor() {
    this.currentServiceRequest.siteRef = new SiteRef();
    this.currentServiceRequest.facilityRef = new FacilityRef();
    this.currentServiceRequest.workflowState = new WorkflowState();
    this.currentServiceRequest.workflowState.currentStep = new WorkflowStep();
    this.currentServiceRequest.createdByRef = new UserProfileRef();
  }

  public getServiceRequests(serviceRequestSearchCriteria: ServiceRequestSearchCriteria): Observable<ServiceRequest[]> {
    return of();
  }

  public findById(serviceRequestId: string): Observable<ServiceRequest> {
    return of();
  }

  public startNewServiceRequest(): ServiceRequest {
    return new ServiceRequest();
  }

  public createServiceRequest(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return of();
  }

  public getAllSites(): Observable<Site[]> {
    return of();
  }

  public getActiveFacilitiesBySiteUid(rpsuid: string): Observable<FacilitySummary[]> {
    return of();
  }

  public getRoomSummariesByFacilityId(facilityId: string): Observable<RoomSummary[]> {
    return of();
  }

  public updateDetails(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return of();
  }

  public updateLocation(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return of();
  }

  public cloneServiceRequest(serviceRequestId: string): Observable<ServiceRequest> {
    return of();
  }

  public getAssetsByIds(assetRefs: AssetRef[]): Observable<AssetSummary[]> {
    return of();
  }

  public getAssetSummariesByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return of();
  }

  public updateAssets(serviceRequest: ServiceRequest): Observable<ServiceRequest> {
    return of();
  }

  public requestCancel(serviceRequest: ServiceRequest): Observable<void> {
    return of();
  }

  public getMaxUploadSize(): Observable<number> {
    return of();
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }

  public saveAttachment(serviceRequestId: string, attachment: Attachment): Observable<Attachment> {
    return of();
  }

  public removeAttachment(serviceRequestId: string, attachmentId: string): Observable<Attachment[]> {
    return of();
  }

  public removeAttachments(fileIds: string[]): Observable<void> {
    return of();
  }

  public getRequestTypes(): Observable<string[]> {
    return of();
  }

  public getPriorityGroups(): Observable<PriorityGroup[]> {
    return of();
  }

  public getSeverityRefs(): Observable<SeverityRef[]> {
    return of();
  }
}
