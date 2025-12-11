import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {EhrTaskHistoryRecord} from '../../models/ehr-task-history-record.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {DatePipe} from '@angular/common';
import {saveAs} from 'file-saver';
import {ContentConstants, ElementConstants} from '../../../../../constants/index';
import {DateRange} from '../../../../../models/date-range.model';

@Component({
  selector: 'lc-ehr-request-queue-details',
  templateUrl: './ehr-request-queue-details.component.html'
})
export class EhrRequestQueueDetailsComponent implements OnInit {

  public taskHistoryRecords: Array<EhrTaskHistoryRecord> = [];
  public loadingTaskRecords: boolean = false;
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  @ViewChild('taskHistoryWrapper', { static: true })
  public taskHistoryWrapperComponent: LcDataWrapperComponent;
  public taskHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'taskHistoryWrapper',
    title: 'EHR Task History',
    titleIcon: 'fas fa-bars',
    filterSettings: {
      fields: [
        'entryDateFormatted',
        'category',
        'logLevel',
        'message',
        'userPkiDn',
        'exceptionText',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'entryDateFormatted', label: 'Entry Date'},
        {name: 'category', label: 'Category'},
        {name: 'logLevel', label: 'Log Level'},
        {name: 'message', label: 'Message'},
        {name: 'userPkiDn', label: 'User'},
        {name: 'exceptionText', label: 'Exception'},
      ],
      sortDirection: '-',
      defaultSortField: 'entryDateFormatted'
    },
    exportSettings: {
      columns: [
        {fieldName: 'entryDateFormatted', header: 'Entry Date'},
        {fieldName: 'category', header: 'Category'},
        {fieldName: 'logLevel', header: 'Log Level'},
        {fieldName: 'message', header: 'Message'},
        {fieldName: 'userPkiDn', header: 'User'},
        {fieldName: 'exceptionText', header: 'Exception'},
      ],
      generateHeaders: true,
      fileName: 'taskHistoryData',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: false
  };

  constructor(private logger: LoggerService, private utilService: UtilService, private datePipe: DatePipe,
              private navigationService: StateNavigationService, private notificationService: NotificationService,
              public communicationsEhrService: CommunicationsEhrService) { }

  public ngOnInit() {
    this.loadingTaskRecords = true;
    if (this.communicationsEhrService.selectedEhrRequestQueueRecord) {
      this.communicationsEhrService.getTaskHistoryByRequestId(this.communicationsEhrService.selectedEhrRequestQueueRecord.requestId, null, null).subscribe((records) => {
        for (const record of records) {
          if (!this.utilService.isNullOrEmpty(record.entryDate)) {
            record.entryDateFormatted = this.datePipe.transform(record.entryDate, ContentConstants.FORMAT_DATE_TIME);
          } else {
            record.entryDateFormatted = null;
          }
          this.taskHistoryRecords.push(record);
        }

        this.loadingTaskRecords = false;
      });
    }
  }

  public taskHistoryDisplayUpdated(data: any): void {
    this.taskHistoryRecords = data.length ? data : [];
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public download(): void {
    this.communicationsEhrService.downloadTaskHistoryFile(this.communicationsEhrService.selectedEhrRequestQueueRecord.requestId).subscribe((response) => {
      console.log(response);
      const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
      saveAs(file, this.communicationsEhrService.selectedEhrRequestQueueRecord.requestId + ' log');
    }, error => {
      this.notificationService.errorMsg('An error occurred while downloading the log. Please contact your system administrator.');
    });
  }

  public delete(): void {
    this.communicationsEhrService.deleteRequest(this.communicationsEhrService.selectedEhrRequestQueueRecord.requestId).subscribe((result) => {
      if (result > 0) {
        this.notificationService.successMsg('Ehr Request Queue record successfully deleted');
        this.communicationsEhrService.getRequests(new DateRange());
      }
    });
    this.navigationService.back();
  }

  public trackByHistoryRecord(index: number, record: EhrTaskHistoryRecord): string {
    return record.id;
  }

}
