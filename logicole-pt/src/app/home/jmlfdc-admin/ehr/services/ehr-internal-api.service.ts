import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '../../../../services/core/index';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants/index';
import {Observable} from 'rxjs';
import {EhrSiteCustomer} from '../models/ehr-site-customer';
import {EhrCustomersBySite} from '../models/ehr-customers-by-site';
import {EhrEquipmentRecord} from '../../../equipment/equipment-records/models/ehr-equipment-record.model';
import {EhrSearchCriteria} from '../models/ehr-search-criteria.model';
import {OfferSummary} from '../ehr-item-sync/models/offer-summary.model';

@Injectable()
export class EhrInternalApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.EHR_INTERNAL_API, logger, http, authenticationService, loaderService);
  }

  public getCustomerOrgs(): Observable<Array<EhrSiteCustomer>> {
    return this.get(`getCustomerOrgs`);
  }

  public saveCustomerOrg(ehrSiteCustomer: EhrSiteCustomer): Observable<EhrSiteCustomer> {
    return this.post('saveCustomerOrg', ehrSiteCustomer);
  }

  public getEhrSiteCustmers(type: string): Observable<EhrCustomersBySite[]>  {
    return this.get('getEhrSiteCustomers?type=' + type);
  }

  public getEhrEquipmentRecords(ehrSearchCriteria: EhrSearchCriteria): Observable<EhrEquipmentRecord[]> {
    return this.post('getEhrEquipmentRecords', ehrSearchCriteria);
  }

  public setEquipmentEhrEnabled(id: string, sendToEhr: boolean) {
    return this.get('setEquipmentEhrEnabled?id=' + id + '&isEhrEnabled=' + sendToEhr);
  }

  public resetItemCatalogSyncDate(id: string): Observable<EhrSiteCustomer> {
    return this.get('resetItemCatalogSyncDate?id=' + id);
  }

  public resetEquipmentCatalogSyncDate(id: string): Observable<EhrSiteCustomer> {
    return this.get('resetEquipmentCatalogSyncDate?id=' + id);
  }

  public setOfferEhrEnabled(id: string, isEhrEnabled: boolean): Observable<OfferSummary>  {
    return this.get('setOfferEhrEnabled?id=' + id + '&isEhrEnabled=' + isEhrEnabled);
  }

  public enterpriseProductIdentifierIsEHREnabled(enterpriseProductIdentifier: string) {
    return this.get(`enterpriseProductIdentifierIsEHREnabled?enterpriseProductIdentifier=${encodeURIComponent(enterpriseProductIdentifier)}`, true);
  }
}
