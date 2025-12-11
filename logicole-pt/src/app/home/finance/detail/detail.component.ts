import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {StateService} from '@uirouter/angular';
import {FundingSourceFieldConfig} from '../models/funding-source-field-config.model';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {FundingNode} from '../models/funding-node.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FundingNodeBase} from '../common/funding-node.base';
import {FundingSource} from '../models/funding-source.model';
import {FieldConfig} from '../models/field-config.model';
import {ProcessingBalance} from '../models/processing-balance.model';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {concatMap, filter, finalize, take, takeUntil, tap} from 'rxjs/operators';
import {FundingNodeConfigChild} from '../models/funding-node-config-child.model';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {UtilService} from '../../../services/util.service';
import {Observable, of} from 'rxjs';
import {WindowService} from '../../../services/window.service';
import {FinancialSystemConfigLabelValue} from '../common/finance.base';
import {IconDisplayMode} from '../enums/icon-display-mode.enum';

@Component({
  selector: 'lc-detail-finance',
  templateUrl: './detail.component.html'
})
export class FinanceDetailComponent extends FundingNodeBase implements OnInit {
  @Input() public fundingSourceId: string;
  @Input() public fundingNodesFundingNodeId: string;
  @ViewChild('fundingNodeWrapper', {static: true})
  public fundingNodeWrapperComponent: LcDataWrapperComponent;
  public fundingNodeWrapperSettings: LcDataWrapperSettings = this.getFundingNodeWrapperSettings();

  @ViewChild('fundingChildWrapper')
  public fundingChildWrapperComponent: LcDataWrapperComponent;
  public fundingChildWrapperSettings: LcDataWrapperSettings = this.getFundingChildWrapperSettings();

  @ViewChild('fundingSourceRefWrapper')
  public fundingSourceRefWrapperComponent: LcDataWrapperComponent;
  public fundingSourceRefWrapperSettings: LcDataWrapperSettings = this.getFundingSourceRefWrapperSettings();

  public canCreateFundingChild: Boolean = true;
  public selectedFundingSource: FundingSource = null;
  public configFieldName: string;
  public ACTIVE: string = 'Active';
  public RETIRED: string = 'Retired';
  public FUNDING_NODE_PAGE_SIZE: number = 5;
  public FUNDING_CHILD_PAGE_SIZE: number = 10;
  public fundingNodePagingSelections: Array<number> = [5, 10, 25];
  public fundingChildPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  public fundNodeFieldConfig: {[field: string]: FieldConfig} = {};
  public childNodeFieldConfig: {[field: string]: FieldConfig} = {};
  public loadingFundingNode: Boolean = false;
  public selectedFundChild: ProcessingBalance;
  public editOrNewFund: ProcessingBalance;
  public loadingFundingSource: Boolean = false;
  public loadingDetailNodeList: Boolean = false;
  public detailFundingNodes: FundingNode[] = [];
  public loadingFundingChild: boolean = false;
  public fundingChildConfig: FundingNodeConfigChild = new FundingNodeConfigChild();
  public fundingSourceFinancialSystemConfigLabelValues: FinancialSystemConfigLabelValue[] = [];

  // UI
  public IconDisplayMode = IconDisplayMode;

