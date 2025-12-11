import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {CatalogSearchApiService} from './catalog-search-api.service';
import {CatalogSummary} from '../models/catalog-summary.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {Item} from '../../models/item.model';
import {tap} from 'rxjs/operators';
import {Catalog} from '../../models/catalog.model';
import {ItemService} from '../../item-management/services/item.service';
import {CatalogAddRequest} from '../models/catalog-add-request.model';
import {UtilService} from '../../../../services/util.service';
import {CatalogUpdateRequest} from '../models/catalog-update-request.model';
import {CatalogUpdateResult} from '../models/catalog-update-result.model';
import {ItemUpdateRequest} from '../../item-management/models/item-update-request.model';
import {CommodityCode} from '../../../finance/models/commodity-code.model';
import {ExpandCollapseEditService} from '../../common/components/form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {CommodityCodeRef} from '../../models/commodity-code-ref.model';
import {CatalogItem} from '../../models/catalog-item.model';
import {SuggestedItem} from '../../models/suggested-item.model';
import {BuyerSellerAccountDTO} from '../../../order/models/buyer-seller-account-dto.model';
import {CatalogSourcing} from '../../models/catalog-sourcing.model';
import {SellerRef} from '../../../fulfillment/models/seller-ref.model';


@Injectable(
  {providedIn: 'root'}
)
export class CatalogService {

  public allCatalogSearchSummaries: Array<CatalogSummary> = [];
  public displayedCatalogSearchSummaries: Array<CatalogSummary> = [];
  public selectedCatalogSearchSummaries: Array<CatalogSummary> = [];
  public selectedCatalogSummary: CatalogSummary = new CatalogSummary();
  public catalogData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshCustomerCatalogDataRequired$ = new BehaviorSubject<boolean>(false);
  public areCatalogSummariesLoading: boolean = false;
  public addingCatalogRecordToCatalog: boolean = false;
  public editingCatalogRecord: boolean = false;
  public isCommodityEquipment: boolean = false;

  private _selectedCatalogItemRecord: CatalogItem = new CatalogItem();
  private _initialCatalogItemRecord: CatalogItem = new CatalogItem();

  public searchInput: string = '';
  public isSearchFromNavigation: boolean = false;

