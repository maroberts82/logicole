import {Injectable} from '@angular/core';
import {BehaviorSubject, forkJoin, Observable} from 'rxjs';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {FinanceAdminApiService} from './finance-admin-api.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FundingCategory} from '../models/funding-category.model';
import {FundingNode} from '../models/funding-node.model';
import {FundingNodeConfig} from '../models/funding-node-config.model';
import {FundingSource} from '../models/funding-source.model';
import {Organization} from '../../../models/organization.model';
import {ProcessingBalance} from '../models/processing-balance.model';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {UtilService} from '../../../services/util.service';
import {FundingNodeChild} from '../models/funding-node-child.model';
import {FundingSourceContinuation} from '../models/funding-source-continuation.model';

@Injectable({
  providedIn: 'root'
})
export class FinanceAdminService {
  // Do not add State in the service, maintain state in the component, if needed create a "Subject" and listen to it from the components that are interested.
  private readonly fundingSourceFiscalYear$ = new BehaviorSubject<string>('');
  public readonly refreshFundingSources$ = new BehaviorSubject<boolean>(false);
  public readonly refreshFundingNodes$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public readonly refreshDetails$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public readonly fundingNodeEdits$ = new BehaviorSubject<FundingNode>(null);
  public readonly fundingNodeChildEdits$ = new BehaviorSubject<FundingNodeChild>(null);
  public readonly durationCompleted$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public readonly currentFiscalYear: string;
  public readonly fundingChildDisplay: string = 'Expense Center';
  public readonly fundingNodeDisplay: string = 'Project Center';
  public readonly fundingSourceDisplay: string = 'Funding Source';
  private readonly fundingSourceContinuation$ = new BehaviorSubject<FundingSourceContinuation>(null);
  private readonly isFundingSourceContinuation$ = new BehaviorSubject<boolean>(false);
  constructor(private logger: LoggerService,
              public orderBy: ArraySortPipePipe,
              public financeAdminApiService: FinanceAdminApiService,
              private notificationService: NotificationService,
              private utils: UtilService) {
    this.logger.info('finance admin service starting');
    this.currentFiscalYear = String(this.utils.getFiscalYear());
  }

  public getFundingSourceContinuation$(): Observable<FundingSourceContinuation> {
    return this.fundingSourceContinuation$;
  }

  public setFundingSourceContinuation(fundingSourceContinuation: FundingSourceContinuation) {
    this.fundingSourceContinuation$.next(fundingSourceContinuation);
  }

  public getIsFundingSourceContinuation$(): Observable<boolean> {
    return this.isFundingSourceContinuation$;
  }

  public setIsFundingSourceContinuation(value: boolean) {
    this.isFundingSourceContinuation$.next(value);
  }

  public getActiveFundingSourceContinuation(): Observable<FundingSourceContinuation> {
    this.logger.debug(`getActiveFundingSourceContinuation`);
    return this.financeAdminApiService.getActiveFundingSourceContinuation();
  }

  public getFundingSourceFiscalYear(): string {
    return this.fundingSourceFiscalYear$.getValue();
  }

  public getAllowCreateFundingNodeConfigs(): Observable<FundingNodeConfig[]> {
    return this.financeAdminApiService.getAllowCreateFundingNodeConfigs();
  }

  public getFundingSourceList(): Observable<FundingSource[]> {
    const fiscalYear = this.getFundingSourceFiscalYear();
    return (fiscalYear)
      ? this.getAllFundingSourcesByFiscalYear(fiscalYear)
      : this.getAllFundingSourcesByFiscalYear(this.currentFiscalYear);
  }

  public getAllFundingSourcesByFiscalYear(fiscalYear: string): Observable<FundingSource[]> {
    this.fundingSourceFiscalYear$.next(fiscalYear);
    return this.financeAdminApiService.getAllFundingSources(fiscalYear);
  }

  public getFundingSourceFiscalYears(): Observable<string[]> {
    return this.financeAdminApiService.getAllFundingSourceFiscalYears();
  }

  public getNewParentNode(fundingSourceId: string): Observable<ProcessingBalance> {
    this.logger.debug(`getNewParentNode`);
    return this.financeAdminApiService.getNewParentNode(fundingSourceId);
  }

  public createFundingSource(fundingSourceWrapper: FundingSourceWrapper): Observable<FundingSource> {
    this.logger.debug(`createFundingSource`);
    return this.financeAdminApiService.createFundingSource(fundingSourceWrapper);
  }

