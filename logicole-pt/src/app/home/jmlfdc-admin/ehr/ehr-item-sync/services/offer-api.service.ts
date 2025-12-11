import {Injectable} from '@angular/core';
import {LoaderService} from '../../../../../services/loader.service';
import {ApiService} from '../../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {EhrSearchCriteria} from '../../models/ehr-search-criteria.model';
import {Observable} from 'rxjs';
import {OfferSummary} from '../models/offer-summary.model';
import {Offer} from '../models/offer.model';

@Injectable()
export class OfferApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.OFFER_API, logger, http, authenticationService, loaderService);
  }

  public getOfferById(id: string): Observable<Offer> {
    return this.get(`getOfferById?id=${id}`);
  }

  public getOffersByEHRSearchCriteria(ehrOfferSearch: EhrSearchCriteria): Observable<Array<OfferSummary>> {
    return this.post('getOffersByEHRSearchCriteria', ehrOfferSearch);
  }

  public findByNDC(siteOrgId: string, ndc: string): Observable<Array<Offer>> {
    return this.get(`findByNDC?siteOrgId=${siteOrgId}&ndc=${ndc}`);
  }

  public findByManufacturerNameAndCatalogNumber(siteOrgId: string, manufacturer: string, manufacturerCatalogNumber: string): Observable<Array<Offer>> {
    return this.get(`findByManufacturerNameAndCatalogNumber?siteOrgId=${siteOrgId}&manufacturerNm=${manufacturer}&manufCatNum=${manufacturerCatalogNumber}`);
  }

  public findByManufacturerCatalogNumber(siteOrgId: string, manufacturerCatalogNumber: string): Observable<Array<Offer>> {
    return this.get(`findByManufacturerCatalogNumber?siteOrgId=${siteOrgId}&manufCatNum=${manufacturerCatalogNumber}`);
  }

  public findByEnterpriseProductIdentifier(siteOrgId: string, customerId: string, enterpriseProductIdentifier: string): Observable<Array<Offer>> {
    return this.get(`findByEnterpriseProductIdentifier?siteOrgId=${siteOrgId}&customerId=${customerId}&enterpriseProductIdentifier=${enterpriseProductIdentifier}`);
  }

  public findByMMCId(siteOrgId: string, mmcId: string): Observable<Array<Offer>> {
    return this.get(`findByMMCId?siteOrgId=${siteOrgId}&mmcId=${mmcId}`);
  }

  public findBySiteItemId(siteOrgId: string, siteItemId: string): Observable<Array<Offer>> {
    return this.get(`findBySiteItemId?siteOrgId=${siteOrgId}&siteItemId=${siteItemId}`);
  }

  public addOffersToEHRCatalog(offerIds: Array<string>): Observable<Array<Offer>> {
    return this.post('addOffersToEHRCatalog', offerIds);
  }

  public buildOfferFromABiCatalog(offer: Offer): Observable<Offer> {
    return this.post('buildOfferFromABiCatalog', offer);
  }

  public getEHREnabledenterpriseProductIdentifierCount(enterpriseProductIdentifiers: Array<string>): Observable<number> {
    return this.post('getEHREnabledenterpriseProductIdentifierCount', enterpriseProductIdentifiers);
  }

}
