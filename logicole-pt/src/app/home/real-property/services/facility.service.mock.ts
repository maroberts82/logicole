import {AssetReviewType} from '../models/asset-review-type.model';
import {Observable, of, Subject} from 'rxjs';
import {Facility} from '../models/facility.model';
import {FacilityMeasurement} from '../models/facility-measurement.model';
import {FacilityOccupancy} from '../models/facility-occupancy.model';
import {FacilityReview} from '../models/facility-review.model';
import {FacilityPermit} from '../models/facility-permit.model';
import {Site} from '../models/site.model';
import {FacilityAllocationPt} from '../models/facility-allocation-pt.model';
import {FacilityFunctionPt} from '../models/facility-function-pt.model';
import {FacilityConfigurationPt} from '../models/facility-configuration-pt.model';
import {RpimAllocation} from '../models/rpim-allocation.model';
import {RpimAssetReview} from '../models/rpim-asset-review.model';
import {RpimConfiguration} from '../models/rpim-configuration.model';
import {FacilitySummary} from '../models/facility-summary.model';
import {FacilityAllocation} from '../models/facility-allocation.model';
import {CategoryCode} from '../models/category-code.model';
import {MeasurementUnit} from '../models/measurement-unit.model';
import {FacilityConfiguration} from '../models/facility-configuration.model';
import {FacilityFunction} from '../models/facility-function.model';
import {MainAccountCodeRef} from '../models/main-account-code-ref.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {MeasurementTypeRef} from '../models/measurement-type-ref.model';
import {RouteInfo} from '@lc-constants/*';
import {FacilityGrant} from '../models/facility-grant.model';
import {FacilityCondition} from '../models/facility-condition.model';

export class FacilityServiceMock {

  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';
  public facilitySummariesStatus: string = this.ACTIVE;
  public currentFacilitySummaries: FacilitySummary[] = [];

  public selectedFacility: Facility = new Facility();

  public categoryCodes: CategoryCode[] = [];
  public mainAccountCodeRefs: MainAccountCodeRef[] = [];
  public measurementTypes: MeasurementTypeRef[] = [];
  public measurementUnits: MeasurementUnit[] = [];
  public organizationCodeRefs: OrganizationCodeRef[] = [];
  public loadingCategoryCodes: boolean = false;
  public loadingMainAccountCodes: boolean = false;
  public loadingMeasurementTypes: boolean;
  public loadingMeasurementUnits: boolean = false;
  public loadingOrganizationCodes: boolean = false;

  public fullCategoryCode = new CategoryCode();
  public primaryMeasurementTypeRef: MeasurementTypeRef;
  public secondaryMeasurementTypeRef: MeasurementTypeRef;
  public primaryMeasurementExists: boolean = false;

  public currentFacilityMeasurements: FacilityMeasurement[] = [];
  public currentFacilityOccupancies: FacilityOccupancy[] = [];
  public currentFacilityAssetReviews: FacilityReview[] = [];
  public currentFacilityPermits: FacilityPermit[] = [];
  public currentFacilityCondition: FacilityCondition = new FacilityCondition();
  public currentPtFacilityAllocations: FacilityAllocationPt[] = [];
  public currentPtFacilityConfigurations: FacilityConfigurationPt[] = [];
  public currentPtFacilityFunctions: FacilityFunctionPt[] = [];
  public selectedSiteOnFacilityManagementView: Site = new Site();
  public rpimAllocations: RpimAllocation[] = [];
  public rpimConfigurations: RpimConfiguration[] = [];
  public currentRpimAssetReviews: RpimAssetReview[] = [];

  // these are used to communicate between the core classification component and the
  // core measurement component (siblings) when the user changes the category code
  // and cancels out of an edit in the midst of making a category code change
  private _editMeasurementsAfterCategoryCodeChange = new Subject();
  public editMeasurementsAfterCategoryCodeChange$ = this._editMeasurementsAfterCategoryCodeChange.asObservable();
  private _cancelMeasurementEditAfterCategoryCodeChange = new Subject();
  public cancelMeasurementEditAfterCategoryCodeChange$ = this._cancelMeasurementEditAfterCategoryCodeChange.asObservable();
  private _validateMeasurementsAfterCategoryCodeChange = new Subject();
  public validateMeasurementsAfterCategoryCodeChange$ = this._validateMeasurementsAfterCategoryCodeChange.asObservable();
  public measurementsValidatedAfterCategoryCodeChange: boolean = false;
  private _saveMeasurementsAfterCategoryCodeChange = new Subject();
  public saveMeasurementsAfterCategoryCodeChange$ = this._saveMeasurementsAfterCategoryCodeChange.asObservable();

