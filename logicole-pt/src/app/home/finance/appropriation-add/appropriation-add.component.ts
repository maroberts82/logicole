import {Component, HostListener, Input, OnDestroy, OnInit} from '@angular/core';
import {MainAccountCode} from '../models/main-account-code.model';
import {MainAccountType} from '../models/main-account-type.model';
import {StateService} from '@uirouter/angular';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {Organization} from '@lc-app-models';
import {FundingNodeConfig} from '../models/funding-node-config.model';
import {SLOA} from '../models/SLOA.model';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {forkJoin, iif, Observable, of} from 'rxjs';
import {BudgetLineItem} from '../models/budget-line-item.model';
import {concatMap, filter, finalize, flatMap, map, take, takeUntil, tap} from 'rxjs/operators';
import {SubAllocationHolder} from '../models/sub-allocation-holder.model';
import {MemorandumReason} from '../models/memorandum-reason.model';
import {SubClass} from '../models/sub-class.model';
import {TreasuryDepartment} from '../models/treasury-department.model';
import {RefDataCollectionNames} from '../enums/ref-data-collection-names.enum';
import {Duration} from '../models/duration.model';
import {FundingSource} from '../models/funding-source.model';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FundingNodeRef} from '../models/funding-node-ref.model';
import {FinancialSystem} from '../models/financial-system.model';
import {FundCode} from '../models/fund-code.model';
import {FunctionalArea} from '../models/functional-area.model';
import {FinanceBase} from '../common/finance.base';
import {UtilService} from '../../../services/util.service';
import {FundingSourceFieldConfig} from '../models/funding-source-field-config.model';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';
import {FinancialSystemsEnum} from '../enums/financial-systems.enum';
import {FundIdentification} from '../models/fund-identification.model';
import {ColumnType} from '../enums/column-type.enum';
import {LineOfAccountingData} from '../models/line-of-accounting-data.model';
import {FundingSourceField} from '../models/funding-source-field.model';

@Component({
  selector: 'lc-appropriation-add',
  templateUrl: './appropriation-add.component.html'
})
export class AppropriationAddComponent extends FinanceBase implements OnInit, OnDestroy {
  @Input() public fundingSourceId: string;
  @Input() public isEditing: boolean;
  public isSiteSelected: boolean = true;
  public isStepOne: boolean = false;
  public isStepOneComplete: boolean = false;
  public isStepTwo: boolean = false;
  public isStepThree: boolean = false;
  public isTargetValid: boolean = false;
  public addAnother: boolean = false;
  public durationEnabled: boolean = false;
  public durationsFilter: number[] = [];
  public matDurations: Duration[] = [];
  public fundingSourceChanged: boolean = false;
  public showDuration: boolean = true;
  public selectedMainAccount: MainAccountCode = null;
  public fiscalYears: string[] = [];
  public fiscalYearsFilter: string[] = [];
  public selectedMainAccountType: MainAccountType;
  public mainAccountCodesFilter: string[] = [];
  public mainAccountTypesFilter: string[] = [];
  public fundCodesFilter: string[] = [];
  public subAllocationHolders: string[] = [];
  public selectedSiteId: string;
  public selectedFinancialSystem: FinancialSystem;
  public selectedMemorandumReason: string;
  public selectedType: string;
  public selectedSubType: string;
  public allowCreateFundingNodeConfigs: FundingNodeConfig[] = [];
  public budgetLineItems$: Observable<BudgetLineItem[]>;
  public mainAccountCodes$: Observable<MainAccountCode[]>;
  public mainAccountCodes: MainAccountCode[] = [];
  public mainAccountCodesUnfiltered: MainAccountCode[] = [];
  public mainAccountTypes$: Observable<MainAccountType[]>;
  public subAllocationHolders$: Observable<SubAllocationHolder[]>;
  public memorandumReasons$: Observable<MemorandumReason[]>;
  public subClasses$: Observable<SubClass[]>;
  public treasuryDepartments$: Observable<TreasuryDepartment[]>;
  public fundIdentifications$: Observable<FundIdentification[]>;
  public startFiscalYearEditable: boolean = true;
  public originalFundingSourceTarget: number = 0;
  public loadingFundingSource: boolean = false;
  public relatedExpenseCenters: FundingNodeRef[] = [];
  public selectedSite: Organization;
  public fundCodes: FundCode[];
  public functionalAreas: FunctionalArea[];
  public fundingSourceDisplay: string;
  public storedFundingSource: FundingSource;
  public shouldSave: boolean = false;
  public isVA: boolean = false;
  public lineOfAccountingData: LineOfAccountingData = new LineOfAccountingData();
  public namedFundingSourceField: {[name: string]: FundingSourceField} = {};

