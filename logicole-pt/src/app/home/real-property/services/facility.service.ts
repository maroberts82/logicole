import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {Facility} from '../models/facility.model';
import {Site} from '../models/site.model';
import {FacilityMeasurement} from '../models/facility-measurement.model';
import {FacilityOccupancy} from '../models/facility-occupancy.model';
import {FacilityReview} from '../models/facility-review.model';
import {FacilityPermit} from '../models/facility-permit.model';
import {FacilityConfiguration} from '../models/facility-configuration.model';
import {FacilityFunction} from '../models/facility-function.model';
import {FacilityApiService} from './facility-api.service';
import {BehaviorSubject, Observable, Subject} from 'rxjs';
import {Attachment, Note} from '@lc-app-models';
import {AssetReviewType} from '../models/asset-review-type.model';
import {PermitTypeRef} from '../models/permit-type-ref.model';
import {RouteConstants} from '@lc-constants/*';
import {FacilityAcquisition} from '../models/facility-acquisition.model';
import {FacilityFunding} from '../models/facility-funding.model';
import {RpimAsset} from '../models/rpim-asset.model';
import {RpimFacility} from '../models/rpim-facility.model';
import {AuthoritativeDataService} from './authoritative-data.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {FacilityAddress} from '../models/facility-address.model';
import {FacilityClassification} from '../models/facility-classification.model';
import {FacilityStructural} from '../models/facility-structural.model';
import {FacilityAdditional} from '../models/facility-additional.model';
import {FacilityAllocationPt} from '../models/facility-allocation-pt.model';
import {FacilityConfigurationPt} from '../models/facility-configuration-pt.model';
import {FacilityAllocation} from '../models/facility-allocation.model';
import {CategoryCode} from '../models/category-code.model';
import {FacilityHeader} from '../models/facility-header.model';
import {FacilityFunctionPt} from '../models/facility-function-pt.model';
import {FacilitySummary} from '../models/facility-summary.model';
import {RpimAllocation} from '../models/rpim-allocation.model';
import {RpimAssetReview} from '../models/rpim-asset-review.model';
import {RpimAcquisition} from '../models/rpim-acquisition.model';
import {RpimConfiguration} from '../models/rpim-configuration.model';
import {FacilityGeoLocation} from '../models/facility-geo-location.model';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';
import {UtilService} from '../../../services/util.service';
import {MeasurementUnit} from '../models/measurement-unit.model';
import {RealPropertyLookupService} from './real-property-lookup.service';
import {MainAccountCodeRef} from '../models/main-account-code-ref.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {MeasurementTypeRef} from '../models/measurement-type-ref.model';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {finalize, takeUntil} from 'rxjs/operators';
import {DmisId} from '../models/dmis-id.model';
import {DmisIdRef} from '../models/dmis-id-ref.model';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {FacilityGrant} from '../models/facility-grant.model';
import {RpimGrant} from '../models/rpim-grant.model';
import {InstallationSiteApiService} from './installation-site-api.service';
import {FacilityCondition} from '../models/facility-condition.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {FacilityChildrenStatus} from '../models/facility-children-status.model';
import {FacilityBusinessContact} from '../models/facility-business-contact.model';
import {FacilityBusinessContactDetail} from '../models/facility-business-contact-detail.model';
import {SearchLength} from '../constants/search-length.constants';
import {ServiceAgency} from '../space/models/service-agency.model';
import { FacCode } from '../models/fac-code.model';
import {FacilityAttributeRef} from '../models/facility-attribute-ref.model';

@Injectable({
  providedIn: 'root'
})
export class FacilityService {

  public areFacilitiesLoading: boolean = false;
  public facilitiesWrapperComponent: LcDataWrapperComponent;
  public facilitiesSyncWrapperComponent: LcDataWrapperComponent;
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';
  public facilitySummariesStatus: string = this.ACTIVE;

  public dashboardReportSelection: string;

  public currentFacilitySummaries: FacilitySummary[] = [];
  public allFacilitySummaries: FacilitySummary[] = [];
  public selectedFacilitySummaries: FacilitySummary[] = [];
  public currentFacilityPosition: number = 0;

  public selectedFacility: Facility = new Facility();

  public serviceAgencies: ServiceAgency[] = [
    {'code': 'AF', 'name': 'Air Force'},
    {'code': 'DA', 'name': 'Army'},
    {'code': 'DN', 'name': 'Navy'},
    {'code': 'WH', 'name': 'Washington Headquarters Services'}
  ];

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
  public dmisIdRefs: DmisIdRef[] = [];

  public loadingFacilityDmisIds: boolean = false;

  public fullCategoryCode = new CategoryCode();
  public primaryMeasurementTypeRef: MeasurementTypeRef;
  public secondaryMeasurementTypeRef: MeasurementTypeRef;
  public primaryMeasurementExists: boolean = false;

  public defaultSelectedSiteOnFacilityManagementView: Site = null;
  public selectedSiteOnFacilityManagementView: Site = null;

  // facilityMeasurementEdit is in the service because it potentially
  // needs to be updated by changes to category code in the Configuration section
  public facilityMeasurementEdit: FacilityMeasurement[] = [];

  public currentFacilityMeasurements: FacilityMeasurement[] = [];
  public currentFacilityOccupancies: FacilityOccupancy[] = [];
  public currentFacilityAssetReviews: FacilityReview[] = [];
  public currentFacilityPermits: FacilityPermit[] = [];
  public currentFacilityCondition: FacilityCondition = new FacilityCondition();

  public currentPtFacilityAllocations: FacilityAllocationPt[] = [];
  public currentPtFacilityConfigurations: FacilityConfigurationPt[] = [];
  public currentPtFacilityFunctions: FacilityFunctionPt[] = [];

  public editingAnyFacilitySection: boolean = false;

  public navigatingToSpecificTab: boolean = false;
  public facilityActiveTab: string = 'facility';

  public rpimAcquisition: RpimAcquisition;
  public rpimAllocations: RpimAllocation[] = [];
  public rpimConfigurations: RpimConfiguration[] = [];
  public rpimAsset: RpimAsset;
  public rpimFacility: RpimFacility;
  public rpimGrant: RpimGrant;
  public currentRpimAssetReviews: RpimAssetReview[] = [];

  private RPIR_ERROR: string = '#ERR#';

  public refreshFacilityManagementDataRequired$ = new BehaviorSubject<boolean>(false);

  public showLeaseTab: boolean;

  public showRPFuncRelatedTab: boolean;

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
  public facCodes: FacCode[];

  constructor(private arraySortPipe: ArraySortPipePipe,
              public authoritativeDataService: AuthoritativeDataService,
              private datePipe: DmlesDatePipe,
              private facilityApiService: FacilityApiService,
              private installationSiteApiService: InstallationSiteApiService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              public realPropertyLookupService: RealPropertyLookupService,
              private stateNavigationService: StateNavigationService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService) {
    this.logger.debug(`starting FacilityService`);
    this.loadCategoryCodes();
    this.loadFacCodes();
    this.loadMainAccountCodes();
    this.loadMeasurementTypes();
    this.loadMeasurementUnits();
    this.loadOrganizationCodes();
    this.loadFacilityDmisIds();
  }

