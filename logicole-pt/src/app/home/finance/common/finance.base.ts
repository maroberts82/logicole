import {Directive, OnDestroy, OnInit} from '@angular/core';
import {BehaviorSubject, forkJoin, Observable, of, Subject} from 'rxjs';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FundingNodeConfig} from '../models/funding-node-config.model';
import {FundingNodeConfigChild} from '../models/funding-node-config-child.model';
import {FundingSourceFieldConfig} from '../models/funding-source-field-config.model';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {FundingSourceSubType} from '../enums/funding-source-sub-type.enum';
import {FundingStatus} from '../enums/funding-status.enum';
import {FundingNodeRef} from '../models/funding-node-ref.model';
import {LoggerService} from '@lc-logger-service';
import {concatMap, take, takeUntil, tap} from 'rxjs/operators';
import {FundingSource} from '../models/funding-source.model';
import {ProcessingBalance} from '../models/processing-balance.model';
import {FundingSourceContinuation} from '../models/funding-source-continuation.model';
import {MemorandumReasonDescription} from '../enums/memorandum-reason.enum';
import {FinancialSystem} from '../models/financial-system.model';
import {FundingSourceType} from '../enums/funding-source-type.enum';
import {BalanceDisplayText} from '../enums/icon-display-mode.enum';

export interface FinancialSystemConfigLabelValue {
  label: string;
  value: string;
}

@Directive()
// tslint:disable-next-line:directive-class-suffix
export class FinanceBase implements OnInit, OnDestroy {
  public fundingSourceConfig: FundingNodeConfig = new FundingNodeConfig();
  public fundingNodeConfig: FundingNodeConfigChild = new FundingNodeConfigChild();
  public fundingChildConfig: FundingNodeConfigChild = new FundingNodeConfigChild();
  public configFieldList: Array<FundingSourceFieldConfig> = [];
  public altConfig: {[key: string]: FundingSourceFieldConfig} = {};
  public relatedExpenseCenters: FundingNodeRef[] = [];
  public storedTarget0: number;
  public storedTarget1: number;
  public selectedFundingSource: FundingSource;
  public selectedFund: ProcessingBalance;
  private readonly allowCreateFundingNodeConfigs$ = new BehaviorSubject<FundingNodeConfig[]>([]);

  public fundingSourceDisplay: string;
  public fundingNodeDisplay: string;
  public fundingChildDisplay: string;
  public allowCreate: boolean = false;
  public isFundingSourceContinuation: boolean = false;
  public fundingSourceContinuation: FundingSourceContinuation;

