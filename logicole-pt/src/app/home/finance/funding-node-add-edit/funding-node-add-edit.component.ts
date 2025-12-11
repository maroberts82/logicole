import {Component, ViewChild} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {StateService, Transition} from '@uirouter/angular';
import {FundingSourceRef} from '../models/funding-source/funding-source-ref.model';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants } from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FundingNodeBase} from '../common/funding-node.base';
import {FundingStatus} from '../enums/funding-status.enum';
import {concatMap, finalize, take, takeUntil, tap} from 'rxjs/operators';
import {iif, Observable} from 'rxjs';
import {ProcessingBalance} from '../models/processing-balance.model';
import {FundingSource} from '../models/funding-source.model';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {UtilService} from '../../../services/util.service';
import {FundingNode} from '../models/funding-node.model';
import {FundingNodeChild} from '../models/funding-node-child.model';

@Component({
  selector: 'lc-funding-node-add-edit',
  templateUrl: './funding-node-add-edit.component.html'
})
export class FundingNodeAddEditComponent extends FundingNodeBase {

  public isGenDataComplete: boolean = false;
  public isLoadingData: boolean = true;
  public isFinancialCommodityCodeDataComplete: boolean = true;
  public isTargetValid: boolean = true;
  public FUNDING_CHILD_PAGE_SIZE: number = 10;
  public fundingChildrenPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public showRelatedDetailsFlag: Array<boolean> = [];
  public ACTIVE: string = 'Active';
  public isNewOrEdit: string;
  public fundingNodeChanged: boolean = false;
  public fundingNodeSaved: boolean = false;
  public showBalanceData: boolean = false;
  public showTargetCalcs: boolean = false;
  public isFundingNodeActive: boolean = false;
  // const used in template
  public FundingStatus = FundingStatus;

  public fundingSourceRefPagingSelections: Array<number> = [5, 10, 25];
  public selectedFundingSource: FundingSource;

