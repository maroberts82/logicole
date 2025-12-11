import {OrganizationCodeRef} from '../../models/organization-code-ref.model';
import {RealPropertyFunding} from '../../models/real-property-funding.model';

export class ProjectConstructionFundDetail {​​​​​​​
  public fiscalYear: string;
  public organizationCodeRef: OrganizationCodeRef;
  public funding: RealPropertyFunding;
  public committedAmount: number;
  public obligatedAmount: number;
  public availableAmount: number;

  constructor(obj?: any) {
    this.fiscalYear = obj?.fiscalYear || null;
    this.organizationCodeRef = obj?.organizationCodeRef ? new OrganizationCodeRef(obj.organizationCodeRef) : null;
    this.funding = obj?.funding ? new RealPropertyFunding(obj.funding) : null;
    this.committedAmount = obj?.committedAmount || 0;
    this.obligatedAmount = obj?.obligatedAmount || 0;
    this.availableAmount = obj?.availableAmount || 0;
  }
}​​​​​​​