  public commodityList: Array<any> = [];

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              private expandCollapseEditService: ExpandCollapseEditService,
              private catalogSearchApiService: CatalogSearchApiService) {
    // Can we remove this? 12/8/2021
    // this.loadCommodityList();
  }

  get initialCatalogRecord(): CatalogItem {
    return this._initialCatalogItemRecord;
  }

  get selectedCatalogItemRecord(): CatalogItem {
    return this._selectedCatalogItemRecord;
  }

  set selectedCatalogItemRecord(value: CatalogItem) {
    this._selectedCatalogItemRecord = value;
    this._initialCatalogItemRecord = this.utilService.deepCopy(value);
  }


  public getCatalogUpdateRequest(updatedCatalogItem: CatalogItem): CatalogUpdateRequest {
    const request: CatalogUpdateRequest = new CatalogUpdateRequest();
    request.initialCatalogItemRecord = this._initialCatalogItemRecord;
    request.updatedCatalogItemRecord = updatedCatalogItem;
    request.initialCatalogItemRecord.item = this._initialCatalogItemRecord.item;
    request.updatedCatalogItemRecord.item = updatedCatalogItem.item;
    return request;
  }

  public displaySingleItem(catalogSummary: CatalogSummary): void {
    this.selectedCatalogSearchSummaries = [];
    // this.retrieveItem(catalogSummary, true);
  }

  public getCatalogSearchResultsAndAggregations(searchScope: string, searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.catalogSearchApiService.getCatalogSearchResultsAndAggregations(searchScope, searchInput);
  }

  public getNonCatalogPurchaseSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.catalogSearchApiService.getNonCatalogPurchaseSearchResults(searchInput);
  }

  public getOrderCatalogIds(searchResultIds: Array<string>) {
    return this.catalogSearchApiService.getOrderCatalogIds(searchResultIds);
  }

  public addItemToCatalog(id: string, newCatalogItem: Item) {
    return this.catalogSearchApiService.addItemToCatalog(id, newCatalogItem).pipe(
      tap(() => this.catalogData$.next(true))
    );
  }

  public getCatalogById(id: string) {
    return this.catalogSearchApiService.getCatalogById(id);
  }

  public getCatalogWithItemById(id: string) {
    return this.catalogSearchApiService.getCatalogWithItemById(id);
  }

  public addNewCatalogRecord(catalogAddRequest: CatalogAddRequest) {
    return this.catalogSearchApiService.addNewCatalogRecord(catalogAddRequest)
      .pipe(
        tap(() => {
          this.refreshCustomerCatalogDataRequired$.next(true);
        }));
  }

  public addCatalogRecord(catalog: Catalog) {
    return this.catalogSearchApiService.addCatalogRecord(catalog).pipe(
      tap(() =>
        this.refreshCustomerCatalogDataRequired$.next(true)
      ));
  }

  public updateCatalogRecord(customerItemSourcing: Catalog) {
    return this.catalogSearchApiService.updateCatalogRecord(customerItemSourcing).pipe(
      tap(() => this.refreshCustomerCatalogDataRequired$.next(true)
      ));
  }

  public applyCasingAndSubstitutionRules(text: string): Observable<string> {
    return this.catalogSearchApiService.applyCasingAndSubstitutionRules(text);
  }

  public updateLocalItemInformation(catalogUpdateRequest: CatalogUpdateRequest): Observable<CatalogUpdateResult> {
    return this.catalogSearchApiService.updateLocalItemInformation(catalogUpdateRequest);
  }

  public getCatalogItemCommodityCodeList(): Observable<Array<CommodityCode>> {
    return this.catalogSearchApiService.getCatalogItemCommodityCodeList();
  }

  public findExistingCatalogItems(manufacturerName: string, manufacturerPartNumber: string, ndc: string): Observable<Array<SuggestedItem>> {
    return this.catalogSearchApiService.findExistingCatalogItems(manufacturerName, manufacturerPartNumber, ndc);
  }

  public setNewCatalogState() {
    this.addingCatalogRecordToCatalog = true;
    this.editingCatalogRecord = false;
    this.selectedCatalogItemRecord = new CatalogItem();
    this.selectedCatalogItemRecord.item = new Item();
    this.selectedCatalogItemRecord.isActive = true;

    this.expandCollapseEditService.isCardBeingEdited = false;
    this.expandCollapseEditService.conflictDetails = [];
    // this.confirmingDelete = false;
    // this.isDeleted = false;
    // this.isCatalogInfoFormEnabled = true;
    // this.newCatalog = true;
    // this.addingToCatalog = true;
  }

  public resetStates(): void {
    this.addingCatalogRecordToCatalog = false;
    this.editingCatalogRecord = true;
    // this.selectedCatalogItemRecord = new CatalogItem();
    // this.selectedCatalogItemRecord.item = new Item();
    // this.selectedCatalogItemRecord.isActive = true;
    this.expandCollapseEditService.isCardBeingEdited = false;
    this.expandCollapseEditService.conflictDetails = [];
  }

  public loadCommodityList(): void {
    this.getCatalogItemCommodityCodeList()
      .subscribe((result) => {
        this.commodityList = [];
        result.forEach((code) => {
          const commodity: CommodityCode = code;
          if (!this.utilService.isNullOrUndefined(commodity.commodityClassName)) {
            const refValue: CommodityCodeRef = new CommodityCodeRef(commodity);
            this.commodityList.push({
              text: commodity.commodityClassName,
              value: commodity.id,
              ref: refValue,
              commodityCode: commodity,
            });
          }
        });
        this.commodityList.sort((left, right) => {
          if ((this.utilService.isNullOrUndefined(left)) && (this.utilService.isNullOrUndefined(right))) {
            return 0;
          }
          if (this.utilService.isNullOrUndefined(left)) {
            return -1;
          }
          if (this.utilService.isNullOrUndefined(right)) {
            return 1;
          }
          return left.text.localeCompare(right.text);
        });
      });
  }

  public applyFieldEditsToCatalogRecord(catalogRecord: CatalogItem): void {
    if (this.utilService.isNullOrUndefined(catalogRecord.item.shortItemDescription)) {
      catalogRecord.item.shortItemDescription = catalogRecord.shortDescription;
    }
    if (this.utilService.isNullOrUndefined(catalogRecord.item.longItemDescription)) {
      catalogRecord.item.longItemDescription = catalogRecord.longDescription;
    }
    this.logger.debug('catalogRecord.catalogItemIdentifier is ' + catalogRecord.catalogItemIdentifier);
    this.logger.debug('catalogRecord.item.enterpriseProductIdentifier is ' + catalogRecord.item.enterpriseProductIdentifier);
    if ((this.utilService.isNullOrUndefined(catalogRecord.catalogItemIdentifier)) &&
      (!this.utilService.isNullOrUndefined(catalogRecord.item.enterpriseProductIdentifier))) {
      this.logger.debug('setting catalogItemIdentifier to ' + catalogRecord.catalogItemIdentifier);
      catalogRecord.catalogItemIdentifier = catalogRecord.item.enterpriseProductIdentifier;
      this.logger.debug('setting catalogItemIdentifier to ' + catalogRecord.catalogItemIdentifier);
    }
  }

  public getCatalogCommodityResults(searchText: string): Observable<Array<any>> {
    return this.catalogSearchApiService.getCatalogCommodityResults(searchText);
  }

  public getCatalogProductGroupResults(searchText: string): Observable<Array<any>> {
    return this.catalogSearchApiService.getCatalogProductGroupResults(searchText);
  }

  public getCatalogProductSubstituteGroupResults(searchText: string): Observable<Array<any>> {
    return this.catalogSearchApiService.getCatalogProductSubstituteGroupResults(searchText);
  }

  public getCatalogSourcing(catalogItemIdentifier: string): Observable<CatalogSourcing> {
    return this.catalogSearchApiService.getCatalogSourcing(catalogItemIdentifier);
  }

  public getAuthorizedSellersForCurrentNode(): Observable<Array<BuyerSellerAccountDTO>> {
    return this.catalogSearchApiService.getAuthorizedSellersForCurrentNode();
  }

  public getSellerRefFromBuyerSellerAccount(buyerSellerAccount: BuyerSellerAccountDTO): Observable<SellerRef> {
    return this.catalogSearchApiService.getSellerRefFromBuyerSellerAccount(buyerSellerAccount);
  }

  public addCatalogSourcingRecord(catalogSourcingRecord: Catalog): Observable<Catalog> {
    return this.catalogSearchApiService.addCatalogSourcingRecord(catalogSourcingRecord);
  }
}
