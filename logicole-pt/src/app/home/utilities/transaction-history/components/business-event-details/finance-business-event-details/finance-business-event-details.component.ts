import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {FinanceBusinessEvent} from '../../../models/finance-models/finance-business-event.model';
import {Subject} from 'rxjs';
import {Balances} from '../../../../../finance/models/balances.model';
import {UtilService} from '../../../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FundingSourceRef} from '../../../../../finance/models/funding-source/funding-source-ref.model';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {TransactionHistoryService} from '../../../services/transaction-history.service';
import {SLOA} from '../../../../../finance/models/SLOA.model';

@Component({
  selector: 'lc-finance-business-event-details',
  templateUrl: './finance-business-event-details.component.html'
})
export class FinanceBusinessEventDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public balanceUpdatesDisplay: string;
  public isLoading: boolean;

  public expenseCenterSloaSelected: SLOA;
  public projectCenterSloaSelected: SLOA;

  @Input()
  public financeBusinessEvent: FinanceBusinessEvent;

  public expenseCenterFundingSourceDisplayedRecords: FundingSourceRef[] = [];
  public expenseCenterAllFundingSourceRecords: FundingSourceRef[] = [];
  @ViewChild('expenseCenterFundingSourceWrapper', {static: false})
  public expenseCenterFundingSourceWrapperComponent: LcDataWrapperComponent;
  public expenseCenterFundingSourceWrapperSettings: LcDataWrapperSettings = {
    id: 'expenseCenterFundingSourceWrapper',
    title: 'Funding Sources',
    isInnerObject: true,
    exportSettings: {
      fileName: 'expenseCenterFundingSources'
    },
    dataFields: [
      {label: 'Name', name: 'name', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'type', sortable: true, filterable: true, exportable: true},
      {label: 'Sub Type', name: 'subType', sortable: true, filterable: true, exportable: true},
      {label: 'Financial System', name: 'financialSystemName', sortable: true, filterable: true, exportable: true},
      {
        label: 'SLOA Activity',
        name: 'sloaActivity',
        title: 'Standard Line of Accounting',
        sortable: true,
        filterable: true,
        exportable: true,
        clickCallback: (item: FundingSourceRef) => this.onExpenseCenterSloaClicked(item)
      },
      {label: 'Begin Date', name: 'beginDate', dataType: 'date', sortable: true, filterable: true, exportable: true},
      {label: 'End Date', name: 'endDate', dataType: 'date', sortable: true, filterable: true, exportable: true},
      {label: 'Begin Fiscal Year', name: 'startFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'End Fiscal Year', name: 'endFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'Owning Organization Name', name: 'owningOrgName', sortable: true, filterable: true, exportable: true},
      {label: 'Status', name: 'status', sortable: true, filterable: true, exportable: true}
    ],
    paginationSettings: {itemsPerPage: 10}
  };

  public projectCenterFundingSourceAllRecords: FundingSourceRef[] = [];
  public projectCenterFundingSourceDisplayedRecords: FundingSourceRef[] = [];
  @ViewChild('projectCenterFundingSourceWrapper', {static: false})
  public projectCenterFundingSourceWrapperComponent: LcDataWrapperComponent;
  public projectCenterFundingSourceWrapperSettings: LcDataWrapperSettings = {
    id: 'projectCenterFundingSourceWrapper',
    title: 'Funding Sources',
    isInnerObject: true,
    exportSettings: {
      fileName: 'expenseCenterFundingSources'
    },
    dataFields: [
      {label: 'Name', name: 'name', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'type', sortable: true, filterable: true, exportable: true},
      {label: 'Sub Type', name: 'subType', sortable: true, filterable: true, exportable: true},
      {label: 'Financial System', name: 'financialSystemName', sortable: true, filterable: true, exportable: true},
      {
        label: 'SLOA Activity',
        name: 'sloaActivity',
        title: 'Standard Line of Accounting',
        sortable: true,
        filterable: true,
        exportable: true,
        clickCallback: (item: FundingSourceRef) => this.onProjectCenterSloaClicked(item)
      },
      {label: 'Begin Date', name: 'beginDate', dataType: 'date', sortable: true, filterable: true, exportable: true},
      {label: 'End Date', name: 'endDate', dataType: 'date', sortable: true, filterable: true, exportable: true},
      {label: 'Begin Fiscal Year', name: 'startFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'End Fiscal Year', name: 'endFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'Owning Organization Name', name: 'owningOrgName', sortable: true, filterable: true, exportable: true},
      {label: 'Status', name: 'status', sortable: true, filterable: true, exportable: true}
    ],
    paginationSettings: {itemsPerPage: 10}
  };

  constructor(private utilService: UtilService,
              private notificationService: NotificationService,
              private transactionHistoryService: TransactionHistoryService) {
  }

  public ngOnInit(): void {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadTableData() {
    this.expenseCenterSloaSelected = null;
    this.projectCenterSloaSelected = null;

    this.transactionHistoryService.getAsyncCall()
      .pipe(takeUntil(this.destroy$)).subscribe(_ => {

      if (this.expenseCenterFundingSourceWrapperComponent) {
        this.expenseCenterAllFundingSourceRecords = this.financeBusinessEvent.expenseCenterRef.fundingSourceRefs;
        this.expenseCenterFundingSourceWrapperComponent.populateDataList(this.mapExtraFundingSourceFields(this.expenseCenterAllFundingSourceRecords));
      }

      if (this.projectCenterFundingSourceWrapperComponent) {
        this.projectCenterFundingSourceAllRecords = this.financeBusinessEvent.projectCenterRef.fundingSourceRefs;
        this.projectCenterFundingSourceWrapperComponent.populateDataList(this.mapExtraFundingSourceFields(this.projectCenterFundingSourceAllRecords));
      }

    });
  }

  private mapExtraFundingSourceFields(fundingSourceData: FundingSourceRef[]): FundingSourceRef[] {
    return fundingSourceData.map(response => {
      return {
        ...response,
        financialSystemName: response?.financialSystemRef?.name,
        owningOrgName: response?.owningOrg?.name,
        sloaActivity: this.determineSloaCellData(response?.sloa)
      };
    });
  }

  private determineSloaCellData(sloa: SLOA): string {
    if (!this.utilService.isNullOrEmpty(sloa)) {
      return 'View Details';
    }
  }

  // Recommend moving this to the BT call that gets the Finance BT Event
  public getFinanceOutputGroup(balanceUpdates: Balances): void {
    if (!this.utilService.isNullOrEmpty(balanceUpdates)) {
      this.balanceUpdatesDisplay = balanceUpdates.commitments ? 'COMMITMENT' :
        balanceUpdates.credits ? 'CREDIT' :
          balanceUpdates.expenses ? 'EXPENSE' :
            balanceUpdates.nSales ? 'NSALE' :
              balanceUpdates.obligations ? 'OBLIGATION' :
                balanceUpdates.rSales ? 'RSALE' :
                  balanceUpdates.surcharges ? 'SURCHARGE' : '';
    } else {
      this.balanceUpdatesDisplay = '';
    }
  }

  private onExpenseCenterSloaClicked(item: FundingSourceRef) {
    this.expenseCenterSloaSelected = item.sloa;
  }

  private onProjectCenterSloaClicked(item: FundingSourceRef) {
    this.projectCenterSloaSelected = item.sloa;
  }

  public onCloseSelectedExpenseCenterSloa() {
    this.expenseCenterSloaSelected = null;
  }

  public onCloseSelectedProjectCenterSloa() {
    this.projectCenterSloaSelected = null;
  }
}