  // enum used in template
  public ColumnType = ColumnType;

  @HostListener('document:mouseup')
  @HostListener('document:keyup')
  public shouldSaveEventHandler() {
    this.shouldSave = !(this.isStepOne && this.isStepOneComplete && this.isStepTwo && this.isStepThree && this.fundingSourceChanged);
  }

  constructor(public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              public financeReferenceDataApiService: FinanceReferenceDataApiService,
              public logger: LoggerService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public ngOnInit() {
    if (this.fundingSourceId) {
      const siteListWithSLOA$ = (sloa: SLOA) => this.getSiteList()
        .pipe(
          concatMap(({ financialSystem,  fundCodes, functionalAreas}) => this.getEditDependencies(financialSystem.id, sloa))
        );

      this.financeAdminService.getFundingSourceById(this.fundingSourceId)
        .pipe(
          tap(fundingSourceWrapper => {
            this.selectedFundingSource = fundingSourceWrapper.fundingSource;
            this.setRelatedExpenseCenters(fundingSourceWrapper.relatedExpenseCenters);
          }),
          concatMap(fundingSourceWrapper =>
            iif(
              () => this.isEditing,
              siteListWithSLOA$(fundingSourceWrapper.fundingSource.sloa),
              this.getSiteList()
            )
          ),
          takeUntil(this.destroy$)
        )
        .subscribe(_ => this.postProcessing());
    } else {
      this.getSiteList().subscribe();
    }
    this.checkForFundingSourceContinuation().subscribe();
  }

  private postProcessing() {
    this.fundingSourceConfig = this.getConfig();
    if (this.selectedFinancialSystem.name === FinancialSystemsEnum.VA) {
      this.isVA = true;

      // Used in template to get named FundingSourceField
      if (this.selectedFundingSource.financialSystemFields) {
        for (const field of this.selectedFundingSource.financialSystemFields) {
          this.namedFundingSourceField[field.name] = field;
        }
      }
    }
  }

  private setRelatedExpenseCenters(relatedExpenseCenters: FundingNodeRef[]) {
    if (relatedExpenseCenters) {
      this.relatedExpenseCenters = relatedExpenseCenters;
      if (relatedExpenseCenters.length > 0) {
        this.storedTarget0 = relatedExpenseCenters[0].target;
      }
      if (relatedExpenseCenters.length > 1) {
        this.storedTarget1 = relatedExpenseCenters[1].target;
      }
    }
  }

  private getSiteList(): Observable<{financialSystem: FinancialSystem, fundCodes: FundCode[], functionalAreas: FunctionalArea[]}> {
    return this.financeAdminService.getSiteList()
      .pipe(
        filter(organizations => !!organizations && organizations.length === 1),
        flatMap(organization => organization),
        tap(organization => this.selectedSite = organization),
        tap(organization => this.selectedSiteId = organization.id),
        concatMap(organization => this.getSelectedFinancialSystem(organization)),
        tap(financialSystem => this.selectedFinancialSystem = financialSystem),
        concatMap(financialSystem =>
          forkJoin({
            financialSystem: of(financialSystem),
            fundCodes: this.getFundCodes(this.selectedFinancialSystem.id),
            functionalAreas: this.getFunctionalAreas(this.selectedFinancialSystem.id)
          })
        ),
        tap(_ => {
          this.setDefaultFiscalYears();
          this.initializeVariables();
        }),
        takeUntil(this.destroy$)
      );
  }

  // tslint:disable-next-line:max-line-length
  private getEditDependencies(financialSystemId: string, sloa: SLOA): Observable<{mainAccountTypes: MainAccountType[], mainAccountCodes: MainAccountCode[], fundingSourceFieldConfigList: FundingSourceFieldConfig[]}> {
    return forkJoin({
      mainAccountTypes: this.mainAccountTypes$
        .pipe(
          tap(mainAccountTypes => {
            const selectedMainAccountType = mainAccountTypes.find(mainAccountType => mainAccountType.code === sloa.mainAccountType);
            if (selectedMainAccountType) {
              this.matDurations = selectedMainAccountType.duration;
            }
            this.fundingSourceDisplay = this.getFundingSourceDisplay();
          })
        ),
      mainAccountCodes: this.mainAccountCodes$
        .pipe(
          tap(mainAccountCodes => {
            this.selectedMainAccount = mainAccountCodes.find(mainAccountCode =>
              (mainAccountCode.code === sloa.mainAccountCode)
              && (mainAccountCode.mainAccountTypeRef.code === sloa.mainAccountType));
          })
        ),
      fundingSourceFieldConfigList: this.getFundingSourceFieldConfigList(financialSystemId)
        .pipe(
          tap(
            fundingSourceFieldConfig => {
              this.configFieldList = fundingSourceFieldConfig;
            }
          )
        )
    });
  }

  private setDefaultFiscalYears() {
    let currentFiscalYear = Number(this.financeAdminService.currentFiscalYear);
    this.fiscalYears = [];
    for (let i = 0; i < 4; i++) {
      this.fiscalYears.push(currentFiscalYear.toString());
      currentFiscalYear = currentFiscalYear - 1;
    }
  }

  public initializeVariables() {
    this.fundingSourceChanged = false;
    this.selectedMainAccount = new MainAccountCode();
    this.selectedMainAccountType = null;
    this.selectedType = null;
    this.selectedMemorandumReason = null;
    this.selectedSubType = null;
    this.allowCreateFundingNodeConfigs =
      this.getAllowCreateFundingNodeConfigs()
        .filter(fundingNodeConfig => fundingNodeConfig.financialSystemRef.name === this.selectedFinancialSystem.name);

    this.getData();
    if (!this.isEditing) {
      this.isStepOne = false;
      this.isStepOneComplete = false;
      this.isStepTwo = false;
      this.isStepThree = false;
      this.durationEnabled = false;
    } else {
      this.isStepOne = true;
      this.isStepOneComplete = true;
      this.isStepTwo = true;
      this.isStepThree = true;
      this.isTargetValid = true;
      this.storedFundingSource = this.utilService.deepCopy(this.selectedFundingSource);
    }
  }

  private getConfig(): FundingNodeConfig {
    if (!this.selectedSubType && this.selectedFundingSource) {
      this.selectedSubType = this.selectedFundingSource.subType;
    }

    return this.allowCreateFundingNodeConfigs
      .find(fundingNodeConfig => fundingNodeConfig.subType === this.selectedSubType);
  }

  public getSelectedFinancialSystem(selectedSite: Organization): Observable<FinancialSystem> {
    return this.financeAdminApiService.getFinancialSystemByNodeId(selectedSite.id);
  }

  public selectType() {
    this.fundingSourceConfig = this.getConfig();
    if (this.fundingSourceConfig) {
      this.selectedType = this.fundingSourceConfig.type;
      if (!this.isEditing) {
        this.getNewFundingSource();
      } else {
        this.onRevert();
      }
    }
  }

  public getNewFundingSource() {
    this.loadingFundingSource = true;
    this.mainAccountCodes$
      .pipe(
        concatMap(mainAccountCodes => this.loadFundingSourceAndNodeConfigs(this.selectedSite.id, this.selectedType, this.selectedSubType)),
        takeUntil(this.destroy$),
        finalize(() => this.loadingFundingSource = false)
      )
      .subscribe(([fundingSourceWrapper, fundingSourceFieldConfig, fundingNodeConfig]) => {
        this.selectedFundingSource = fundingSourceWrapper.fundingSource;
        this.setRelatedExpenseCenters(fundingSourceWrapper.relatedExpenseCenters);
        this.selectedFundingSource.isEditable = true;
        this.fundingSourceConfig = fundingNodeConfig;
        this.configFieldList = fundingSourceFieldConfig;

        if (this.selectedMemorandumReason) {
          this.selectedFundingSource.memorandumReason = this.selectedMemorandumReason;
        }

        this.isStepOne = false;
        this.isStepOneComplete = false;
        this.isStepTwo = false;
        this.isStepThree = false;
        this.durationEnabled = false;

        this.postProcessing();
      });
  }

  public onRevert() {
    if (!this.isEditing) {
      this.clearSelectedFundingSource();
    } else {
      this.setFundingSourceById(this.selectedFundingSource.id)
        .pipe(
          concatMap(_ => this.getEditDependencies(this.selectedFinancialSystem.id, this.selectedFundingSource.sloa))
        ).subscribe();
    }
    this.initializeVariables();
  }

  public clearSelectedFundingSource() {
    this.logger.debug(`clearSelectedFundingSource`);
    this.selectedFundingSource = null;
    this.originalFundingSourceTarget = 0;
  }

  public setFundingSourceById(id: string) {
    this.logger.debug(`setFundingSourceById`);
    this.loadingFundingSource = true;
    return this.financeAdminApiService.getFundingSourceById(id)
      .pipe(
        tap(fundingSourceWrapper => {
          this.selectedFundingSource = fundingSourceWrapper.fundingSource;
          this.originalFundingSourceTarget = this.selectedFundingSource.target;
        }),
        concatMap(fundingSourceWrapper => {
          return this.getFundingSourceAndNodeConfigsPreFlight(fundingSourceWrapper);
        }),
        tap(([fundingSourceWrapper, fundingSourceFieldConfig, fundingNodeConfig]) => {
          this.loadExpenseCentersAndTargets(fundingSourceWrapper);
          this.fundingSourceConfig = fundingNodeConfig;
          this.configFieldList = fundingSourceFieldConfig;
        }),
        takeUntil(this.destroy$),
        finalize(() => this.loadingFundingSource = false)
      );
  }

  public onDataChanged() {
    this.fundingSourceChanged = true;
  }

  public getData() {
    this.budgetLineItems$ = this.financeReferenceDataApiService.getRefDataDetail<BudgetLineItem>(RefDataCollectionNames.BUDGET_LINE_ITEM);
    this.mainAccountCodes$ = this.financeReferenceDataApiService.getRefDataDetail<MainAccountCode>(RefDataCollectionNames.MAIN_ACCOUNT_CODE, this.selectedSubType)
                                .pipe(
                                  map(mainAccountCodes => mainAccountCodes.map(mainAccountCode => new MainAccountCode(mainAccountCode))),
                                  tap(mainAccountCodes => {
                                    this.mainAccountCodesUnfiltered = [... mainAccountCodes];
                                    this.mainAccountCodes = mainAccountCodes;
                                  }),
                                  take(1),
                                );
    this.mainAccountTypes$ = this.financeReferenceDataApiService.getRefDataDetail<MainAccountType>(RefDataCollectionNames.MAIN_ACCOUNT_TYPE)
                                .pipe(
                                  take(1)
                                );
    this.subAllocationHolders$ = this.financeReferenceDataApiService.getRefDataDetail<SubAllocationHolder>(RefDataCollectionNames.SUB_ALLOCATION_HOLDER);
    this.memorandumReasons$ = this.financeReferenceDataApiService.getRefDataDetail<MemorandumReason>(RefDataCollectionNames.MEMORANDUM_REASON);
    this.subClasses$ = this.financeReferenceDataApiService.getRefDataDetail<SubClass>(RefDataCollectionNames.SUB_CLASS);
    this.treasuryDepartments$ = this.financeReferenceDataApiService.getRefDataDetail<TreasuryDepartment>(RefDataCollectionNames.TREASURY_DEPARTMENT);
    this.fundIdentifications$ = this.financeReferenceDataApiService.getRefDataDetail<FundIdentification>(RefDataCollectionNames.FUND_IDENTIFICATION);
  }

  public onCheckStepOne() {
    const fundCodesBySiteMac$ = this.financeAdminService.getFundCodesBySiteMac(this.selectedSiteId,
      this.selectedFundingSource.sloa.mainAccountCode,
      this.selectedFundingSource.startFiscalYear,
      this.selectedFundingSource.duration)
      .pipe(
        takeUntil(this.destroy$)
      );

    const fundCodesBySiteMacWithoutFilter$ = fundCodesBySiteMac$
      .pipe(
        tap(_ => {
          if (!this.isVA) {
            this.selectedFundingSource.sloa.fundCode = '';
          }
          this.selectedFundingSource.sloa.subAllocationHolder = '';
        }),
      );

    const fundCodesBySiteMacWithFilter$ = fundCodesBySiteMac$
      .pipe(
        tap(_ => this.selectedFundingSource.sloa.fundCode = this.fundCodesFilter[0]),
        concatMap(_ => this.selectFundCode())
      );


    if (this.selectedFundingSource.startFiscalYear &&
      this.selectedFundingSource.sloa.mainAccountCode &&
      this.selectedFundingSource.sloa.mainAccountType &&
      this.selectedFundingSource.duration != null &&
      this.selectedSiteId != null) {
      this.isStepOne = true;
      fundCodesBySiteMac$
        .pipe(
          tap(result => this.fundCodesFilter = result),
          concatMap(fundCodes =>
            iif(
              () => this.fundCodesFilter && this.fundCodesFilter.length === 1,
              fundCodesBySiteMacWithFilter$,
              fundCodesBySiteMacWithoutFilter$
            )
          )
        ).subscribe(_ => {
          this.calculateDates();
          this.onDataChanged();
          this.onCheckStepOneComplete();
        });
    } else {
      this.selectedFundingSource.endFiscalYear = '';
      this.selectedFundingSource.sloa.programYear = '';
      this.selectedFundingSource.beginDate = null;
      this.selectedFundingSource.endDate = null;
      this.isStepOne = false;
      this.onDataChanged();
    }
  }

  public onCheckStepOneComplete() {
    if (this.selectedFundingSource.startFiscalYear &&
      this.selectedFundingSource.sloa.mainAccountCode &&
      this.selectedFundingSource.sloa.mainAccountType &&
      this.validateTarget() &&
      (this.selectedFundingSource.duration > 0 ||
        this.selectedFundingSource.sloa.availabilityType === 'X')) {
      this.isStepOneComplete = true;
      this.onCheckStepTwo();
    } else {
      this.isStepOneComplete = false;
    }
  }

  public calculateDates() {
    const startDate: Date = new Date(Number(this.selectedFundingSource.startFiscalYear), 9, 1);
    startDate.setFullYear(startDate.getFullYear() - 1);
    this.selectedFundingSource.beginDate = startDate;
    if (this.selectedMainAccountType.availabilityTypeCode !== 'X') {
      this.selectedFundingSource.sloa.programYear = '';

      if (this.selectedFundingSource.duration > 0) {
        const endDate: Date = new Date(Number(this.selectedFundingSource.startFiscalYear), 8, 30);
        endDate.setFullYear(startDate.getFullYear() + this.selectedFundingSource.duration);

        this.selectedFundingSource.endFiscalYear = endDate.getFullYear().toString();
        this.selectedFundingSource.endDate = endDate;
      } else {
        this.selectedFundingSource.endFiscalYear = '';
        this.selectedFundingSource.endDate = null;
      }
    } else {
      this.selectedFundingSource.endFiscalYear = '';
      this.selectedFundingSource.endDate = null;
      this.selectedFundingSource.sloa.programYear = this.selectedFundingSource.startFiscalYear;
    }
  }

  private validateTarget() {
    if (this.selectedFundingSource.subType.startsWith('Assemblage')) {
      return this.assemblageTargetsMatch();
    } else {
      return (this.fundingSourceConfig.isTargetRequired &&
        this.selectedFundingSource.target > 0 && this.isTargetValid)
        || !this.fundingSourceConfig.isTargetRequired;
    }
  }

  public onCheckStepTwo() {
    const tempSloa: SLOA = this.selectedFundingSource.sloa;

    if ((this.altConfig['reimbursable']['isRequired'] && !tempSloa.reimbursable) ||
      (this.altConfig['subAccount']['isRequired'] && !tempSloa.subAccount) ||
      (this.altConfig['subAllocationHolder']['isRequired'] && !tempSloa.subAllocationHolder) ||
      (this.altConfig['businessEventType']['isRequired'] && !tempSloa.businessEventType) ||
      (this.altConfig['fundCode']['isRequired'] && !tempSloa.fundCode) ||
      (this.altConfig['budgetLineItemId']['isRequired'] && !tempSloa.budgetLineItemId) ||
      (this.altConfig['functionalArea']['isRequired'] && !tempSloa.functionalArea) ||
      (this.altConfig['agencyAccountingId']['isRequired'] && !tempSloa.agencyAccountingId) ||
      (this.altConfig['agencyDisbursingId']['isRequired'] && !tempSloa.agencyDisbursingId)) {
      this.isStepTwo = false;
    } else {
      this.isStepTwo = true;
      this.onCheckStepThree();
    }
    this.onDataChanged();
  }

  public onCheckStepThree() {
    let invalidField: boolean = false;
    for (const field of this.selectedFundingSource.financialSystemFields) {
      if (this.altConfig[field.name]['isRequired'] && !field.value) {
        invalidField = true;
      }
    }

    if (this.isVA && this.selectedFundingSource.fundIdentification) {
      for (const field of this.selectedFundingSource.financialSystemFields) {
        if (field.name === 'apportionmentCode') {
          // 5th character of Fund Identifier
          field.value = this.selectedFundingSource.fundIdentification.charAt(4);
        }
        if (field.name === 'limitCode') {
          // 6th character of Fund Identifier
          field.value = this.selectedFundingSource.fundIdentification.charAt(5);
        }
      }
    }

    this.isStepThree = !invalidField;
    this.onDataChanged();
  }

  private assemblageTargetsMatch() {
    return (this.selectedFundingSource.target === (
      this.relatedExpenseCenters[0].target +
      this.relatedExpenseCenters[1].target));
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public onSaveFundingSource() {
    this.validateFundingSource();
    const fundingSourceWrapper = {fundingSource: this.selectedFundingSource, relatedExpenseCenters: this.relatedExpenseCenters } as FundingSourceWrapper;
    if (!this.isEditing) {
      this.financeAdminService.createFundingSource(fundingSourceWrapper)
        .subscribe(fundingSource => {
          if (fundingSource) {
            this.notificationService.successMsg('Funding Source Created');
            this.logger.debug(`createFundingSource = ${JSON.stringify(fundingSource)}`);
            if (this.addAnother) {
              this.selectType();
            } else {
              this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_DETAIL, {
                fundingSourceId: fundingSource.id,
              })
              .then(_ => {
                this.refreshSources();
              });
            }
          } else {
            this.notificationService.errorMsg('Error Creating Funding Source');
          }
      });
    } else {
      this.financeAdminService.updateFundingSource(fundingSourceWrapper)
        .subscribe(fundingSource => {
          if (fundingSource) {
            this.notificationService.successMsg('Funding Source Updated');
            this.logger.debug(`updateFundingSource = ${JSON.stringify(fundingSource)}`);

            this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_DETAIL, {
              fundingSourceId: fundingSource.id
            })
            .then(_ => {
              this.refreshSources();
            });
          } else {
            this.notificationService.errorMsg('Error Updating Funding Source');
          }
      });
    }
  }

