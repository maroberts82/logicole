import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {UploadType} from '../../../models/upload-type.model';
import {AbiFileManagerApiService} from '../../../services/abi-file-manager-api.service';
import {AbiTaskHistoryManagerApiService} from '../../../services/abi-task-history-manager-api.service';
import {LoggerService, NotificationService} from '../../../../../../services/core';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {FileManagerService} from '../../../../../../services/file-manager.service';

@Component({
  selector: 'lc-manage-uploads-utility',
  templateUrl: './manage-uploads-utility.component.html'
})
export class ManageUploadsUtilityComponent implements OnInit {

  public uploadTypes: any[] = [
    {text: 'Upload ScriptPro Delta', value: UploadType.SCRIPTPRO},
    {text: 'Upload GHX Delta', value: UploadType.GHX},
    {text: 'Upload HCPCS Implant Data', value: UploadType.HCPCS_IMPLANT},
    {text: 'Upload Packaging Worksheet', value: UploadType.PACKAGING_WORKSHEET},
    {text: 'Upload GenericID to UNSPSC Map Data', value: UploadType.GENERIC_ID_UNSPSC_MAP},
    {text: 'Upload MMC to NSN Map Data', value: UploadType.MMC_NSN_MAP},
    {text: 'Upload Edited Staging Data', value: UploadType.STAGING_EDITING_SPREADSHEET},
    {text: 'Upload ECRI Equipment Product Information', value: UploadType.ECRI},
    {text: 'Upload Item Research', value: UploadType.ITEM_RESEARCH}
  ];
  public selectedUploadType: string;
  public uploadHistoryData: Array<any>;
  @ViewChild('fileUploadsDataWrapper', { static: true })
  public fileUploadsDataWrapper: LcDataWrapperComponent;
  public fileUploadsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'fileUploadsDataWrapper',
    title: 'ABi Upload History',
    showRefresh: true,
    headerButtons: [
      {
        actionId: 'clearHistory',
        text: 'Clear Upload History',
        tooltipSettings: {
          placement: 'top',
          ariaLabel: 'Clear Upload History',
          text: 'Clear Upload History'
        }
      }
    ],
    sortSettings: {
      defaultSortField: 'entryDate',
      sortDirection: '-',
      sortFields: [
        {label: 'Date', name: 'entryDate'},
        {label: 'Category', name: 'category'},
        {label: 'Log Level', name: 'logLevel'},
        {label: 'Message', name: 'message'},
        {label: 'User', name: 'userPkiDn'},
        {label: 'Exception', name: 'exceptionText'},
      ]
    },
    filterSettings: {
      fields: ['entryDateFormatted', 'category', 'logLevel', 'message', 'userPkiDn', 'exceptionText', 'requestId'],
      placeholder: 'Filter...'
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  @ViewChild('confirmationMessageBox', { static: true })
  public confirmationMessageBox: LcMessageBoxComponent;
  public confirmationMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showCloseButton: false,
    showOkCancelButtons: false,
    showLargeModal: false
  };
  public maxFileSize: number;

  constructor(public abiFileManagerService: AbiFileManagerApiService,
              private abiTaskHistoryManagerService: AbiTaskHistoryManagerApiService,
              private fileManagerService: FileManagerService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnInit(): void {
    this.loadUploadHistory();
    this.selectedUploadType = UploadType.SCRIPTPRO;
    this.fileManagerService.getMaxPostSize().subscribe(value => this.maxFileSize = value);
  }

  public onRefreshUploadHistoryClicked(): void {
    this.loadUploadHistory();
  }

  private onClearUploadHistoryClicked(): void {
    this.confirmationMessageBox.showDialog();
  }

  private onConfirmClearUploadHistoryClicked(): void {
    this.abiFileManagerService.deleteUploadHistory().subscribe(() => {
      this.notificationService.successMsg('The Upload History has been cleared.');
      this.loadUploadHistory();
    });
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'clearHistory') {
      this.onClearUploadHistoryClicked();
    }
  }

  private loadUploadHistory(): void {
    this.abiTaskHistoryManagerService.getTaskHistoryByCategory('ABiFileUpload').subscribe(response => {
      const data = response;
      if ((data !== null) && (typeof data !== 'undefined')) {
        for (let i = 0; i < data.length; i++) {
          data[i].entryDate = new Date(data[i].entryDate);
          data[i].entryDateFormatted = this.datePipe.transform(data[i].entryDate);
          data[i].id = i;
        }
      }
      this.uploadHistoryData = data;
      this.fileUploadsDataWrapper.populateDataList(this.uploadHistoryData);
    });
  }

  public updateUploadsTableData(data: any[]): void {
    this.uploadHistoryData = data || [];
  }

  public confirmationButtonClicked(value: string): void {
    if (value === 'Yes') {
      this.onConfirmClearUploadHistoryClicked();
    }
  }
}
