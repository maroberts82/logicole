import {BehaviorSubject, Observable, of} from 'rxjs';
import {FundingCategory} from '../models/funding-category.model';
import {FundingNode} from '../models/funding-node.model';
import {FundingNodeConfig} from '../models/funding-node-config.model';
import {FundingSource} from '../models/funding-source.model';
import {FundingSourceContinuation} from '../models/funding-source-continuation.model';
import {Organization} from '@lc-app-models';
import {ProcessingBalance} from '../models/processing-balance.model';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {CommodityCode} from '../models/commodity-code.model';

export class FinanceAdminServiceMock {
  public readonly currentFiscalYear: string = '';
  public fundingSourceContinuation: FundingSourceContinuation;
  private readonly fundingSourceContinuation$ = new BehaviorSubject<FundingSourceContinuation>(null);
  private readonly isFundingSourceContinuation$ = new BehaviorSubject<boolean>(false);

  constructor() {
  }

  public getFundingSourceContinuation$(): Observable<FundingSourceContinuation> {
    return this.fundingSourceContinuation$;
  }

  public setFundingSourceContinuation(fundingSourceContinuation: FundingSourceContinuation) {
    return this.fundingSourceContinuation$.next(fundingSourceContinuation);
  }

  public getIsFundingSourceContinuation$(): Observable<boolean> {
    return this.isFundingSourceContinuation$;
  }

  public setIsFundingSourceContinuation(value: boolean) {
    this.isFundingSourceContinuation$.next(value);
  }

  public getActiveFundingSourceContinuation(): Observable<FundingSourceContinuation> {
    return of(new FundingSourceContinuation());
  }

  public getNewParentNode(): Observable<ProcessingBalance> { return of(new ProcessingBalance()); }

  public getAllowCreateFundingNodeConfigs(): Observable<FundingNodeConfig[]> {
    return of([new FundingNodeConfig()]);
  }

  public getFundingSourceList(): Observable<FundingSource[]> {
    return of([]);
  }

  public getAllFundingSourcesByFiscalYear(fiscalYear: string): Observable<FundingSource[]> {
    return of([]);
  }

  public getFundingSourceFiscalYears(): Observable<string[]> {
    return of([]);
  }

  public createFundingSource(fundingSource: FundingSource): Observable<FundingSource> {
    return of(new FundingSource());
  }

  public updateFundingSource(fundingSource: FundingSource): Observable<FundingSource> {
    return of(new FundingSource());
  }

  public updateNode(fund: FundingNode): Observable<{processingBalance: ProcessingBalance, detailFundingNodes: FundingNode[]}> {
    return of();
  }

  public getFundingParent(id: string): Observable<ProcessingBalance> {
    return of(new ProcessingBalance());
  }

  public getFundingSourceById(id: string): Observable<FundingSourceWrapper> {
    return of(new FundingSourceWrapper());
  }
  public getProjectCenterList(fundingSourceId: string): Observable<FundingNode[]> {
    return of([]);
  }

  public getDetailNodeList(fundingSourceId: string): Observable<FundingNode[]> {
    return of([]);
  }

  public getSiteList(): Observable<Organization[]> {
    return of([new Organization()]);
  }

  public getSubAllocationHoldersBySiteFundCode(
    selectedSite: string, mainAccountCode: string, fiscalYear: string, duration: number, fundCode: string) {
    return of([]);
  }

  public getFundCodesBySiteMac(selectedSite: string, mainAccountCode: string, fiscalYear: string, duration: number): Observable<string[]> {
    return of([]);
  }

  public getCommodityCodesByFinancialSystem(financialSystem: String): Observable<FundingCategory[]> {
    return of([new FundingCategory()]);
  }

  public getCommodityCodesForCurrentNode() {
    const list: Array<CommodityCode> = [];
    list.push(new CommodityCode());
    return new Promise<Array<CommodityCode>>(resolve => resolve(list));
  }

  public getFundingNodeConfigSubTypes(): Observable<String[]> {
    return of(['']);
  }

  public getAllFundingNodesByFiscalYear(fiscalYear: string): Observable<FundingNode[]> {
    return of([]);
  }

  public getAllFundingNodeFiscalYears(): Observable<string[]> {
    return of([]);
  }

  public removeFundingNodeFcc(selectedFundId: string, financialCommodityCode: string): Observable<FundingNode> {
    return of(new FundingNode());
  }

  public removeFundingChildFcc(selectedChildId: string, financialCommodityCode: string): Observable<FundingNode> {
    return of(new FundingNode());
  }

  public addFccToFundingNode(selectedFundId: string, selectedFundingCategory: FundingCategory): Observable<FundingNode> {
    return of(new FundingNode());
  }

  public addFccToFundingNodeChild(selectedChildId: string, selectedFundingCategory: FundingCategory): Observable<FundingNode> {
    return of(new FundingNode());
  }

  public retireFundingSource(): Observable<FundingSource> {
    return of(new FundingSource());
  }

  public unRetireFundingSource(): Observable<FundingSource> {
    return of(new FundingSource());
  }
}
