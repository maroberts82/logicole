import {Injectable} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {RealPropertyLookupApiService} from './real-property-lookup-api.service';
import {GsaRegion} from '../models/gsa-region.model';
import {MetroStatisticalArea} from '../models/metro-statistical-area.model';
import {Observable} from 'rxjs';
import {MainAccountCode} from '../models/main-account-code.model';
import {OrganizationCode} from '../models/organization-code.model';
import {ReportingComponent} from '../models/reporting-component.model';
import {OperationalStatus} from '../models/operational-status.model';
import {CommandClaimant} from '../models/command-claimant.model';
import {CategoryCode} from '../models/category-code.model';
import {EpaRegion} from '../models/epa-region.model';
import {MainAccountCodeRef} from '../models/main-account-code-ref.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {RpaTypeRef} from '../models/rpa-type-ref.model';
import {FacilityTypeRef} from '../models/facility-type-ref.model';
import {ConditionCodeRef} from '../models/condition-code-ref.model';
import {HistoricStatusRef} from '../models/historic-status-ref.model';
import {AdaComplianceRef} from '../models/ada-compliance-ref.model';
import {ConstructionMaterialRef} from '../models/construction-material-ref.model';
import {ConstructionTypeRef} from '../models/construction-type-ref.model';
import {RpaInterestTypeRef} from '../models/rpa-interest-type-ref.model';
import {RpaSustainabilityRef} from '../models/rpa-sustainability-ref.model';
import {CommandClaimantRef} from '../models/command-claimant-ref.model';
import {RecordTypeRef} from '../models/record-type-ref.model';
import {FunctionalCapabilityRef} from '../models/functional-capability-ref.model';
import {MeasurementTypeRef} from '../models/measurement-type-ref.model';
import {MeasurementUnit} from '../models/measurement-unit.model';
import {NfpaConstructionTypeRef} from '../models/nfpa-construction-type-ref.model';
import {OccupancyTypeRef} from '../models/occupancy-type-ref.model';
import {ReimbursableAgreementSupportRef} from '../models/reimbursable-agreement-support-ref.model';
import {RpaOperationalStatusRef} from '../models/rpa-operational-status-ref.model';
import {AddressStreetTypeCode} from '../models/address-street-type-code.model';
import {AddressTypeCode} from '../models/address-type-code.model';
import {AddressStreetPostDirectionCode} from '../models/address-street-post-direction-code.model';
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
export class RealPropertyLookupService {

  private serviceName: string = 'Real Property Lookup Service';

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private realPropertyLookupApiService: RealPropertyLookupApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getInstallationOperationalStatusCodes(): Observable<OperationalStatus[]> {
    return this.realPropertyLookupApiService.getInstallationOperationalStatusCodes();
  }

  public getReportingComponents(): Observable<ReportingComponent[]> {
    return this.realPropertyLookupApiService.getReportingComponents();
  }

  public getCategoryCodes(): Observable<CategoryCode[]> {
    return this.realPropertyLookupApiService.getCategoryCodes();
  }

  public getCategoryCodeById(categoryCodeId): Observable<CategoryCode> {
    return this.realPropertyLookupApiService.getCategoryCodeById(categoryCodeId);
  }

  public getCategoryCodesByIds(categoryCodeIds: string[]): Observable<CategoryCode[]> {
    return this.realPropertyLookupApiService.getCategoryCodesByIds(categoryCodeIds);
  }

  public getSiteOperationalStatusCodes(): Observable<OperationalStatus[]> {
    return this.realPropertyLookupApiService.getSiteOperationalStatusCodes();
  }

  public getCommandClaimants(): Observable<CommandClaimant[]> {
    return this.realPropertyLookupApiService.getCommandClaimants();
  }

  public getEpaRegions(): Observable<EpaRegion[]> {
    return this.realPropertyLookupApiService.getEpaRegions();
  }

  public getGrantAuthorityTypes(): Observable<GrantAuthorityTypeRef[]> {
    return this.realPropertyLookupApiService.getGrantAuthorityTypes();
  }

  public getGrantCapitalLeaseCriteriaCodes(): Observable<GrantCapitalLeaseCriteriaRef[]> {
    return this.realPropertyLookupApiService.getGrantCapitalLeaseCriteriaCodes();
  }

  public getGrantStatusCodes(): Observable<GrantStatusRef[]> {
    return this.realPropertyLookupApiService.getGrantStatusCodeRefs();
  }

  public getGsaRegions(): Observable<GsaRegion[]> {
    return this.realPropertyLookupApiService.getGsaRegions();
  }

  public getInstrumentTypes(): Observable<InstrumentTypeRef[]> {
    return this.realPropertyLookupApiService.getInstrumentTypes();
  }

  public getMetroStatisticalAreas(): Observable<MetroStatisticalArea[]> {
    return this.realPropertyLookupApiService.getMetroStatisticalAreas();
  }

  public getOrganizationCodes(): Observable<OrganizationCode[]> {
    return this.realPropertyLookupApiService.getOrganizationCodes();
  }