  constructor() {
  }

  public loadCategoryCodes() {
  }

  public loadMainAccountCodes() {
  }

  public loadMeasurementTypes() {
  }

  public loadMeasurementUnits() {
  }

  public loadOrganizationCodes() {
  }

  public setSelectedFacility(facility) {
  }

  public determineRetrievedCategoryCode(categoryCodeId: string) {
  }

  public determineRetrievedRpaDesignCategoryCode(categoryCodeId: string) {
  }

  public selectActiveFacility(facility: Facility, backRouteInfo: RouteInfo): void {
  }

  public setFacilityCoreTabActive() {
  }

  public setFacilityRoomRecordsTabActive() {
  }

  public loadFacilityDmisIds() {
  }

  public loadFacilitySummaries(selectedStatus: string) {
  }

  public createFacility(): Observable<Facility> {
    return of(new Facility());
  }

  public getMaxUploadSize() {
    return of(1);
  }

  public getAssetReviewRefs() {
    return of('file contents');
  }

  public getActiveFacilities(): Observable<FacilitySummary[]> {
    return of([new FacilitySummary()]);
  }

  public getFileInfo(fileId: string) {
    return of([new AssetReviewType()]);
  }

  public getCategoryCodes(): Observable<CategoryCode[]> {
    return of([new CategoryCode()]);
  }

  public getMeasurementUnits(): Observable<MeasurementUnit[]> {
    return of([new MeasurementUnit()]);
  }

  public getFacilityAllocationByFacilityId(id): Observable<FacilityAllocation[]> {
    return of([new FacilityAllocation()]);
  }

  public addFacilityAllocation(isForNewFacility, facilityAllocation): Observable<FacilityAllocation> {
    return of(new FacilityAllocation());
  }

  public deleteFacilityAllocation(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityAllocation(facilityAllocation): Observable<FacilityAllocation> {
    return of(new FacilityAllocation());
  }

  public getFacilityConfigurationByFacilityId(id): Observable<FacilityConfiguration[]> {
    return of([new FacilityConfiguration()]);
  }

  public addFacilityConfiguration(isForNewFacility, facilityConfiguration): Observable<FacilityConfiguration> {
    return of(new FacilityConfiguration());
  }

  public deleteFacilityConfiguration(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityConfiguration(facilityConfiguration): Observable<FacilityConfiguration> {
    return of(new FacilityConfiguration());
  }

  public getFacilityFunctionByFacilityId(id): Observable<FacilityFunction[]> {
    return of([new FacilityFunction()]);
  }

  public addFacilityFunction(facilityFunction): Observable<FacilityFunction> {
    return of(new FacilityFunction());
  }

  public deleteFacilityFunction(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityFunction(facilityFunction): Observable<FacilityFunction> {
    return of(new FacilityFunction());
  }

  public addFacilityMeasurement(isForNewFacility, facilityMeasurement): Observable<FacilityMeasurement> {
    return of(new FacilityMeasurement());
  }

  public deleteFacilityMeasurement(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityMeasurement(facilityMeasurement): Observable<FacilityMeasurement> {
    return of(new FacilityMeasurement());
  }

  public addFacilityOccupancy(isForNewFacility, facilityOccupancy): Observable<FacilityOccupancy> {
    return of(new FacilityOccupancy());
  }

  public deleteFacilityOccupancy(): Observable<boolean> {
    return of(true);
  }

  public updateFacilityOccupancy(facilityOccupancy): Observable<FacilityOccupancy> {
    return of(new FacilityOccupancy());
  }

  public getMaxFacilityAttachmentSize() {
    return of(1);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of([]);
  }

  public getFacilityGrantsByFacilityId(): Observable<FacilityGrant[]> {
    return of([]);
  }

  public getFacilityConditionByFacilityId(): Observable<FacilityCondition> {
    return of(new FacilityCondition());
  }
}
