import {SiteRef} from './site-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class FacilitySummary {
  public id: string = '';
  public siteRef: SiteRef;
  public name: string = '';
  public facilityNumber: string = '';
  public facilityRpuid: string = '';
  public yearBuilt: Date;
  public facilityType: string = '';
  public assetType: string = '';
  public constructionType: string = '';
  public commandClaimantCode: string = '';
  public isFacilityActive: boolean = false;
  public isFacilityActiveFormatted: string = '';
  public serviceAgencyCode: string;
  /*serviceAgencyName is populated by mapping from hardcoded values in FacilityService for now*/
  public serviceAgencyName: string;
  public primaryUnitOfMeasureValue: number;
  public primaryUnitOfMeasurEuomCode: string = '';
  public interestType: string;
  public managedByNodeRef: OrganizationRef;

  // PT Only
  public yearBuiltFormatted: string = '';
  public selected: boolean = false;
  public displayName: string = '';

  constructor(obj?: FacilitySummary) {
    this.id = obj?.id || '';
    this.siteRef = obj?.siteRef || null;
    this.name = obj?.name || '';
    this.facilityNumber = obj?.facilityNumber || '';
    this.facilityRpuid = obj?.facilityRpuid || '';
    this.yearBuilt = obj?.yearBuilt || new Date();
    this.facilityType = obj?.facilityType || '';
    this.assetType = obj?.assetType || '';
    this.constructionType = obj?.constructionType || '';
    this.commandClaimantCode = obj?.commandClaimantCode || '';
    this.isFacilityActive = obj?.isFacilityActive || false;
    this.serviceAgencyCode = obj?.serviceAgencyCode || '';
    this.serviceAgencyName = obj?.serviceAgencyName || '';
    this.primaryUnitOfMeasureValue = obj?.primaryUnitOfMeasureValue;
    this.primaryUnitOfMeasurEuomCode = obj?.primaryUnitOfMeasurEuomCode || '';
    this.interestType = obj?.interestType || '';
    this.managedByNodeRef = obj?.managedByNodeRef || null;

    this.yearBuiltFormatted = obj?.yearBuiltFormatted || '';
    this.selected = obj?.selected || false;
    this.displayName = obj?.displayName || '';
  }
}