  public validateFundingSource() {
    const tempSloa: SLOA = this.selectedFundingSource.sloa;
    if (tempSloa.agencyAccountingId) {
      this.selectedFundingSource.sloa.agencyAccountingId = tempSloa.agencyAccountingId.toUpperCase();
    }
    if (tempSloa.agencyDisbursingId) {
      this.selectedFundingSource.sloa.agencyDisbursingId = tempSloa.agencyDisbursingId.toUpperCase();
    }
    if (tempSloa.projectIdentifier) {
      this.selectedFundingSource.sloa.projectIdentifier = tempSloa.projectIdentifier.toUpperCase();
    }
    if (tempSloa.activity) {
      this.selectedFundingSource.sloa.activity = tempSloa.activity.toUpperCase();
    }
    if (tempSloa.workOrderId) {
      this.selectedFundingSource.sloa.workOrderId = tempSloa.workOrderId.toUpperCase();
    }
    if (tempSloa.businessEventType) {
      this.selectedFundingSource.sloa.businessEventType = tempSloa.businessEventType.toUpperCase();
    }
    if (tempSloa.budgetActivity) {
      this.selectedFundingSource.sloa.budgetActivity = tempSloa.budgetActivity.toUpperCase();
    }
    if (tempSloa.budgetSubActivity) {
      this.selectedFundingSource.sloa.budgetSubActivity = tempSloa.budgetSubActivity.toUpperCase();
    }
    for (const field of this.selectedFundingSource.financialSystemFields) {
      if (this.altConfig[field.name]['dataType'] === 'string') {
        field.value = field.value.toUpperCase();
      }
    }
  }

