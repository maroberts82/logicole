import {OrganizationCodeRef} from './organization-code-ref.model';
import {MainAccountCodeRef} from './main-account-code-ref.model';
import {Facility} from './facility.model';

export class FacilityAcquisition {
  public facilityId: string = '';
  public acquisitionBasicCost: number;
  public acquisitionCost: number;
  public acquisitionFundingOrgRef: OrganizationCodeRef;
  public acquisitionFundRef: MainAccountCodeRef;
  public acquisitionRecordedCost: number = 0.0;
  public acquisitionDate: Date;

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.acquisitionBasicCost = obj && obj.acquisitionBasicCost || 0;
    this.acquisitionCost = obj && obj.acquisitionCost || 0;
    this.acquisitionFundingOrgRef = obj && obj.acquisitionFundingOrgRef || new OrganizationCodeRef();
    this.acquisitionFundRef = obj && obj.acquisitionFundRef || new MainAccountCodeRef();
    this.acquisitionRecordedCost = obj && obj.acquisitionRecordedCost || 0;
    this.acquisitionDate = obj && obj.acquisitionDate || null;
  }
}
