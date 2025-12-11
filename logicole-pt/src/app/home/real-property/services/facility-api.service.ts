import {Injectable} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../services/loader.service';
import {Facility} from '../models/facility.model';
import {Observable} from 'rxjs';
import {FacilityMeasurement} from '../models/facility-measurement.model';
import {FacilityOccupancy} from '../models/facility-occupancy.model';
import {FacilityReview} from '../models/facility-review.model';
import {FacilityPermit} from '../models/facility-permit.model';
import {FacilityAllocation} from '../models/facility-allocation.model';
import {FacilityConfiguration} from '../models/facility-configuration.model';
import {FacilityFunction} from '../models/facility-function.model';
import {FacilityAcquisition} from '../models/facility-acquisition.model';
import {FacilityFunding} from '../models/facility-funding.model';
import {FacilityClassification} from '../models/facility-classification.model';
import {FacilityStructural} from '../models/facility-structural.model';
import {FacilityAdditional} from '../models/facility-additional.model';
import {RealPropertyDashboardInfo} from '../../dashboard/models/real-property-dashboard-info';
import {CategoryCode} from '../models/category-code.model';
import {MeasurementUnit} from '../models/measurement-unit.model';
import {FacilityHeader} from '../models/facility-header.model';
import {FacilityAddress} from '../models/facility-address.model';
import {FacilitySummary} from '../models/facility-summary.model';
import {FacilityGeoLocation} from '../models/facility-geo-location.model';
import {tap} from 'rxjs/operators';
import {Attachment} from '@lc-app-models';
import {FacilityGrant} from '../models/facility-grant.model';
import {FacilityCondition} from '../models/facility-condition.model';
import {SearchInput} from '../../../models/search-input.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {FacilityChildrenStatus} from '../models/facility-children-status.model';
import {FacilityBusinessContact} from '../models/facility-business-contact.model';
import {FacilityBusinessContactDetail} from '../models/facility-business-contact-detail.model';
import {FacilityAttributeRef} from '../models/facility-attribute-ref.model';