  public onSelectFundCode() {
    this.selectFundCode()
      .pipe(take(1))
      .subscribe();
  }

  public selectFundCode() {
    return this.financeAdminService.getSubAllocationHoldersBySiteFundCode(this.selectedSiteId,
      this.selectedFundingSource.sloa.mainAccountCode,
      this.selectedFundingSource.startFiscalYear,
      this.selectedFundingSource.duration,
      this.selectedFundingSource.sloa.fundCode)
      .pipe(
        tap(result => {
          this.subAllocationHolders = result;
          if (this.subAllocationHolders && this.subAllocationHolders.length === 1) {
            this.selectedFundingSource.sloa.subAllocationHolder = this.subAllocationHolders[0];
            this.onCheckStepTwo();
          } else {
            this.selectedFundingSource.sloa.subAllocationHolder = '';
          }
        })
      );
  }

  public onSelectMainAccount(mainAccountCode: MainAccountCode) {
    this.selectedMainAccount = mainAccountCode;
    // Filter MainAccountType based on MainAccountCode
    this.selectedFundingSource.sloa.mainAccountType = mainAccountCode.mainAccountTypeRef.code;
    this.selectedFundingSource.sloa.mainAccountCode = mainAccountCode.code;

    this.selectedFundingSource.sloa.departmentRegular = this.selectedMainAccount.departmentRegularCode;
    this.selectedFundingSource.startFiscalYear = '';
    this.selectedFundingSource.duration = null;

    this.determineDuration();
  }

