import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiService} from '../../../services/api.service';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {OperationalStatus} from '../models/operational-status.model';
import {ReportingComponent} from '../models/reporting-component.model';
import {CategoryCode} from '../models/category-code.model';
import {CommandClaimant} from '../models/command-claimant.model';
import {EpaRegion} from '../models/epa-region.model';
import {GsaRegion} from '../models/gsa-region.model';
import {MetroStatisticalArea} from '../models/metro-statistical-area.model';
import {MeasurementUnit} from '../models/measurement-unit.model';
import {AddressStreetTypeCode} from '../models/address-street-type-code.model';
import {AddressTypeCode} from '../models/address-type-code.model';
import {AddressStreetPostDirectionCode} from '../models/address-street-post-direction-code.model';
import {MainAccountCode} from '../models/main-account-code.model';
import {OrganizationCode} from '../models/organization-code.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {MainAccountCodeRef} from '../models/main-account-code-ref.model';
import {RpaTypeRef} from '../models/rpa-type-ref.model';
import {FacilityTypeRef} from '../models/facility-type-ref.model';
import {ConditionCodeRef} from '../models/condition-code-ref.model';
import {AdaComplianceRef} from '../models/ada-compliance-ref.model';
import {ConstructionMaterialRef} from '../models/construction-material-ref.model';
import {HistoricStatusRef} from '../models/historic-status-ref.model';
import {ConstructionTypeRef} from '../models/construction-type-ref.model';
import {CommandClaimantRef} from '../models/command-claimant-ref.model';
import {RpaInterestTypeRef} from '../models/rpa-interest-type-ref.model';
import {RpaSustainabilityRef} from '../models/rpa-sustainability-ref.model';
import {RecordTypeRef} from '../models/record-type-ref.model';
import {FunctionalCapabilityRef} from '../models/functional-capability-ref.model';
import {MeasurementTypeRef} from '../models/measurement-type-ref.model';
import {OccupancyTypeRef} from '../models/occupancy-type-ref.model';
import {NfpaConstructionTypeRef} from '../models/nfpa-construction-type-ref.model';
import {ReimbursableAgreementSupportRef} from '../models/reimbursable-agreement-support-ref.model';
import {RpaOperationalStatusRef} from '../models/rpa-operational-status-ref.model';
import {DmisId} from '../models/dmis-id.model';
import {DmisIdRef} from '../models/dmis-id-ref.model';
import {GrantAuthorityTypeRef} from '../models/grant-authority-type-ref.model';
import {GrantCapitalLeaseCriteriaRef} from '../models/grant-capital-lease-criteria-ref.model';
import {InstrumentTypeRef} from '../models/instrument-type-ref.model';
import {GrantStatusRef} from '../models/grant-status-ref.model';
import {FacilityOrgFunctionRef} from '../models/facility-org-function-ref.model';
import {FacilityAttributeRef} from '../models/facility-attribute-ref.model';
import {FacilityAttribute} from '../models/facility-attribute.model';

@Injectable({
  providedIn: 'root'
})
export class RealPropertyLookupApiService extends ApiService {

  private serviceName: string = 'RealPropertyLookupApiService';

  constructor(private datePipe: DmlesDatePipe,
              logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.FACILITY_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }


  public getCommandClaimants(): Observable<CommandClaimant[]> {
    return this.get('getCommandClaimantCodes');
  }

  public getInstallationOperationalStatusCodes(): Observable<OperationalStatus[]> {
    return this.get('getInstallationOperationalStatusCodes');
  }

  public getReportingComponents(): Observable<ReportingComponent[]> {
    return this.get('getReportingComponents');
  }

  public getCategoryCodes(): Observable<CategoryCode[]> {
    return this.get('getCategoryCodes');
  }

  public getCategoryCodeById(categoryCodeId: string): Observable<CategoryCode> {
    return this.get('getCategoryCodeById?categoryCodeId=' + categoryCodeId);
  }

  public getCategoryCodesByIds(categoryCodeIds: string[]): Observable<CategoryCode[]> {
    return this.post('getCategoryCodesByIds', categoryCodeIds);
  }

  public getSiteOperationalStatusCodes(): Observable<OperationalStatus[]> {
    return this.get('getSiteOperationalStatusCodes');
  }

  public getEpaRegions(): Observable<EpaRegion[]> {
    return this.get('getEpaRegionCodes');
  }

  public getGsaRegions(): Observable<GsaRegion[]> {
    return this.get('getGsaRegionCodes');
  }

  public getMeasurementUnits(): Observable<MeasurementUnit[]> {
    return this.get('getMeasurementUnits');
  }

  public getAddressStreetTypeCodes(): Observable<AddressStreetTypeCode[]> {
    return this.get('getAddressStreetTypeCodes');
  }

  public getAddressTypeCodes(): Observable<AddressTypeCode[]> {
    return this.get('getAddressTypeCodes');
  }

  public getAddressStreetPostDirectionCodes(): Observable<AddressStreetPostDirectionCode[]> {
    return this.get('getAddressStreetPostDirectionCodes');
  }

  public getMetroStatisticalAreas(): Observable<MetroStatisticalArea[]> {
    return this.get('getMetroStatisticalAreas');
  }

  public getOrganizationCodes(): Observable<OrganizationCode[]> {
    return this.get('getOrganizationCodes');
  }

