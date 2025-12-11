import {AfterContentChecked, Component, OnInit, ViewChild} from '@angular/core';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {LoggerService, NotificationService, StateNavigationService} from '../../../../../../services/core';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiTaskHistoryManagerApiService} from '../../../services/abi-task-history-manager-api.service';
import {AbiDeltaManagementApiService} from '../../../services/abi-delta-management-api.service';
import {AbiConfigurationManagerApiService} from '../../../services/abi-configuration-manager-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {RouteConstants} from '../../../../../../constants';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';

@Component({
  selector: 'lc-view-delta-records',
  templateUrl: './view-delta-records.component.html'
})
export class ViewDeltaRecordsComponent implements OnInit, AfterContentChecked {

  public loadingData: boolean = false;
  public searchInput: string = '';
  public deltaRequestStatusList: Array<any>;
  public deltaOperationsCollapsed: boolean = true;
  public deltaRequestQueueCollapsed: boolean = true;
  public deltaRequestLogCollapsed: boolean = true;
  public logEventsData: Array<any> = null;
  @ViewChild('logDataWrapper', { static: true })
  public logDataWrapper: LcDataWrapperComponent;
  public logDataWrapperSettings: LcDataWrapperSettings = {
    id: 'logDataWrapper',
    title: 'ABi Logging Events',
    filterSettings: {
      placeholder: 'Filter...',
      fields: ['entryDateFormatted', 'category', 'requestId', 'logLevel', 'message', 'userPkiDn']
    },
    sortSettings: {
      defaultSortField: 'entryDate',
      sortDirection: '-',
      sortFields: [
        {label: 'Date', name: 'entryDate'},
        {label: 'Category', name: 'category'},
        {label: 'Request ID', name: 'requestId'},
        {label: 'Log Level', name: 'logLevel'},
        {label: 'Message', name: 'message'},
        {label: 'User', name: 'userPkiDn'}
      ]
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'abiLoggingEvents',
      columns: [
        {header: 'Date', fieldName: 'entryDateFormatted'},
        {header: 'Category', fieldName: 'category'},
        {header: 'Request ID', fieldName: 'requestId'},
        {header: 'Log Level', fieldName: 'logLevel'},
        {header: 'Message', fieldName: 'message'},
        {header: 'User', fieldName: 'userPkiDn'}
      ],
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  public deltaRecordCounts: any = {};
  public viewLogRequestId: string = null;
  public totalNumberOfLogRecords: number;
  public showLogBufferingEditFields: boolean = false;
  public deltaPagedRecords: any[] = [];
  @ViewChild('deltaDataWrapper')
  public deltaDataWrapper: LcDataWrapperComponent;
  public deltaDataWrapperSettings: LcDataWrapperSettings = {
    id: 'deltaDataWrapper',
    title: 'ABi Delta',
    sortSettings: {
      defaultSortField: 'enterpriseProductIdentifier',
      sortFields: [
        {label: 'Enterprise Product Identifier', name: 'enterpriseProductIdentifier'},
        {label: 'Manufacturer', name: 'manufacturer'},
        {label: 'Manufacturer Catalog Number', name: 'manufacturerCatalogNumber'},
        {label: 'NDC', name: 'ndc'},
        {label: 'Common Model', name: 'commonModel'},
        {label: 'Short Item Description', name: 'shortItemDescription'},
        {label: 'Long Item Description', name: 'longItemDescription'},
        {label: 'Product Status', name: 'productStatus'},
        {label: 'UNSPSC Code', name: 'unspscCode'},
        {label: 'Site Count', name: 'siteCount'},
        {label: 'Equipment Count', name: 'equipmentCount'},
        {label: 'Catalog Source', name: 'catalogSource'},
        {label: 'Staging Record Status', name: 'recordStatus'}
      ],
      sortDirection: ''
    },
    filterSettings: {
      fields: [
        'enterpriseProductIdentifier',
        'manufacturer',
        'manufacturerCatalogNumber',
        'ndc',
        'commonModel',
        'shortItemDescription',
        'longItemDescription',
        'productStatus',
        'unspscCode',
        'siteCount',
        'equipmentCount',
        'catalogSource',
        'recordStatus'
      ],
      placeholder: 'Filter...'
    },
    exportSettings: {
      columns: [
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'manufacturer', header: 'Manufacturer'},
        {fieldName: 'manufacturerCatalogNumber', header: 'Manufacturer Catalog Number'},
        {fieldName: 'ndc', header: 'NDC'},
        {fieldName: 'commonModel', header: 'Common Model'},
        {fieldName: 'shortItemDescription', header: 'Short Item Description'},
        {fieldName: 'longItemDescription', header: 'Long Item Description'},
        {fieldName: 'productStatus', header: 'Product Status'},
        {fieldName: 'unspscCode', header: 'UNSPSC Code'},
        {fieldName: 'siteCount', header: 'Site Count'},
        {fieldName: 'equipmentCount', header: 'Equipment Count'},
        {fieldName: 'catalogSource', header: 'Catalog Source'},
        {fieldName: 'recordStatus', header: 'Staging Record Status'},
      ],
      fileName: 'abiDelta',
      generateHeaders: true,
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  constructor(private logger: LoggerService,
              private abiDeltaManagementService: AbiDeltaManagementApiService,
              private abiSelectedRowsService: AbiSelectedRowsService,
              public abiRecordNavigationService: AbiRecordNavigationService,
              private arraySortPipe: ArraySortPipePipe,
              private notificationService: NotificationService,
              private abiTaskHistoryManagerService: AbiTaskHistoryManagerApiService,
              private abiConfigurationManagerService: AbiConfigurationManagerApiService,
              public abiUtilityService: AbiUtilityApiService,
              private datePipe: DmlesDatePipe,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.getDeltaRequestStatusList();
    this.getABiConfigurationSettings();
  }

  public ngAfterContentChecked(): void {
    if (this.abiDeltaManagementService.refreshDeltaListNeeded && this.navigationService.isCurrentState(RouteConstants.ABI_STAGING_VIEW_DELTA_RECORDS.name)) {
      this.abiDeltaManagementService.refreshDeltaListNeeded = false;
      this.executeSearch(false);
    }
  }

  public isResultSetTooLarge(): boolean {
    return (Number(this.abiRecordNavigationService.rowsReturned) >= 1000);
  }

  public executeSearch(clearFilters: boolean) {
    this.loadingData = true;
    this.abiRecordNavigationService.clearProductsData();
    if (clearFilters) {
      this.abiRecordNavigationService.clearLastSearchFilter();
    }
    this.abiDeltaManagementService.searchRecords(this.searchInput).subscribe(response => {
        this.abiRecordNavigationService.setProductsData(response);
        this.deltaPagedRecords = this.abiRecordNavigationService.getProductsData();
        this.deltaDataWrapper.populateDataList(this.abiRecordNavigationService.getProductsData());
        this.abiRecordNavigationService.rowsReturned = this.abiRecordNavigationService.getProductsData().length;
        this.abiRecordNavigationService.setLastSearchFilter(this.searchInput);
        this.loadingData = false;
      },
      () => this.loadingData = false
    );
  }

  public getDeltaRequestStatusList(): void {
    this.getRecordCountsAndBuildStatusList();
  }

  private getRecordCountsAndBuildStatusList(): void {
    this.abiDeltaManagementService.getDeltaRecordCounts().subscribe(response => {
      this.deltaRecordCounts = response;
    });

    this.abiDeltaManagementService.getDeltaRequestStatusList().subscribe(response => {
      this.deltaRequestStatusList = this.arraySortPipe.transform(response, '-requestDate');
      this.deltaRequestQueueCollapsed = false;
    });
  }

  public getABiConfigurationSettings(): void {
    this.abiConfigurationManagerService.getABiConfigurationSettings().subscribe(response => {
      this.abiConfigurationManagerService.configSettings = response;
    });
  }

  public regRowClick(rowData) {
    this.abiRecordNavigationService.selectedRecord = rowData;
    this.abiDeltaManagementService.setInitialRecord(rowData);

    this.abiDeltaManagementService.getDeltaUpdateInformation(this.abiRecordNavigationService.selectedRecord.id).subscribe(response => {
      this.abiDeltaManagementService.deltaUpdateInformation = response;
      this.abiDeltaManagementService.goToPageIndex(this.abiRecordNavigationService.selectedRecordIndex);
      this.abiDeltaManagementService.resetSelectedRecord();
      this.abiDeltaManagementService.createOverriddenFieldsLookup();

      this.navigationService.navigateTo(RouteConstants.ABI_STAGING_DELTA_RECORD_DETAILS);
    });
  }

  public onAutoMoveClicked() {
    this.abiDeltaManagementService.autoMoveDeltaToStaging().subscribe(response => {
      this.getDeltaRequestStatusList();
      this.executeSearch(false);
    });
    this.notificationService.infoMsg('Auto Move Request has been submitted. Open the Delta Request Queue panel and use the Refresh Status button to monitor the status of the request.');
    this.getDeltaRequestStatusList();
    this.executeSearch(false);
  }

  // TODO
  // will be reworking BT and PT to get the logging information from the Application Log via Elastic Search.
  // Leaving this here because I might be able to reuse some of the UI logic and REST API methods
  public onViewLogForRequestId(requestId: string) {
    this.viewLogRequestId = requestId;
    this.showLogBufferingEditFields = false;
    this.deltaRequestLogCollapsed = false;
    this.abiTaskHistoryManagerService.getTaskHistoryByRequestIdRecordCount(requestId).subscribe(response => {
      this.totalNumberOfLogRecords = response;
      this.showLogBufferingEditFields = this.totalNumberOfLogRecords > 1000;
      this.onRefreshLogTable();
    });
  }

  public onRefreshLogTable(): void {
    this.logEventsData = null;
    this.abiTaskHistoryManagerService.getTaskHistoryByRequestId(this.viewLogRequestId).subscribe(response => {
      const data = response;
      if ((data !== null) && (typeof data !== 'undefined')) {
        for (let i = 0; i < data.length; i++) {
          data[i].entryDate = new Date(data[i].entryDate);
          data[i].entryDateFormatted = this.datePipe.transform(data[i].entryDate);
          data[i].id = i;
        }
      }
      this.logEventsData = data;
      this.logDataWrapper.populateDataList(this.logEventsData);
    });
  }

  public onDownloadLogForRequestId(requestId: string, requestDate: Date) {
    this.abiTaskHistoryManagerService.downloadTaskHistoryFile(requestId).subscribe(response => {
      const file = new Blob([response], {type: 'text/plain;charset=utf-8'});

      const exportFilename = 'DeltaRequest.TaskHistory.' +
        this.abiUtilityService.formatDate(requestDate)
          .replace('/', '')
          .replace(' ', '_')
          .replace(':', '') +
        '.tsv';

      saveAs(file, exportFilename);
    });
  }

  public onDeleteRequestButtonClicked(deltaRequestId: any) {
    this.abiDeltaManagementService.deleteDeltaRequest(deltaRequestId).subscribe(() => {
      this.logEventsData = null;
      this.notificationService.successMsg('Delta Request has been deleted successfully.', null);
      this.getDeltaRequestStatusList();
    });
  }

  public getGhxAutomoveSetting(): string {
    if (this.abiConfigurationManagerService.configSettings !== null) {
      const val: string = this.abiConfigurationManagerService.configSettings.GhxAutomoveIsEnabled.value;
      return (val === 'true' ? 'ENABLED' : 'DISABLED');
    } else {
      return '';
    }
  }

  public getScriptProAutomoveSetting(): string {
    if (this.abiConfigurationManagerService.configSettings !== null) {
      const val: string = this.abiConfigurationManagerService.configSettings.ScriptProAutomoveIsEnabled.value;
      return (val === 'true' ? 'ENABLED' : 'DISABLED');
    } else {
      return '';
    }
  }

  public deltaDataUpdated(data: any[]): void {
    this.deltaPagedRecords = data || [];
  }

  public allDeltaDataUpdated(data: any[]): void {
    this.abiRecordNavigationService.setProductsData(data || []);
  }

  public logDataUpdated(data: any[]): void {
    this.logEventsData = data || [];
  }

}