  public determineDuration() {
    this.mainAccountTypes$
      .subscribe(mainAccountTypes => {
        this.selectedMainAccountType = mainAccountTypes.find(mainAccountType => mainAccountType.code === this.selectedFundingSource.sloa.mainAccountType);
        if (this.selectedMainAccountType) {
          this.setDefaultFiscalYears();
          this.fiscalYearsFilter = [];
          this.selectedFundingSource.startFiscalYear = '';
          this.selectedFundingSource.sloa.availabilityType = this.selectedMainAccountType.availabilityTypeCode;
          this.showDuration = !this.selectedMainAccountType.availabilityTypeCode;
          this.matDurations = this.selectedMainAccountType.duration;

          // Check for filter overrides in FundingNodeConfig
          if (this.fundingSourceConfig && this.fundingSourceConfig.filters) {
            const fundingSourceField = this.fundingSourceConfig.filters.find(fundingSourceField => fundingSourceField.name === 'duration');
            if (fundingSourceField) {
              this.selectedFundingSource.duration = +fundingSourceField.value;
              this.durationEnabled = fundingSourceField.isEditable;

              this.onSelectDuration();
            }
          } else {
            if (this.matDurations.length === 1) {
              this.selectedFundingSource.duration = this.matDurations[0].years;
              this.durationEnabled = false;
              this.onSelectDuration();
            } else {
              for (let i = 0; i < this.selectedMainAccountType.duration.length; i++) {
                if (this.matDurations[i].isDefault) {
                  this.selectedFundingSource.duration = this.matDurations[i].years;
                  this.durationEnabled = true;
                  this.onSelectDuration();
                  break;
                }
              }
            }
          }
          if (!this.isVA) {
            this.selectedFundingSource.sloa.fundCode = '';
          }
          this.selectedFundingSource.sloa.subAllocationHolder = '';
          this.isStepTwo = false;

          // Signal to Observers complete
          this.financeAdminService.durationCompleted$.next(true);
        }
      });
  }

