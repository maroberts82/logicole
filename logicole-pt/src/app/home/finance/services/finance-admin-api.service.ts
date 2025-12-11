import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';

import {ApiService} from '../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';

import {FunctionalArea} from '../models/functional-area.model';
import {FundCode} from '../models/fund-code.model';
import {FundingNode} from '../models/funding-node.model';
import {FundingNodeChild} from '../models/funding-node-child.model';
import {FundingNodeConfig} from '../models/funding-node-config.model';
import {FundingSourceContinuation} from '../models/funding-source-continuation.model';
import {FundingSourceFieldConfig} from '../models/funding-source-field-config.model';
import {ProcessingBalance} from '../models/processing-balance.model';
import {RefData} from '../models/ref-data.model';
import {FundingCategory} from '../models/funding-category.model';
import {Organization} from '@lc-app-models';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {FundingSource} from '../models/funding-source.model';
import {FinancialSystem} from '../models/financial-system.model';

@Injectable({
  providedIn: 'root'
})
export class FinanceAdminApiService extends ApiService {
  private serviceName: string = 'FinanceAdminApiService';
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.FINANCE_ADMIN_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public clearFundingSourceContinuation(fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return this.post(`clearFundingSourceContinuation`, fundingSourceContinuation);
  }

  public createFundingSourceContinuation(type: string, fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return this.post(`createFundingSourceContinuation?type=` + type, fundingSourceContinuation);
  }

  public extendFundingSourceContinuation(type: string,
                                         priorFundingSourceContinuationId: string,
                                         fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return this.post(`extendFundingSourceContinuation?type=${type}&priorId=${priorFundingSourceContinuationId}`, fundingSourceContinuation);
  }

  public getCurrentFiscalYear(): Observable<string> {
    return this.get(`getCurrentFiscalYear`);
  }

  public getSubAllocationHoldersBySiteFundCode(
    selectedSiteId: String, mainAccountCode: String, fiscalYear: String, duration: number, fundCode: String): Observable<string[]> {
    return this.get(`getSubAllocationHoldersBySiteFundCode?siteNodeId=${selectedSiteId}&mainAccountCode=${mainAccountCode}&fiscalYear=${fiscalYear}&duration=${duration}&fundCode=${fundCode}`);
  }

  public getFundCodesByFinancialSystem(financialSystemId: String): Observable<FundCode[]> {
    return this.get(`getFundCodesByFinancialSystem?financialSystemId=` + financialSystemId);
  }

  public getFundCodesBySiteMac(selectedSiteId: String, mainAccountCode: String, fiscalYear: String, duration: number): Observable<string[]> {
    return this.get(`getFundCodesBySiteMac?siteNodeId=${selectedSiteId}&mainAccountCode=${mainAccountCode}&fiscalYear=${fiscalYear}&duration=${duration}`);
  }

  public getDurationsBySiteMac(selectedSiteId: String, mainAccountCode: String): Observable<number[]> {
    return this.get(`getDurationsBySiteMac?siteNodeId=${selectedSiteId}&mainAccountCode=${mainAccountCode}`);
  }

  public getFinancialSystemFieldConfigList(financialSystemId: String): Observable<FundingSourceFieldConfig[]> {
    return this.get(`getFinancialSystemFieldConfigList?financialSystemId=` + financialSystemId);
  }

  public getFunctionalAreasByFinancialSystem(financialSystemId: String): Observable<FunctionalArea[]> {
    return this.get(`getFunctionalAreasByFinancialSystem?financialSystemId=` + financialSystemId);
  }

  public getMainAccountCodesBySite(selectedSiteId: String): Observable<string[]> {
    return this.get(`getMainAccountCodesBySite?siteNodeId=` + selectedSiteId);
  }

  public getMainAccountTypesBySiteMac(selectedSiteId: String, mainAccountCode: String): Observable<string[]> {
    return this.get(`getMainAccountTypesBySiteMac?siteNodeId=${selectedSiteId}&mainAccountCode=${mainAccountCode}`);
  }

  public getCommodityCodesByFinancialSystem(financialSystem: String): Observable<FundingCategory[]> {
    return this.get(`getCommodityCodesByFinancialSystem?financialSystem=${financialSystem}`);
  }

  public getCommodityCodesForCurrentNode() {
    return this.get('getCommodityCodesForCurrentNode');
  }

  public getActiveFundingSourceContinuation(): Observable<FundingSourceContinuation> {
    return this.get(`getActiveFundingSourceContinuation`);
  }

  public getFundingSourceContinuations(): Observable<FundingSourceContinuation[]> {
    return this.get(`getFundingSourceContinuations`);
  }

  public getFundingNodeConfigSubTypes(): Observable<string[]> {
    return this.get(`getSubTypesByFinancialSystems`);
  }

  public getFundingSourceById(id: string): Observable<FundingSourceWrapper> {
    return this.get('getFundingSourceById?id=' + id);
  }

  public getNewFundingSource(siteNodeId: string, type: string, subType: string): Observable<FundingSourceWrapper> {
    return this.get(`getNewFundingSource?siteNodeId=${siteNodeId}&type=${type}&subType=${subType}`);
  }

  public createFundingSource(fundingSourceWrapper: FundingSourceWrapper): Observable<FundingSource> {
    return this.post(`createFundingSource`, fundingSourceWrapper);
  }

