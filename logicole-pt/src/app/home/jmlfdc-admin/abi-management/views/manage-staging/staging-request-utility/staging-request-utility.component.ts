import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {saveAs} from 'file-saver';
import {StagingRequestType} from '../../../models/staging-request-type.model';
import {LoggerService} from '@lc-logger-service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiTaskHistoryManagerApiService} from '../../../services/abi-task-history-manager-api.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {NotificationService} from '../../../../../../services/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-staging-request-utility',
  templateUrl: './staging-request-utility.component.html'
})
export class StagingRequestUtilityComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public stagingRequestQueueOptions: any[] = [
    {text: 'Apply Staging Updates to Production', value: StagingRequestType.APPLY_STAGING_CHANGES_TO_PRODUCTION},
    {text: 'Apply Implant Attribute Info', value: StagingRequestType.UPDATE_STAGING_IMPLANT_ATTRIBUTE},
    {
      text: 'Apply Generic ID UNSPSC Map Attribute Info',
      value: StagingRequestType.UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE
    },
    {
      text: 'Apply Critical Item Category UNSPSC Map Attribute Info',
      value: StagingRequestType.UPDATE_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP_ATTRIBUTE
    },
    {text: 'Apply NSNs to Packaging Records', value: StagingRequestType.APPLY_NSNS_TO_PACKAGING_RECORDS},
    {text: 'Download GHX Export', value: StagingRequestType.GHX_DATA_EXPORT},
    {text: 'Download MMC Exceptions', value: StagingRequestType.MMC_EXCEPTION_REPORT},
    {text: 'Download Editable Staging Data', value: StagingRequestType.OFFLINE_EDITING_SPREADSHEET},
    {text: 'Download Packaging Worksheet', value: StagingRequestType.PACKAGING_WORKSHEET},
    {
      text: 'Download Site Catalog No ABi Record Worksheet',
      value: StagingRequestType.SITE_CATALOG_NO_ABI_RECORD_WORKSHEET
    },
    {text: 'Promote Approval Candidates', value: StagingRequestType.PROMOTE_APPROVAL_CANDIDATES},
    {text: 'Apply Casing Exceptions', value: StagingRequestType.APPLY_CASING_EXCEPTIONS }
  ];
  public stagingQueueData: Array<any>;
  @ViewChild('stagingQueueDataWrapper', {static: true})
  public stagingQueueDataWrapper: LcDataWrapperComponent;
  public stagingQueueDataWrapperSettings: LcDataWrapperSettings = {
    id: 'stagingQueueDataWrapper',
    title: 'Staging Requests',
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    sortSettings: {
      defaultSortField: 'requestDate',
      sortDirection: '-',
      sortFields: [
        {label: 'Request Id', name: 'requestId'},
        {label: 'Request Date', name: 'requestDate'},
        {label: 'Request Type', name: 'requestType'},
        {label: 'Status', name: 'status'},
        {label: 'Notes', name: 'notes'}
      ]
    },
    filterSettings: {
      fields: ['requestId', 'requestDateFormatted', 'requestType', 'status', 'notes'],
      placeholder: 'Filter...'
    }
  };
  public logEventsData: Array<any>;
  @ViewChild('logEventsDataWrapper')
  public logEventsDataWrapper: LcDataWrapperComponent;
  public logEventsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'logEventsDataWrapper',
    title: 'ABi Logging Events',
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    sortSettings: {
      defaultSortField: 'entryDate',
      sortDirection: '-',
      sortFields: [
        {label: 'Date', name: 'entryDate'},
        {label: 'Category', name: 'category'},
        {label: 'Log Level', name: 'logLevel'},
        {label: 'Message', name: 'message'},
        {label: 'User', name: 'userPkiDn'},
        {label: 'Exception', name: 'exceptionText'}
      ]
    },
    filterSettings: {
      fields: ['entryDateFormatted', 'category', 'logLevel', 'message', 'userPkiDn', 'exceptionText'],
      placeholder: 'Filter...'
    }
  };
  public showStagingQueueLog: boolean = false;
  public logRequestId: string;
  public selectedStagingRequest: string = StagingRequestType.APPLY_STAGING_CHANGES_TO_PRODUCTION;
  private searchCriteriaObject: any;
  public showLoadingIcon: boolean = false;
  public minGroupSize: number = 2;
  public minOrderAmount: number = 1000;
  public mmcIdExists: boolean = false;
  public catalogSourceList: string[] = ['GHX', 'SCRIPTPRO', 'ECRI', 'Research'];
  public selectedCatalogSource: string;

  public manufacturerNameRange: string = 'A:C';

  public manufacturerNameRangeOptions: any[] = [
    {text: 'Manufacturer Names: A-C', value: 'A:C'},
    {text: 'Manufacturer Names: D-F', value: 'D:F'},
    {text: 'Manufacturer Names: G-I', value: 'G:I'},
    {text: 'Manufacturer Names: J-L', value: 'J:L'},
    {text: 'Manufacturer Names: M-O', value: 'M:O'},
    {text: 'Manufacturer Names: P-R', value: 'P:R'},
    {text: 'Manufacturer Names: S-T', value: 'S:T'},
    {text: 'Manufacturer Names: U-V', value: 'U:V'},
    {text: 'Manufacturer Names: W-Z and Special Characters', value: 'W:Z,*'},
  ];

  public startIndex: number = 0;
  public endIndex: number = 1000;
  public chunkSize: number = 1000;
  public inUseRecordCount: number = 0;
  public showSubtasks: boolean = false;

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              private abiUtilityService: AbiUtilityApiService,
              private notificationService: NotificationService,
              private abiTaskHistoryManagerService: AbiTaskHistoryManagerApiService,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnInit(): void {
    this.buildStagingQueueData();
    this.onStagingRequestTypeChanged(null);
  }

  private generateGhxItemMasterSpreadsheet(): void {
    this.abiStagingManagementService.generateGHXItemMasterSpreadsheet().subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private generateMmcExceptionReport(): void {
    this.abiStagingManagementService.generateMmcExceptionReport().subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private applyStagingChangesToProduction(): void {
    this.abiStagingManagementService.applyStagingChangesToProduction(this.startIndex, this.endIndex, this.chunkSize).subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private updateGenericIdUnspscMapAttributes(): void {
    this.abiStagingManagementService.updateGenericIdUnspscMapAttributes().subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private updateUnspscCriticalItemCategoryMapAttributes(): void {
    this.abiStagingManagementService.updateUnspscCriticalItemCategoryMapAttributes().subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private applyNsnsToPackagingRecords(): void {
    this.abiStagingManagementService.applyNsnsToPackagingRecords().subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private promoteApprovalCandidates(): void {
    this.abiStagingManagementService.promoteApprovalCandidates(this.selectedCatalogSource).subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private applyCasingExceptions(): void {
    this.abiStagingManagementService.applyCasingExceptions().subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private updateStagingImplantAttributes(): void {
    this.abiStagingManagementService.updateStagingImplantAttributes().subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private generateOfflineEditingSpreadsheet(): void {
    const mode: string = this.abiStagingManagementService.getBusinessTierSearchMode(this.searchCriteriaObject.viewMode);
    const matchOption: string = this.abiStagingManagementService.getBusinessTierMatchOption(this.searchCriteriaObject.matchOption);
    const filterData: string = this.searchCriteriaObject.searchCriteria;

    this.abiStagingManagementService.generateStagingEditingSpreadsheet(mode, matchOption, filterData).subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private generatePackagingWorksheet(): void {
    const mode: string = this.abiStagingManagementService.getBusinessTierSearchMode(this.searchCriteriaObject.viewMode);
    const matchOption: string = this.abiStagingManagementService.getBusinessTierMatchOption(this.searchCriteriaObject.matchOption);
    const filterData: string = this.searchCriteriaObject.searchCriteria;

    this.abiStagingManagementService.generatePackagingWorksheet(mode, matchOption, filterData).subscribe(response => {
      this.notificationService.infoMsg(response.notes);
      this.refreshStagingQueueData();
    });
  }

  private generateSiteCatalogNoABiRecordWorksheet(): void {
    this.abiStagingManagementService.generateSiteCatalogNoABiRecordWorksheet(this.minGroupSize, this.minOrderAmount,
      this.mmcIdExists, this.manufacturerNameRange)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.notificationService.infoMsg(response.notes);
        this.refreshStagingQueueData();
      });
  }

  public refreshStagingQueueData(): void {
    this.buildStagingQueueData();
  }

  public onStagingQueueTableCallback(command, record): void {
    switch (command) {
      case 'deleteStagingQueueRecord':
        this.abiStagingManagementService.deleteStagingRequest(record.requestId).subscribe(() => {
          this.notificationService.successMsg('The staging request was deleted.');
          this.refreshStagingQueueData();
        });
        break;
      case 'viewLog':
        this.showStagingQueueLog = true;
        this.logRequestId = record.requestId;
        this.onRefreshStagingQueueLogClicked();
        break;
      case 'downloadLog':
        const requestId = record.requestId;
        const requestType = record.requestType;
        const requestDate = this.abiUtilityService.parseDateString(record.requestDate);
        this.onDownloadLogForRequestId(requestId, requestType, requestDate);
        break;
      default:
        break;
    }
  }

  private onDownloadLogForRequestId(requestId: string, requestType: string, requestDate: Date) {
    this.showLoadingIcon = true;
    this.abiTaskHistoryManagerService.downloadTaskHistoryFile(requestId).subscribe(response => {
        const file = new Blob([response], {type: 'text/plain;charset=utf-8'});

        const exportFilename: string = 'StagingRequest.TaskHistory.' +
          this.abiUtilityService.formatDate(requestDate)
            .replace(/\//g, '')
            .replace(/ /g, '_')
            .replace(/:/g, '') +
          '.tsv';

        saveAs(file, exportFilename, {autoBom: false});
        this.showLoadingIcon = false;
      },
      () => this.showLoadingIcon = false
    );
  }

  public onRefreshStagingQueueLogClicked(): void {
    this.logEventsData = null;

    this.abiTaskHistoryManagerService.getTaskHistoryByRequestIdRecordCount(this.logRequestId).subscribe(() => {
        this.abiTaskHistoryManagerService.getTaskHistoryByRequestId(this.logRequestId).subscribe(response => {
            const data = response;
            if ((data !== null) && (typeof data !== 'undefined')) {
              for (let i = 0; i < data.length; i++) {
                data[i].entryDate = new Date(data[i].entryDate);
                data[i].id = i;
                data[i].entryDateFormatted = this.datePipe.transform(data[i].entryDate);
              }
            }
            this.logEventsData = data;
            this.logEventsDataWrapper.populateDataList(this.logEventsData);
          }
        );
      }
    );
  }

  public isPromoteApprovalCandidatesRadioSelected(): boolean {
    return this.selectedStagingRequest === StagingRequestType.PROMOTE_APPROVAL_CANDIDATES;
  }

  public isSiteCatalogNoABiRecordWorksheetRadioSelected(): boolean {
    return this.selectedStagingRequest === StagingRequestType.SITE_CATALOG_NO_ABI_RECORD_WORKSHEET;
  }

  public showBufferingControls(): boolean {
    return (this.selectedStagingRequest === StagingRequestType.APPLY_STAGING_CHANGES_TO_PRODUCTION);
  }

  public getChunkSize(): number {
    let chunkSize: number = 1000;
    if (this.selectedStagingRequest === StagingRequestType.APPLY_STAGING_CHANGES_TO_PRODUCTION) {
      chunkSize = 2000;
    }
    return chunkSize;
  }

  public showSearchControl(): boolean {
    return [StagingRequestType.OFFLINE_EDITING_SPREADSHEET, StagingRequestType.PACKAGING_WORKSHEET].indexOf(this.selectedStagingRequest) > -1;
  }

  public onRunButtonClicked(): void {
    switch (this.selectedStagingRequest) {
      case StagingRequestType.GHX_DATA_EXPORT:
        this.generateGhxItemMasterSpreadsheet();
        break;
      case StagingRequestType.MMC_EXCEPTION_REPORT:
        this.generateMmcExceptionReport();
        break;
      case StagingRequestType.APPLY_STAGING_CHANGES_TO_PRODUCTION:
        this.applyStagingChangesToProduction();
        break;
      case StagingRequestType.UPDATE_STAGING_IMPLANT_ATTRIBUTE:
        this.updateStagingImplantAttributes();
        break;
      case StagingRequestType.OFFLINE_EDITING_SPREADSHEET:
        this.generateOfflineEditingSpreadsheet();
        break;
      case StagingRequestType.PACKAGING_WORKSHEET:
        this.generatePackagingWorksheet();
        break;
      case StagingRequestType.SITE_CATALOG_NO_ABI_RECORD_WORKSHEET:
        this.generateSiteCatalogNoABiRecordWorksheet();
        break;
      case StagingRequestType.UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE:
        this.updateGenericIdUnspscMapAttributes();
        break;
      case StagingRequestType.UPDATE_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP_ATTRIBUTE:
        this.updateUnspscCriticalItemCategoryMapAttributes();
        break;
      case StagingRequestType.APPLY_NSNS_TO_PACKAGING_RECORDS:
        this.applyNsnsToPackagingRecords();
        break;
      case StagingRequestType.PROMOTE_APPROVAL_CANDIDATES:
        this.promoteApprovalCandidates();
        break;
      case StagingRequestType.APPLY_CASING_EXCEPTIONS:
        this.applyCasingExceptions();
        break;
    }
  }

  public onSearchCriteriaChanged(criteria: any): void {
    this.searchCriteriaObject = criteria;
  }

  private buildStagingQueueData(): void {
    this.abiStagingManagementService.getStagingRequests(this.showSubtasks).subscribe(response => {
      const data = response;
      for (let i = 0; i < data.length; i++) {
        data[i].id = i + 1;
        data[i].requestDate = new Date(data[i].requestDate);
        data[i].requestType = this.formatRequestType(data[i].requestType);
        data[i].requestDateFormatted = this.datePipe.transform(data[i].requestDate);
      }
      this.stagingQueueData = data;
      this.stagingQueueDataWrapper.populateDataList(this.stagingQueueData);
    });
  }

  public stagingQueueDataUpdated(records: any[]): void {
    this.stagingQueueData = records || [];
  }

  public stagingQueueLogDataUpdated(records: any[]): void {
    this.logEventsData = records || [];
  }

  private formatRequestType(requestType: string): string {
    let formattedRequestType = requestType;
    switch (requestType) {
      case 'BUILD_GHX_ITEM_MASTER_SPREADSHEET':
        formattedRequestType = 'Download GHX Export';
        break;
      case 'PROCESS_HCPCS_IMPLANT_UPLOAD':
        formattedRequestType = 'HCPCS Implant Data Upload';
        break;
      case 'RUN_STAGING_POST_PROCESS':
        formattedRequestType = 'Apply Post Processing Updates';
        break;
      case 'BUILD_MMC_EXCEPTION_REPORT':
        formattedRequestType = 'Download MMC Exceptions';
        break;
      case 'RUN_APPLY_STAGING_CHANGES_TO_PRODUCTION':
        formattedRequestType = 'Apply Staging Updates to Production';
        break;
      case 'APPLY_STAGING_CHANGES_TO_PRODUCTION_SUBTASK':
        formattedRequestType = 'Apply Staging updates to Production Subtask';
        break;
      case 'UPDATE_STAGING_IMPLANT_ATTRIBUTES':
        formattedRequestType = 'Apply Implant Attribute Info';
        break;
      case 'UPDATE_COMMODITY_TYPE_ATTRIBUTES':
        formattedRequestType = 'Apply Commodity Type Attribute Info';
        break;
      case 'BUILD_STAGING_EDITING_SPREADSHEET':
        formattedRequestType = 'Download Editable Staging Data';
        break;
      case 'PROCESS_STAGING_FILE_UPLOAD':
        formattedRequestType = 'Apply Uploaded Staging Edits';
        break;
      case 'BUILD_PACKAGING_WORKSHEET':
        formattedRequestType = 'Download Packaging Worksheet';
        break;
      case 'BUILD_SITE_CATALOG_NO_ABI_RECORD_WORKSHEET':
        formattedRequestType = 'Build Site Catalog No ABi Record Worksheet';
        break;
      case 'PROCESS_COMMODITY_TYPE_UPLOAD':
        formattedRequestType = 'Commodity Type Data Upload';
        break;
      case 'PROCESS_GENERIC_ID_UNSPSC_MAP_UPLOAD':
        formattedRequestType = 'Generic ID UNSPSC Map Data Upload';
        break;
      case 'UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE':
        formattedRequestType = 'Apply Generic ID UNSPSC Map Attribute Info';
        break;
      case 'PROCESS_PACKAGING_WORKSHEET_UPLOAD':
        formattedRequestType = 'Apply Packaging Worksheet Updates to Staging';
        break;
      case 'PROCESS_ECRI_UPLOAD':
        formattedRequestType = 'Apply ECRI Equipment Product Information Updates';
        break;
      case 'PROCESS_MMC_NSN_MAP_UPLOAD':
        formattedRequestType = 'MMC to NSN Map Data Upload';
        break;
      case 'APPLY_NSNS_TO_PACKAGING_RECORDS':
        formattedRequestType = 'Apply NSNs to Packaging Records.';
        break;
      case 'PROMOTE_APPROVAL_CANDIDATES':
        formattedRequestType = 'Promote Approval Candidates';
        break;
      case 'PROCESS_GHX_UPLOAD':
        formattedRequestType = 'Process GHX Upload';
        break;
      case 'UPLOAD_ABI_FILE':
        formattedRequestType = 'Upload ABi File';
        break;
      case 'APPLY_CASING_EXCEPTIONS':
        formattedRequestType = 'Apply Casing Exceptions';
    }
    return formattedRequestType;
  }

  public trackByRequestId(index, record) {
    return record.requestId;
  }

  public onStagingRequestTypeChanged(event: any): void {
    this.chunkSize = this.getChunkSize();
    if (this.showBufferingControls()) {
      this.getInUseRecordsCount();
    }
  }

  public getInUseRecordsCount(): void {
    this.inUseRecordCount = 0;
    this.abiStagingManagementService.getInUseRecordsCount().subscribe((response) => {
      this.inUseRecordCount = response;
      this.endIndex = this.inUseRecordCount;
    });
  }

  public showInUseRecordsMessage(): boolean {
    return (this.inUseRecordCount !== 0);
  }

  public onShowSubtasksChanged(): void {
    this.buildStagingQueueData();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
