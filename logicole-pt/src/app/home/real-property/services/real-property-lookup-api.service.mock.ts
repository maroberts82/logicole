import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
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
import {FacilityTypeRef} from '../models/facility-type-ref.model';
import {HistoricStatusRef} from '../models/historic-status-ref.model';
import {RecordTypeRef} from '../models/record-type-ref.model';
import {ConstructionMaterialRef} from '../models/construction-material-ref.model';
import {FunctionalCapabilityRef} from '../models/functional-capability-ref.model';
import {RpaTypeRef} from '../models/rpa-type-ref.model';
import {RpaInterestTypeRef} from '../models/rpa-interest-type-ref.model';
import {ConditionCodeRef} from '../models/condition-code-ref.model';
import {ConstructionTypeRef} from '../models/construction-type-ref.model';
import {RpaSustainabilityRef} from '../models/rpa-sustainability-ref.model';
import {AdaComplianceRef} from '../models/ada-compliance-ref.model';
import {CommandClaimantRef} from '../models/command-claimant-ref.model';
import {MeasurementTypeRef} from '../models/measurement-type-ref.model';
import {OccupancyTypeRef} from '../models/occupancy-type-ref.model';
import {NfpaConstructionTypeRef} from '../models/nfpa-construction-type-ref.model';
import {ReimbursableAgreementSupportRef} from '../models/reimbursable-agreement-support-ref.model';
import {RpaOperationalStatusRef} from '../models/rpa-operational-status-ref.model';
import {DmisId} from '../models/dmis-id.model';
import {DmisIdRef} from '../models/dmis-id-ref.model';
import {FacilityAttribute} from '../models/facility-attribute.model';
import {FacilityAttributeRef} from '../models/facility-attribute-ref.model';

@Injectable()
export class RealPropertyLookupApiServiceMock {

  constructor() {
  }

  public getInstallationOperationalStatusCodes(): Observable<OperationalStatus[]> {
    return of([new OperationalStatus()]);
  }

  public getReportingComponents(): Observable<ReportingComponent[]> {
    return of([new ReportingComponent()]);
  }

  public getSiteOperationalStatusCodes(): Observable<OperationalStatus[]> {
    return of([new OperationalStatus()]);
  }

  public getCategoryCodes(): Observable<CategoryCode[]> {
    return of([new CategoryCode()]);
  }

  public getCategoryCodeById(categoryCodeId): Observable<CategoryCode> {
    return of(new CategoryCode());
  }

  public getCommandClaimants(): Observable<CommandClaimant[]> {
    return of([new CommandClaimant()]);
  }

  public getEpaRegions(): Observable<EpaRegion[]> {
    return of([new EpaRegion()]);
  }

  public getGsaRegions(): Observable<GsaRegion[]> {
    return of([new GsaRegion()]);
  }

  public getMetroStatisticalAreas(): Observable<MetroStatisticalArea[]> {
    return of([new MetroStatisticalArea()]);
  }

  public getMeasurementUnits(): Observable<MeasurementUnit[]> {
    return of([new MeasurementUnit()]);
  }

  public getAddressStreetTypeCodes(): Observable<AddressStreetTypeCode[]> {
    return of([new AddressStreetTypeCode()]);
  }

  public getAddressTypeCodes(): Observable<AddressTypeCode[]> {
    return of([new AddressTypeCode()]);
  }

  public getAddressStreetPostDirectionCodes(): Observable<AddressStreetPostDirectionCode[]> {
    return of([new AddressStreetPostDirectionCode()]);
  }

  public getOrganizationCodes(): Observable<OrganizationCode[]> {
    return of([new OrganizationCode()]);
  }

  public getOrganizationCodeRefs(): Observable<OrganizationCodeRef[]> {
    return of([new OrganizationCodeRef()]);
  }

  public getMainAccountCodes(): Observable<MainAccountCode[]> {
    return of([new MainAccountCode()]);
  }

  public getMainAccountCodeRefs(): Observable<MainAccountCodeRef[]> {
    return of([new MainAccountCodeRef()]);
  }

  public getRpaTypeCodeRefs(): Observable<RpaTypeRef[]> {
    return of([new RpaTypeRef]);
  }

  public getFacilityTypeRefs(): Observable<FacilityTypeRef[]> {
    return of([new FacilityTypeRef]);
  }

  public getConditionCodeRefs(): Observable<ConditionCodeRef[]> {
    return of([new ConditionCodeRef]);
  }

  public getAdaComplianceRefs(): Observable<AdaComplianceRef[]> {
    return of([new AdaComplianceRef]);
  }

  public getConstructionMaterialRefs(): Observable<ConstructionMaterialRef[]> {
    return of([new ConstructionMaterialRef]);
  }

  public getHistoricStatusRefs(): Observable<HistoricStatusRef[]> {
    return of([new HistoricStatusRef]);
  }

  public getConstructionTypeRefs(): Observable<ConstructionTypeRef[]> {
    return of([new ConstructionTypeRef]);
  }

  public getCommandClaimantRefs(): Observable<CommandClaimantRef[]> {
    return of([new CommandClaimantRef]);
  }

  public getRpaInterestTypeRefs(): Observable<RpaInterestTypeRef[]> {
    return of([new RpaInterestTypeRef]);
  }

  public getRpaSustainabilityRefs(): Observable<RpaSustainabilityRef[]> {
    return of([new RpaSustainabilityRef]);
  }

  public getRecordTypeRefs(): Observable<RecordTypeRef[]> {
    return of([new RecordTypeRef]);
  }

  public getFunctionalCapabilityRefs(): Observable<FunctionalCapabilityRef[]> {
    return of([new FunctionalCapabilityRef]);
  }

  public getMeasurementTypeRefs(): Observable<MeasurementTypeRef[]> {
    return of([new MeasurementTypeRef()]);
  }

  public getOccupancyTypeRefs(): Observable<OccupancyTypeRef[]> {
    return of([new OccupancyTypeRef()]);
  }

  public getNfpaConstructionTypeRefs(): Observable<NfpaConstructionTypeRef[]> {
    return of([new NfpaConstructionTypeRef()]);
  }

  public getReimbursableAgreementSupportRefs(): Observable<ReimbursableAgreementSupportRef[]> {
    return of([new ReimbursableAgreementSupportRef()]);
  }

  public getRpaOperationalStatusRefs(): Observable<RpaOperationalStatusRef[]> {
    return of([new RpaOperationalStatusRef()]);
  }

  public getAllDmis(): Observable<DmisId[]> {
    return of([new DmisId()]);
  }

  public getDmisById(id: string): Observable<DmisId> {
    return of(new DmisId());
  }

  public getDmisIdRefs(): Observable<DmisIdRef[]> {
    return of([new DmisIdRef()]);
  }

  public createDmis(dmisId: DmisId): Observable<DmisId> {
    return of(new DmisId());
  }

  public saveDmis(dmisId: DmisId): Observable<DmisId> {
    return of(new DmisId());
  }

  public deleteDmis(dmisId: DmisId) {
    return of(new DmisId());
  }

  public getFacilityAttributes(): Observable<FacilityAttribute[]> {
    return of([new FacilityAttribute()]);
  }

  public getFacilityAttributeRefs(): Observable<FacilityAttributeRef[]> {
    return of([new FacilityAttributeRef()]);
  }

}
