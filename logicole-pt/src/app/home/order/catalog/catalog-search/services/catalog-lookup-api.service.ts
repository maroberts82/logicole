import {Injectable} from '@angular/core';
import {ApiService} from '../../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {SearchInput} from '../../../../../models/search-input.model';
import { CommodityClass } from 'app/home/catalog/models/commodity-class.model';
import { SpecialHandling } from 'app/home/catalog/models/special-handling.model';
import {AssemblageItem} from '../../../../assemblage/models/assemblage-item.model';

@Injectable(
  {providedIn: 'root'}
)

export class CatalogLookupApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CATALOG_LOOKUP_API, logger, http, authenticationService, loaderService);
  }

  public getCommodityClasses() {
    return this.get('getCommodityClasses');
  }

  public getCommodityClassRefs() {
    return this.get('getCommodityClassRefs');
  }

  public getFundingCategories() {
    return this.get('getFundingCategories');
  }

  public createCommodityClass(commodityClass: CommodityClass) {
    return this.post('createCommodityClass', commodityClass);
  }

  public updateCommodityClass(commodityClass: CommodityClass) {
    return this.post('updateCommodityClass', commodityClass);
  }

  public deleteCommodityClass(commodityClass: CommodityClass) {
    return this.post('deleteCommodityClass', commodityClass);
  }

  public getSpecialHandlings() {
    return this.get('getSpecialHandling');
  }

  public createSpecialHandling(specialHandling: SpecialHandling) {
    return this.post('createSpecialHandling', specialHandling);
  }

  public updateSpecialHandling(specialHandling: SpecialHandling) {
    return this.post('updateSpecialHandling', specialHandling);
  }

  public deleteSpecialHandling(specialHandling: SpecialHandling) {
    return this.post('deleteSpecialHandling', specialHandling);
  }

  public getBuyerSellerAccountListByBuyerId() {
    return this.get('getBuyerSellerAccountListByBuyerId');
  }

/*  public getCatalogSearch(searchInput: SearchInput) {
    return this.post('getCatalogSearchResults', searchInput);
  }*/

  public getCatalogAndNonCatalogSearchResults(searchInput: SearchInput) {
    return this.post('getCatalogAndNonCatalogSearchResults', searchInput);
  }

  public getCatalogSearchResultsForAssemblage(items: Array<AssemblageItem>) {
    return this.post('getCatalogSearchResultsForAssemblage', items);
  }

  public getNonCatalogPurchaseSearchResults(searchInput: SearchInput) {
    return this.post('getNonCatalogPurchaseSearchResults', searchInput);
  }
}