  public updateFundingSource(fundingSourceWrapper: FundingSourceWrapper): Observable<FundingSource> {
    return this.post(`updateFundingSource`, fundingSourceWrapper);
  }

  public getAllFundingSources(fiscalYear: string): Observable<FundingSource[]> {
    return this.get(`getAllFundingSources?fiscalYear=` + fiscalYear);
  }

  public getAllFundingSourceFiscalYears(): Observable<string[]> {
    return this.get(`getAllFundingSourceFiscalYears`);
  }

  public updateNode(fund: FundingNode): Observable<ProcessingBalance> {
    return this.post(`updateFundingNode`, fund);
  }

  public getFundingNodesByFundingSource(fundingSourceId: string): Observable<FundingNode[]> {
    return this.get(`getFundingNodesByFundingSource?id=` + fundingSourceId);
  }

  public getFundingNodeById(id: string): Observable<ProcessingBalance> {
    return this.get('getFundingNodeById?id=' + id);
  }

  public getParentProcessingBalance(childId: string): Observable<ProcessingBalance> {
    return this.get('getParentProcessingBalance?childId=' + childId);
  }

  public getAllowCreateFundingNodeConfigs(): Observable<FundingNodeConfig[]> {
    return this.get(`getAllowCreateFundingNodeConfigs`);
  }

  public getFundingNodeConfigByType(financialSystemId: string, type: string, subType: string): Observable<FundingNodeConfig> {
    return this.get(`getFundingNodeConfigByType?financialSystemId=${financialSystemId}&type=${type}&subType=${subType}`);
  }

  public getAllFundingNodes(fiscalYear: string): Observable<FundingNode[]> {
    return this.get(`getAllFundingNodes?fiscalYear=` + fiscalYear);
  }

  public getAllFundingNodeFiscalYears(): Observable<string[]> {
    return this.get(`getAllFundingNodeFiscalYears`);
  }

  public createFundingNodeChild(id: string, childNode: FundingNodeChild): Observable<ProcessingBalance> {
    return this.post(`createFundingNodeChild?id=` + id, childNode);
  }

  public getNewParentNode(fundingSourceId: string): Observable<ProcessingBalance> {
    return this.get(`getNewParentNode?fundingSourceId=` + fundingSourceId);
  }

  public updateChildNode(id: string, fundingNodeChild: FundingNodeChild): Observable<ProcessingBalance> {
    return this.post(`updateFundingNodeChild?id=` + id, fundingNodeChild);
  }

  public getAvailableSiteNodes(): Observable<Organization[]> {
    return this.get(`getAvailableSiteNodes`);
  }

  public getFinancialSystemByNodeId(id: string): Observable<FinancialSystem> {
    return this.get(`getFinancialSystemByNodeId?nodeId=` + id);
  }

  public updateFundingSourceContinuation(fundingSourceContinuation: FundingSourceContinuation): Observable<FundingSourceContinuation> {
    return this.post(`updateFundingSourceContinuation`, fundingSourceContinuation);
  }

  public getFundingOrgsForCurrentNodeId(parentFinanceNodeId: string): Observable<FundingNode[]> {
    return this.get('getFundingOrgsForCurrentNodeId?parentNodeId=' + parentFinanceNodeId);
  }

  public retireFund(parent: FundingNode): Observable<ProcessingBalance> {
    return this.post(`retireFund`, parent);
  }

  public retireFundChild(child: FundingNodeChild): Observable<ProcessingBalance> {
    return this.post(`retireFund`, child);
  }

  public unretireFund(parent: FundingNode): Observable<ProcessingBalance> {
    return this.post(`unretireFund`, parent);
  }

  public unretireFundChild(child: FundingNodeChild): Observable<ProcessingBalance> {
    return this.post(`unretireFund`, child);
  }

  public removeFundingNodeFcc(selectedFundId: string, fcc: string): Observable<FundingNode> {
    return this.get('removeFundingNodeFcc?selectedFundId=' + selectedFundId + '&fcc=' + fcc);
  }

  public addFccToFundingNode(selectedFundId: string, selectedFundingCategory: FundingCategory): Observable<FundingNode>{
    return this.post('addFccToFundingNode?selectedFundId=' + selectedFundId , selectedFundingCategory);
  }

  public setDefaultFund(orgLabel: string, fundingChildId: string, resetFlag: string): Observable<FundingNode> {
    return this.get('setDefaultFund?orgId=' + orgLabel + '&fundingChildId=' + fundingChildId + '&resetFlag=' + resetFlag);
  }

  public retireFundingSource(id: string): Observable<FundingSource> {
    return this.get('retireFundingSource?id=' + id);
  }

  public expireFundingSource(id: string): Observable<FundingSource> {
    return this.get('expireFundingSource?id=' + id);
  }

  public unRetireFundingSource(id: string): Observable<FundingSource> {
    return this.get('unRetireFundingSource?id=' + id);
  }

  public createReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return this.post(`createReferenceData?collectionName=${collectionName}`, referenceData);
  }

  public updateReferenceData(collectionName: string, referenceData: Object): Observable<Object> {
    return this.post(`updateReferenceData?collectionName=${collectionName}`, referenceData);
  }

  public deleteReferenceData(collectionName: string, id: string): Observable<boolean> {
    return this.get(`deleteReferenceData?collectionName=${collectionName}&id=${id}`);
  }
}
