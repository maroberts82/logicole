import {Component} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {StateService, Transition} from '@uirouter/angular';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {iif, Observable} from 'rxjs';
import {FundUsageType} from '../models/fund-usage-type.model';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {RefDataCollectionNames} from '../enums/ref-data-collection-names.enum';
import {FundingNodeBase} from '../common/funding-node.base';
import {FundingStatus} from '../enums/funding-status.enum';
import {FundUsageTypes} from '../enums/fund-usage-types.enum';
import {FundingNode} from '../models/funding-node.model';
import {FundingNodeChild} from '../models/funding-node-child.model';
import {concatMap, map, take, tap, takeUntil, finalize} from 'rxjs/operators';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {ProcessingBalance} from '../models/processing-balance.model';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';

@Component({
  selector: 'lc-funding-child-view-edit',
  templateUrl: './funding-child-view-edit.component.html'
})
export class FundingChildViewEditComponent extends FundingNodeBase {
  public isTargetLevelRequired: boolean = false;
  public isGenDataComplete: boolean = false;
  public isFinancialCommodityCodeDataComplete: boolean = true;
  public isFundingNodeEnabled: boolean = true;
  public searchText: string = '';
  public isNewOrEdit: string;
  public fundingChildChanged: boolean = false;
  public fundingChildSaved: boolean = false;
  public showBalanceData: boolean = false;
  public isTargetValid: boolean = true;
  public fundUsageTypes: FundUsageType[] = [];
  public isFundingNodeActive: boolean = false;
  public fundingSourceStatus: string = '';
  public targetLevelText: string = '';
  public targetLevelWarning: string = '';
  public targetLevels: Array<any> = [];
  // const used in template
  public FundingStatus = FundingStatus;


  constructor(public logger: LoggerService,
              public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              public financeReferenceDataApiService: FinanceReferenceDataApiService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              private notificationService: NotificationService,
              private transition: Transition) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public getData(){
    this.financeReferenceDataApiService.getRefDataDetail<FundUsageType>(RefDataCollectionNames.FUND_USAGE_TYPE)
      .pipe(
        map(fundUsageTypes => fundUsageTypes.map(fundUsageType => new FundUsageType(fundUsageType))),
        tap(fundUsageTypes => this.fundUsageTypes = fundUsageTypes),
        take(1)
      ).subscribe();

    let editing: boolean = false;
    const transitionParams = this.transition.params();
    if (transitionParams) {
      if (transitionParams.editing !== undefined && transitionParams.editing) {
        editing = transitionParams.editing;
      }

      if (transitionParams.fundingSourceId && transitionParams.fundingNodeId) {
        const fundingSourceAndNodeConfigs$ = (fundingSourceWrapper: FundingSourceWrapper) => this.getFundingSourceAndNodeConfigsPreFlight(fundingSourceWrapper)
            .pipe(
              concatMap(_  => this.getFundingParentForEdit(transitionParams.fundingNodeId)),
              tap(processingBalance => this.selectedFundChild = processingBalance),
              tap(processingBalance => this.mapUsageTypes()),
              concatMap(processingBalance => this.financeAdminApiService.getParentProcessingBalance(processingBalance.fundingNodeChild.id)),
              tap(processingBalance => this.selectedFund = processingBalance),
              concatMap(_ => this.financeAdminApiService.getFundingNodesByFundingSource(this.selectedFundingSource.id)),
              tap(detailFundingNodes => this.detailFundingNodes = detailFundingNodes),
              takeUntil(this.destroy$)
            );

        const fundingSourceAndNodeConfigsEdit$ = (fundingSourceWrapper: FundingSourceWrapper) => fundingSourceAndNodeConfigs$(fundingSourceWrapper)
          .pipe(
            tap(detailFundingNodes => {
              this.isNewOrEdit = 'Edit';
              this.showBalanceData = true;
              this.fundingChildSaved = true;
              this.isGenDataComplete = true;
              this.isFundingNodeEnabled = false;
              if (this.selectedFund && this.selectedFund.fundingNode
                && this.selectedFundChild && this.selectedFundChild.fundingNodeChild) {
                this.fundingSourceStatus = this.getFundingSourceStatus(this.selectedFund.fundingNode, this.selectedFundChild.fundingNodeChild);
              }
            })
          );

        const fundingSourceAndNodeConfigsNoEdit$ = (fundingSourceWrapper: FundingSourceWrapper) => fundingSourceAndNodeConfigs$(fundingSourceWrapper)
          .pipe(
            tap(detailFundingNodes => {
              this.isNewOrEdit = 'New';
              this.showBalanceData = false;
              this.fundingChildSaved = false;
              this.isGenDataComplete = false;
              if (this.selectedFund) {
                this.isFundingNodeEnabled = false;
              }
            })
          );

        this.financeAdminService.getFundingSourceById(transitionParams.fundingSourceId)
          .pipe(
            tap(fundingSourceWrapper => this.selectedFundingSource = fundingSourceWrapper.fundingSource),
            tap(fundingSourceWrapper => this.setBalanceFormula(fundingSourceWrapper.fundingSource)),
            concatMap(fundingSourceWrapper =>
              iif(
                () => editing,
                fundingSourceAndNodeConfigsEdit$(fundingSourceWrapper),
                fundingSourceAndNodeConfigsNoEdit$(fundingSourceWrapper)
              )
            ),
            tap(fundingNodes => {
              this.fundingChildChanged = false;
              this.isFundingNodeActive = this.isActive();
            }),
            concatMap(_ => this.subscribeToFundingNodeChildEdits(this.selectedFundChild)),
            takeUntil(this.destroy$)
          )
          .subscribe(_ => {
            this.refreshSources();
          });
      }
    }
  }

