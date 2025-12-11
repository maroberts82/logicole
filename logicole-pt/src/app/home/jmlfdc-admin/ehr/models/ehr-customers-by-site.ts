import {EhrCustomer} from './ehr-customer.model';

export class EhrCustomersBySite {
  public siteOrgId: string = '';
  public siteOrgName: string = '';
  public customers: EhrCustomer[] = [];
}
