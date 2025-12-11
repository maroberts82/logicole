import {MainAccountCode} from '../models/main-account-code.model';
import {RefData} from '../models/ref-data.model';
import {Observable, of} from 'rxjs';
import {BudgetLineItem} from '../models/budget-line-item.model';
import {CommodityCode} from '../models/commodity-code.model';
import {CostCenter} from '../models/cost-center.model';
import {FinancialSystem} from '../models/financial-system.model';
import {ForeignCurrency} from '../models/foreign-currency.model';
import {FundCode} from '../models/fund-code.model';
import {FundUsageType} from '../models/fund-usage-type.model';
import {MainAccountType} from '../models/main-account-type.model';
import {SalesCodeType} from '../models/sales-code-type.model';
import {SubAllocationHolder} from '../models/sub-allocation-holder.model';
import {SubClass} from '../models/sub-class.model';
import {TreasuryDepartment} from '../models/treasury-department.model';

export class RefDataServiceMock {
  public collectionName: string;

  public setSelectedRefListItemId(value: RefData): void {

  }

  public getMainAccountCodes() {

  }

  public getRefDataListByModule(module: string): Observable<RefData[]> {
    return of([]);
  }

  public getRefDataListByCollectionName(name: string): Observable<RefData> {
    return of();
  }

  public getBudgetLineItems(): Observable<BudgetLineItem[]> {
    return of([]);
  }

  public getCommodityCodes(): Observable<CommodityCode[]> {
    return of([]);
  }

  public getCostCenters(): Observable<CostCenter[]> {
    return of([]);
  }

  public getFinancialSystems(): Observable<FinancialSystem[]> {
    return of([]);
  }

  public getForeignCurrencies(): Observable<ForeignCurrency[]> {
    return of([]);
  }

  public getFundCodes(): Observable<FundCode[]> {
    return of([]);
  }

  public getFundUsageTypes(): Observable<FundUsageType[]> {
    return of([]);
  }

  public getMainAccountCodeLookups(): Observable<MainAccountCode[]> {
    return of([]);
  }

  public getMainAccountTypes(): Observable<MainAccountType[]> {
    return of([]);
  }

  public getSalesCodeTypes(): Observable<SalesCodeType[]> {
    return of([]);
  }

  public getSubAllocationHolders(): Observable<SubAllocationHolder[]> {
    return of([]);
  }

  public getSubClasses(): Observable<SubClass[]> {
    return of([]);
  }

  public getTreasuryDepartments(): Observable<TreasuryDepartment[]> {
    return of([]);
  }

  public getRefDataDetail(collectionName: string): Observable<Object[]> {
    return of([]);
  }

  public createReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return of();
  }

  public deleteReferenceData(collectionName: string, id: string): Observable<boolean> {
    return of(true);
  }

  public updateReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return of();
  }
}
