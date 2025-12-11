import {Observable, of} from 'rxjs';
import {Facility} from '../models/facility.model';
import {FacilityMeasurement} from '../models/facility-measurement.model';
import {FacilityOccupancy} from '../models/facility-occupancy.model';
import {FacilityReview} from '../models/facility-review.model';
import {FacilityPermit} from '../models/facility-permit.model';
import {FacilityAllocation} from '../models/facility-allocation.model';
import {FacilityConfiguration} from '../models/facility-configuration.model';
import {FacilityFunction} from '../models/facility-function.model';
import {Attachment} from '@lc-app-models';
import {PermitTypeRef} from '../models/permit-type-ref.model';
import {AssetReviewType} from '../models/asset-review-type.model';
import {FacilityAcquisition} from '../models/facility-acquisition.model';
import {FacilityFunding} from '../models/facility-funding.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {MainAccountCodeRef} from '../models/main-account-code-ref.model';
import {CategoryCode} from '../models/category-code.model';
import {ReimbursableAgreementSupportRef} from '../models/reimbursable-agreement-support-ref.model';
import {MeasurementUnit} from '../models/measurement-unit.model';
import {FacilityHeader} from '../models/facility-header.model';
import {FacilityAddress} from '../models/facility-address.model';
import {FacilitySummary} from '../models/facility-summary.model';
import {FacilityCondition} from '../models/facility-condition.model';
import {tap} from 'rxjs/operators';

export class FacilityApiServiceMock {

  constructor() {
  }

  public createFacility(): Observable<Facility> {
    return of(new Facility());
  }

  public getAllFacilities(): Observable<Facility[]> {
    return of([new Facility()]);
  }

  public getFacilitySummaries(): Observable<FacilitySummary[]> {
    return of([new FacilitySummary()]);
  }

  public getFacCodes(): Observable<any> {
    return of();
  }

  public getAssetReviewRefs(): Observable<AssetReviewType[]> {
    return of([new AssetReviewType()]);
  }

  public getFacilityById(id): Observable<Facility> {
    return of(new Facility());
  }

  public getFacilitiesBySiteUid(rpsuid): Observable<FacilitySummary[]> {
    return of([new FacilitySummary()]);
  }

  public getFacilitiesBySiteId(siteId): Observable<FacilitySummary[]> {
    return of([new FacilitySummary()]);
  }

  public getActiveSiblingFacilities(facilityId: string): Observable<FacilitySummary[]> {
    return of([new FacilitySummary()]);
  }

  public getFacilityMeasurementByFacilityId(facilityId): Observable<FacilityMeasurement[]> {
    return of([new FacilityMeasurement()]);
  }

  public getFacilityOccupancyByFacilityId(facilityId): Observable<FacilityOccupancy[]> {
    return of([new FacilityOccupancy()]);
  }

  public getFacilityReviewByFacilityId(facilityId): Observable<FacilityReview[]> {
    return of([new FacilityReview()]);
  }

  public getFacilityPermitByFacilityId(id): Observable<FacilityPermit[]> {
    return of([new FacilityPermit()]);
  }

  public getFacilityAllocationByFacilityId(id): Observable<FacilityAllocation[]> {
    return of([new FacilityAllocation()]);
  }

  public getFacilityConfigurationByFacilityId(id): Observable<FacilityConfiguration[]> {
    return of([new FacilityConfiguration()]);
  }

  public getFacilityFunctionByFacilityId(id): Observable<FacilityFunction[]> {
    return of([new FacilityFunction()]);
  }

  public getMaxUploadSize(id): Observable<number> {
    return of(100);
  }

  public getPermitTypeRefs(id): Observable<PermitTypeRef[]> {
    return of([new PermitTypeRef()]);
  }

  public removeAttachment(): Observable<boolean> {
    return of(true);
  }

  public saveAttachment(): Observable<Attachment> {
    return of(new Attachment());
  }

  public updateFacilityAssetReview(facilityAssetReview): Observable<FacilityReview> {
    return of(new facilityAssetReview());
  }

  public addFacilityAssetReview(facilityAssetReview): Observable<FacilityReview> {
    return of(new facilityAssetReview());
  }