@Injectable({
  providedIn: 'root'
})
export class FacilityApiService extends ApiService {
  public serviceName: string = 'Facility Api Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.FACILITY_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public createFacility(siteUid, facility): Observable<Facility> {
    return this.post('createFacility?siteUid=' + siteUid, facility);
  }

  public deleteFacilityNote(facilityId, noteId) {
    return this.get('deleteFacilityNote?facilityId=' + facilityId + '&noteId=' + noteId);
  }

  public getAllFacilities(): Observable<Facility[]> {
    return this.get('getAllFacilities');
  }

  public getActiveFacilities(): Observable<FacilitySummary[]> {
    return this.get('getActiveFacilities');
  }

  public getFacilitySummaries(searchInput: SearchInput): Observable<FacilitySummary[]> {
    return this.post('getFacilitySummaries', searchInput);
  }

  public getAssetReviewRefs() {
    return this.get('getAssetReviewRefs');
  }

  public getFacilityById(id): Observable<Facility> {
    return this.get('getFacilityById?id=' + id);
  }

  public getFacilitiesByIds(ids): Observable<Facility[]> {
    return this.post('getFacilitiesByIds', ids);
  }

  public getFacilitiesBySiteUid(rpsuid): Observable<FacilitySummary[]> {
    return this.get('getFacilitiesBySiteUid?rpsuid=' + rpsuid).pipe(
      tap(facilities => {
        facilities.forEach(facility => {
          if (facility.isFacilityActive) {
            facility.isFacilityActiveFormatted = 'Active';
          } else {
            facility.isFacilityActiveFormatted = 'Inactive';
          }
        });
      })
    );
  }

  public getFacilitiesBySiteId(siteId): Observable<FacilitySummary[]> {
    return this.get('getFacilitiesBySiteId?siteId=' + siteId).pipe(
      tap(facilities => {
        facilities.forEach(facility => {
          if (facility.isFacilityActive) {
            facility.isFacilityActiveFormatted = 'Active';
          } else {
            facility.isFacilityActiveFormatted = 'Inactive';
          }
        });
      })
    );
  }

  public getFacilityMeasurementByFacilityId(facilityId): Observable<FacilityMeasurement[]> {
    return this.get('getFacilityMeasurementByFacilityId?facilityId=' + facilityId);
  }

  public getFacilityOccupancyByFacilityId(facilityId): Observable<FacilityOccupancy[]> {
    return this.get('getFacilityOccupancyByFacilityId?facilityId=' + facilityId);
  }

  public getFacilityReviewByFacilityId(facilityId): Observable<FacilityReview[]> {
    return this.get('getFacilityReviewByFacilityId?facilityId=' + facilityId);
  }

  public getFacilityPermitByFacilityId(id): Observable<FacilityPermit[]> {
    return this.get('getFacilityPermitByFacilityId?id=' + id);
  }

  public getFacilityConditionByFacilityId(id): Observable<FacilityCondition> {
    return this.get('getFacilityConditionByFacilityId?facilityId=' + id);
  }

  public getFacilityAllocationByFacilityId(facilityId): Observable<FacilityAllocation[]> {
    return this.get('getFacilityAllocationByFacilityId?facilityId=' + facilityId);
  }

  public getFacilityConfigurationByFacilityId(facilityId): Observable<FacilityConfiguration[]> {
    return this.get('getFacilityConfigurationByFacilityId?facilityId=' + facilityId);
  }

  public getMaxUploadSize() {
    return this.get('getMaxUploadSize');
  }

  public getPermitTypeRefs() {
    return this.get('getPermitTypeRefs');
  }

  public getFacilityFunctionByFacilityId(facilityId): Observable<FacilityFunction[]> {
    return this.get('getFacilityFunctionByFacilityId?facilityId=' + facilityId);
  }

  public getFacilityGrantsByFacilityId(facilityId): Observable<FacilityGrant[]> {
    return this.get('getFacilityGrantsByFacilityId?facilityId=' + facilityId);
  }

  public getCurrentFacilityGrantById(grantId): Observable<FacilityGrant> {
    return this.get('getCurrentFacilityGrantById?grantId=' + grantId);
  }

  public removeAttachment(facilityId, fileId) {
    return this.get('removeAttachment?facilityId=' + facilityId + '&fileId=' + fileId);
  }

  public updateFacilityAssetReviews(facilityReviews: FacilityReview[]): Observable<boolean> {
    return this.post('updateFacilityReview', facilityReviews);
  }

  public updateFacilityPermit(facilityPermit): Observable<FacilityPermit> {
    return this.post('updateFacilityPermit', facilityPermit);
  }

  public addFacilityPermit(isForNewFacility, facilityPermit): Observable<FacilityPermit> {
    return this.post('addFacilityPermit?isForNewFacility=' + isForNewFacility, facilityPermit);
  }

  public deleteFacilityPermit(id: string) {
    return this.get('deleteFacilityPermit?id=' + id);
  }

  public saveAttachment(facilityId: string, attachmentToSave: Attachment): Observable<Attachment> {
    return this.post('saveAttachment?facilityId=' + facilityId, attachmentToSave);
  }

  public saveFacilityNote(facilityId, noteToSave) {
    return this.post('saveFacilityNote?facilityId=' + facilityId, noteToSave);
  }

  public saveStatementOfConditions(facility) {
    return this.post('updateFacility', facility);
  }

  public saveAuditRecord(facility) {
    return this.post('updateFacility', facility);
  }

  public updateFacilityAcquisition(facilityAcquisition: FacilityAcquisition): Observable<FacilityAcquisition> {
    return this.post('updateFacilityAcquisition', facilityAcquisition);
  }

  public updateFacilityFunding(facilityFunding: FacilityFunding): Observable<FacilityFunding> {
    return this.post('updateFacilityFunding', facilityFunding);
  }

  public updateFacilityClassification(facilityClassification: FacilityClassification): Observable<FacilityClassification> {
    return this.post('updateFacilityClassification', facilityClassification);
  }

  public updateFacilityStructural(facilityStructural: FacilityStructural): Observable<FacilityStructural> {
    return this.post('updateFacilityStructural', facilityStructural);
  }

  public updateFacilityAdditional(facilityAdditional: FacilityAdditional): Observable<FacilityAdditional> {
    return this.post('updateFacilityAdditional', facilityAdditional);
  }

  public updateFacilityCondition(facilityCondition: FacilityCondition): Observable<FacilityCondition> {
    return this.post('updateFacilityCondition', facilityCondition);
  }

  public updateFacilityContacts(id: string, contacts: FacilityBusinessContact[]): Observable<FacilityBusinessContactDetail[]> {
    return this.post('updateFacilityContacts?id=' + id, contacts);
  }

  public updateFacilityMeasurement(facilityMeasurement): Observable<FacilityMeasurement> {
    return this.post('updateFacilityMeasurement', facilityMeasurement);
  }

  public addGrant(facilityGrant): Observable<FacilityGrant> {
    return this.post('addFacilityGrant', facilityGrant);
  }

  public updateFacilityGrant(facilityGrant): Observable<FacilityGrant> {
    return this.post('updateFacilityGrant', facilityGrant);
  }

  public deleteFacilityGrant(grantId: string): Observable<FacilityGrant[]> {
    return this.get('deleteFacilityGrant?grantId=' + grantId);
  }

  public updateFacilityGrantAmendments(facilityGrant): Observable<FacilityGrant> {
    return this.post('updateFacilityGrantAmendments', facilityGrant);
  }

  public addFacilityMeasurement(isForNewFacility, facilityMeasurement): Observable<FacilityMeasurement> {
    return this.post('addFacilityMeasurement?isForNewFacility=' + isForNewFacility, facilityMeasurement);
  }

  public deleteFacilityMeasurement(id: string) {
    return this.get('deleteFacilityMeasurement?id=' + id);
  }

  public updateFacilityOccupancy(facilityOccupancy): Observable<FacilityOccupancy> {
    return this.post('updateFacilityOccupancy', facilityOccupancy);
  }

  public addFacilityOccupancy(isForNewFacility, facilityOccupancy): Observable<FacilityOccupancy> {
    return this.post('addFacilityOccupancy?isForNewFacility=' + isForNewFacility, facilityOccupancy);
  }

  public deleteFacilityOccupancy(id: string) {
    return this.get('deleteFacilityOccupancy?id=' + id);
  }

  public getFacilityChildrenStatusCounts(id: string, isActive: boolean): Observable<FacilityChildrenStatus[]> {
    return this.get('getFacilityChildrenStatusCounts?id=' + id + '&isActive=' + (isActive ? 'true' : 'false'));
  }

  public getRealPropertyDashboardStats(): Observable<RealPropertyDashboardInfo> {
    return this.get('getFacilityDashboardCounts');
  }

  public getCategoryCodes(): Observable<CategoryCode[]> {
    return this.get('getCategoryCodes');
  }

  public getFacCodes(): Observable<any> {
    return this.get('getFacCodes');
  }

  public getMeasurementUnits(): Observable<MeasurementUnit[]> {
    return this.get('getMeasurementUnits');
  }

  public updateFacilityAllocation(facilityAllocation): Observable<FacilityAllocation> {
    return this.post('updateFacilityAllocation', facilityAllocation);
  }

  public addFacilityAllocation(isForNewFacility, facilityAllocation): Observable<FacilityAllocation> {
    return this.post('addFacilityAllocation?isForNewFacility=' + isForNewFacility, facilityAllocation);
  }

  public deleteFacilityAllocation(id): Observable<boolean> {
    return this.get('deleteFacilityAllocation?id=' + id);
  }

  public updateFacilityConfiguration(facilityConfiguration): Observable<FacilityConfiguration> {
    return this.post('updateFacilityConfiguration', facilityConfiguration);
  }

  public addFacilityConfiguration(isForNewFacility, facilityConfiguration): Observable<FacilityConfiguration> {
    return this.post('addFacilityConfiguration?isForNewFacility=' + isForNewFacility, facilityConfiguration);
  }

  public deleteFacilityConfiguration(id): Observable<boolean> {
    return this.get('deleteFacilityConfiguration?id=' + id);
  }

  public updateFacilityFunction(facilityFunction): Observable<FacilityFunction> {
    return this.post('updateFacilityFunction', facilityFunction);
  }

  public addFacilityFunction(isForNewFacility, facilityFunction): Observable<FacilityFunction> {
    return this.post('addFacilityFunction?isForNewFacility=' + isForNewFacility, facilityFunction);
  }

  public deleteFacilityFunction(id): Observable<boolean> {
    return this.get('deleteFacilityFunction?id=' + id);
  }

  public updateFacilityHeader(facilityHeader: FacilityHeader): Observable<FacilityHeader> {
    return this.post('updateFacilityHeader', facilityHeader);
  }

  public updateFacilityAddress(facilityAddress: FacilityAddress): Observable<FacilityAddress> {
    return this.post('updateFacilityAddress', facilityAddress);
  }

  public updateFacilityGeoLocation(facilityGeoLocation: FacilityGeoLocation): Observable<FacilityGeoLocation> {
    return this.post('updateFacilityGeoLocation', facilityGeoLocation);
  }

  public setFacilityActive(id: string, cascade: boolean): Observable<Facility> {
    return this.get('setFacilityActive?id=' + id + '&cascade=' + (cascade ? 'true' : 'false'));
  }

  public setFacilityInactive(id): Observable<Facility> {
    return this.get('setFacilityInactive?id=' + id);
  }

  public isFacilityRpuidUnique(rpuid: string): Observable<string> {
    return this.get('isFacilityRpuidUnique?rpuid=' + rpuid);
  }

  public getMaxFacilityAttachmentSize() {
    return this.get('getMaxFacilityAttachmentSize');
  }

  public saveFloorplan(facilityId: string, floorplanToSave: Attachment): Observable<Attachment> {
    return this.post('saveFloorplan?facilityId=' + facilityId, floorplanToSave);
  }

  public removeFloorplan(facilityId: string, fileId: string) {
    return this.get('removeFloorplan?facilityId=' + facilityId + '&fileId=' + fileId);
  }

  public getFacilitiesRequiringHistoricEvaluation(): Observable<FacilitySummary[]> {
    return this.get('getFacilitiesRequiringHistoricEvaluation');
  }

  public getFacilitiesWithExpiringPermits(): Observable<FacilitySummary[]> {
    return this.get('getFacilitiesWithExpiringPermits');
  }

  public getFacilitiesWithExpiredPermits(): Observable<FacilitySummary[]> {
    return this.get('getFacilitiesWithExpiredPermits');
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }

  public bulkUpdateFacilitiesActive(facilityIds: string[], cascadeSetActive: boolean) {
    return this.post('bulkUpdateFacilitiesActive?cascadeSetActive=' + cascadeSetActive, facilityIds);
  }

  public bulkUpdateFacilitiesInactive(facilityIds: string[]) {
    return this.post('bulkUpdateFacilitiesInactive', facilityIds);
  }

  public getActiveFacilitiesByRpsuid(rpsuid: string): Observable<FacilitySummary[]> {
    return this.get('getActiveFacilitiesByRpsuid?rpsuid=' + rpsuid);
  }

  public getActiveFacilitiesBySiteId(siteId: string): Observable<FacilitySummary[]> {
    return this.get('getActiveFacilitiesBySiteId?siteId=' + siteId);
  }

  public getBusinessContactRefs(isActive?: boolean): Observable<BusinessContactRef[]> {
    return this.get('getBusinessContactRefs?isActive=' + (isActive == null ? '' : (isActive ? 'true' : 'false')));
  }

  public getFacilityContactByBusinessContactId(businessContactId: string): Observable<FacilityBusinessContactDetail> {
    return this.post('getFacilityContactByBusinessContactId', businessContactId);
  }

  public getFacilityContactsByIds(contacts: FacilityBusinessContact[]): Observable<FacilityBusinessContactDetail[]> {
    return this.post('getFacilityContactsByIds', contacts);
  }

  public getFacilitiesBySiteAndOrg(siteId: string, managedByNodeRefId: string, selectedStatus: string): Observable<Facility[]> {
    return this.get(`getFacilitiesBySiteAndOrg?siteId=${siteId}&managedByNodeRefId=${managedByNodeRefId}&selectedStatus=${selectedStatus}`);
  }

  public isManagedByNodeRPFuncEnabled(nodeId: string): Observable<boolean> {
    return this.get(`isManagedByNodeRPFuncEnabled?nodeId=${nodeId}`);
  }

  public updateFacilityAttributes(id: string, facilityAttribute: FacilityAttributeRef[]): Observable<Facility> {
      return this.post('updateFacilityAttributes?id=' + id, facilityAttribute);


  }
}
