import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {SearchInput} from '../../../../models/search-input.model';
import {Observable} from 'rxjs';
import {Catalog} from '../../models/catalog.model';
import {Item} from '../../models/item.model';
import {CatalogAddRequest} from '../models/catalog-add-request.model';
import {CatalogAddResult} from '../models/catalog-add-result.model';
import {CatalogUpdateRequest} from '../models/catalog-update-request.model';
import {CatalogUpdateResult} from '../models/catalog-update-result.model';
import {CommodityCode} from '../../../finance/models/commodity-code.model';
import {CatalogOrderDeprecated} from '../../models/catalog-order-deprecated.model';
import {CatalogItem} from '../../models/catalog-item.model';
import {ChangeHistory} from '../../models/update/change-history.model';
import {SuggestedItem} from '../../models/suggested-item.model';
import {BuyerSellerAccountDTO} from '../../../order/models/buyer-seller-account-dto.model';
import {CatalogSourcing} from '../../models/catalog-sourcing.model';
import {SellerRef} from '../../../fulfillment/models/seller-ref.model';


@Injectable(
  {providedIn: 'root'}
)
export class CatalogSearchApiService extends ApiService{

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CATALOG_API, logger, http, authenticationService, loaderService);
  }

  public getCatalogSearchResultsAndAggregations(searchScope: string, searchInput: SearchInput) {
    return this.post('getScopedCatalogSearchResults?scope=' + searchScope, searchInput);
  }

  // public getCatalogById(id: string): Observable<Catalog>{
  public getCatalogById(id: string): Observable<CatalogOrderDeprecated>{
    return this.get('getById?id=' + id);
  }

  public getCatalogWithItemById(id: string): Observable<CatalogItem>{
    return this.get('getCatalogWithItemById?id=' + id);
  }

  public addNewCatalogRecord(catalogAddRequest: CatalogAddRequest): Observable<CatalogAddResult>{
    return this.post('addCatalogRecord', catalogAddRequest);
  }

  public addCatalogRecord(catalog: Catalog): Observable<Catalog>{
    return this.post('saveCatalogRecord', catalog);
  }

  public addItemToCatalog(id: string, newCatalogItem: Item): Observable<Catalog> {
    return this.post('addItemToCatalog?id=' + id, newCatalogItem);
  }

  public addEntireCatalog(customerCatalog: Array<Catalog>): Observable<Array<Catalog>>{
    return this.post('addEntireCatalog', customerCatalog);
  }

  public getNonCatalogPurchaseSearchResults(searchInput: SearchInput) {
    return this.post('getNonCatalogPurchaseSearchResults', searchInput);
  }

  public  getOrderCatalogIds(nonCatalogPurchaseIds: Array<string>): Observable<Array<string>>{
    return this.post('getOrderCatalogIds', nonCatalogPurchaseIds);
  }

  public updateCatalogRecord(catalog: Catalog): Observable<Catalog>{
    return this.post('updateCatalogRecord', catalog);
  }

  public applyCasingAndSubstitutionRules(text: string): Observable<string> {
    return this.getText('applyCasingAndSubstitutionRules?text=' + text);
  }

  public updateLocalItemInformation(catalogUpdateRequest: CatalogUpdateRequest): Observable<CatalogUpdateResult> {
    return this.post('updateLocalItemInformation', catalogUpdateRequest);
  }

  public getCatalogItemCommodityCodeList(): Observable<Array<CommodityCode>> {
    return this.get('getCatalogItemCommodityCodeList');
  }

  public findExistingCatalogItems(manufacturerName: string, manufacturerCatalogNumber: string, ndc: string): Observable<Array<SuggestedItem>> {
    return this.get( 'findExistingCatalogItems?manufacturerName=' + manufacturerName +
      '&manufacturerCatalogNumber=' + manufacturerCatalogNumber + '&ndc=' + ndc);
  }

  public getCatalogCommodityResults(searchText: string): Observable<Array<any>> {
    return this.post( 'getCatalogCommodityResults', searchText );
  }

  public getCatalogProductGroupResults(searchText: string): Observable<Array<any>> {
    return this.post( 'getCatalogProductGroupResults', searchText );
  }

  public getCatalogProductSubstituteGroupResults(searchText: string): Observable<Array<any>> {
    return this.post( 'getCatalogProductSubstituteGroupResults', searchText );
  }

  public getCatalogSourcing(catalogItemIdentifier: string): Observable<CatalogSourcing> {
    return this.get('getCatalogSourcing?catalogItemIdentifier=' + catalogItemIdentifier);
  }

  public getAuthorizedSellersForCurrentNode(): Observable<Array<BuyerSellerAccountDTO>> {
    return this.get('getAuthorizedSellersForCurrentNode');
  }

  public getSellerRefFromBuyerSellerAccount(buyerSellerAccount: BuyerSellerAccountDTO): Observable<SellerRef> {
    return this.post('getSellerRefFromBuyerSellerAccount', buyerSellerAccount);
  }

  public addCatalogSourcingRecord(catalogSourcingRecord: Catalog): Observable<Catalog> {
    return this.post('addCatalogSourcingRecord', catalogSourcingRecord);
  }
}
