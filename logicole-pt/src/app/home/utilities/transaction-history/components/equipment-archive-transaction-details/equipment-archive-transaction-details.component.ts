import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';
import {Transition} from '@uirouter/core';
import {LoggerService} from '@lc-logger-service';
import {finalize, takeUntil} from 'rxjs/operators';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LegacyDmlssHistoryApiService} from '../../services/legacy-dmlss-history-api.service';
import {Subject} from 'rxjs';
import {EquipmentArchiveTransactions} from '../../models/archive-models/equipment-archive-transactions.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-equipment-archive-transactions',
  templateUrl: './equipment-archive-transaction-details.component.html'
})
export class EquipmentArchiveTransactionDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private documentNumber: string;
  private dodaac: string;
  private transactionSerial: string;

  public isLoading: boolean;
  public showDetail: boolean;

  public searchResultsPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  public transactionCode: string;

  public allRecords: EquipmentArchiveTransactions[] = [];
  public displayData: EquipmentArchiveTransactions[] = [];
  public displayedRecords: EquipmentArchiveTransactions[] = [];
  public detailRecord: EquipmentArchiveTransactions = new EquipmentArchiveTransactions();

  @ViewChild('itemWrapper', {static: false})
  public itemWrapperComponent: LcDataWrapperComponent;
  public itemWrapperSettings: LcDataWrapperSettings = {
    id: 'itemWrapper',
    title: 'Items',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 5},
    exportSettings: {
      exportAsExcelCsv: true,
      fileName: 'equipmentItems'
    },
    dataFields: [
      {name: 'meEcn', label: 'ECN', sortable: true, filterable: true, exportable: true, dataType: 'string', clickCallback: (item: EquipmentArchiveTransactions) => this.onItemClicked(item)},
      {name: 'newItemId', label: 'Item Id', sortable: true, filterable: true, exportable: true},
      {name: 'customerIdName', label: 'Customer', sortable: true, filterable: true, exportable: true},
      {name: 'transactionReversed', label: 'Reversed Indicator', sortable: true, filterable: true, exportable: true},
      {name: 'reversalUserId', label: 'Reversed By', sortable: true, filterable: true, exportable: true},
      {name: 'reversalOccurredDate', label: 'Reversed Date', sortable: true, filterable: true, exportable: true, dataType: 'dateTime'},
    ]
  };

  @ViewChild('itemWrapperNoECN', {static: false})
  public itemWrapperNoECNComponent: LcDataWrapperComponent;
  public itemWrapperNoECNSettings: LcDataWrapperSettings = {
    id: 'itemWrapperNoECN',
    title: 'Items',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 5},
    exportSettings: {
      exportAsExcelCsv: true,
      fileName: 'equipmentItems'
    },
    dataFields: [
      {name: 'newItemId', label: 'Item Id', sortable: true, filterable: true, exportable: true},
      {name: 'customerIdName', label: 'Customer', sortable: true, filterable: true, exportable: true},
      {name: 'transactionReversed', label: 'Reversed Indicator', sortable: true, filterable: true, exportable: true},
      {name: 'reversalUserId', label: 'Reversed By', sortable: true, filterable: true, exportable: true},
      {name: 'reversalOccurredDate', label: 'Reversed Date', sortable: true, filterable: true, exportable: true, dataType: 'dateTime'},
    ]
  };

  constructor(private legacyDmlssHistoryApiService: LegacyDmlssHistoryApiService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private transition: Transition,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (this.transition.params()) {
      this.transactionSerial = this.transition.params().transactionSerial;
      this.dodaac = this.transition.params().dodaac;
      this.documentNumber = this.transition.params().documentNumber;
      this.transactionCode = this.transition.params().transactionCode;

      if (this.transactionSerial) {
        this.loadDetails();
      } else {
        this.navigationService.navigateToState(RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL);
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack() {
    this.navigationService.navigateToState(RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL);
  }

  public onRefreshButtonClicked() {
    this.loadDetails();
  }

  private loadDetails() {
    if (this.transactionSerial) {
      this.legacyDmlssHistoryApiService.findArchiveECNsByTransactionSerial(this.transactionSerial, this.dodaac, this.documentNumber)
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$)).subscribe(response => {
        this.displayData = response;
        this.displayData.forEach((record: EquipmentArchiveTransactions) => {
          if (record.transactionCode === 'DAE' || record.transactionCode === 'IAE') {
            if (record.newOrganizationId && record.newOrganizationName) {
              record.customerIdName = record.newOrganizationId + ' - ' + record.newOrganizationName;
            } else if (record.newOrganizationId && (record.newOrganizationName === '' || record.newCustomerOrganizationName === null)) {
              record.customerIdName = record.newOrganizationId;
            } else if (record.newOrganizationName && (record.newOrganizationId === '' || record.newOrganizationId === null)) {
              record.customerIdName = record.newOrganizationName;
            } else {
              record.customerIdName = '';
            }
          } else {
            if (record.newCustomerOrganizationId && record.newCustomerOrganizationName) {
              record.customerIdName = record.newCustomerOrganizationId + ' - ' + record.newCustomerOrganizationName;
            } else if (record.newCustomerOrganizationId && (record.newCustomerOrganizationName === '' || record.newCustomerOrganizationName === null)) {
              record.customerIdName = record.newCustomerOrganizationId;
            } else if (record.newCustomerOrganizationName && (record.newCustomerOrganizationId === '' || record.newCustomerOrganizationId === null)) {
              record.customerIdName = record.newCustomerOrganizationName;
            } else {
              record.customerIdName = '';
            }
          }
        });
        if (this.itemWrapperComponent) {
          this.itemWrapperComponent.populateDataList(this.displayData);
        } else if (this.itemWrapperNoECNComponent) {
          this.itemWrapperNoECNComponent.populateDataList(this.displayData);
        }
        if (this.displayData.length == 1 && (this.displayData[0].transactionCode === 'DAE' || this.displayData[0].transactionCode === 'IAE')) {
          this.onItemClicked(this.displayData[0]);
        }
      });
    }
  }

  private onItemClicked(item: EquipmentArchiveTransactions) {
    this.detailRecord = item;

    if (this.detailRecord.equipmentLoanDate != null && this.detailRecord.loanDaysQuantity != null) {
      let returnDate = new Date(this.detailRecord.equipmentReturnDate);
      returnDate.setDate(this.detailRecord.equipmentLoanDate.getDate() + this.detailRecord.loanDaysQuantity);
      this.detailRecord.equipmentReturnDate = returnDate;
    }

    if (!this.utilService.isStringNullOrEmpty(this.detailRecord.oldCustomerOrganizationId)
      && !this.utilService.isStringNullOrEmpty(this.detailRecord.oldCustomerOrganizationName)) {
      this.detailRecord.oldCustomerIdAndName = this.detailRecord.oldCustomerOrganizationId.concat(' - ', this.detailRecord.oldCustomerOrganizationName);
    }

    if (!this.utilService.isStringNullOrEmpty(this.detailRecord.newCustomerOrganizationId)
      && !this.utilService.isStringNullOrEmpty(this.detailRecord.newCustomerOrganizationName)) {
      this.detailRecord.newCustomerIdAndName = this.detailRecord.newCustomerOrganizationId.concat(' - ', this.detailRecord.newCustomerOrganizationName);
    }

    this.showDetail = true;
  }
}
