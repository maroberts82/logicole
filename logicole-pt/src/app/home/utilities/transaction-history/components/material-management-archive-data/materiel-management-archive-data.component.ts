import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {LegacyMaterialManagementHistory} from '../../models/archive-models/legacy-material-management-history-data.model';
import {RouteUtilitiesConstants} from '../../../constants/route-utilities.constants.ts';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';

@Component({
  selector: 'lc-materiel-management-archive-data',
  templateUrl: './materiel-management-archive-data.component.html'
})
export class MaterielManagementArchiveDataComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Output()
  public refreshEmitter = new EventEmitter();

  @Input()
  public tableData: Array<LegacyMaterialManagementHistory>;

  @Input()
  public isLoading: boolean;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  public allRecords: LegacyMaterialManagementHistory[] = [];
  public displayedRecords: LegacyMaterialManagementHistory[] = [];

  public searchButtonClicked: boolean = false;
  public maxRecordInfoMessage: string = '';
  public shown: boolean = false;

  @ViewChild('archiveHistoryWrapper', {static: false})
  public archiveHistoryWrapperComponent: LcDataWrapperComponent;
  public archiveHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'archiveHistoryWrapper',
    title: 'Materiel Management - Archived Transactions',
    showRefresh: true,
    exportSettings: {
      fileName: 'materielManagementArchiveTransactions'
    },
    dataFields: [
      {name: 'documentNumber', label: 'Document #', sortable: true, filterable: true, exportable: true, clickCallback: (item: LegacyMaterialManagementHistory) => this.onItemClicked(item)},
      {name: 'dodaac', label: 'Organization Identifier', sortable: false, filterable: false, exportable: true, tableViewable: false},
      {name: 'transactionCode', label: 'Transaction Code', sortable: true, filterable: true, exportable: true},
      {name: 'transactionCodeDescription', label: 'Transaction Description', sortable: false, filterable: false, exportable: true},
      {name: 'reverseTransaction', label: 'Transaction Reversed Indicator', sortable: true, filterable: true, exportable: true},
      {name: 'itemId', label: 'Item Id', sortable: true, filterable: true, exportable: true},
      {name: 'itemDescription', label: 'Item Description', sortable: true, filterable: true, exportable: true},
      {name: 'quantity', label: 'Quantity', sortable: true, filterable: true, exportable: true},
      {name: 'unitOfPurchaseCode', label: 'Unit of Purchase Code', sortable: true, filterable: true, exportable: true},
      {name: 'unitOfPurchasePrice', label: 'Unit of Purchase Price', sortable: true, filterable: true, exportable: true, dataType: 'money'},
      {name: 'total', label: 'Total', sortable: true, filterable: true, exportable: true, dataType: 'money'},
      {name: 'fundCenter', label: 'Fund Center', sortable: true, filterable: true, exportable: true},
      {name: 'sourceOfSupplyCode', label: 'Source Of Supply Code', sortable: true, filterable: true, exportable: true},
      {name: 'sourceOfSupplyTypeCode', label: 'Source Of Supply Type', sortable: true, filterable: true, exportable: true},
      {name: 'localContractNum', label: 'Local Contract #', sortable: true, filterable: true, exportable: true},
      {name: 'contractNumber', label: 'Contract #', sortable: true, filterable: true, exportable: true},
      {name: 'contractLineItemNumber', label: 'Contract Line Item #', sortable: true, filterable: true, exportable: true},
      {name: 'callNumber', label: 'Call #', sortable: true, filterable: true, exportable: true},
      {name: 'userId', label: 'User Id', sortable: false, filterable: false, exportable: true, tableViewable: false},
      {name: 'occurredDate', label: 'Date Occurred', sortable: true, filterable: true, exportable: true}
    ],
    paginationSettings: {itemsPerPage: 50}
  };

  constructor(private utilService: UtilService,
              private navigationService: StateNavigationService,
              private loggerService: LoggerService,
              private legacyDmlssHistoryService: LegacyDmlssHistoryService,
              private notificationService: NotificationService,
  ) {
  }


  public ngOnInit(): void {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public allDataUpdated(records: LegacyMaterialManagementHistory[]): void {
    this.allRecords = records.length ? records : [];
  }

  public dataDisplayUpdated(records: LegacyMaterialManagementHistory[]): void {
    this.displayedRecords = records.length ? records : [];
  }

  public processSearchResponse(response: any): void {
    this.tableData = response.hits?.fields;
    this.populateDataWrapper();
    this.evaluateRecordLimits(response.total, response.limit);
  }

  public populateDataWrapper() {
    if (this.archiveHistoryWrapperComponent) {
      this.archiveHistoryWrapperComponent.populateDataList(this.tableData);
    }
  }

  public onRefresh() {
    this.refreshEmitter.emit();
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public onItemClicked(item: LegacyMaterialManagementHistory) {
    this.navigationService.navigateToStateWithDataParameters(RouteUtilitiesConstants.MM_ARCHIVE_TRANSACTION_DETAILS, {
      'id': item.id
    });
  }

}
