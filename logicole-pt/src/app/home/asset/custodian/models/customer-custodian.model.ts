import {Custodian} from './custodian.model';
import {OrganizationRef} from '@lc-app-models';

export class CustomerCustodian {
  public customerRef: OrganizationRef;
  public custodian: Custodian;

  constructor(obj?: Partial<CustomerCustodian>) {
    this.customerRef = (obj?.customerRef !== undefined)
      ? new OrganizationRef(obj.customerRef)
      : new OrganizationRef();
    this.custodian = (obj?.custodian !== undefined)
      ? new Custodian(obj.custodian)
      : new Custodian();
  }
}
