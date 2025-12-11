import { Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild } from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import { Subject } from 'rxjs';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';
import {NotificationService} from '@lc-services/*';
import {EquipmentArchiveTransactions} from '../../models/archive-models/equipment-archive-transactions.model';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';
import {ArchiveOrganization} from '../../models/archive-models/archive-organization.model';

@Component({
  selector: 'lc-equipment-archive-data',
  templateUrl: './equipment-archive-data.component.html'
})
export class EquipmentArchiveDataComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output()
  public refreshEmitter = new EventEmitter();

  @Input() public tableData: Array<EquipmentArchiveTransactions>;
  @Input() public selectedOrg: ArchiveOrganization;
  @Input()  public isLoading: boolean = false;

  public allRecords: EquipmentArchiveTransactions[] = [];
  public displayedRecords: EquipmentArchiveTransactions[] = [];
  public searchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchButtonClicked: boolean = false;
  public shown: boolean = false;

  public maxRecordInfoMessage: string = '';

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('equipmentArchiveHistoryWrapper', {static: false})
  public equipmentArchiveHistoryWrapperComponent: LcDataWrapperComponent;
  public equipmentArchiveHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'equipmentArchiveHistoryWrapper',
    title: 'Equipment - Archived Transactions',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 50},
    exportSettings: {
      exportAsExcelCsv: true,
      fileName: 'equipmentArchiveTransactions'
    },
    dataFields: [
      {name: 'documentNumber', label: 'Document #', sortable: true, filterable: true, exportable: true, clickCallback: (item: EquipmentArchiveTransactions) => this.onItemClicked(item)},
      {name: 'transactionCode', label: 'Transaction Code', sortable: true, filterable: true, exportable: true},
      {name: 'quantity', label: 'Quantity', sortable: true, filterable: true, exportable: true},
      {name: 'userId', label: 'User Id', sortable: true, filterable: true, exportable: true},
      {name: 'occurredDate', label: 'Date Created', sortable: true, filterable: true, exportable: true, dataType: 'dateTime'}
    ]
  };

  constructor(private utilService: UtilService,
              private navigationService: StateNavigationService,
              private loggerService: LoggerService,
              private legacyDmlssHistoryService: LegacyDmlssHistoryService,
              private notificationService: NotificationService) { }

  public ngOnInit(): void {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public allDataUpdated(records: EquipmentArchiveTransactions[]): void {
    this.allRecords = records.length ? records : [];
  }

  public dataDisplayUpdated(records: EquipmentArchiveTransactions[]): void {
    this.displayedRecords = records.length ? records : [];
  }

  public onReasonsRefresh() {
    this.refreshEmitter.emit();
  }

  public processSearchResponse(response: any): void {
    this.tableData = response.hits?.fields;
    this.tableData.forEach(data => {
      if (data.transactionCode === 'DAE' || data.transactionCode === 'IAE') {
        data.quantity = data.authQuantity;
      } else {
        data.quantity = data['inner_hits']?.ecnList?.hits?.total?.value;
      }
    })

    this.populateDataWrapper();
    this.evaluateRecordLimits(response.total, response.limit);
  }

  public populateDataWrapper() {
    if (this.equipmentArchiveHistoryWrapperComponent) {
      this.equipmentArchiveHistoryWrapperComponent.populateDataList(this.tableData);
    }
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public onItemClicked(item: EquipmentArchiveTransactions) {
    this.navigationService.navigateToStateWithDataParameters(RouteUtilitiesConstants.EQUIPMENT_ARCHIVE_TRANSACTION_DETAILS, {
      'transactionSerial': item.transactionSerial,
      'dodaac': this.selectedOrg.identifier,
      'documentNumber': item.documentNumber,
      'transactionCode': item.transactionCode
    });
  }

}