  private mapUsageTypes() {
    const selectedFundChild = this.selectedFundChild;
    if (selectedFundChild && selectedFundChild.fundingNodeChild) {
      const usage: string[] = selectedFundChild.fundingNodeChild.usage;
      usage.map(usage => this.fundUsageTypes.map(fundUsageType => {
        if (fundUsageType.name === usage) {
          fundUsageType.isSelected = true;
        }
        return fundUsageType;
      }));
    }
  }

  public getFundingSourceStatus(fundingNode: FundingNode, selectedFundChild: FundingNodeChild): string {
    for (const fundRef of fundingNode.fundingSourceRefs) {
      if (fundRef.id === selectedFundChild.fundingSourceRef.id) {
        return fundRef.status;
      }
    }
  }

  public changeTarget() {
    let commodityTargetsTotal = 0.0;
    for (const category of this.selectedFundChild.fundingNodeChild.categories) {
      commodityTargetsTotal = commodityTargetsTotal + category.target;
    }

    this.isFinancialCommodityCodeDataComplete = !((commodityTargetsTotal > 0 ||
      this.fundingChildConfig.requireCategoryTargets) &&
      this.selectedFundChild.fundingNodeChild.target !== commodityTargetsTotal);

    this.checkGenData();
  }

  public isTargetComplete() {
    if (this.fundingChildConfig.requireTarget) {
      return this.selectedFundChild.fundingNodeChild.target >= 0 && this.isTargetValid;
    } else {
      return this.isTargetValid;
    }
  }

  public checkGenData() {
    this.isGenDataComplete = (this.selectedFundChild.fundingNodeChild.name !== '' &&
      this.selectedFundChild.fundingNodeChild.description !== '' && this.isTargetComplete());
    this.dataChanged();
  }

  public isActive() {
    return (this.selectedFundChild && this.selectedFundChild.fundingNodeChild &&
      FundingStatus.ACTIVE === this.selectedFundChild.fundingNodeChild.status);
  }

  public onRetireFundingChild(retire: boolean) {

    const fundingNodeChild = this.selectedFundChild.fundingNodeChild;
    if (fundingNodeChild) {
      this.isLoadingData = true;

      const shouldRetire$ =
        (retire)
          ? this.retireUnretireProcessing(this.financeAdminApiService.retireFundChild(this.selectedFundChild.fundingNodeChild),
                                          this.getFundingNodeChildId())
          : this.retireUnretireProcessing(this.financeAdminApiService.unretireFundChild(this.selectedFundChild.fundingNodeChild),
                                          this.getFundingNodeChildId());

      shouldRetire$
        .pipe(
          take(1),
          finalize(() => this.isLoadingData = false)
        )
        .subscribe(_ => {
          this.refreshSources();
        });
    }
  }

