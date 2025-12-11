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
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {FundingNodeChild} from '../models/funding-node-child.model';


export class FinanceAdminApiServiceMock {

  public clearFundingSourceContinuation(fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return of();
  }

  public createFundingSourceContinuation(type: string, fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return of();
  }

  public extendFundingSourceContinuation(type: string,
                                         priorFundingSourceContinuationId: string,
                                         fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return of();
  }

  public getCurrentFiscalYear() {
    return of();
  }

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

  public getFinancialSystems(): Observable<FinancialSystem[]> {
    return of([]);
  }

  public getFinancialSystemFieldConfigList(financialSystem: String): Observable<FundingSourceFieldConfig[]> {
    return of([]);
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

  public getMemorandumReasons(): Observable<MemorandumReason[]> {
    return of([]);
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

  public getActiveFundingSourceContinuation(): Observable<FundingSourceContinuation> {
    return of();
  }

  public getFundingSourceContinuations(): Observable<FundingSourceContinuation[]> {
    return of([]);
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

  public getFundingSourceById(id: string): Observable<FundingSource> {
    return of();
  }

  public getNewFundingSource(siteNodeId: string, type: string, subType: string): Observable<FundingSource> {
    return of();
  }

  public createFundingSource(fundingSourceWrapper: FundingSourceWrapper) {
    return of();
  }

  public updateFundingSource(fundingSourceWrapper: FundingSourceWrapper) {
    return of();
  }

  public getAllFundingSources(fiscalYear: string) {
    return of();
  }

  public getAllFundingSourceFiscalYears() {
    return of();
  }

  public updateNode(fund: FundingNode) {
    return of();
  }

  public getFundingNodesByFundingSource(fundingSourceId: string) {
    return of();
  }

  public getFundingNodeById(id: string): Observable<ProcessingBalance> {
    return of();
  }

  public getParentProcessingBalance(childId: string): Observable<ProcessingBalance> {
    return of();
  }

  public getAllowCreateFundingNodeConfigs() {
    return of();
  }

  public getFundingNodeConfigByType(financialSystem: string, type: string, subType: string): Observable<FundingNodeConfig> {
    return of();
  }

  public getAllFundingNodes(fiscalYear: string) {
    return of();
  }

  public getAllFundingNodeFiscalYears() {
    return of();
  }

  public getRefDataListByModule(module: string):  Observable<RefData[]> {
    return of([]);
  }

  public getRefDataDetail(collectionName: string): Observable<[]> {
    return of();
  }

  public createFundingNodeChild(id: string, childNode: FundingNodeChild): Observable<ProcessingBalance> {
    return of();
  }

  public getNewParentNode(fundingSourceId: string): Observable<ProcessingBalance> {
    return of();
  }

  public updateChildNode(id: string, fundingNodeChild: FundingNodeChild) {
    return of();
  }

  public getAvailableSiteNodes() {
    return of();
  }

  public getFinancialSystemByNodeId(id: string) {
    return of();
  }

  public updateFundingSourceContinuation(fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return of();
  }

  public getBuyersForCurrentNode(parentFinanceNodeId: string) {
    return of();
  }

  public retireFund(parent: FundingNode): Observable<ProcessingBalance> {
    return of();
  }

  public unretireFund(parent: FundingNode): Observable<ProcessingBalance> {
    return of();
  }

  public removeFundingNodeFcc(selectedFundId: string, fcc: string){
    return of();
  }

  public removeFundingChildFcc(selectedChildId: string, fcc: string){
    return of();
  }

  public addFccToFundingNode(selectedFundId: string, selectedFundingCategory: FundingCategory){
    return of();
  }

  public addFccToFundingNodeChild(selectedChildId: string, selectedFundingCategory: FundingCategory){
    return of();
  }

  public setDefaultFund(orgLabel: string, fundingChildId: string, resetFlag: string){
    return of();
  }

  public getParentNameFromChildID(childId: string) {
    return of();
  }

  public retireFundingSource(id: string) {
    return of();
  }

  public unRetireFundingSource(id: string) {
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
}