  public onSelectDuration() {
    const currentFiscalYear = Number(this.financeAdminService.currentFiscalYear);
    this.fiscalYearsFilter = [];
    if (this.selectedFundingSource.duration > 0) {
      for (let i = 0; i < this.selectedFundingSource.duration; i++) {
        const fiscalYear = currentFiscalYear - i;
        this.fiscalYearsFilter.push(fiscalYear.toString());
      }
    }
    if (this.fiscalYearsFilter.indexOf(this.selectedFundingSource.startFiscalYear) < 0) {
      this.selectedFundingSource.startFiscalYear = '';
    }
    if (this.fiscalYears.length) {
      this.selectedFundingSource.startFiscalYear = this.fiscalYears[0];
    } else if (this.fiscalYearsFilter.length) {
      this.selectedFundingSource.startFiscalYear = this.fiscalYearsFilter[0];
    }

    if (!this.selectedFundingSource.sloa.availabilityType) {
      if (this.selectedFundingSource.duration === 0) {
        this.selectedFundingSource.sloa.availabilityType = 'X';
      }
    } else if (this.selectedFundingSource.duration > 0) {
      this.selectedFundingSource.sloa.availabilityType = null;
    }

    // Check for filter overrides in FundingNodeConfig
    if (this.fundingSourceConfig && this.fundingSourceConfig.filters) {
      const fundingSourceField = this.fundingSourceConfig.filters.find(fundingSourceField => fundingSourceField.name === 'startingFiscalYear');
      if (fundingSourceField) {
        this.startFiscalYearEditable = fundingSourceField.isEditable;
      }
    }
    this.onCheckStepOne();
  }