  constructor(public logger: LoggerService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              public notificationService: NotificationService,
              private utilService: UtilService,
              private windowService: WindowService) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public ngOnInit() {
    super.ngOnInit();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.financeAdminService.refreshDetails$,
      this.getData.bind(this)
    );
  }

  public getData() {
    if (this.fundingSourceId) {
      this.financeAdminService.getFundingSourceById(this.fundingSourceId)
        .pipe(
          tap(fundingSourceWrapper => this.selectedFundingSource = fundingSourceWrapper.fundingSource),
          tap(fundingSourceWrapper => this.setBalanceFormula(fundingSourceWrapper.fundingSource)),
          concatMap(_ => this.refreshFundingNodeList()),
          concatMap(_ => this.financeAdminApiService.getFinancialSystemByNodeId(this.selectedFundingSource.owningOrg.id)),
          tap(financialSystem => {
            this.fundingSourceFinancialSystemConfigLabelValues = this.getFinancialSystemConfigLabelValues(this.selectedFundingSource, financialSystem);
          }),
          takeUntil(this.destroy$),
        )
        .subscribe(_ => {
          // Configure any label overrides at the project/expense levels
          if (this.fundingNodeConfig?.fieldConfig) {
            this.fundingNodeConfig.fieldConfig.map((config => {
              this.fundNodeFieldConfig[config.name] = config;
            }));
          }
          if (this.fundingChildConfig?.fieldConfig) {
            this.fundingChildConfig.fieldConfig.map((config => {
              this.childNodeFieldConfig[config.name] = config;
            }));
          }

          // Force Details to Top
          this.windowService.scrollToTop();
        });
    }
    this.checkForFundingSourceContinuation().subscribe();
  }

  public onRefreshFundingNodeList() {
    this.refreshFundingNodeList().subscribe();
  }

  private refreshFundingNodeList(): Observable<ProcessingBalance | boolean> {
    if (this.selectedFundingSource) {
      this.isLoadingData = true;
      return this.financeAdminService.getDetailNodeList(this.selectedFundingSource.id)
        .pipe(
          filter(detailFundingNodes => !!detailFundingNodes && detailFundingNodes.length > 0),
          tap(detailFundingNodes => this.detailFundingNodes = detailFundingNodes),
          tap(detailFundingNodes => this.fundingNodeWrapperComponent.populateDataList(this.detailFundingNodes)),
          concatMap(detailFundingNodes => this.getFundingSourceAndNodeConfigsPreFlight({fundingSource: this.selectedFundingSource} as FundingSourceWrapper)),
          tap(([fundingSourceWrapper, fundingSourceFieldConfig, fundingNodeConfig]) => {
            this.loadExpenseCentersAndTargets(fundingSourceWrapper);
            this.fundingSourceConfig = fundingNodeConfig;
            this.configFieldList = fundingSourceFieldConfig;
          }),
          // Pick first one, should this always be the case when there is more than one Project Center in the Funding Source?
          concatMap(_ => this.setFundingParent(this.detailFundingNodes[0].id)),
          tap(_ => this.setBaseProperties()),  // calling setBaseProperties any earlier would miss setting of selectedFund
          take(1),
          finalize(() => this.isLoadingData = false)
        );
    }
  }

  public setFundingParent(id: string): Observable<ProcessingBalance> {
    this.logger.debug(`setFundingParent -> getFundingNodeById`);
    if (!id) {
      return of(new ProcessingBalance());
    }
    this.loadingFundingNode = true;

    const fundingChild$ = (selectedFund) => {
      const selectedFundHaveChildren = selectedFund.fundingNode.children;
      if (selectedFundHaveChildren.length === 1) {
        return this.setFundingChild(selectedFund.fundingNode.children[0].id);
      }
      if (selectedFundHaveChildren.length > 1 && !this.fundingNodesFundingNodeId && this.selectedFundChild && this.selectedFundChild.fundingNodeChild) {
        return this.setFundingChild(this.selectedFundChild.fundingNodeChild.id);
      }
      if (selectedFundHaveChildren.length > 1 && this.fundingNodesFundingNodeId) {  // This occurs when coming from funding-search
        return this.setFundingChild(this.fundingNodesFundingNodeId);
      }
      // If all else fails just return empty ProcessingBalance
      return of(new ProcessingBalance());
    };

    return this.financeAdminApiService.getFundingNodeById(id)
      .pipe(
        tap(fund => {
          this.selectedFund = fund;
          if (fund.isNearExhaustion) {
            this.notificationService.warningMsg('Fund is nearing exhaustion');
          }
          this.fundingChildWrapperComponent.populateDataList(this.selectedFund.fundingNode.children);
        }),
        concatMap(fund => fundingChild$(fund)),
        takeUntil(this.destroy$),
        finalize(() => this.loadingFundingNode = false)
      );
  }

  public setFundingChild(id: string): Observable<ProcessingBalance> {
    this.logger.debug(`setFundingChild -> getFundingNodeById ` + id);
    this.loadingFundingChild = true;
    return this.financeAdminApiService.getFundingNodeById(id)
      .pipe(
        takeUntil(this.destroy$),
        tap(fund => this.selectedFundChild = fund),
        finalize(() => this.loadingFundingChild = false)
      )
  }

  public findConfigFieldByName(fundingSourceFieldConfig: FundingSourceFieldConfig) {
    return fundingSourceFieldConfig.name === this.configFieldName;
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public selectFundingChildDetail(fundingNode) {
    if (!this.isFundingChildSelected(fundingNode)) {
      this.setFundingChild(fundingNode.id)
        .pipe(
          take(1)
        ).subscribe();
    }
  }

  public isFundingChildSelected(record: FundingNode) {
    return this.selectedFundChild &&
      this.selectedFundChild.fundingNodeChild.id === record.id;
  }

  public onRefreshFundingChildList() {
    if (this.selectedFund) {
      this.setFundingParent(this.selectedFund.fundingNode.id)
        .pipe(
          take(1)
        ).subscribe();
    }
  }

  public onRefreshFundingSourceRefList() {
    if (this.selectedFund) {
      this.fundingSourceRefWrapperComponent.populateDataList(this.selectedFund.fundingNode.fundingSourceRefs);
    }
  }

  public onAddFundingChild() {
    if (this.stateService.includes(RouteConstants.FINANCE_DETAIL.name)) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_CHILD_ADD, {
        fundingNodeId: this.selectedFund.fundingNode.id,
      });
    } else {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_FUNDING_CHILD_ADD, {
        fundingSourceId: this.selectedFundingSource.id,
        fundingNodeId: this.selectedFund.fundingNode.id,
      });
    }
  }

  public onRundingChildDataDisplayUpdated(data: any): void {
    if (!this.isLoadingData) {
      if (this.selectedFund) {
        this.selectedFund.fundingNode.children = data.length ? data : [];
      }
    }
  }

  public onAddFundingNode() {
    this.editOrNewFund = null;

    if (this.stateService.includes(RouteConstants.FINANCE_DETAIL.name)) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_NODE_ADD, {
        fundingNodeId: this.selectedFund.fundingNode.id,
      });
    } else {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_FUNDING_NODE, {
        fundingSourceId: this.selectedFundingSource.id,
      });
    }
  }

  public onFundingNodeDataDisplayUpdated(data: any): void {
    if (!this.isLoadingData) {
      this.detailFundingNodes = data.length ? data : [];
    }
  }

  public onFundingSourceRefDataDisplayUpdated(data: any): void {
    if (!this.isLoadingData) {
      if (this.selectedFund) {
        this.selectedFund.fundingNode.fundingSourceRefs = data.length ? data : [];
      }
    }
  }

  public onEditFundingSource() {
    if (this.stateService.includes(RouteConstants.FINANCE_DETAIL.name)) {
      this.logger.debug(`Navigate to RouteConstants.FINANCE_FUNDING_SOURCE_ADD`);
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_ADD, {
        fundingSourceId: this.selectedFundingSource.id,
        isEditing: true,
      });
    } else {
      this.logger.debug(`Navigate to RouteConstants.FINANCE_FUNDING_SOURCE_EDIT`);
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_EDIT, {
        fundingSourceId: this.selectedFundingSource.id,
        isEditing: true,
      });
    }
  }

  public onEditFundingChild(row) {
    this.selectFundingChildDetail(row);
    this.editSelectedFundingChild(row.id);
  }

  public onEditFundingNode(row) {
    this.selectFundingNodeDetail(row);
    this.editSelectedFundingNode(row.id);
  }

  public selectFundingNodeDetail(row) {
    if (!this.isFundingNodeSelected(row)) {
      this.selectedFundChild = null;
      this.setFundingParent(row.id)
        .pipe(
          take(1)
        ).subscribe();
    }
    // TODO: Use fundingNodeConfig to set this value
    this.canCreateFundingChild = true;
  }

  public isFundingNodeSelected(record: FundingNode) {
    return this.selectedFund &&
      this.selectedFund.fundingNode.id === record.id;
  }

  public editSelectedFundingNode(selectedFundingNodeId: string) {
    if (this.stateService.includes(RouteConstants.FINANCE_DETAIL.name)) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_NODE_ADD, {
        fundingNodeId: selectedFundingNodeId,
        fundingSourceId: this.selectedFundingSource.id,
      });
    } else {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_FUNDING_NODE, {
        fundingNodeId: selectedFundingNodeId,
        fundingSourceId: this.selectedFundingSource.id,
      });
    }
  }

  public editSelectedFundingChild(selectedFundingNodeId: string) {
    if (this.stateService.includes(RouteConstants.FINANCE_DETAIL.name) ||
      this.stateService.includes(RouteConstants.FINANCE_FUNDING_NODE_ADD.name)) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_CHILD_EDIT, {
        fundingNodeId: selectedFundingNodeId,
        fundingSourceId: this.selectedFundingSource.id,
        editing: true,
      });
    } else {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_FUNDING_CHILD, {
        fundingNodeId: selectedFundingNodeId,
        fundingSourceId: this.selectedFundingSource.id,
        editing: true,
      });
    }
  }

  private getFundingNodeWrapperSettings(): LcDataWrapperSettings {
    return {
      id: 'fundingNodeWrapper',
      dataFields: [
        {name: 'fundingNodeType', label: 'Type', sortable: false, filterable: false, exportable: true},
        {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
        {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
        {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
        {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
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
        itemsPerPage: this.FUNDING_NODE_PAGE_SIZE
      },
      showRefresh: true, isInnerObject: true,
      showExport: false, showButtonGroup: false, showSelectInput: false
    };
  }

  private getFundingChildWrapperSettings(): LcDataWrapperSettings {
    return {
      id: 'fundingChildWrapper',
      dataFields: [
        {name: 'fundingNodeType', label: 'Type', sortable: false, filterable: false, exportable: true},
        {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
        {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
        {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
        {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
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
      showRefresh: true, isInnerObject: true,
      showExport: false, showButtonGroup: false, showSelectInput: false
    };
  }

  private getFundingSourceRefWrapperSettings(): LcDataWrapperSettings {
    return {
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
        itemsPerPage: this.FUNDING_CHILD_PAGE_SIZE
      },
      showRefresh: true, isInnerObject: true,
      showExport: false, showButtonGroup: false, showSelectInput: false
    };
  }
}