  private getFundingNodeChildId(): string | null {
    return (this.selectedFundChild) ? this.selectedFundChild.fundingNodeChild.id : null;
  }

  private retireUnretireProcessing(processingBalance: Observable<ProcessingBalance>,
                                   fundingNodeChildId: string): Observable<ProcessingBalance> {
    return processingBalance.pipe(
      tap(processingBalance => this.selectedFund = processingBalance),
      concatMap(processingBalance => this.getFundingChild(fundingNodeChildId)),
      tap(processingBalance => this.selectedFundChild = processingBalance),
    );
  }

  public selectFundingNode() {
    this.checkGenData();
  }

  public selectTargetLevel() {
    this.dataChanged();
  }

  public dataChanged() {
    this.fundingChildChanged = true;
  }

  public onUsageTypeClicked(fundUsageType: FundUsageType, event) {
    if (event.checked) {
      this.addUsageToFundingNodeChild(fundUsageType);
      this.usageTypePostProcessing(fundUsageType, event);
    } else {
      this.removeUsageFromFundingNodeChild(fundUsageType);
    }

    this.dataChanged();
  }

  private addUsageToFundingNodeChild(fundUsageType: FundUsageType) {
    // Also mark the fundUsageType as selected
    fundUsageType.isSelected = true;

    this.selectedFundChild.fundingNodeChild.usage.push(fundUsageType.name);
  }

  private removeUsageFromFundingNodeChild(fundUsageType) {
    // Also mark the fundUsageType as de-selected
    fundUsageType.isSelected = false;

    for (let i = 0; i < this.selectedFundChild.fundingNodeChild.usage.length; i++){
      if (this.selectedFundChild.fundingNodeChild.usage[i] === fundUsageType.name) {
        this.selectedFundChild.fundingNodeChild.usage.splice(i, 1);
      }
    }
  }

  private usageTypePostProcessing(usage: FundUsageType, event) {
    const usageSelected = usage.isSelected = event.checked;

    // if assemblage fund, automatically select Pharmacy & Non-Pharmacy
    if (FundUsageTypes.ASSEMBLAGE === usage.name && usageSelected) {
      this.fundUsageTypes.map(fundUsageType => {
        if (fundUsageType.name === FundUsageTypes.PHARMACY || fundUsageType.name === FundUsageTypes.NON_PHARMACY) {
          // Always remove usageType before adding
          this.removeUsageFromFundingNodeChild(fundUsageType);
          if (usageSelected) {
            this.addUsageToFundingNodeChild(fundUsageType);
          }
        }
        return fundUsageType;
      });
    }
  }

  public saveFundingChild() {
    let fundingChildName = 'Funding Child';
    if (this.fundingChildConfig.displayLabel) {
      fundingChildName = this.fundingChildConfig.displayLabel;
    }

    this.updateChildNode()
      .subscribe(result => {
        if (result) {
          if (result.isNearExhaustion) {
            this.notificationService.warningMsg('Fund is nearing exhaustion');
          }

          if (this.isNewOrEdit === 'New') {
            this.notificationService.successMsg(fundingChildName + ' Created');
            this.isNewOrEdit = 'Edit';
            this.logger.debug(`createFundingChild = ${JSON.stringify(this.selectedFund)}`);
          } else {
            this.notificationService.successMsg(fundingChildName + ' Updated');
            this.logger.debug(`updateFundingChild = ${JSON.stringify(this.selectedFund)}`);
          }
          this.showBalanceData = true;
          this.fundingChildSaved = true;
          this.fundingChildChanged = false;
        } else {
          this.notificationService.errorMsg('Error Updating ' + fundingChildName);
        }
        this.refreshSources();
      });
  }

  public updateChildNode() {
    this.logger.debug(`updateChildNode`);
    return this.financeAdminApiService.updateChildNode(this.selectedFund.fundingNode.id, this.selectedFundChild.fundingNodeChild)
      .pipe(
        tap(processingBalance => this.selectedFundChild = processingBalance),
        concatMap(processingBalance => this.financeAdminApiService.getParentProcessingBalance(processingBalance.fundingNodeChild.id)),
        tap(processingBalance => this.selectedFund = processingBalance),
        takeUntil(this.destroy$)
      );
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public revert() {
    this.getData();
  }
}