  public getFunctionalAreas(financialSystemId: string): Observable<FunctionalArea[]> {
    this.logger.debug(`getFunctionalAreasByFinancialSystem`);
    return this.financeAdminApiService.getFunctionalAreasByFinancialSystem(financialSystemId)
      .pipe(
        tap(functionalAreas => this.functionalAreas = functionalAreas)
      );
  }

  public getFundCodes(financialSystemId: string): Observable<FundCode[]> {
    this.logger.debug(`getFundCodesByFinancialSystem`);
    return this.financeAdminApiService.getFundCodesByFinancialSystem(financialSystemId)
      .pipe(
        tap(fundCodes => this.fundCodes = fundCodes)
      );
  }

  public selectMemorandumReason() {
    if (this.selectedFundingSource) {
      this.selectedFundingSource.memorandumReason = this.selectedMemorandumReason;
    }
  }

  public onExpireFundingSource() {
    this.financeAdminService.expireFundingSource(this.selectedFundingSource)
      .pipe(take(1))
      .subscribe(fundingSource => {
        this.refreshSources();
        this.selectedFundingSource = fundingSource;
      });
  }

  public onRetireFundingSource(retire: boolean) {
    const shouldRetire$ =
      (retire)
        ? this.financeAdminService.retireFundingSource(this.selectedFundingSource)
        : this.financeAdminService.unRetireFundingSource(this.selectedFundingSource);

    shouldRetire$
      .pipe(take(1))
      .subscribe(fundingSource => {
        this.refreshSources();
        this.selectedFundingSource = fundingSource;
      });
  }