  public deleteFacilityAssetReview(id: string) {
    return of(true);
  }

  public updateFacilityPermit(facilityPermit): Observable<FacilityPermit> {
    return of(new facilityPermit());
  }

  public addFacilityPermit(isForNewFacility, facilityPermit): Observable<FacilityPermit> {
    return of(new facilityPermit());
  }

  public deleteFacilityPermit(id: string) {
    return of(true);
  }

  public updateFacilityCondition(facilityCondition: FacilityCondition): Observable<FacilityCondition> {
    return of(new FacilityCondition());
  }

  public saveStatementOfConditions(): Observable<Facility> {
    return of(new Facility());
  }

  public updateFacilityAcquisition(facilityAcquisition: FacilityAcquisition): Observable<FacilityAcquisition> {
    return of(new FacilityAcquisition());
  }

  public updateFacilityFunding(facilityFunding: FacilityFunding): Observable<FacilityFunding> {
    return of(new FacilityFunding());
  }

  public updateFacilityMeasurement(facilityMeasurement): Observable<FacilityMeasurement> {
    return of(new facilityMeasurement());
  }

  public addFacilityMeasurement(isForNewFacility, facilityMeasurement): Observable<FacilityMeasurement> {
    return of(new facilityMeasurement());
  }

  public deleteFacilityMeasurement(id: string) {
    return of(true);
  }

  public updateFacilityOccupancy(facilityOccupancy): Observable<FacilityOccupancy> {
    return of(new facilityOccupancy());
  }

  public addFacilityOccupancy(isForNewFacility, facilityOccupancy): Observable<FacilityOccupancy> {
    return of(new facilityOccupancy());
  }

  public deleteFacilityOccupancy(id: string) {
    return of(true);
  }

  public getOrganizationCodes(): Observable<OrganizationCodeRef[]> {
    return of([new OrganizationCodeRef()]);
  }

  public getMainAccountCodes(): Observable<MainAccountCodeRef[]> {
    return of([new MainAccountCodeRef()]);
  }

  public getCategoryCodes(): Observable<CategoryCode[]> {
    return of([new CategoryCode()]);
  }

  public getMeasurementUnits(): Observable<MeasurementUnit[]> {
    return of([new MeasurementUnit()]);
  }

  public getReimbursableAgreementSupportRefs(): Observable<ReimbursableAgreementSupportRef[]> {
    return of([new ReimbursableAgreementSupportRef()]);
  }

  public updateFacilityAllocation(facilityAllocation): Observable<FacilityAllocation> {
    return of(new FacilityAllocation());
  }

  public addFacilityAllocation(isForNewFacility, facilityAllocation): Observable<FacilityAllocation> {
    return of(new FacilityAllocation());
  }

  public deleteFacilityAllocation(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityConfiguration(facilityConfiguration): Observable<FacilityConfiguration> {
    return of(new FacilityConfiguration());
  }

  public addFacilityConfiguration(isForNewFacility, facilityConfiguration): Observable<FacilityConfiguration> {
    return of(new FacilityConfiguration());
  }

  public deleteFacilityConfiguration(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityFunction(facilityFunction): Observable<FacilityFunction> {
    return of(new FacilityFunction());
  }

  public addFacilityFunction(isForNewFacility, facilityFunction): Observable<FacilityFunction> {
    return of(new FacilityFunction());
  }

  public deleteFacilityFunction(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityHeader(facilityHeader: FacilityHeader): Observable<FacilityHeader> {
    return of(new FacilityHeader());
  }

  public updateFacilityAddress(facilityAddress: FacilityAddress): Observable<FacilityAddress> {
    return of(new FacilityAddress());
  }

  public setFacilityActive(id): Observable<Facility> {
    return of(new Facility());
  }

  public setFacilityInactive(id): Observable<Facility> {
    return of(new Facility());
  }

  public isFacilityRpuidUnique(rpuid: string): Observable<string> {
    return of('');
  }

  public getMaxFacilityAttachmentSize(id): Observable<number> {
    return of(100);
  }

}
