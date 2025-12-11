import { Injectable } from '@angular/core';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {Assemblage} from '../models/assemblage.model';
import {AssemblageItem} from '../models/assemblage-item.model';
import {AuthoritativeAssemblageProduct} from '../models/authoritative-assemblage-product.model';
import {AuthoritativeAssemblage} from '../models/authoritative-assemblage.model';
import {BuyerRef} from '../../order/models/buyer-ref.model';
import {AssemblageFinanceData} from '../models/assemblage-finance-data.model';
import {FundingNodeBalance} from '../../finance/models/funding-node-balance.model';
import {AssemblageBusinessEventInfo} from '../models/assemblage-business-event-info.model';

@Injectable({
  providedIn: 'root'
})
export class AssemblageApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSEMBLAGE_API, logger, http, authenticationService, loaderService);
  }

  public getAssemblages(identifier: String, increment: String, subAssemblage: String): Observable<Assemblage[]> {
    return this.get(`getAssemblages?identifier=${identifier}&increment=${increment}&subAssemblage=${subAssemblage}`);
  }

  public getAssemblageSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[], scannerMode: boolean, customerId: string) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.post(`getAssemblageSearchResults?scannerMode=${scannerMode}&customerId=${customerId}`, searchInput);
  }

  public getSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.post('getAuthoritativeAssemblageSearchResults', searchInput);
  }

  public getSearchResultsAndAggregationsForAssemblageCreate() {
    return this.post('getAuthoritativeAssemblageSearchResultsForAssemblageCreate', new SearchInput);
  }

  public getAssemblageFundSearchResultsAndAggregations(searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchCriteria = searchCriteria;
    return this.post(`getAssemblageFundSearchResults`, searchInput);
  }

  public addAssemblage(assemblage: Assemblage, buildControlNumbers: Array<string>, subAssemblages: Array<AuthoritativeAssemblage>, assemblageLocations: Array<string>,
                       assemblageItems: Array<AssemblageItem>): Observable<Assemblage> {
    const assemblageInfo = {
      'assemblage': assemblage,
      'buildControlNumbers': buildControlNumbers,
      'assemblageLocations': assemblageLocations,
      'subAssemblages': subAssemblages,
      'assemblageItems': assemblageItems
    };
    return this.post('addAssemblage', assemblageInfo, true);
  }

  public updateAssemblage(assemblage: Assemblage, regenerateInstance: boolean): Observable<Assemblage> {
    const assemblageInfo = {
      'assemblage': assemblage,
      'regenerateInstance': regenerateInstance
    };
    return this.post('updateAssemblage', assemblageInfo, true);
  }

  public updateAssemblages(assemblagesToUpdate: Assemblage[]) {
    return this.post('updateAssemblages', assemblagesToUpdate);
  }

  public addAssemblageItem(assemblageItem: AssemblageItem): Observable<AssemblageItem> {
    return this.post('addAssemblageItem', assemblageItem);
  }

  public updateAssemblageItem(assemblageItem: AssemblageItem): Observable<AssemblageItem> {
    return this.post('updateAssemblageItem', assemblageItem);
  }

  public deleteAssemblageItem(assemblageItem: AssemblageItem): Observable<AssemblageItem> {
    return this.post('deleteAssemblageItem', assemblageItem);
  }

  public saveEndItems(assemblageItems: AssemblageItem[]): Observable<AssemblageItem> {
    return this.post('saveEndItems', assemblageItems);
  }

  public getCurrentEndItems(id: String): Observable<AssemblageItem[]> {
    return this.get(`getCurrentEndItems?id=${id}`);
  }

  public saveSupportItems(assemblageItems: AssemblageItem[]): Observable<AssemblageItem> {
    return this.post('saveSupportItems', assemblageItems);
  }

  public getCurrentSupportItems(id: String): Observable<AssemblageItem[]> {
    return this.get(`getCurrentSupportItems?id=${id}`);
  }

  public getAssemblageById(id: String): Observable<Assemblage> {
    return this.get(`getAssemblageById?id=${id}`);
  }

  public getItemsByAssemblageId(id: String): Observable<AssemblageItem[]> {
    return this.get(`getItemsByAssemblageId?id=${id}`);
  }

  public getAssemblageReplenishmentItems(id: String, showDeferredItems: boolean, showCriticalItems: boolean, showDatedOnlyItems: boolean, critical: number, nonCritical: number, targetAmount: number) {
    return this.get(`getAssemblageReplenishmentItems?id=${id}&showDeferredItems=${showDeferredItems}&showCriticalItems=${showCriticalItems}&showDatedOnlyItems=${showDatedOnlyItems}&critical=${critical}&nonCritical=${nonCritical}&targetAmount=${targetAmount}`);
  }

  public getAssemblageReplenishmentItemsByExpirationDate(id: String, includeShortages: boolean, expirationDateStart: Date, expirationDateEnd: Date) {
    return this.get(`getAssemblageReplenishmentItemsByExpirationDate?id=${id}&includeShortages=${includeShortages}&expirationDateStart=${expirationDateStart}&expirationDateEnd=${expirationDateEnd}`);
  }

  public getAuthoritativeAssemblageByIdentifierAndIncrement(identifier: String, increment: String): Observable<AuthoritativeAssemblage[]> {
    return this.get(`getAuthoritativeAssemblageByIdentifierAndIncrement?identifier=${identifier}&increment=${increment}`);
  }

  public getAuthoritativeAssemblageProductsById(id: String): Observable<AuthoritativeAssemblageProduct[]> {
    return this.get(`getAuthoritativeAssemblageProductsById?id=${id}`);
  }
  public getCurrentUserOrgMilServiceId(): Observable<string>{
    return this.getText(`getCurrentUserOrgMilServiceId`);
  }

  public getItemsByEnterpriseProductIdOrDescription(buyerId: string, searchText: string): Observable<AssemblageItem[]> {
    return this.get(`getByEnterpriseProductIdOrDescription?id=${buyerId}&searchText=${searchText}`);
  }

  public getAncestryRecordsByCustomerItemIdentifierOrDescription(buyerId: string, searchText: string): Observable<AssemblageItem[]> {
    return this.get(`getAncestryRecordsByCustomerItemIdentifierOrDescription?id=${buyerId}&searchText=${searchText}`);
  }

  public getCustomersForCurrentUserSite(scope: string): Observable<Array<BuyerRef>>{
    return this.get(`getCustomersForCurrentUserSite?customerType=${scope}`);
  }

  public getNewAuthoritativeAssemblageIndicatorDays(): Observable<number>{
    return this.getText(`getNewAuthoritativeAssemblageIndicatorDays`);
  }

  public getItemCountByAssemblageId(id: String): Observable<string> {
    return this.get(`getItemCountByAssemblageId?id=${id}`);
  }

  public getCriticalItemCountByAssemblageId(id: String): Observable<string> {
    return this.get(`getCriticalItemCountByAssemblageId?id=${id}`);
  }

  public updateInventoryCycle(assemblage: Assemblage) {
    return this.post('updateInventoryCycle', assemblage);
  }

  public getSubAssemblageCount(identifier: String, increment: String, instance: String): Observable<number> {
    return this.get(`getSubAssemblageCount?identifier=${identifier}&increment=${increment}&instance=${instance}`);
  }

  public getAvailablePrimeSubItems(id: String): Observable<AssemblageItem[]> {
    return this.get(`getItemsAvailableForPrimeSub?id=${id}`);
  }

  public getCurrentSubItems(id: String): Observable<AssemblageItem[]> {
    return this.get(`getAssemblageItemsByPrimeItemId?id=${id}`);
  }

  public savePrimeSubItems(assemblageItems: AssemblageItem[]): Observable<AssemblageItem> {
    return this.post('savePrimeSubItems', assemblageItems);
  }

  public getAssemblageItemById(id: String): Observable<AssemblageItem> {
    return this.get(`getAssemblageItemById?id=${id}`);
  }

  public getAssemblageFinanceData(id: String, isLog: boolean): Observable<AssemblageFinanceData[]> {
    return this.get(`getAssemblageFinanceData?organizationId=${id}&isLog=${isLog}`);
  }

  public getLogOwnedFundBalances(directId: String, salesId: String): Observable<FundingNodeBalance[]> {
    return this.get(`getLogOwnedFundBalances?directId=${directId}&salesId=${salesId}`);
  }

  public getCustomerOwnedFundBalances(id: String): Observable<FundingNodeBalance[]> {
    return this.get(`getCustomerOwnedFundBalances?id=${id}`);
  }

  public getMaxFundingAvailableBalance(directId: String, salesId: String, expenseCenter: String): Observable<number> {
    return this.get(`getMaxFundingAvailableBalance?directId=${directId}&salesId=${salesId}&expenseCenter=${expenseCenter}`);
  }

  public saveBusinessEventHistory(assemblageBusinessEventInfo: AssemblageBusinessEventInfo) {
    return this.post('saveBusinessEventHistory', assemblageBusinessEventInfo);
  }

  public saveBusinessEventsHistory(businessEventInfoData: any[]) {
    return this.post('saveBusinessEventsHistory', businessEventInfoData);
  }

  public getAssemblageItemsByItemIdForInternalTransfer(id: String, assemblageId: String) {
    return this.get(`getAssemblageItemsByItemIdForInternalTransfer?id=${id}&assemblageId=${assemblageId}`);
  }

  public getAssemblageDashboardStats(): Observable<any> {
    return this.get(`getAssemblageDashboardStats`);
  }

  public getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(assemblageId: String, customerItemId: String, enterpriseProductId: String) {
    return this.get(`getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId?assemblageId=${assemblageId}&customerItemId=${customerItemId}&enterpriseProductId=${enterpriseProductId}`);
  }
}