  public getOrganizationCodeRefs(): Observable<OrganizationCodeRef[]> {
    return this.realPropertyLookupApiService.getOrganizationCodeRefs();
  }

  public getMainAccountCodes(): Observable<MainAccountCode[]> {
    return this.realPropertyLookupApiService.getMainAccountCodes();
  }

  public getMainAccountCodeRefs(): Observable<MainAccountCodeRef[]> {
    return this.realPropertyLookupApiService.getMainAccountCodeRefs();
  }

  public getRpaTypeCodeRefs(): Observable<RpaTypeRef[]> {
    return this.realPropertyLookupApiService.getRpaTypeCodeRefs();
  }

  public getFacilityTypeRefs(): Observable<FacilityTypeRef[]> {
    return this.realPropertyLookupApiService.getFacilityTypeRefs();
  }

  public getConditionCodeRefs(): Observable<ConditionCodeRef[]> {
    return this.realPropertyLookupApiService.getConditionCodeRefs();
  }

  public getAdaComplianceCodeRefs(): Observable<AdaComplianceRef[]> {
    return this.realPropertyLookupApiService.getAdaComplianceRefs();
  }

  public getConstructionMaterialRefs(): Observable<ConstructionMaterialRef[]> {
    return this.realPropertyLookupApiService.getConstructionMaterialRefs();
  }

  public getHistoricStatusCodeRefs(): Observable<HistoricStatusRef[]> {
    return this.realPropertyLookupApiService.getHistoricStatusRefs();
  }

  public getConstructionTypeRefs(): Observable<ConstructionTypeRef[]> {
    return this.realPropertyLookupApiService.getConstructionTypeRefs();
  }

  public getCommandClaimantRefs(): Observable<CommandClaimantRef[]> {
    return this.realPropertyLookupApiService.getCommandClaimantRefs();
  }

  public getRpaInterestTypeRefs(): Observable<RpaInterestTypeRef[]> {
    return this.realPropertyLookupApiService.getRpaInterestTypeRefs();
  }

  public getRpaSustainabilityRefs(): Observable<RpaSustainabilityRef[]> {
    return this.realPropertyLookupApiService.getRpaSustainabilityRefs();
  }

  public getRecordTypeRefs(): Observable<RecordTypeRef[]> {
    return this.realPropertyLookupApiService.getRecordTypeRefs();
  }

  public getFunctionalCapabilityRefs(): Observable<FunctionalCapabilityRef[]> {
    return this.realPropertyLookupApiService.getFunctionalCapabilityRefs();
  }

  public getMeasurementTypeRefs(): Observable<MeasurementTypeRef[]> {
    return this.realPropertyLookupApiService.getMeasurementTypeRefs();
  }

  public getMeasurementUnits(): Observable<MeasurementUnit[]> {
    return this.realPropertyLookupApiService.getMeasurementUnits();
  }

  public getNfpaConstructionTypeRefs(): Observable<NfpaConstructionTypeRef[]> {
    return this.realPropertyLookupApiService.getNfpaConstructionTypeRefs();
  }

  public getOccupancyTypeRefs(): Observable<OccupancyTypeRef[]> {
    return this.realPropertyLookupApiService.getOccupancyTypeRefs();
  }

  public getReimbursableAgreementSupportRefs(): Observable<ReimbursableAgreementSupportRef[]> {
    return this.realPropertyLookupApiService.getReimbursableAgreementSupportRefs();
  }

  public getRpaOperationalStatusRefs(): Observable<RpaOperationalStatusRef[]> {
    return this.realPropertyLookupApiService.getRpaOperationalStatusRefs();
  }

  public getAddressStreetPostDirectionCodes(): Observable<AddressStreetPostDirectionCode[]> {
    return this.realPropertyLookupApiService.getAddressStreetPostDirectionCodes();
  }

  public getAddressStreetTypeCodes(): Observable<AddressStreetTypeCode[]> {
    return this.realPropertyLookupApiService.getAddressStreetTypeCodes();
  }

  public getAddressTypeCodes(): Observable<AddressTypeCode[]> {
    return this.realPropertyLookupApiService.getAddressTypeCodes();
  }

  public getAllDmisIds(): Observable<DmisId[]> {
    return this.realPropertyLookupApiService.getAllDmis();
  }

  public getDmisById(id: string): Observable<DmisId> {
    return this.realPropertyLookupApiService.getDmisById(id);
  }

  public getDmisIdRefs(): Observable<DmisIdRef[]> {
    return this.realPropertyLookupApiService.getDmisIdRefs();
  }

  public getFacilityOrgFunctionRefs(): Observable<FacilityOrgFunctionRef[]> {
    return this.realPropertyLookupApiService.getFacilityOrgFunctionRefs();
  }

  public getFacilityAttributeRefs(): Observable<FacilityAttributeRef[]> {
    return this.realPropertyLookupApiService.getFacilityAttributeRefs();
  }

  public getFacilityAttributes(): Observable<FacilityAttribute[]> {
    return this.realPropertyLookupApiService.getFacilityAttributes();
  }

}
