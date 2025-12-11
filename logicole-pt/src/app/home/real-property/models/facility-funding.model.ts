import {OrganizationCodeRef} from './organization-code-ref.model';
import {MainAccountCodeRef} from './main-account-code-ref.model';
import {Facility} from './facility.model';

export class FacilityFunding {
  public facilityId: string = '';
  public estimatedUsefulQty: number = 0;
  public replacementFundRef: MainAccountCodeRef;
  public replacementFundingOrgRef: OrganizationCodeRef;
  public modernizationFundRef: MainAccountCodeRef;
  public modernFundingOrgRef: OrganizationCodeRef;
  public financialReportingOrgRef: OrganizationCodeRef;
  public currentDepreciation: number = 0.0;
  public totalDepreciation: number = 0.0;
  public plantReplacementValue: number = 0;
  public annualOperatingCost: number = 0.0;
  public rpaPlacedInServiceDate: Date;
  public hasCipPhase: boolean = false;

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.estimatedUsefulQty = obj && obj.estimatedUsefulQty || 0;
    this.replacementFundRef = obj && obj.replacementFundRef || new MainAccountCodeRef();
    this.replacementFundingOrgRef = obj && obj.replacementFundingOrgRef || new OrganizationCodeRef();
    this.modernizationFundRef = obj && obj.modernizationFundRef || new MainAccountCodeRef();
    this.modernFundingOrgRef = obj && obj.modernFundingOrgRef || new OrganizationCodeRef();
    this.financialReportingOrgRef = obj && obj.financialReportingOrgRef || new OrganizationCodeRef();
    this.currentDepreciation = obj && obj.currentDepreciation || 0;
    this.totalDepreciation = obj && obj.totalDepreciation || 0;
    this.plantReplacementValue = obj && obj.plantReplacementValue || 0;
    this.annualOperatingCost = obj && obj.annualOperatingCost || 0;
    this.rpaPlacedInServiceDate = obj && obj.rpaPlacedInServiceDate || null;
    this.hasCipPhase = obj && obj.hasCipPhase || false;
  }
}
