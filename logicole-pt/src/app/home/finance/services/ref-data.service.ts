import {Injectable} from '@angular/core';
import {MainAccountCode} from '../models/main-account-code.model';
import {RefData} from '../models/ref-data.model';
import {Observable} from 'rxjs';
import {BudgetLineItem} from '../models/budget-line-item.model';
import {map} from 'rxjs/operators';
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
import {RefDataCollectionNames} from '../enums/ref-data-collection-names.enum';
import {FinanceReferenceDataApiService} from './finance-reference-data-api.service';

@Injectable({
  providedIn: 'root'
})
export class RefDataService {
  private selectedRefListItemId: any;
  public collectionName: string;

  constructor(public financeReferenceDataApiService: FinanceReferenceDataApiService) {
  }

  public setSelectedRefListItemId(value: RefData): void {
    this.selectedRefListItemId = value.id;
  }

  public getRefDataListByModule(module: string): Observable<RefData[]> {
    return this.financeReferenceDataApiService.getRefDataListByModule(module);
  }

  public getRefDataListByCollectionName(name: string): Observable<RefData> {
    return this.financeReferenceDataApiService.getRefDataListByCollectionName(name);
  }

  public getAccountingClassifications(): Observable<BudgetLineItem[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.ACCOUNTING_CLASSIFICATION);
  }

  public getBudgetLineItems(): Observable<BudgetLineItem[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.BUDGET_LINE_ITEM);
  }

  public getCommodityCodes(): Observable<CommodityCode[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.COMMODITY_CODE).pipe(
      map( (items: Array<CommodityCode>) => {
        return items;
      }));
  }

  public getCostCenters(): Observable<CostCenter[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.COST_CENTER).pipe(
      map( (items: Array<CostCenter>) => {
        return items;
      }));
  }

  public getFinancialSystems(): Observable<FinancialSystem[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.FINANCIAL_SYSTEM).pipe(
      map( (items: Array<FinancialSystem>) => {
        return items;
      }));
  }

  public getForeignCurrencies(): Observable<ForeignCurrency[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.FOREIGN_CURRENCY).pipe(
      map( (items: Array<ForeignCurrency>) => {
        return items;
      }));
  }

  public getFundCodes(): Observable<FundCode[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.FUND_CODE).pipe(
      map( (items: Array<FundCode>) => {
        return items;
      }));
  }

  public getFundUsageTypes(): Observable<FundUsageType[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.FUND_USAGE_TYPE).pipe(
      map( (items: Array<FundUsageType>) => {
        return items;
      }));
  }

  public getMainAccountCodeLookups(): Observable<MainAccountCode[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.MAIN_ACCOUNT_CODE).pipe(
      map( (items: Array<MainAccountCode>) => {
        return items;
      }));
  }

  public getMainAccountTypes(): Observable<MainAccountType[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.MAIN_ACCOUNT_TYPE).pipe(
      map( (items: Array<MainAccountType>) => {
        return items;
      }));
  }

  public getSalesCodeTypes(): Observable<SalesCodeType[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.SALES_CODE_TYPE).pipe(
      map( (items: Array<SalesCodeType>) => {
        return items;
      }));
  }

  public getSubAllocationHolders(): Observable<SubAllocationHolder[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.SUB_ALLOCATION_HOLDER).pipe(
      map( (items: Array<SubAllocationHolder>) => {
        return items;
      }));
  }

  public getSubClasses(): Observable<SubClass[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.SUB_CLASS).pipe(
      map( (items: Array<SubClass>) => {
        return items;
      }));
  }

  public getTreasuryDepartments(): Observable<TreasuryDepartment[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(RefDataCollectionNames.TREASURY_DEPARTMENT).pipe(
      map( (items: Array<TreasuryDepartment>) => {
        return items;
      }));
  }

  public getRefDataDetail(collectionName: string): Observable<Object[]> {
    return this.financeReferenceDataApiService.getRefDataDetail(collectionName);
  }

  public createReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return this.financeReferenceDataApiService.createReferenceData(collectionName, referenceData);
  }

  public updateReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return this.financeReferenceDataApiService.updateReferenceData(collectionName, referenceData);
  }

  public deleteReferenceData(collectionName: string, id: string): Observable<boolean> {
    return this.financeReferenceDataApiService.deleteReferenceData(collectionName, id);
  }
}