  public FundingSourceSubType = FundingSourceSubType;
  public FundingStatus = FundingStatus;
  public MemorandumReasonDescription = MemorandumReasonDescription;
  // Default
  public balanceFormula: string = 'Fund Target Amount + Credits + Reimbursable Sales – (Commitments + Obligations + Surcharges)';

  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              public logger: LoggerService) {
    this.financeAdminService.getAllowCreateFundingNodeConfigs()
      .pipe(take(1))
      .subscribe(fundingNodeConfigs => {
        this.allowCreateFundingNodeConfigs$.next(fundingNodeConfigs);
        this.allowCreate = fundingNodeConfigs && fundingNodeConfigs.length > 0;
      });
  }

  public ngOnInit() {
  }

  public getAllowCreateFundingNodeConfigs(): FundingNodeConfig[] {
    return this.allowCreateFundingNodeConfigs$.getValue();
  }

  protected loadSourceDisplay() {
    this.fundingSourceDisplay = this.getFundingSourceDisplay();
    this.fundingNodeDisplay = this.getFundingNodeDisplay();
    this.fundingChildDisplay = this.getFundingChildDisplay();
  }

  public getFundingSourceById(id: string): Observable<FundingSourceWrapper> {
    return this.financeAdminApiService.getFundingSourceById(id);
  }

  public loadExpenseCentersAndTargets(fundWrapper: FundingSourceWrapper) {
    if (fundWrapper.relatedExpenseCenters && fundWrapper.relatedExpenseCenters.length > 0) {
      this.relatedExpenseCenters = fundWrapper.relatedExpenseCenters;
      this.storedTarget0 = fundWrapper.relatedExpenseCenters[0].target;
      this.storedTarget1 = fundWrapper.relatedExpenseCenters[1].target;
    }
  }
  public loadFundingSourceAndNodeConfigs(siteId: string, type: string, subType: string): Observable<[FundingSourceWrapper, FundingSourceFieldConfig[], FundingNodeConfig]> {
    subType = subType.replace(' ', '_');
    return this.financeAdminApiService.getNewFundingSource(siteId, type, subType)
      .pipe(
        concatMap(fundingSourceWrapper => {
          return this.getFundingSourceAndNodeConfigsPreFlight(fundingSourceWrapper);
        }));
  }

  public getFundingSourceAndNodeConfigsPreFlight(fundingSourceWrapper: FundingSourceWrapper): Observable<[FundingSourceWrapper, FundingSourceFieldConfig[], FundingNodeConfig]> {
    const fundingSource = fundingSourceWrapper.fundingSource;
    const finSysRefId = fundingSource.financialSystemRef.id;
    const type = fundingSource.type.toUpperCase();
    const subType = fundingSource.subType.toUpperCase();
    return forkJoin([
      of(fundingSourceWrapper),
      this.getFundingSourceFieldConfigList(finSysRefId),
      this.getFundingSourceConfig(finSysRefId, type, subType)
    ]);
  }

  public getFundingSourceFieldConfigList(financialSystemId: string): Observable<FundingSourceFieldConfig[]> {
    this.logger.debug(`getFundingSourceFieldConfigList`);
    return this.financeAdminApiService.getFinancialSystemFieldConfigList(financialSystemId)
      .pipe(
        tap(fieldList => {
          this.mapFinancialSystemToFields(fieldList);
        }),
        take(1)
      );
  }

  private mapFinancialSystemToFields(fundingSourceFieldConfigList: FundingSourceFieldConfig[]) {
    fundingSourceFieldConfigList
      .map(fundingSourceFieldConfig => {
        this.altConfig[fundingSourceFieldConfig.name] = fundingSourceFieldConfig;
      });
  }

  public getFundingSourceConfig(financialSystemId: string, type: string, subType: string): Observable<FundingNodeConfig> {
    this.logger.debug(`loadFundingSourceConfig`);
    this.logger.debug(`preparing to GET funding source config - ` + financialSystemId + `,` + type + `,` + subType);
    return this.financeAdminApiService.getFundingNodeConfigByType(financialSystemId, type, subType)
      .pipe(
        tap(fundingSourceConfig => this.fundingSourceConfig = fundingSourceConfig),
        tap(fundingSourceConfig => this.processFundingNodeConfig(fundingSourceConfig)),
        takeUntil(this.destroy$)
      );
  }

  public processFundingNodeConfig(fundingSourceConfig: FundingNodeConfig) {
    this.logger.debug(`processFundingNodeConfig`);
    if (fundingSourceConfig) {
      this.fundingNodeConfig = new FundingNodeConfigChild();
      this.fundingChildConfig = new FundingNodeConfigChild();
      for (const levelOneChild of this.fundingSourceConfig.children) {
        this.fundingNodeConfig = levelOneChild;
        for (const levelTwoChild of this.fundingNodeConfig.children) {
          this.fundingChildConfig = levelTwoChild;
          break;
        }
      }
      this.loadSourceDisplay();
    }
  }

  public getFundingSourceDisplay(): string {
    let sourceDisplay: string = this.financeAdminService.fundingSourceDisplay;
    if (this.fundingSourceConfig.displayLabel && this.fundingSourceConfig.displayLabel.length > 0) {
      sourceDisplay = this.fundingSourceConfig.displayLabel;
    } else if (this.selectedFundingSource) {
      sourceDisplay = this.selectedFundingSource.type;
    }

    if (this.selectedFundingSource?.memorandumReason) {
      sourceDisplay += ' - ' + MemorandumReasonDescription.get(this.selectedFundingSource?.memorandumReason)
    }

    return sourceDisplay;
  }

  public getFundingNodeDisplay(): string {
    if (this.fundingNodeConfig.displayLabel && this.fundingNodeConfig.displayLabel.length > 0) {
      return this.fundingNodeConfig.displayLabel;
    } else {
      return this.financeAdminService.fundingNodeDisplay;
    }
  }

  public getFundingChildDisplay(): string {
    if (this.fundingChildConfig.displayLabel && this.fundingChildConfig.displayLabel.length > 0) {
      return this.fundingChildConfig.displayLabel;
    } else {
      return this.financeAdminService.fundingChildDisplay;
    }
  }

  protected checkForFundingSourceContinuation(): Observable<FundingSourceContinuation> {
    return this.financeAdminService.getIsFundingSourceContinuation$()
      .pipe(
        tap(isFundingSourceContinuation => this.isFundingSourceContinuation = isFundingSourceContinuation),
        concatMap(_ => this.financeAdminService.getFundingSourceContinuation$()),
        tap(fundingSourceContinuation => this.fundingSourceContinuation = fundingSourceContinuation),
        takeUntil(this.destroy$)
      );
  }

  protected refreshSources() {
    this.financeAdminService.refreshDetails$.next(true);
    this.financeAdminService.refreshFundingNodes$.next(true);
    this.financeAdminService.refreshFundingSources$.next(true);
  }

  protected getFinancialSystemConfigLabelValues(fundingSource: FundingSource, financialSystem: FinancialSystem): FinancialSystemConfigLabelValue[] {
    const financialSystemFields: Array<FundingSourceFieldConfig> = financialSystem.fields;
    const financialSystemConfigLabelValues: FinancialSystemConfigLabelValue[] = [];

    fundingSource.financialSystemFields
        // TODO: should we show Labels without values?
        // .filter(fundingSourceFinancialSystemField => !!fundingSourceFinancialSystemField.value)
        .map(fundingSourceFinancialSystemField => {
          financialSystemFields.find(finSystemField => {
            if (finSystemField.name === fundingSourceFinancialSystemField.name) {
              financialSystemConfigLabelValues.push({
                label: finSystemField.label,
                value: fundingSourceFinancialSystemField.value
              });
            }
          })
        })

    return financialSystemConfigLabelValues;
  }

  protected setBalanceFormula(selectedFundingSource: FundingSource) {
    if (FundingSourceType.STOCK_4930 === selectedFundingSource.sloa.mainAccountCode) {
      this.balanceFormula = BalanceDisplayText.BALANCE_FORMULA_4930;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
