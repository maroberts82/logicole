import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {CatalogLookupApiService} from './catalog-lookup-api.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchInput} from '../../../../../models/search-input.model';
import {FundingCategory} from '../../../../finance/models/funding-category.model';
import {UtilService} from '../../../../../services/util.service';
import {Observable} from 'rxjs';
import {CatalogSearchType} from '../models/catalog-search-type.enum';
import {CommodityClass} from 'app/home/catalog/models/commodity-class.model';
import {SpecialHandling} from 'app/home/catalog/models/special-handling.model';
import {CommodityCodeRef} from 'app/home/catalog/models/commodity-code-ref.model';
import {AbiCollectionManagerApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-collection-manager-api.service';
import {CartApiService} from '../../../cart/services/cart-api.service';

@Injectable(
  {providedIn: 'root'}
)

export class CatalogLookupService {

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private catalogLookupApiService: CatalogLookupApiService,
              private abiCollectionManagerService: AbiCollectionManagerApiService,
              private cartApiService: CartApiService,
              private utilService: UtilService) {
  }

  public getCommodityClasses() {
    return this.catalogLookupApiService.getCommodityClasses();
  }

  public getCommodityClassRefs() {
    return this.catalogLookupApiService.getCommodityClassRefs();
  }

  public getFundingCategories(): Observable<FundingCategory[]> {
    return this.catalogLookupApiService.getFundingCategories();
  }

  public createCommodityClass(commodityClass: CommodityClass) {
    return this.catalogLookupApiService.createCommodityClass(commodityClass);
  }

  public updateCommodityClass(commodityClass: CommodityClass) {
    return this.catalogLookupApiService.updateCommodityClass(commodityClass);
  }

  public deleteCommodityClass(commodityClass: CommodityClass) {
    return this.catalogLookupApiService.deleteCommodityClass(commodityClass);
  }

  public getSpecialHandlings() {
    return this.catalogLookupApiService.getSpecialHandlings();
  }

  public createSpecialHandling(specialHandling: SpecialHandling) {
    return this.catalogLookupApiService.createSpecialHandling(specialHandling);
  }

  public updateSpecialHandling(specialHandling: SpecialHandling) {
    return this.catalogLookupApiService.updateSpecialHandling(specialHandling);
  }

  public deleteSpecialHandling(specialHandling: SpecialHandling) {
    return this.catalogLookupApiService.deleteSpecialHandling(specialHandling);
  }

  public getCollectionData(collectionName: string, collectionQueryObject: string) {
    return this.abiCollectionManagerService.getCollectionData(collectionName, collectionQueryObject);
  }

  public upsertCollectionRecord(collectionName: string, recordToUpdateJson: string) {
    return this.abiCollectionManagerService.upsertCollectionRecord(collectionName, recordToUpdateJson);
  }

  public deleteCollectionRecord(collectionName: string, recordId: string) {
    return this.abiCollectionManagerService.deleteCollectionRecord(collectionName, recordId);
  }

  public getBuyerSellerAccountListByBuyerId() {
    return this.catalogLookupApiService.getBuyerSellerAccountListByBuyerId();
  }

  public getCatalogAndNonCatalogSearchResults(searchText: string, searchType: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    if (searchType === CatalogSearchType.CUSTOMER_CATALOG){
      return this.cartApiService.getCatalogSearch(searchInput);
    } else {
      return this.catalogLookupApiService.getCatalogAndNonCatalogSearchResults(searchInput);
    }
  }

  public getCatalogSearch(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.cartApiService.getCatalogSearch(searchInput);
  }

  public getNonCatalogPurchaseSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.catalogLookupApiService.getNonCatalogPurchaseSearchResults(searchInput);
  }

  public setCommodityCode(fundingCategory: FundingCategory) {
    let selectedCommodityCodeRef = new CommodityCodeRef();
    if (!this.utilService.isNullOrUndefined(fundingCategory.commodityCodeRef)) {
      selectedCommodityCodeRef = fundingCategory.commodityCodeRef;
    } else if (!this.utilService.isNullOrUndefined(fundingCategory)) {
      selectedCommodityCodeRef.code = fundingCategory.financialCommodityCode;
      selectedCommodityCodeRef.type = fundingCategory.financialCommodityCodeType;
      selectedCommodityCodeRef.name = fundingCategory.name;
      selectedCommodityCodeRef.commodityType = fundingCategory.objectClassCode;
    }
    return selectedCommodityCodeRef;
  }

}
