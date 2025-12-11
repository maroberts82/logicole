import {Observable, of} from 'rxjs';
import {FundingSourceContinuation} from '../models/funding-source-continuation.model';
import {FundingCategory} from '../models/funding-category.model';
import {ProcessingBalance} from '../models/processing-balance.model';
import {FundingNode} from '../models/funding-node.model';
import {RefData} from '../models/ref-data.model';
import {FundingNodeConfig} from '../models/funding-node-config.model';
import {FundingSource} from '../models/funding-source.model';
import {SubClass} from '../models/sub-class.model';
import {CommodityCode} from '../models/commodity-code.model';
import {SalesCodeType} from '../models/sales-code-type.model';
import {MemorandumReason} from '../models/memorandum-reason.model';
import {MainAccountType} from '../models/main-account-type.model';
import {ForeignCurrency} from '../models/foreign-currency.model';
import {FunctionalArea} from '../models/functional-area.model';
import {FundingSourceFieldConfig} from '../models/funding-source-field-config.model';
import {FinancialSystem} from '../models/financial-system.model';
import {BudgetLineItem} from '../models/budget-line-item.model';
import {FundCode} from '../models/fund-code.model';
import {MainAccountCode} from '../models/main-account-code.model';
import {LineOfAccountingTemplate} from '../models/line-of-accounting-template.model';
import {AccountingClassificationRef} from '../models/accounting-classification-ref.model';
import {CostCenterRef} from '../models/cost-center-ref.model';


export class FinanceReferenceDataApiServiceMock {

  public getSubAllocationHoldersBySiteFundCode(
    selectedSiteId: String, mainAccountCode: String, fiscalYear: String, duration: number, fundCode: String) {
    return of();
  }

  public getFundCodesByFinancialSystem(financialSystemId: String): Observable<FundCode[]> {
    return of([]);
  }

  public getFundCodesBySiteMac(selectedSiteId: String, mainAccountCode: String, fiscalYear: String, duration: number) {
    return of();
  }

  public getBudgetLineItems(): Observable<BudgetLineItem[]>{
    return of([]);
  }

  public getDurationsBySiteMac(selectedSiteId: String, mainAccountCode: String) {
    return of();
  }

  public getFunctionalAreasByFinancialSystem(financialSystem: String): Observable<FunctionalArea[]> {
    return of([]);
  }

  public getForeignCurrencies(): Observable<ForeignCurrency[]> {
    return of([]);
  }

  public getMainAccountCodes(): Observable<MainAccountCode[]> {
    return of([]);
  }

  public getMainAccountCodesBySite(selectedSiteId: String) {
    return of();
  }

  public getMainAccountTypeCodes(): Observable<MainAccountType[]> {
    return of([]);
  }

  public getMainAccountTypesBySiteMac(selectedSiteId: String, mainAccountCode: String) {
    return of();
  }

  public getSalesCodeTypes(): Observable<SalesCodeType[]> {
    return of([]);
  }

  public getCommodityCodes(): Observable<CommodityCode[]> {
    return of([]);
  }

  public getCommodityCodesByFinancialSystem(financialSystem: String): Observable<FundingCategory[]> {
    return of();
  }

  public getCommodityCodesForCurrentNode() {
    return of();
  }

  public getFundUsageTypes() {
    return of();
  }

  public getFundingNodeConfigSubTypes() {
    return of();
  }

  public getSubClasses(): Observable<SubClass[]> {
    return of([]);
  }

  public getFundingNodeConfigByType(financialSystem: string, type: string, subType: string): Observable<FundingNodeConfig> {
    return of();
  }

  public getRefDataListByModule(module: string):  Observable<RefData[]> {
    return of([]);
  }

  public getRefDataDetail(collectionName: string): Observable<[]> {
    return of();
  }

  public addBudgetLineItem(budgetLineItem: BudgetLineItem): Observable<BudgetLineItem[]> {
    return of([]);
  }

  public updateBudgetLineItem(budgetLineItem: BudgetLineItem): Observable<BudgetLineItem[]> {
    return of([]);
  }

  public deleteBudgetLineItem(budgetLineItem: BudgetLineItem): Observable<boolean> {
    return of(false);
  }

  public getRefDataListByCollectionName(name: string): Observable<RefData> {
    return of();
  }

  public getLineOfAccountingFromTemplate(financialSystemId: string, fundIdentificationCode: string, fiscalYear: string): Observable<LineOfAccountingTemplate[]> {
    return of([]);
  }

  public getAccountingClassificationsFromTemplate(financialSystemId: string, fundIdentificationCode: string, fiscalYear: string): Observable<AccountingClassificationRef[]> {
    return of([]);
  }

  public getCostCentersFromTemplate(financialSystemId: string, fundIdentificationCode: string, fiscalYear: string, accountingClassificationCode: string): Observable<CostCenterRef[]> {
    return of([]);
  }
}