  public loadCategoryCodes(): void {
    // only load if not already loaded
    if (this.categoryCodes.length === 0) {
      this.loadingCategoryCodes = true;
      this.facilityApiService.getCategoryCodes().subscribe((codes) => {
        this.categoryCodes = this.utilService.sortByName(codes, 'code')
          .map(code => this.mapCategoryCodeDisplayText(code));
        this.loadingCategoryCodes = false;
      });
    }
  }

  public loadFacCodes(): void {
    this.facilityApiService.getFacCodes().subscribe((codes) => {
      this.facCodes = codes;
    });
  }

  public loadMainAccountCodes(): void {
    // only load if not already loaded
    if (this.mainAccountCodeRefs.length === 0) {
      this.loadingMainAccountCodes = true;
      this.realPropertyLookupService.getMainAccountCodeRefs().subscribe(refs => {
        this.mainAccountCodeRefs = this.utilService.sortByName(refs, 'code')
          .map(ref => this.mapMainAccountCodeDisplayText(ref));
        this.loadingMainAccountCodes = false;
      });
    }
  }

  public loadMeasurementTypes() {
    // only load if not already loaded
    if (this.measurementTypes.length === 0) {
      this.loadingMeasurementTypes = true;
      this.realPropertyLookupService.getMeasurementTypeRefs().subscribe(refs => {
        this.measurementTypes = this.utilService.sortByName(refs, 'name');
        this.loadingMeasurementTypes = false;
      });
    }
  }

   public loadFacilityDmisIds() {
     // only load if not already loaded
     if (this.dmisIdRefs.length === 0) {
       this.loadingFacilityDmisIds = true;
       this.realPropertyLookupService.getDmisIdRefs().subscribe(refs => {
         this.dmisIdRefs = refs;
         this.dmisIdRefs = this.arraySortPipe.transform(this.dmisIdRefs, 'dmisId');
         for (let i = 0; i < this.dmisIdRefs.length; i++)  {
           this.dmisIdRefs[i] = new DmisIdRef(this.dmisIdRefs[i]);
         }
         this.loadingFacilityDmisIds = false;
       });
     }
   }

  public loadMeasurementUnits() {
    // only load if not already loaded
    if (this.measurementUnits.length === 0) {
      this.loadingMeasurementUnits = true;
      this.realPropertyLookupService.getMeasurementUnits().subscribe(units => {
        this.measurementUnits = this.utilService.sortByName(units, 'code').map(unit => this.mapMeasurementUnitDisplayText(unit));
        this.loadingMeasurementUnits = false;
      });
    }
  }

  public loadOrganizationCodes(): void {
    // only load if not already loaded
    if (this.organizationCodeRefs.length === 0) {
      this.loadingOrganizationCodes = true;
      this.realPropertyLookupService.getOrganizationCodeRefs().subscribe(refs => {
        this.organizationCodeRefs = this.utilService.sortByName(refs, 'code')
          .map(ref => this.mapOrganizationCodeDisplayText(ref));
        this.loadingOrganizationCodes = false;
      });
    }
  }

  public compareObjectsById(o1: any, o2: any) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public isSearchValid(search?: string, ignoreWarning?: boolean): boolean {
    if (search && search.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      return true;
    } else {
      if (!ignoreWarning) {
        this.notificationService.warningMsg('Search criteria must be at least ' + SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM.toString() + ' characters');
      }
      return false;
    }
  }

  public loadFacilitySummaries(searchText: string) {
    if (!this.isSearchValid(searchText, true) ) {
      return;
    }
    // this.areFacilitiesLoading = true;
    this.currentFacilitySummaries = [];
    this.executeSearch(searchText);
  }

