import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {saveAs} from 'file-saver';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {NotificationService} from '../../../../../../services/core';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'lc-manage-downloads-utility',
  templateUrl: './manage-downloads-utility.component.html'
})
export class ManageDownloadsUtilityComponent implements OnInit {

  public showLoadingIcon: boolean = false;
  public downloadFilesData: Array<any>;
  @ViewChild('downloadFilesDataWrapper', { static: true })
  public downloadFilesDataWrapper: LcDataWrapperComponent;
  public downloadFilesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'downloadFilesDataWrapper',
    title: 'Manage ABi Downloads',
    showRefresh: true,
    filterSettings: {
      placeholder: 'Filter...',
      fields: ['fileType', 'filename', 'fileDateFormatted', 'fileSize']
    },
    sortSettings: {
      sortFields: [
        {label: 'File Type', name: 'fileType'},
        {label: 'File Name', name: 'filename'},
        {label: 'File Date', name: 'fileDate'},
        {label: 'File Size', name: 'fileSize'}
      ],
      sortDirection: '-',
      defaultSortField: 'fileDate'
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  constructor(private abiStagingManagementService: AbiStagingManagementApiService,
              private datePipe: DmlesDatePipe,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.getDownloadsData();
  }

  private getDownloadsData(): void {
    this.abiStagingManagementService.getDownloadFiles().subscribe(response => {
        const data = response;
        if ((data !== null) && (typeof data !== 'undefined')) {
          for (let i = 0; i < data.length; i++) {
            data[i].fileDate = new Date(data[i].fileDate);
            data[i].fileSize = this.formatFileSize(data[i].fileSize);
            data[i].fileDateFormatted = this.datePipe.transform(data[i].fileDate);
          }
        }
        this.downloadFilesData = data;
        this.downloadFilesDataWrapper.populateDataList(this.downloadFilesData);
      },
      () => {
        this.notificationService.errorMsg('An error occurred while getting the Download Files data.', null);
      }
    );
  }

  public refreshDownloadFilesData(): void {
    this.getDownloadsData();
  }

  private formatFileSize(fileSize: number): string {
    let formattedFileSize: string = fileSize.toString();

    // NOTE: filesize from the file mangler is actually in KB, not bytes...
    if (fileSize > 1048576) {
      formattedFileSize = (fileSize / 1000000).toFixed(2) + ' GB';
    } else if (fileSize > 1024) {
      formattedFileSize = (fileSize / 1024).toFixed(2) + ' MB';
    } else {
      formattedFileSize = fileSize + ' KB';
    }
    return formattedFileSize;
  }

  public onDownloadFilesTableCallback(command, record): void {
    switch (command) {
      case 'deleteGHXFile':
        this.abiStagingManagementService.deleteABiFile(record.id).subscribe(response => {
            if (response > 0) {
              this.notificationService.successMsg('The ABi File was deleted.', null);
            } else {
              this.notificationService.errorMsg('The ABi File could not be deleted.', null);
            }
            this.refreshDownloadFilesData();
          },
          () => {
            this.notificationService.errorMsg('An error occurred while trying to delete the ABi File.', null);
          });
        break;
      case 'download':
        this.downloadFile(record.id, record.filename);
        break;
      default:
        break;
    }
  }

  private downloadFile(id: string, filename: string): void {
    this.showLoadingIcon = true;
    this.abiStagingManagementService.downloadABiFile(id).subscribe(response => {
        this.showLoadingIcon = false;
        const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
        saveAs(file, filename);
      },
      () => {
        this.showLoadingIcon = false;
        this.notificationService.errorMsg('An error occurred while downloading the file.', null);
      }
    );
  }

  public downloadsFilesUpdated(data: any[]): void {
    this.downloadFilesData = data || [];
  }

}
