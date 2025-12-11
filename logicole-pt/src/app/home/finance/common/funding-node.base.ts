import {Directive, OnInit} from '@angular/core';
import {Observable} from 'rxjs';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FinanceBase} from './finance.base';
import {LoggerService} from '@lc-logger-service';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {FundingNode} from '../models/funding-node.model';
import {ProcessingBalance} from '../models/processing-balance.model';
import {filter, finalize, takeUntil, tap} from 'rxjs/operators';
import {FundingNodeChild} from '../models/funding-node-child.model';

@Directive()
// tslint:disable-next-line:directive-class-suffix
export abstract class FundingNodeBase extends FinanceBase implements OnInit {

  // The following currently only apply to the detail component
  public canAddFundingNode: boolean = false;
  public canAddFundingChild: boolean = false;

  public detailFundingNodes: FundingNode[];
  public editOrNewFund: ProcessingBalance;
  public isLoadingData: boolean = false;
  public selectedFundChild: ProcessingBalance;
  public loadingFundingChild: boolean = false;

  constructor(public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              public logger: LoggerService) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public ngOnInit() {
    this.getData();
    this.setBaseProperties();
  }

  // To be implemented by children
  public abstract getData();

  public setBaseProperties() {
    this.loadSourceDisplay();
    this.canAddFundingChild = this.setCanAddFundingChild();
    this.canAddFundingNode = this.setCanAddFundingNode();
  }

  private setCanAddFundingChild(): boolean {
    return this.fundingChildConfig && this.fundingChildConfig.allowCreate &&
      (!this.fundingNodeConfig.hasChildLimit ||
        (this.fundingNodeConfig.hasChildLimit &&
          (this.selectedFund && this.selectedFund.fundingNode.children &&
            this.selectedFund.fundingNode.children.length < this.fundingNodeConfig.childLimit)));
  }

  private setCanAddFundingNode(): boolean {
    return this.fundingNodeConfig && this.fundingNodeConfig.allowCreate &&
      (!this.fundingSourceConfig.hasChildLimit ||
        (this.fundingSourceConfig.hasChildLimit &&
          (this.detailFundingNodes &&
            this.detailFundingNodes.length < this.fundingSourceConfig.childLimit)));
  }

  protected subscribeToFundingNodeEdits(fund: ProcessingBalance): Observable<FundingNode> {
    return this.financeAdminService.fundingNodeEdits$
      .pipe(
        filter(fundingNode => !!fundingNode),
        tap(fundingNode => fund.fundingNode = fundingNode),
        takeUntil(this.destroy$),
    );
  }

  protected subscribeToFundingNodeChildEdits(fund: ProcessingBalance): Observable<FundingNodeChild> {
    return this.financeAdminService.fundingNodeChildEdits$
      .pipe(
        filter(fundingNode => !!fundingNode),
        tap(fundingNode => fund.fundingNodeChild = fundingNode),
        takeUntil(this.destroy$),
      );
  }

  public getFundingParentForEdit(id: string): Observable<ProcessingBalance> {
    this.logger.debug(`getFundingParentForEdit -> getFundingNodeById`);
    this.isLoadingData = true;
    return this.financeAdminService.getFundingNodeById(id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingData = false)
      );
  }


  public getFundingChild(id: string): Observable<ProcessingBalance> {
    this.loadingFundingChild = true;
    return this.financeAdminApiService.getFundingNodeById(id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingFundingChild = false)
      );
  }
}