  public getOrganizationCodeRefs(): Observable<OrganizationCodeRef[]> {
    return this.get('getOrganizationCodeRefs');
  }

  public getMainAccountCodes(): Observable<MainAccountCode[]> {
    return this.get('getMainAccountCodes');
  }

  public getMainAccountCodeRefs(): Observable<MainAccountCodeRef[]> {
    return this.get('getMainAccountCodeRefs');
  }

  public getRpaTypeCodeRefs(): Observable<RpaTypeRef[]> {
    return this.get('getRpaTypeCodeRefs');
  }

  public getFacilityTypeRefs(): Observable<FacilityTypeRef[]> {
    return this.get('getFacilityTypeRefs');
  }

  public getConditionCodeRefs(): Observable<ConditionCodeRef[]> {
    return this.get('getConditionCodeRefs');
  }

  public getAdaComplianceRefs(): Observable<AdaComplianceRef[]> {
    return this.get('getAdaComplianceRefs');
  }

  public getConstructionMaterialRefs(): Observable<ConstructionMaterialRef[]> {
    return this.get('getConstructionMaterialRefs');
  }

  public getHistoricStatusRefs(): Observable<HistoricStatusRef[]> {
    return this.get('getHistoricStatusRefs');
  }

  public getConstructionTypeRefs(): Observable<ConstructionTypeRef[]> {
    return this.get('getConstructionTypeRefs');
  }

  public getCommandClaimantRefs(): Observable<CommandClaimantRef[]> {
    return this.get('getCommandClaimantRefs');
  }

  public getRpaInterestTypeRefs(): Observable<RpaInterestTypeRef[]> {
    return this.get('getRpaInterestTypeRefs');
  }

  public getRpaSustainabilityRefs(): Observable<RpaSustainabilityRef[]> {
    return this.get('getRpaSustainabilityRefs');
  }

  public getRecordTypeRefs(): Observable<RecordTypeRef[]> {
    return this.get('getRecordTypeRefs');
  }

  public getFunctionalCapabilityRefs(): Observable<FunctionalCapabilityRef[]> {
    return this.get('getFunctionalCapabilityRefs');
  }

  public getMeasurementTypeRefs(): Observable<MeasurementTypeRef[]> {
    return this.get('getMeasurementTypeRefs');
  }

  public getOccupancyTypeRefs(): Observable<OccupancyTypeRef[]> {
    return this.get('getOccupancyTypeRefs');
  }

  public getNfpaConstructionTypeRefs(): Observable<NfpaConstructionTypeRef[]> {
    return this.get('getNfpaConstructionTypeRefs');
  }

  public getReimbursableAgreementSupportRefs(): Observable<ReimbursableAgreementSupportRef[]> {
    return this.get('getReimbursableAgreementSupportCodeRefs');
  }

  public getRpaOperationalStatusRefs(): Observable<RpaOperationalStatusRef[]> {
    return this.get('getRpaOperationalStatusRefs');
  }

  public getAllDmis(): Observable<DmisId[]> {
    return this.get('getAllDmis');
  }

  public getDmisById(id: string): Observable<DmisId> {
    return this.get('getDmisById?id=' + id);
  }

  public getDmisIdRefs(): Observable<DmisIdRef[]> {
    return this.get('getDmisIdRefs');
  }

  public createDmis(dmisId: DmisId): Observable<DmisId> {
    return this.post('createDmis', dmisId);
  }

  public saveDmis(dmisId: DmisId): Observable<DmisId> {
    return this.post('saveDmis', dmisId);
  }

  public deleteDmis(dmisId: DmisId) {
    return this.get(`deleteDmis?id=${dmisId.id}`);
  }

  public getGrantAuthorityTypes(): Observable<GrantAuthorityTypeRef[]> {
    return this.get('getGrantAuthorityTypeCodeRefs');
  }

  public getGrantCapitalLeaseCriteriaCodes(): Observable<GrantCapitalLeaseCriteriaRef[]> {
    return this.get('getGrantCapitalLeaseCriteriaCodeRefs');
  }

  public getInstrumentTypes(): Observable<InstrumentTypeRef[]> {
    return this.get('getInstrumentTypeRefs');
  }

  public getGrantStatusCodeRefs(): Observable<GrantStatusRef[]> {
    return this.get('getGrantStatusCodeRefs');
  }

  public getFacilityOrgFunctionRefs(): Observable<FacilityOrgFunctionRef[]> {
    return this.get('getFacilityOrgFunctionRefs');
  }

  public getFacilityAttributeRefs(): Observable<FacilityAttributeRef[]> {
    return this.get('getFacilityAttributeRefs');
  }

  public getFacilityAttributes(): Observable<FacilityAttribute[]> {
    return this.get('getFacilityAttributes');
  }

  public getFacilityAttributeById(id: string): Observable<FacilityAttribute> {
    return this.get('getFacilityAttributeById?id=' + id);
  }

  public createFacilityAttribute(facilityAttribute: FacilityAttribute): Observable<FacilityAttribute> {
    return this.post('createFacilityAttribute', facilityAttribute);
  }

  public saveFacilityAttribute(facilityAttribute: FacilityAttribute): Observable<FacilityAttribute> {
    return this.post('saveFacilityAttribute', facilityAttribute);
  }

  public deleteFacilityAttribute(facilityAttribute: FacilityAttribute) {
    return this.get(`deleteFacilityAttribute?id=${facilityAttribute.id}`);
  }

}

