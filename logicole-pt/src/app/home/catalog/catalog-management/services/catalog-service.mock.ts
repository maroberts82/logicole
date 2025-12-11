import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {CatalogSearchApiService} from './catalog-search-api.service';
import {CatalogSummary} from '../models/catalog-summary.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import {BehaviorSubject, Observable, of} from 'rxjs';
import {Item} from '../../models/item.model';
import {tap} from 'rxjs/operators';
import {Catalog} from '../../models/catalog.model';
import {CatalogUpdateRequest} from '../models/catalog-update-request.model';
import {CatalogUpdateResult} from '../models/catalog-update-result.model';
import {CommodityCode} from '../../../finance/models/commodity-code.model';
import {BuyerSellerAccountDTO} from '../../../order/models/buyer-seller-account-dto.model';

@Injectable(
  {providedIn: 'root'}
)
export class CatalogServiceMock {

  public allCatalogSearchSummaries: Array<CatalogSummary> = [];
  public displayedCatalogSearchSummaries: Array<CatalogSummary> = [];
  public selectedCatalogSearchSummaries: Array<CatalogSummary> = [];
  public selectedCatalogRecord: CatalogSummary = new CatalogSummary();
  public catalogData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshCustomerCatalogDataRequired$ = new BehaviorSubject<boolean>(false);
  public areCatalogSummariesLoading: boolean = false;

  constructor() {

  }

  public displaySingleItem(catalogSummary: CatalogSummary): void {
  }

  public getCatalogSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    return of();
  }

  public getNonCatalogPurchaseSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    return of();
  }

  public getOrderCatalogIds(searchResultIds: Array<string>) {
    return of();
  }

  public addItemToCatalog(id: string, newCatalogItem: Item) {
    return of();
  }

  public getCatalogById(id: string) {
    return of();
  }

  public addCatalogRecord(catalog: Catalog) {
    return of();
  }

  public updateCatalogRecord(customerItemSourcing: Catalog) {
    return of();
  }

  public applyCasingAndSubstitutionRules(text: string): Observable<string> {
    return of();
  }

  public updateLocalItemInformation(catalogUpdateRequest: CatalogUpdateRequest): Observable<CatalogUpdateResult> {
    return of();
  }

  public getCatalogItemCommodityCodeList(): Observable<Array<CommodityCode>> {
    return of();
  }

  public loadCommodityList(): void {

  }

  public getCatalogRecordsByCatalogItemIdentifier(catalogItemIdentifier: string): Observable<Array<Catalog>> {
    return of();
  }

  public getAuthorizedSellersForCurrentNode(): Observable<Array<BuyerSellerAccountDTO>> {
    return of();
  }
}
