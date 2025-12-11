import {OrganizationCodeRef} from './organization-code-ref.model';
import {RealPropertyFunding} from './real-property-funding.model';

export class RealPropertyProjectFund {
  public fiscalYear: string;
  public contractType: string;
  public organizationCodeRef: OrganizationCodeRef;
  public funding: RealPropertyFunding;
  public createdDate: Date;
  public amount: number;

  constructor(obj?: any) {
    this.fiscalYear = obj?.fiscalYear || null;
    this.contractType = obj?.contractType || null;
    this.organizationCodeRef = obj?.organizationCodeRef ? new OrganizationCodeRef(obj.organizationCodeRef) : null;
    this.funding = obj?.funding ? new RealPropertyFunding(obj.funding) : null;
    this.createdDate = obj?.createdDate ? new Date(obj.createdDate) : null;
    this.amount = (obj?.amount || obj?.amount === 0) ? obj.amount : null;
  }
}