  private executeSearch(searchText: string) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    if (this.facilitySummariesStatus !== this.ALL) {
      searchInput.searchCriteria = this.buildSearchCriteria();
    }
    this.facilityApiService.getFacilitySummaries(searchInput)
      .pipe(
        finalize(() => {
          this.areFacilitiesLoading = false;
        })).subscribe(facilities => {
      this.currentFacilitySummaries = facilities;
      if (this.facilitiesWrapperComponent) {
        this.formatFacilitySummaries();
        this.facilitiesWrapperComponent.populateDataList(this.currentFacilitySummaries);
      }
    });
  }

  public formatFacilitySummaries(): void {
    this.currentFacilitySummaries.forEach(summary => {
      const serviceAgency = !this.utilService.isNullOrEmpty(summary.serviceAgencyCode) ?
        this.serviceAgencies.find(serviceAgency => serviceAgency.code === summary.serviceAgencyCode) : null;
      summary['serviceAgencyName'] = serviceAgency ? serviceAgency.name : '';

      if (!summary['unitOfMeasureValueFormatted']) {
        summary['unitOfMeasureValueFormatted'] =
          (!this.utilService.isNullOrEmpty(summary.primaryUnitOfMeasureValue) ?
            summary.primaryUnitOfMeasureValue : '') + ' ' + (!this.utilService.isNullOrEmpty(summary.primaryUnitOfMeasurEuomCode) ? summary.primaryUnitOfMeasurEuomCode : '');
      }
      if (!summary['primaryUnitOfMeasureValueFormatForSort']) {
        // account for null in sorting (sort null before zero)
        summary['primaryUnitOfMeasureValueFormatForSort'] = !this.utilService.isNullOrEmpty(summary.primaryUnitOfMeasureValue) ? summary.primaryUnitOfMeasureValue : -1;
      }

      if (!summary['yearBuiltFormatted'] && !this.utilService.isNullOrEmpty(summary.yearBuilt)) {
        summary['yearBuiltFormatted'] = this.datePipe.transform(summary.yearBuilt);
      }
      if (summary.isFacilityActive) {
        summary.isFacilityActiveFormatted = 'Active';
      } else {
        summary.isFacilityActiveFormatted = 'Inactive';
      }
    });
  }

  public createFacility(siteUid: string, facility: Facility): Observable<Facility> {
    return this.facilityApiService.createFacility(siteUid, facility);
  }

  public deleteFacilityNote(facilityId: string, noteId: string) {
    return this.facilityApiService.deleteFacilityNote(facilityId, noteId);
  }

  public getMaxUploadSize() {
    return this.facilityApiService.getMaxUploadSize();
  }

  public getAssetReviewRefs(): Observable<AssetReviewType[]> {
    return this.facilityApiService.getAssetReviewRefs();
  }

  public getPermitTypeRefs(): Observable<PermitTypeRef[]> {
    return this.facilityApiService.getPermitTypeRefs();
  }

  public getRpimAcquisition() {
    this.authoritativeDataService.getRpimAcquisition(this.selectedFacility.facilityRpuid).subscribe((result) => {
      this.rpimAcquisition = result;
    }, _ => {
      this.notificationService.warningMsg('No Authoritative Data exists for this Facility');
      console.log('No Authoritative Data exists for Facility: ' + this.selectedFacility.facilityRpuid);
    });
  }

  public getRpimAllocations() {
    this.authoritativeDataService.getRpimAllocations(this.selectedFacility.facilityRpuid).subscribe((result) => {
      this.rpimAllocations = result;
    }, _ => {
      this.notificationService.warningMsg('No Authoritative Data exists for this Facility');
      console.log('No Authoritative Data exists for Facility: ' + this.selectedFacility.facilityRpuid);
    });
  }

  public getRpimConfigurations() {
    this.authoritativeDataService.getRpimConfigurations(this.selectedFacility.facilityRpuid).subscribe((result) => {
      this.rpimConfigurations = result;
    }, _ => {
      this.notificationService.warningMsg('No Authoritative Data exists for this Facility');
      console.log('No Authoritative Data exists for Facility: ' + this.selectedFacility.facilityRpuid);
    });
  }

  public getRpimAssetReviews() {
    this.authoritativeDataService.getRpimAssetReview(this.selectedFacility.facilityRpuid).subscribe((result) => {
      this.currentRpimAssetReviews = [];
      this.currentRpimAssetReviews = result;
    }, _ => {
      this.notificationService.warningMsg('Error when retrieving Authoritative Asset Reviews for this Facility');
      console.log('Error when retrieving Authoritative Asset Reviews for this Facility: ' + this.selectedFacility.facilityRpuid);
    });
  }

  public getRpimAsset() {
    this.authoritativeDataService.getRpimAsset(this.selectedFacility.facilityRpuid).subscribe((result) => {
      this.rpimAsset = result;
    }, _ => {
      this.notificationService.warningMsg('No Authoritative Data exists for this Facility');
      console.log('No Authoritative Data exists for Facility: ' + this.selectedFacility.facilityRpuid);
    });
  }

  public getRpimFacility() {
    this.authoritativeDataService.getRpimFacility(this.selectedFacility.facilityRpuid).subscribe((result) => {
      this.rpimFacility = result;
    }, _ => {
      this.notificationService.warningMsg('No Authoritative Data exists for this Facility');
      console.log('No Authoritative Data exists for Facility: ' + this.selectedFacility.facilityRpuid);
    });
  }

  public getRpimGrant() {
    this.authoritativeDataService.getRpimGrant(this.selectedFacility.facilityRpuid).subscribe((result) => {
      this.rpimGrant = result;
    }, _ => {
      console.log('No Authoritative Data exists for Facility: ' + this.selectedFacility.facilityRpuid);
    });
  }

  public removeAttachment(fileId: string): Observable<boolean> {
    return this.facilityApiService.removeAttachment(this.selectedFacility.id, fileId);
  }

  public saveAttachment(attachment: Attachment): Observable<Attachment> {
    return this.facilityApiService.saveAttachment(this.selectedFacility.id, attachment);
  }

  public saveFacilityNote(facilityId: string, noteToSave: Note) {
    return this.facilityApiService.saveFacilityNote(facilityId, noteToSave);
  }

  public saveStatementOfConditions(facility: Facility) {
    return this.facilityApiService.saveStatementOfConditions(facility).toPromise().then((result) => {
      this.selectedFacility = result;
      this.determineRetrievedCategoryCode(this.selectedFacility.categoryCodeId);
      return this.selectedFacility;
    });
  }

  public saveAuditRecord(facility: Facility) {
    return this.facilityApiService.saveAuditRecord(facility).toPromise().then((result) => {
      this.selectedFacility = result;
      this.determineRetrievedCategoryCode(this.selectedFacility.categoryCodeId);
      this.determineRetrievedRpaDesignCategoryCode(this.selectedFacility.rpaDesignCategoryId);
      return this.selectedFacility;
    });
  }

  public setFacilityActiveTab(tab: string) {
    this.facilityActiveTab = tab;
  }

  public setSelectedFacility(facility: Facility) {
    this.selectedFacility = new Facility(facility);
    if (this.selectedFacility.siteRef) {
      this.getRpimAsset();
      this.getRpimFacility();
      this.getRpimAcquisition();
      this.getRpimAllocations();
      this.getRpimAssetReviews();
      this.getRpimConfigurations();
      this.getRpimGrant();
    }
  }

  public setCurrentFacilityMeasurements(facilityMeasurements: FacilityMeasurement[]) {
    this.currentFacilityMeasurements = [];
    for (let i = 0; i < facilityMeasurements.length; i++) {
      this.currentFacilityMeasurements[i] = new FacilityMeasurement(facilityMeasurements[i]);
    }
    // sort alphabetically by measurementTypeRef.name
    this.currentFacilityMeasurements = this.arraySortPipe.transform(this.currentFacilityMeasurements, 'measurementTypeRef.name');

    // move Primary Area array elements to top
    for (let i = 0; i < this.currentFacilityMeasurements.length; i++) {
      if (this.currentFacilityMeasurements[i].measurementTypeRef.name.toLowerCase().includes('primary')) {
        const item = this.currentFacilityMeasurements[i];
        this.currentFacilityMeasurements.splice(i, 1);
        this.currentFacilityMeasurements.unshift(item);
      }
    }
  }

  public setCurrentFacilityOccupancies(facilityOccupancies: FacilityOccupancy[]) {
    this.currentFacilityOccupancies = [];
    for (let i = 0; i < facilityOccupancies.length; i++) {
      this.currentFacilityOccupancies[i] = new FacilityOccupancy(facilityOccupancies[i]);
    }
  }

  public setCurrentFacilityAssetReviews(currentFacilityAssetReviews: FacilityReview[]) {
    this.currentFacilityAssetReviews = [];
    for (let i = 0; i < currentFacilityAssetReviews.length; i++) {
      this.currentFacilityAssetReviews[i] = new FacilityReview(currentFacilityAssetReviews[i]);
    }
  }

  public setCurrentFacilityPermits(currentFacilityPermits: FacilityPermit[]) {
    this.currentFacilityPermits = [];
    for (let i = 0; i < currentFacilityPermits.length; i++) {
      this.currentFacilityPermits[i] = new FacilityPermit(currentFacilityPermits[i]);
    }
  }

  public setCurrentFacilityCondition(currentFacilityCondition: FacilityCondition) {
    if (this.utilService.isNullOrEmpty(currentFacilityCondition)) {
      this.currentFacilityCondition = new FacilityCondition();
    } else {
      this.currentFacilityCondition = new FacilityCondition(currentFacilityCondition);
    }
  }

  public getFacilityChildrenStatusCounts(id: string, isActive: boolean): Observable<FacilityChildrenStatus[]> {
    return this.facilityApiService.getFacilityChildrenStatusCounts(id, isActive);
  }

  public getFacilityGrantsByFacilityId(facilityId: string) {
    return this.facilityApiService.getFacilityGrantsByFacilityId(facilityId);
  }

  public getCurrentFacilityGrantById(grantId: string) {
    return this.facilityApiService.getCurrentFacilityGrantById(grantId);
  }

  public selectActiveFacility(facility: Facility): void {
    this.facilityApiService.getFacilityMeasurementByFacilityId(facility.id).subscribe(result => {
      this.setCurrentFacilityMeasurements(result);
    });

    this.facilityApiService.getFacilityOccupancyByFacilityId(facility.id).subscribe(result => {
      this.setCurrentFacilityOccupancies(result);
    });

    this.facilityApiService.getFacilityReviewByFacilityId(facility.id).subscribe(result => {
      this.setCurrentFacilityAssetReviews(result);
    });

    this.facilityApiService.getFacilityPermitByFacilityId(facility.id).subscribe(result => {
      this.setCurrentFacilityPermits(result);
    });

    this.facilityApiService.getFacilityConditionByFacilityId(facility.id).subscribe(result => {
      this.setCurrentFacilityCondition(result);
    });

    this.refreshCurrentPtFacilityAllocations(facility.id);
    this.refreshCurrentPtFacilityConfigurations(facility.id);
    this.refreshCurrentPtFacilityFunctions(facility.id);
  }

  public refreshCurrentPtFacilityAllocations(facilityId: string) {
    this.facilityApiService.getFacilityAllocationByFacilityId(facilityId).subscribe(result => {
      this.currentPtFacilityAllocations = [];
      for (let i = 0; i < result.length; i++) {
        this.currentPtFacilityAllocations.push(new FacilityAllocationPt());
        this.currentPtFacilityAllocations[i].facilityAllocation = new FacilityAllocation(result[i]);
      }
      this.sortCurrentPtFacilityAllocations();

      const categoryCodeIds: string[] = result
        .filter(allocation => !this.utilService.isNullOrEmpty(allocation.categoryCodeId))
        .map(allocation => allocation.categoryCodeId);

      let categoryCodes: CategoryCode[] = [];

      if (categoryCodeIds.length > 0) {
        this.realPropertyLookupService.getCategoryCodesByIds(categoryCodeIds).subscribe(results => {
          categoryCodes = results.map(categoryCode => new CategoryCode(categoryCode));

          for (let i = 0; i < result.length; i++) {
            this.enhanceCurrentPtFacilityAllocations(this.currentPtFacilityAllocations[i], categoryCodes);
          }
        });
      }
    });
  }

  public enhanceCurrentPtFacilityAllocations(currentPtFacilityAllocation: FacilityAllocationPt, categoryCodes: CategoryCode[]) {
    const categoryCode = categoryCodes.find(categoryCode => categoryCode.id === currentPtFacilityAllocation.facilityAllocation.categoryCodeId);
    if (categoryCode) {
      currentPtFacilityAllocation.categoryCode = new CategoryCode(categoryCode);
      currentPtFacilityAllocation.categoryCode.serviceAgencyName =
        this.lookupServiceAgencyName(currentPtFacilityAllocation.categoryCode);
      currentPtFacilityAllocation.categoryCode.associatedMeasurementUnits =
        this.determineAssociatedMeasurementUnits(currentPtFacilityAllocation.categoryCode);

      if (currentPtFacilityAllocation.facilityAllocation.sharedUseType === 'P') {
        currentPtFacilityAllocation.sharedUseTypeName = 'Primary';
      } else if (currentPtFacilityAllocation.facilityAllocation.sharedUseType === 'S') {
        currentPtFacilityAllocation.sharedUseTypeName = 'Secondary';
      }

    }

    if (currentPtFacilityAllocation.facilityAllocation.dmisIdRef && currentPtFacilityAllocation.facilityAllocation.dmisIdRef.id) {
      this.realPropertyLookupService.getDmisById(currentPtFacilityAllocation.facilityAllocation.dmisIdRef.id).subscribe(dmisId => {
        currentPtFacilityAllocation.dmisIdMetadata = new DmisId(dmisId);
      });
    }
    this.currentPtFacilityAllocations.forEach((el, index) => {
      this.initAssetCategory(el.categoryCode, el);
    });
  }

  public sortCurrentPtFacilityAllocations() {
    // sort alphabetically by facilityAllocation.sharedUseType - Primary will sort to top
    this.currentPtFacilityAllocations = this.arraySortPipe.transform(this.currentPtFacilityAllocations, 'facilityAllocation.sharedUseType');
  }


  public refreshCurrentPtFacilityConfigurations(facilityId: string) {
    this.currentPtFacilityConfigurations = [];
    this.facilityApiService.getFacilityConfigurationByFacilityId(facilityId).subscribe(result => {

      const categoryCodeIds: string[] = result
        .filter(config => !this.utilService.isNullOrEmpty(config.designCategoryCodeId))
        .map(config => config.designCategoryCodeId);

      let categoryCodes: CategoryCode[] = [];

      if (categoryCodeIds.length > 0) {
        this.realPropertyLookupService.getCategoryCodesByIds(categoryCodeIds).subscribe(results => {
          categoryCodes = results.map(categoryCode => new CategoryCode(categoryCode));

          for (let i = 0; i < result.length; i++) {
            this.currentPtFacilityConfigurations.push(new FacilityConfigurationPt());
            this.currentPtFacilityConfigurations[i].facilityConfiguration = new FacilityConfiguration(result[i]);

            const categoryCode = categoryCodes.find(categoryCode => categoryCode.id === this.currentPtFacilityConfigurations[i].facilityConfiguration.designCategoryCodeId);
            if (categoryCode) {
              this.currentPtFacilityConfigurations[i].categoryCode = new CategoryCode(categoryCode);
              this.currentPtFacilityConfigurations[i].categoryCode.serviceAgencyName =
                this.lookupServiceAgencyName(this.currentPtFacilityConfigurations[i].categoryCode);
              this.currentPtFacilityConfigurations[i].categoryCode.associatedMeasurementUnits =
                this.determineAssociatedMeasurementUnits(this.currentPtFacilityConfigurations[i].categoryCode);
            }

            let ref = null;
            const facCodeCode = categoryCode.facCodeRef.code;
            if (facCodeCode) {
              ref = this.facCodes.find((el) => {
                return facCodeCode === el.code;
              });
            }
            this.currentPtFacilityConfigurations[i].facilityCategoryName = ref?.facilityCategoryRef?.name;
           }
        });
      }
    });
  }

  public refreshCurrentPtFacilityFunctions(facilityId: string) {
    this.currentPtFacilityFunctions = [];
    this.facilityApiService.getFacilityFunctionByFacilityId(facilityId).subscribe(result => {

      const categoryCodeIds: string[] = result.
      filter(facilityFunction => !this.utilService.isNullOrEmpty(facilityFunction.categoryCodeId))
        .map(facilityFunction => facilityFunction.categoryCodeId);

      let categoryCodes: CategoryCode[] = [];

      if (categoryCodeIds.length > 0) {
        this.realPropertyLookupService.getCategoryCodesByIds(categoryCodeIds).subscribe(results => {
          categoryCodes = results.map(categoryCode => new CategoryCode(categoryCode));

          for (let i = 0; i < result.length; i++) {
            this.currentPtFacilityFunctions.push(new FacilityFunctionPt());
            this.currentPtFacilityFunctions[i].facilityFunction = new FacilityFunction(result[i]);
            const categoryCode = categoryCodes.find(categoryCode => categoryCode.id === this.currentPtFacilityFunctions[i].facilityFunction.categoryCodeId);
            if (categoryCode) {
              this.currentPtFacilityFunctions[i].categoryCode = new CategoryCode(categoryCode);
              this.currentPtFacilityFunctions[i].categoryCode.serviceAgencyName =
                this.lookupServiceAgencyName(this.currentPtFacilityFunctions[i].categoryCode);
              this.currentPtFacilityFunctions[i].categoryCode.associatedMeasurementUnits =
                this.determineAssociatedMeasurementUnits(this.currentPtFacilityFunctions[i].categoryCode);
            }
            let ref = null;
            const facCodeCode = categoryCode.facCodeRef.code;
            if (facCodeCode) {
              ref = this.facCodes.find((el) => {
                return facCodeCode === el.code;
              });
            }
            this.currentPtFacilityFunctions[i].facilityCategoryName = ref?.facilityCategoryRef?.name;
           }

        });
      }
    });
  }

  public determineRetrievedCategoryCode(categoryCodeId: string) {
    if (this.utilService.isNullOrEmpty(categoryCodeId)) {
      this.selectedFacility.retrievedCategoryCode = new CategoryCode();
    } else {
      this.realPropertyLookupService.getCategoryCodeById(categoryCodeId).subscribe(result => {
        this.selectedFacility.retrievedCategoryCode = result;
        this.selectedFacility.retrievedCategoryCode.serviceAgencyName =
          this.lookupServiceAgencyName(this.selectedFacility.retrievedCategoryCode);
        this.selectedFacility.retrievedCategoryCode.associatedMeasurementUnits =
          this.determineAssociatedMeasurementUnits(this.selectedFacility.retrievedCategoryCode);
      });
    }
  }

  public determineRetrievedRpaDesignCategoryCode(categoryCodeId: string) {
    if (this.utilService.isNullOrEmpty(categoryCodeId)) {
      this.selectedFacility.retrievedRpaDesignCategoryCode = new CategoryCode();
    } else {
      this.realPropertyLookupService.getCategoryCodeById(categoryCodeId).subscribe(result => {
        this.selectedFacility.retrievedRpaDesignCategoryCode = result;
        this.selectedFacility.retrievedRpaDesignCategoryCode.serviceAgencyName =
          this.lookupServiceAgencyName(this.selectedFacility.retrievedRpaDesignCategoryCode);
      });
    }
  }

  public getFacilityMeasurement(facilityId: string) {
    return this.facilityApiService.getFacilityMeasurementByFacilityId(facilityId);
  }

  public getFacilityOccupancy(facilityId: string) {
    return this.facilityApiService.getFacilityOccupancyByFacilityId(facilityId);
  }

  public updateFacilityMeasurement(facilityMeasurement): Observable<FacilityMeasurement> {
    return this.facilityApiService.updateFacilityMeasurement(facilityMeasurement);
  }

  public addFacilityMeasurement(isForNewFacility, facilityMeasurement): Observable<FacilityMeasurement> {
    return this.facilityApiService.addFacilityMeasurement(isForNewFacility, facilityMeasurement);
  }

  public deleteFacilityMeasurement(id: string) {
    return this.facilityApiService.deleteFacilityMeasurement(id);
  }

  public updateFacilityOccupancy(facilityOccupancy): Observable<FacilityOccupancy> {
    return this.facilityApiService.updateFacilityOccupancy(facilityOccupancy);
  }

  public addFacilityOccupancy(isForNewFacility, facilityOccupancy): Observable<FacilityOccupancy> {
    return this.facilityApiService.addFacilityOccupancy(isForNewFacility, facilityOccupancy);
  }

  public deleteFacilityOccupancy(id: string) {
    return this.facilityApiService.deleteFacilityOccupancy(id);
  }

  public getFacilityAssetReview(facilityId: string) {
    return this.facilityApiService.getFacilityReviewByFacilityId(facilityId);
  }

  public updateFacilityAssetReviews(facilityReviews: FacilityReview[]): Observable<boolean> {
    return this.facilityApiService.updateFacilityAssetReviews(facilityReviews);
  }

  public getFacilityPermit(facilityId: string) {
    return this.facilityApiService.getFacilityPermitByFacilityId(facilityId);
  }

  public updateFacilityPermit(facilityPermit): Observable<FacilityPermit> {
    return this.facilityApiService.updateFacilityPermit(facilityPermit);
  }

  public addGrant(facilityGrant): Observable<FacilityGrant> {
    return this.facilityApiService.addGrant(facilityGrant);
  }

  public deleteFacilityGrant(grantId): Observable<FacilityGrant[]> {
    return this.facilityApiService.deleteFacilityGrant(grantId);
  }

  public updateFacilityGrant(facilityGrant): Observable<FacilityGrant> {
    return this.facilityApiService.updateFacilityGrant(facilityGrant);
  }

  public updateFacilityGrantAmendments(facilityGrant): Observable<FacilityGrant> {
    return this.facilityApiService.updateFacilityGrantAmendments(facilityGrant);
  }

  public addFacilityPermit(facilityPermit): Observable<FacilityPermit> {
    // facility permits are never added during the process of creating a new facility
    const isForNewFacility: boolean = false;
    return this.facilityApiService.addFacilityPermit(isForNewFacility, facilityPermit);
  }

  public deleteFacilityPermit(id: string) {
    return this.facilityApiService.deleteFacilityPermit(id);
  }

  public updateFacilityAttributes(facilityId: string, facilityAttributes: FacilityAttributeRef[]): Observable<Facility> {
    return this.facilityApiService.updateFacilityAttributes(facilityId, facilityAttributes);
  }

  public lookupServiceAgencyName(categoryCode: CategoryCode): string {
    let returnValue: string = ';';
    if (!this.utilService.isNullOrEmpty(categoryCode.serviceAgencyCode)) {
      const serviceAgency = this.serviceAgencies.find(serviceAgency => serviceAgency.code === categoryCode.serviceAgencyCode);
      returnValue = serviceAgency.name;
    }
    return returnValue;
  }

  public determineAssociatedMeasurementUnits(categoryCode: CategoryCode): MeasurementUnit[] {
    const associatedMeasurementUnits: MeasurementUnit[] = [];
    if (!this.utilService.isNullOrEmpty(categoryCode.primaryUomCode)) {
      const measurementUnit = this.measurementUnits.find(measurementUnit => measurementUnit.code === categoryCode.primaryUomCode);
      associatedMeasurementUnits.push(measurementUnit);
    }
    if (!this.utilService.isNullOrEmpty(categoryCode.uom1Code) && categoryCode.uom1Code !== categoryCode.primaryUomCode) {
      const measurementUnit = this.measurementUnits.find(measurementUnit => measurementUnit.code === categoryCode.uom1Code);
      associatedMeasurementUnits.push(measurementUnit);
    }
    if (!this.utilService.isNullOrEmpty(categoryCode.uom2Code) && categoryCode.uom2Code !== categoryCode.primaryUomCode) {
      const measurementUnit = this.measurementUnits.find(measurementUnit => measurementUnit.code === categoryCode.uom2Code);
      associatedMeasurementUnits.push(measurementUnit);
    }
    if (!this.utilService.isNullOrEmpty(categoryCode.uom3Code) && categoryCode.uom3Code !== categoryCode.primaryUomCode) {
      const measurementUnit = this.measurementUnits.find(measurementUnit => measurementUnit.code === categoryCode.uom3Code);
      associatedMeasurementUnits.push(measurementUnit);
    }
    return associatedMeasurementUnits.map(uom => this.mapMeasurementUnitDisplayText(uom));
  }

  public determineFullCategoryCode(categoryCode: CategoryCode): CategoryCode {
    let fullCategoryCode: CategoryCode;
    if (this.utilService.isNullOrEmpty(categoryCode.id)) {
      fullCategoryCode = new CategoryCode();
    } else {
      fullCategoryCode = new CategoryCode(categoryCode);
      fullCategoryCode.serviceAgencyName =
        this.lookupServiceAgencyName(fullCategoryCode);
      fullCategoryCode.associatedMeasurementUnits =
        this.determineAssociatedMeasurementUnits(fullCategoryCode);
    }
    return fullCategoryCode;
  }

  public determineIndexOfMeasurement(type: string): number[] {
    const indexOfMeasurement: number[] = [];
    for (let i = 0; i < this.facilityMeasurementEdit.length; i++) {
      if (!this.facilityMeasurementEdit[i].isMarkedForDelete) {
        if (!this.utilService.isNullOrEmpty(this.facilityMeasurementEdit[i].measurementTypeRef.name) && this.facilityMeasurementEdit[i].measurementTypeRef.name.toLowerCase().includes(type)) {
          indexOfMeasurement.push(i);
        }
      }
    }
    return indexOfMeasurement;
  }

  private setPrimaryMeasurementTypeRef(): void {
    // only need to do this once
    if (this.utilService.isNullOrEmpty(this.primaryMeasurementTypeRef)) {
      for (let i = 0; i < this.measurementTypes.length; i++) {
        if (this.measurementTypes[i].name.toLowerCase().includes('primary')) {
          this.primaryMeasurementTypeRef = this.measurementTypes[i];
          break;
        }
      }
    }
  }

  private setSecondaryMeasurementTypeRef(): void {
    // only need to do this once
    if (this.utilService.isNullOrEmpty(this.secondaryMeasurementTypeRef)) {
      for (let i = 0; i < this.measurementTypes.length; i++) {
        if (this.measurementTypes[i].name.toLowerCase().includes('secondary')) {
          this.secondaryMeasurementTypeRef = this.measurementTypes[i];
          break;
        }
      }
    }
  }

  private setOrCreatePrimaryFacilityMeasurementEdit(primaryIndexArray: number[]): void {
    this.setPrimaryMeasurementTypeRef();

    if (primaryIndexArray.length > 0) {
      for (let i = 0; i < primaryIndexArray.length; i++) {
        // update the primary measurement
        this.facilityMeasurementEdit[primaryIndexArray[i]].value = 0;
        if (this.fullCategoryCode.associatedMeasurementUnits.length > 0
          && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[0])
          && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[0].code)) {
          this.facilityMeasurementEdit[primaryIndexArray[i]].uomCode = this.fullCategoryCode.associatedMeasurementUnits[0].code;
        } else {
          this.facilityMeasurementEdit[primaryIndexArray[i]].uomCode = '';
        }
      }
    } else {
      this.facilityMeasurementEdit = [];
      // create a primary measurement
      const facilityMeasurement: FacilityMeasurement = new FacilityMeasurement();
      facilityMeasurement.facilityRef.id = this.selectedFacility.id;
      facilityMeasurement.facilityRef.name = this.selectedFacility.name;
      facilityMeasurement.facilityRef.facilityNumber = this.selectedFacility.facilityNumber;
      facilityMeasurement.facilityRef.siteDodaac =
        this.utilService.isNullOrEmpty(this.selectedFacility.siteDodaac) ? '' : this.selectedFacility.siteDodaac;
      facilityMeasurement.measurementTypeRef = this.primaryMeasurementTypeRef;
      facilityMeasurement.value = 0;
      if (this.fullCategoryCode.associatedMeasurementUnits.length > 0
        && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[0])
        && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[0].code)) {
        facilityMeasurement.uomCode = this.fullCategoryCode.associatedMeasurementUnits[0].code;
      } else {
        facilityMeasurement.uomCode = '';
      }
      this.facilityMeasurementEdit.push(facilityMeasurement);
    }
  }

  private setOrCreateSecondaryFacilityMeasurementEdit(secondaryIndexArray: number[]): void {
    this.setSecondaryMeasurementTypeRef();

    // if there is a secondary UOM for the selected category code
    if (this.fullCategoryCode.associatedMeasurementUnits.length > 1
      && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[1])
      && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[1].code)) {

      // if the facilityMeasurementEdit includes secondary measurements
      if (secondaryIndexArray.length > 0) {
        for (let i = 0; i < secondaryIndexArray.length; i++) {
          // update the secondary measurements
          this.facilityMeasurementEdit[secondaryIndexArray[i]].value = 0;
          this.facilityMeasurementEdit[secondaryIndexArray[i]].uomCode = this.fullCategoryCode.associatedMeasurementUnits[1].code;
        }
      } else { // the facilityMeasurementEdit does not include a secondary measurement yet
        // create a secondary measurement
        const facilityMeasurement: FacilityMeasurement = new FacilityMeasurement();
        facilityMeasurement.facilityRef.id = this.selectedFacility.id;
        facilityMeasurement.facilityRef.name = this.selectedFacility.name;
        facilityMeasurement.facilityRef.facilityNumber = this.selectedFacility.facilityNumber;
        facilityMeasurement.facilityRef.siteDodaac =
          this.utilService.isNullOrEmpty(this.selectedFacility.siteDodaac) ? '' : this.selectedFacility.siteDodaac;
        facilityMeasurement.measurementTypeRef = this.secondaryMeasurementTypeRef;
        facilityMeasurement.value = 0;
        facilityMeasurement.uomCode = this.fullCategoryCode.associatedMeasurementUnits[1].code;
        this.facilityMeasurementEdit.push(facilityMeasurement);
      }
    } else {  // there is no secondary UOM for the selected category code

      // if the facilityMeasurementEdit includes secondary measurements
      if (secondaryIndexArray.length > 0) {
        for (let i = 0; i < secondaryIndexArray.length; i++) {

          if (this.utilService.isNullOrEmpty(this.facilityMeasurementEdit[secondaryIndexArray[i]].id)) {
            // if this is a secondary measurement that hasn't been saved to the database, remove it
            this.facilityMeasurementEdit.splice(secondaryIndexArray[i], 1);
          } else {
            // if this ia a secondary measurement that is in the database
            // use the primary UOM and let the user decide whether to delete it
            this.facilityMeasurementEdit[secondaryIndexArray[i]].value = 0;
            if (this.fullCategoryCode.associatedMeasurementUnits.length > 0
              && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[0])
              && !this.utilService.isNullOrEmpty(this.fullCategoryCode.associatedMeasurementUnits[0].code)) {
              this.facilityMeasurementEdit[secondaryIndexArray[i]].uomCode = this.fullCategoryCode.associatedMeasurementUnits[0].code;
            } else {
              this.facilityMeasurementEdit[secondaryIndexArray[i]].uomCode = '';
            }
          }
        }
      }
    }
  }

  public checkForPrimaryMeasurement(): void {
    this.primaryMeasurementExists = false;
    for (const facilityMeasurement of this.facilityMeasurementEdit) {
      if (!facilityMeasurement.isMarkedForDelete) {
        if (!this.utilService.isNullOrEmpty(facilityMeasurement.measurementTypeRef.name) && facilityMeasurement.measurementTypeRef.name.toLowerCase().includes('primary')) {
          this.primaryMeasurementExists = true;
          break;
        }
      }
    }
  }

  public editMeasurementsAfterCategoryCodeChange() {
    this._editMeasurementsAfterCategoryCodeChange.next();
  }

  public cancelMeasurementsEditAfterCategoryCodeChange() {
    this._cancelMeasurementEditAfterCategoryCodeChange.next();
  }

  public validateMeasurementsAfterCategoryCodeChange() {
    this._validateMeasurementsAfterCategoryCodeChange.next();
  }

  public saveMeasurementsAfterCategoryCodeChange() {
    this._saveMeasurementsAfterCategoryCodeChange.next();
  }

  public resetMeasurements(categoryCode: CategoryCode): void {
    this.fullCategoryCode = this.determineFullCategoryCode(categoryCode);

    const primaryIndexArray = this.determineIndexOfMeasurement('primary');
    this.setOrCreatePrimaryFacilityMeasurementEdit(primaryIndexArray);

    const secondaryIndexArray = this.determineIndexOfMeasurement('secondary');
    this.setOrCreateSecondaryFacilityMeasurementEdit(secondaryIndexArray);

    this.checkForPrimaryMeasurement();
  }

  public updateFacilityAcquisition(facilityAcquisition: FacilityAcquisition): Observable<FacilityAcquisition> {
    return this.facilityApiService.updateFacilityAcquisition(facilityAcquisition);
  }

  public updateFacilityFunding(facilityFunding: FacilityFunding): Observable<FacilityFunding> {
    return this.facilityApiService.updateFacilityFunding(facilityFunding);
  }

  public updateFacilityClassification(facilityClassification: FacilityClassification): Observable<FacilityClassification> {
    return this.facilityApiService.updateFacilityClassification(facilityClassification);
  }

  public updateFacilityStructural(facilityStructural: FacilityStructural): Observable<FacilityStructural> {
    return this.facilityApiService.updateFacilityStructural(facilityStructural);
  }

  public updateFacilityAdditional(facilityAdditional: FacilityAdditional): Observable<FacilityAdditional> {
    return this.facilityApiService.updateFacilityAdditional(facilityAdditional);
  }

  public updateFacilityCondition(facilityCondition: FacilityCondition): Observable<FacilityCondition> {
    return this.facilityApiService.updateFacilityCondition(facilityCondition);
  }

  public updateFacilityContacts(contacts: FacilityBusinessContact[], id: string): Observable<FacilityBusinessContactDetail[]> {
    return this.facilityApiService.updateFacilityContacts(id, contacts);
  }

  public updateFacilityHeader(facilityHeader: FacilityHeader): Observable<FacilityHeader> {
    return this.facilityApiService.updateFacilityHeader(facilityHeader);
  }

  public updateFacilityAddress(facilityAddress: FacilityAddress): Observable<FacilityAddress> {
    return this.facilityApiService.updateFacilityAddress(facilityAddress);
  }

  public updateFacilityGeoLocation(facilityGeoLocation: FacilityGeoLocation): Observable<FacilityGeoLocation> {
    return this.facilityApiService.updateFacilityGeoLocation(facilityGeoLocation);
  }

  public setFacilityActive(id: string, cascade: boolean): Observable<Facility> {
    return this.facilityApiService.setFacilityActive(id, cascade);
  }

  public setFacilityInactive(id): Observable<Facility> {
    return this.facilityApiService.setFacilityInactive(id);
  }

  public isFacilityRpuidUnique(rpuid: string): Observable<string> {
    return this.facilityApiService.isFacilityRpuidUnique(rpuid);
  }

  public addFacilityAllocation(isForNewFacility, facilityAllocation): Observable<FacilityAllocation> {
    return this.facilityApiService.addFacilityAllocation(isForNewFacility, facilityAllocation);
  }

  public deleteFacilityAllocation(id): Observable<boolean> {
    return this.facilityApiService.deleteFacilityAllocation(id);
  }

  public updateFacilityAllocation(facilityAllocation): Observable<FacilityAllocation> {
    return this.facilityApiService.updateFacilityAllocation(facilityAllocation);
  }

  public addFacilityConfiguration(isForNewFacility, facilityConfiguration): Observable<FacilityConfiguration> {
    return this.facilityApiService.addFacilityConfiguration(isForNewFacility, facilityConfiguration);
  }

  public deleteFacilityConfiguration(id): Observable<boolean> {
    return this.facilityApiService.deleteFacilityConfiguration(id);
  }

  public updateFacilityConfiguration(facilityConfiguration): Observable<FacilityConfiguration> {
    return this.facilityApiService.updateFacilityConfiguration(facilityConfiguration);
  }

  public addFacilityFunction(facilityFunction): Observable<FacilityFunction> {
    // facility functions are never added during the process of creating a new facility
    const isForNewFacility: boolean = false;
    return this.facilityApiService.addFacilityFunction(isForNewFacility, facilityFunction);
  }

  public deleteFacilityFunction(id): Observable<boolean> {
    return this.facilityApiService.deleteFacilityFunction(id);
  }

  public updateFacilityFunction(facilityFunction): Observable<FacilityFunction> {
    return this.facilityApiService.updateFacilityFunction(facilityFunction);
  }

  public setLeaseTab(): void {
    this.showLeaseTab = this.selectedFacility.rpaInterestTypeRef.code === 'LEAS' ||
      this.selectedFacility.rpaInterestTypeRef.code === 'LESS';

    if (!this.showLeaseTab && this.facilityActiveTab === 'lease') {
      this.setFacilityActiveTab('facility');
    }
  }

  public setshowRPFuncRelatedTab(): void {
    this.showRPFuncRelatedTab = true;
    this.facilityApiService.isManagedByNodeRPFuncEnabled(this.selectedFacility.managedByNodeRef.id).subscribe(enabled => {
      if (!enabled) {
        this.showRPFuncRelatedTab = false;
      }
    });
  }

  public isDifferenceWithRpimValueString(rpirValue: string, value: string) {
    let isDifference = false;
    if (rpirValue && this.doesRpirDataContainError(rpirValue)) {
      isDifference = true;
    } else if (rpirValue && rpirValue !== '' && value !== null && value !== undefined && value !== '') {
      if (rpirValue.toLowerCase() !== value.toLowerCase()) {
        isDifference = true;
      }
    } else if (this.isRpirNotNullButValueNull(rpirValue, value)) {
      isDifference = true;
    } else if (this.isRpirNullButValueNotNull(rpirValue, value)) {
      isDifference = true;
    }
    return isDifference;
  }

  public doesRpirDataContainError(data: string) {
    let containsError = false;
    if (data && data.toUpperCase() === this.RPIR_ERROR) {
      containsError = true;
    }
    return containsError;
  }

  public getCostAmount(rpirValue: string): number {
    if (rpirValue.indexOf('%') === rpirValue.length - 1) {
      const rpimNum: number = parseFloat(rpirValue);
      if (!isNaN(rpimNum)) {
        return rpimNum;
      } else {
        return 0;
      }
    } else {
      const rpimNum: number = parseFloat(rpirValue);
      if (!isNaN(rpimNum)) {
        return rpimNum;
      } else {
        return 0;
      }
    }
  }

  public isRpirNotNullButValueNull(rpirValue: string, entryValue: string) {
    let isDifference = false;
    if (rpirValue !== '' && (entryValue === undefined || entryValue === null)) {
      isDifference = true;
    }
    return isDifference;
  }

  public isRpirNullButValueNotNull(rpirValue: string, entryValue: string) {
    let isDifference = false;
    if (rpirValue === '' && entryValue !== undefined && entryValue !== null && entryValue !== '') {
      isDifference = true;
    }
    return isDifference;
  }

  public getMaxFacilityAttachmentSize() {
    return this.facilityApiService.getMaxFacilityAttachmentSize();
  }

  public getActiveFacilities(): Observable<FacilitySummary[]> {
    return this.facilityApiService.getActiveFacilities();
  }

  public getFacilitiesRequiringHistoricEvaluation(): Observable<FacilitySummary[]> {
    return this.facilityApiService.getFacilitiesRequiringHistoricEvaluation();
  }

  public getFacilitiesWithExpiringPermits(): Observable<FacilitySummary[]> {
    return this.facilityApiService.getFacilitiesWithExpiringPermits();
  }

  public getFacilitiesWithExpiredPermits(): Observable<FacilitySummary[]> {
    return this.facilityApiService.getFacilitiesWithExpiredPermits();
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.facilityApiService.getDocumentTypes();
  }

  public currentFacilityChanged(selectedPos: number) {
    this.currentFacilityPosition = selectedPos;
  }

  public retrieveFacility(facilitySummary: FacilitySummary, goToDetails: boolean): void {
    this.installationSiteApiService.getSiteByUid(facilitySummary.siteRef.rpsuid).subscribe(result => {
      this.selectedSiteOnFacilityManagementView = result;

      this.facilityApiService.getFacilityById(facilitySummary.id).subscribe(result => {
        this.setSelectedFacility(result);
        this.determineRetrievedCategoryCode(this.selectedFacility.categoryCodeId);
        this.determineRetrievedRpaDesignCategoryCode(this.selectedFacility.rpaDesignCategoryId);
        this.selectActiveFacility(new Facility(result));
        this.setLeaseTab();
        if (goToDetails) {
          this.stateNavigationService.navigateToState(RouteConstants.REAL_PROPERTY_FACILITY_VIEW, false); // Details page
        }
      });
    });
  }

  public buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
    const criteria: SearchCriterion = new SearchCriterion();
    criteria.propName = 'isFacilityActive';
    criteria.method = 'in';
    const propertyValues: boolean[] = [];
    // If status is Active or Inactive, add filter
    // If status is All, no need for filter
    if (this.facilitySummariesStatus === this.ACTIVE) {
      propertyValues.push(true);
    } else if (this.facilitySummariesStatus === this.INACTIVE) {
      propertyValues.push(false);
    }
    criteria.propValues = propertyValues;
    searchCriteria.push(criteria);
    return searchCriteria;
  }

  public getBusinessContactRefs(isActive?: boolean): Observable<BusinessContactRef[]> {
    return this.facilityApiService.getBusinessContactRefs(isActive);
  }

  public getFacilityContactByBusinessContactId(businessContactId: string): Observable<FacilityBusinessContactDetail> {
    return this.facilityApiService.getFacilityContactByBusinessContactId(businessContactId);
  }

  public getFacilityContactsByIds(contacts: FacilityBusinessContact[]): Observable<FacilityBusinessContactDetail[]> {
    return this.facilityApiService.getFacilityContactsByIds(contacts);
  }

  public getFacilitiesBySiteAndOrg(siteId: string, managedByNodeRefId: string, selectedStatus: string, destroy$: Subject<boolean>): Observable<Facility[]> {
    return this.facilityApiService.getFacilitiesBySiteAndOrg(siteId, managedByNodeRefId, selectedStatus)
      .pipe(
        takeUntil(destroy$),
      );
  }

  public mapMeasurementUnitDisplayText(unit: MeasurementUnit) {
    return {
      ...unit,
      displayText: `${unit.code} - ${unit.name}`
    };
  }

  public mapOrganizationCodeDisplayText(ref: OrganizationCodeRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.name}`
    };
  }

  public mapMainAccountCodeDisplayText(ref: MainAccountCodeRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.name}`
    };
  }

  public mapCategoryCodeDisplayText(code: CategoryCode) {
    return {
      ...code,
      displayText: `${code.code} - ${code.name}`
    };
  }

  public initAssetCategory(selectedCategoryCode: CategoryCode, currentAllocation: FacilityAllocationPt) {
    const facCodeRef = selectedCategoryCode.facCodeRef;
    const facCodeCode = facCodeRef.code;

    let ref = null;
    if (facCodeCode) {
      ref = this.facCodes.find((el) => {
        return facCodeCode === el.code;
      });
    }
    currentAllocation.facilityCategoryName = ref?.facilityCategoryRef?.name;
  }

  public updateFacilityCategoryName(facCodeCode: string): string {
    let facCode: FacCode = null;
    let facilityCategoryName = '';
    if (facCodeCode) {
      facCode = this.facCodes.find( (el) => {
        return facCodeCode === el.code;
      });
      if (facCode) {
        facilityCategoryName = facCode?.facilityCategoryRef?.name;
      }
    }
    return facilityCategoryName;
  }
}