  public updateFundingSource(fundingSourceWrapper: FundingSourceWrapper): Observable<FundingSource> {
    this.logger.debug(`updateFundingSource`);
    return this.financeAdminApiService.updateFundingSource(fundingSourceWrapper);
  }

  public updateNode(fundingNode: FundingNode, fundingSourceId: string): Observable<{processingBalance: ProcessingBalance, detailFundingNodes: FundingNode[]}> {
    this.logger.debug(`updateNode`);
    return forkJoin({
          processingBalance: this.financeAdminApiService.updateNode(fundingNode),
          detailFundingNodes: this.getProjectCenterList(fundingSourceId),
        });
  }

  public getFundingNodeById(id: string): Observable<ProcessingBalance> {
    this.logger.debug(`getFundingNodeById`);
    return this.financeAdminApiService.getFundingNodeById(id);
  }

  public getFundingSourceById(id: string): Observable<FundingSourceWrapper> {
    this.logger.debug(`getFundingSourceById`);
    return this.financeAdminApiService.getFundingSourceById(id);
  }

  public getProjectCenterList(fundingSourceId: string): Observable<FundingNode[]>  {
    this.logger.debug(`getProjectCenterList`);
    return this.financeAdminApiService.getFundingNodesByFundingSource(fundingSourceId);
  }

  public getDetailNodeList(fundingSourceId: string): Observable<FundingNode[]> {
    this.logger.debug(`getDetailNodeList`);
    return this.financeAdminApiService.getFundingNodesByFundingSource(fundingSourceId);
  }

  public getSiteList(): Observable<Organization[]> {
    this.logger.debug(`getSiteList`);
    return this.financeAdminApiService.getAvailableSiteNodes();
  }

  public getSubAllocationHoldersBySiteFundCode(
    selectedSite: string, mainAccountCode: string, fiscalYear: string, duration: number, fundCode: string): Observable<string[]> {
    return this.financeAdminApiService.getSubAllocationHoldersBySiteFundCode(
      selectedSite, mainAccountCode, fiscalYear, duration, fundCode);
  }

  public getFundCodesBySiteMac(selectedSite: string, mainAccountCode: string, fiscalYear: string, duration: number): Observable<string[]> {
    return this.financeAdminApiService.getFundCodesBySiteMac(selectedSite, mainAccountCode, fiscalYear, duration);
  }

  public getCommodityCodesByFinancialSystem(financialSystem: String): Observable<FundingCategory[]> {
    return this.financeAdminApiService.getCommodityCodesByFinancialSystem(financialSystem);
  }

  public getCommodityCodesForCurrentNode() {
    return this.financeAdminApiService.getCommodityCodesForCurrentNode()
      .toPromise().then((result) => {
        return result;
      });
  }

  public getFundingNodeConfigSubTypes(): Observable<string[]> {
    return this.financeAdminApiService.getFundingNodeConfigSubTypes();
  }

  public getAllFundingNodesByFiscalYear(fiscalYear: string): Observable<FundingNode[]> {
    return this.financeAdminApiService.getAllFundingNodes(fiscalYear);
  }

  public getAllFundingNodeFiscalYears(): Observable<string[]> {
    return this.financeAdminApiService.getAllFundingNodeFiscalYears();
  }

  public getFundingOrgsForCurrentNodeId(id: string) {
    return this.financeAdminApiService.getFundingOrgsForCurrentNodeId(id);
  }

  public removeFundingNodeFcc(selectedFundId: string, financialCommodityCode: string): Observable<FundingNode> {
    return this.financeAdminApiService.removeFundingNodeFcc(selectedFundId, financialCommodityCode);
  }

  public addFccToFundingNode(selectedFundId: string, selectedFundingCategory: FundingCategory): Observable<FundingNode> {
    this.logger.debug(`addFccToFundingNode`);
    return this.financeAdminApiService.addFccToFundingNode(selectedFundId, selectedFundingCategory);
  }

  public retireFundingSource(fundingSource: FundingSource): Observable<FundingSource> {
    return this.financeAdminApiService.retireFundingSource(fundingSource.id);
  }

  public unRetireFundingSource(fundingSource: FundingSource): Observable<FundingSource> {
    return this.financeAdminApiService.unRetireFundingSource(fundingSource.id);
  }

  public expireFundingSource(fundingSource: FundingSource): Observable<FundingSource> {
    return this.financeAdminApiService.expireFundingSource(fundingSource.id);
  }
}