  public onTargetChanged() {
    if (this.selectedFundingSource.cumulativeFundAmount > this.selectedFundingSource.target) {
      this.notificationService.errorMsg('The target amount cannot be less than the cumulative amount. ' +
        'Resetting the target to the original amount.');
      this.selectedFundingSource.target = this.originalFundingSourceTarget;
    }
    this.onCheckStepOneComplete();
  }

  public onSelectFundIdentification(fundIdentification: string) {
    const mainAccountCodeStr = fundIdentification.substring(0,4);
    const mainAccountCodes = this.mainAccountCodesUnfiltered.filter(mac => mac.code === mainAccountCodeStr);

    // Clear any previous selections
    this.clearAccountingClassificationCodeData();
    this.clearCostData();

    this.mainAccountCodes = mainAccountCodes;
    if (this.mainAccountCodes && this.mainAccountCodes.length > 0) {
      // Pick first one
      this.onSelectMainAccount(mainAccountCodes[0]);

      this.financeAdminService.durationCompleted$
        .pipe(
          takeUntil(this.destroy$)
        )
        .subscribe(value => {
          if (value) {
            this.financeAdminService.durationCompleted$.next(false);
            return this.financeReferenceDataApiService.getAccountingClassificationsFromTemplate(
              this.selectedFundingSource.financialSystemRef.id,
              this.selectedFundingSource.fundIdentification,
              this.selectedFundingSource.startFiscalYear
            )
            .pipe(
                filter(accountClassificationRefs => !!accountClassificationRefs && accountClassificationRefs.length > 0),
                tap(accountClassificationRefs => this.lineOfAccountingData.accountingClassificationRefs = accountClassificationRefs),
                takeUntil(this.destroy$)
              )
              .subscribe(accountClassificationRefs => {
                this.onCheckStepThree();
              });
          }
        })
    }
  }

  public onAccountingClassificationChange(code: string) {
    // Clear any previous selections
    this.clearCostData();

    this.financeReferenceDataApiService.getCostCentersFromTemplate(
      this.selectedFundingSource.financialSystemRef.id,
      this.selectedFundingSource.fundIdentification,
      this.selectedFundingSource.startFiscalYear,
      code
    ).pipe(
      filter(costCenterRefs => !!costCenterRefs && costCenterRefs.length > 0),
      tap(costCenterRefs => this.lineOfAccountingData.costCenterRefs = costCenterRefs),
      takeUntil(this.destroy$)
    ).subscribe();
  }

  private clearAccountingClassificationCodeData() {
    this.lineOfAccountingData.accountingClassificationRefs = [];
    this.namedFundingSourceField['accountingClassificationCode'].value = '';
  }

  private clearCostData() {
    this.lineOfAccountingData.costCenterRefs = [];
    this.namedFundingSourceField['costCenter'].value = '';
  }
}
