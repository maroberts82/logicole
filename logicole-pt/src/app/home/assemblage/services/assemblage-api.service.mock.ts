import {Observable, of} from 'rxjs';
import {AssemblageItem} from '../models/assemblage-item.model';
import {CatalogRef} from '../../catalog/models/catalog-ref.model';
import {AssemblageRef} from '../models/assemblage-ref.model';
import {DeferredRef} from '../models/deferred-ref.model';
import {ItemRef} from '../../catalog/models/item-ref.model';
import {CriticalRef} from '../models/critical-ref.model';
import {CommingledRef} from '../models/commingled-ref.model';
import {BuyerRef} from '../../order/models/buyer-ref.model';
import {AssemblageFinanceData} from '../models/assemblage-finance-data.model';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchResult} from '../../../models/search-result.model';
import {SearchInput} from '../../../models/search-input.model';
import {Assemblage} from '../models/assemblage.model';
import {AuthoritativeAssemblageProduct} from '../models/authoritative-assemblage-product.model';

export class AssemblageApiServiceMock {

  public assemblageItems: AssemblageItem[];

  constructor() {
    this.assemblageItems = [new AssemblageItem({
      id: '123',
      assemblageRef: new AssemblageRef(),
      minimumQuantityAllowance: 10,
      itemRef: new ItemRef({id: '123', isHazardous: false, enterpriseProductIdentifier: '123', shortItemDescription: 'desc'} as ItemRef),
      isCommingled: true,
      commingledRef: new CommingledRef({id: '123', commingledCode: 'C'} as CommingledRef),
      commingledNote: 'Commingled Note',
      commingledQuantity: 1,
      isCritical: true,
      criticalRef: new CriticalRef({id: '123', criticalCode: 'C1'} as CriticalRef),
      criticalQuantity: 1,
      criticalNote: 'Critical Note',
      idDeferred: true,
      deferredRef: new DeferredRef({id: '123', deferredCode: 'D1'} as DeferredRef),
      deferredNote: 'Deferred Note',
      deferredQuantity: 3,
      catalogRef: new CatalogRef({id: '123', enterpriseProductIdentifier: '123', sellerPackageQuantity: 1, sellerPackageUnit: 'EA', price: 123} as CatalogRef)})];
  }

  public getItemsByAssemblageId(id: String): Observable<AssemblageItem[]> {
    return of([new AssemblageItem()]);
  }

  public getItemsByEnterpriseProductIdOrDescription(searchText: string): Observable<AssemblageItem[]> {
    return of([new AssemblageItem()]);
  }

  public getCurrentUserOrgMilServiceId(): Observable<string>{
    return of('');
  }

  public getNewAuthoritativeAssemblageIndicatorDays(): Observable<number>{
    return of(1);
  }

  public getSubAssemblageCount(identifier: String, increment: String): Observable<number> {
    return of(1);
  }

  public getCustomersForCurrentUserSite(scope: string): Observable<Array<BuyerRef>>{
    return of(new Array());
  }

  public getLogOwnedFinanceData(id: String): Observable<AssemblageFinanceData> {
    const assemblageFinanceData: AssemblageFinanceData = new AssemblageFinanceData();
    assemblageFinanceData.direct = new FundingNodeRef();
    assemblageFinanceData.sales = new FundingNodeRef();

    return of(assemblageFinanceData);
  }

  public getAssemblageFundSearchResultsAndAggregations(searchCriteria: SearchCriterion[], customerId: string) {
    const searchInput = new SearchInput();
    searchInput.searchCriteria = searchCriteria;
    return of(new SearchResult().results.push(new Assemblage()));
  }

  public getAssemblageSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[], scannerMode: boolean, customerId: string) {
    return of(new SearchResult().results.push(new Assemblage()));
  }

  public getAuthoritativeAssemblageProductsById(id: String): Observable<AuthoritativeAssemblageProduct[]> {
    return of([new AuthoritativeAssemblageProduct()]);
  }

  public getItemCountByAssemblageId(id: String): Observable<string> {
    return of('');
  }

  public getCriticalItemCountByAssemblageId(id: String): Observable<string> {
    return of('');
  }
}