  @ViewChild('fundingChildrenWrapper', { static: true })
  public fundingChildrenWrapperComponent: LcDataWrapperComponent;
  public fundingChildrenWrapperSettings: LcDataWrapperSettings = {
    id: 'fundingChildrenWrapper',
    title: 'Related ' + this.getFundingChildDisplay() + 's',
    dataFields: [
      {name: 'fundingNodeType', label: 'Type', sortable: false, filterable: false, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: false, filterable: false, exportable: true},
      {name: 'target', label: 'Target', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      fields: ['status', 'name', 'description', 'target']
    },
    sortSettings: {
      sortFields: [
        {name: 'status', label: 'Status'},
        {name: 'name', label: 'Name'},
        {name: 'description', label: 'Description'},
        {name: 'target', label: 'Target'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    paginationSettings: {
      itemsPerPage: this.FUNDING_CHILD_PAGE_SIZE
    },
    showRefresh: false, showExport: false,
    showButtonGroup: false, showSelectInput: false,
    isInnerObject: true
  };

  @ViewChild('fundingSourceRefWrapper')
  public fundingSourceRefWrapperComponent: LcDataWrapperComponent;
  public fundingSourceRefWrapperSettings: LcDataWrapperSettings = {
    title: 'Related Appropriations',
    id: 'fundingSourceRefWrapper',
    dataFields: [
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'sloa', label: 'SLOA', sortable: false, filterable: false, exportable: true}
    ],
    filterSettings: {
      fields: ['status']
    },
    sortSettings: {
      sortFields: [
        {name: 'status', label: 'Status'}
      ],
      sortDirection: '',
      defaultSortField: 'status'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true, isInnerObject: true,
    showExport: false, showButtonGroup: false, showSelectInput: false
  };


  constructor(public logger: LoggerService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              private notificationService: NotificationService,
              private transition: Transition,
              private utilService: UtilService) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public getData(){
    const transitionParams = this.transition.params();
    if (transitionParams) {
      if (transitionParams.fundingSourceId) {
        const fundingSourceAndNodeConfigs$ = (fundingSourceWrapper: FundingSourceWrapper) => this.getFundingSourceAndNodeConfigsPreFlight(fundingSourceWrapper)
          .pipe(
            tap(([fundingSourceWrapper, configFieldList, fundingNodeConfig])  => {
              this.configFieldList = configFieldList;
              this.fundingSourceConfig = fundingNodeConfig;
            }),
            takeUntil(this.destroy$)
          );

        const fundingSourceAndNodeConfigsEdit$ = (fundingSourceWrapper: FundingSourceWrapper) => fundingSourceAndNodeConfigs$(fundingSourceWrapper)
          .pipe(
            concatMap(_  => this.getFundingParentForEdit(transitionParams.fundingNodeId)),
            tap(processingBalance => {
              this.isNewOrEdit = 'Edit';
              this.showBalanceData = true;
              this.isGenDataComplete = true;
            }),
          );

        const fundingSourceAndNodeConfigsNoEdit$ = (fundingSourceWrapper: FundingSourceWrapper) => fundingSourceAndNodeConfigs$(fundingSourceWrapper)
          .pipe(
            concatMap(processingBalance  => this.getNewParentNode()),
            tap(processingBalance => {
              this.isNewOrEdit = 'New';
              this.showBalanceData = false;
              this.fundingNodeSaved = true;
              this.isGenDataComplete = false;
            }),
          );

        this.financeAdminService.getFundingSourceById(transitionParams.fundingSourceId)
          .pipe(
            tap(fundingSourceWrapper => this.selectedFundingSource = fundingSourceWrapper.fundingSource),
            tap(fundingSourceWrapper => this.setBalanceFormula(fundingSourceWrapper.fundingSource)),
            concatMap(fundingSourceWrapper =>
              iif(
                () => !!transitionParams.fundingNodeId,
                fundingSourceAndNodeConfigsEdit$(fundingSourceWrapper),
                fundingSourceAndNodeConfigsNoEdit$(fundingSourceWrapper)
              )
            ),
            tap(processingBalance => {
              this.editOrNewFund = processingBalance;
              this.selectedFund = this.utilService.deepCopy(processingBalance);
              this.fundingNodeChanged = false;
              this.isFundingNodeActive = this.isActive();
            }),
            concatMap(_ => this.subscribeToFundingNodeEdits(this.editOrNewFund)),
            takeUntil(this.destroy$)
          )
          .subscribe();
      }
    }
  }

  public getNewParentNode(): Observable<ProcessingBalance> {
      return this.financeAdminService.getNewParentNode(this.selectedFundingSource.id)
        .pipe(
          takeUntil(this.destroy$)
        );
  }

  public refreshFundingSourceRefList() {
    if (this.selectedFund) {
      this.fundingSourceRefWrapperComponent.populateDataList(this.selectedFund.fundingNode.fundingSourceRefs);
    }
  }

  public fundingSourceRefDataDisplayUpdated(data: any): void {
    if (this.isGenDataComplete) {
      if (this.selectedFund) {
        this.selectedFund.fundingNode.fundingSourceRefs = data.length ? data : [];
      }
    }
  }

  public fundingChildDataDisplayUpdated(data: any): void {
    if (!this.isLoadingData) {
      if (this.editOrNewFund) {
        this.editOrNewFund.fundingNode.children = data.length ? data : [];
      }
    }
  }

  public goToFundingChildDetail(fundingNodeChild: FundingNodeChild) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_CHILD_EDIT, {
      fundingSourceId: this.selectedFundingSource.id,
      fundingNodeId: fundingNodeChild.id
    });
  }

  public changeTarget() {
    let commodityTargetsTotal = 0.0;
    for (const category of this.editOrNewFund.fundingNode.categories) {
      commodityTargetsTotal = commodityTargetsTotal + category.target;
    }

    this.isFinancialCommodityCodeDataComplete = !((commodityTargetsTotal > 0 ||
    this.fundingNodeConfig.requireCategoryTargets) &&
    this.editOrNewFund.fundingNode.target !== commodityTargetsTotal);

    this.checkGenData();
  }

  public isTargetComplete() {
    if (this.fundingNodeConfig.requireTarget) {
      return this.editOrNewFund.fundingNode.target > 0 && this.isTargetValid;
    } else {
      return this.isTargetValid;
    }
  }

  public checkGenData() {
    this.isGenDataComplete = (this.editOrNewFund.fundingNode.name !== '' &&
      this.editOrNewFund.fundingNode.description !== '' && this.isTargetComplete());

    this.dataChanged();
  }

  public dataChanged() {
    this.fundingNodeChanged = true;
    this.fundingNodeSaved = false;
  }

  public saveFundingNode() {
    let fundingNodeName = 'Funding Node';
    if (this.fundingNodeConfig.displayLabel) {
      fundingNodeName = this.fundingNodeConfig.displayLabel;
    }

    if (this.isNewOrEdit === 'New') {
      // TODO: Funding Source Refs should not be constructed in the PT. The id should be passed down in the call and
      // the BT should retrieve the ref and add it to the array/list
      const fsRef: FundingSourceRef = new FundingSourceRef;
      fsRef.id = this.selectedFundingSource.id;
      fsRef.financialSystemRef = this.selectedFundingSource.financialSystemRef;
      fsRef.name = this.selectedFundingSource.name;
      fsRef.type = this.selectedFundingSource.type;
      fsRef.subType = this.selectedFundingSource.subType;

      this.editOrNewFund.fundingNode.fundingSourceRefs.push(fsRef);
    }

    this.financeAdminService.updateNode(this.editOrNewFund.fundingNode, this.selectedFundingSource.id)
      .pipe(
        take(1)
      )
      .subscribe(({processingBalance, detailFundingNodes}) => {
        if (processingBalance) {
          if (this.isNewOrEdit === 'New') {
            this.notificationService.successMsg(fundingNodeName + ' Created');
            this.isNewOrEdit = 'Edit';
            this.logger.debug(`createFundingNode = ${JSON.stringify(this.editOrNewFund)}`);
          } else {
            this.notificationService.successMsg(fundingNodeName + ' Updated');
            this.logger.debug(`updateFundingNode = ${JSON.stringify(this.editOrNewFund)}`);
          }
          this.showBalanceData = true;
          this.fundingNodeSaved = true;
          this.fundingNodeChanged = false;
          this.selectedFund = processingBalance;
          this.detailFundingNodes = detailFundingNodes;
          this.refreshSources();
        } else {
          this.notificationService.errorMsg('Error Updating ' + fundingNodeName);
        }
      });
  }

  public goBack(): void {
      this.navigationService.back();
  }

  public revert() {
    this.getData();
  }

  public showTargetCalcsData() {
    this.showTargetCalcs = !this.showTargetCalcs;
  }

  public nameClicked(row: any) {
    this.goToFundingChildDetail(row);
  }

  public isActive() {
    return (this.editOrNewFund
         && this.editOrNewFund.fundingNode
         && this.editOrNewFund.fundingNode.status === FundingStatus.ACTIVE
         && this.isNewOrEdit === 'Edit'
    ) || this.isNewOrEdit === 'New';
  }

  public onRetireFundingNode(retire: boolean) {
    if (this.selectedFund) {
      this.isLoadingData = true;
      const shouldRetire$ =
        (retire)
          ? this.retireUnretireProcessing(this.financeAdminApiService.retireFund(this.selectedFund.fundingNode),
                                          this.selectedFundingSource.id,
                                          this.getFundingNodeChildId())
          : this.retireUnretireProcessing(this.financeAdminApiService.unretireFund(this.selectedFund.fundingNode),
                                          this.selectedFundingSource.id,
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

  private retireUnretireProcessing(processingBalance: Observable<ProcessingBalance>,
                                   fundingSourceId: string,
                                   fundingNodeChildId?: string): Observable<FundingNode[] | ProcessingBalance> {
    const retireUnretireProcessing$ =
      processingBalance.pipe(
        tap(processingBalance => this.selectedFund = processingBalance),
        concatMap(processingBalance => this.getFundingParentForEdit(processingBalance.fundingNode.id)),
        tap(processingBalance => this.editOrNewFund = processingBalance),
        concatMap(processingBalance => this.financeAdminService.getProjectCenterList(fundingSourceId)),
        tap(fundingNodes => this.detailFundingNodes = fundingNodes)
      );

    const retireUnretireProcessingWithFundingChild$ =
      retireUnretireProcessing$.pipe(
        concatMap(_ => this.getFundingChild(fundingNodeChildId)),
        tap(processingBalance => this.selectedFundChild = processingBalance)
      );

    return iif(
      () => (fundingNodeChildId) ? true : false,
      retireUnretireProcessingWithFundingChild$,
      retireUnretireProcessing$
    );
  }

  private getFundingNodeChildId(): string | null {
    return (this.selectedFundChild) ? this.selectedFundChild.fundingNodeChild.id : null;
  }

  public fundsNearExhaustion(exDate: number) {
    let near: boolean = false;
    if (exDate) {
      const today: number = Date.now();
      const days: number = this.getDaysDifference(exDate, today);
      near = days < 8;
    }
    return near;
  }

  public fundsExhausted(exDate: number) {
    let near: boolean = false;
    if (exDate) {
      const today: number = Date.now();
      const days: number = this.getDaysDifference(exDate, today);
      near = days < 0;
    }
    return near;
  }

  public getDaysDifference(time1: number, time2: number): number {
    const diffc: number = time1 - time2;
    return Math.round(Math.abs(diffc / (1000 * 60 * 60 * 24)));
  }

  public iconChange(i){
    this.showRelatedDetailsFlag[i] = !this.showRelatedDetailsFlag[i];
  }

  // This is for the expanding and collapsing icons
  public setExpandFlags(param: boolean){
    this.showRelatedDetailsFlag = [];
    if (this.editOrNewFund && this.editOrNewFund.fundingNode) {
      for (let i = 0; i < this.editOrNewFund.fundingNode.children.length; i++) {
        this.showRelatedDetailsFlag.push(param);
      }
    }
  }
}
