import {EhrSiteCustomer} from '../models/ehr-site-customer';
import {Observable, of} from 'rxjs';
import {EhrCustomersBySite} from '../models/ehr-customers-by-site';

export class EhrInternalApiServiceMock {

  constructor() {
  }

  public getCustomerOrgsBySite(siteId: string): Observable<Array<EhrSiteCustomer>> {
    return of([new EhrSiteCustomer()]);
  }

  public saveCustomerOrg(ehrSiteCustomer: EhrSiteCustomer): Observable<EhrSiteCustomer> {
    return of(new EhrSiteCustomer());
  }

  public getEhrSiteCustmers(type: string): Observable<EhrCustomersBySite[]>  {
    return of([new EhrCustomersBySite()]);
  }

  public enterpriseProductIdentifierIsEHREnabled(enterpriseProductIdentifier: string) {
    return of(false);
  }
}
