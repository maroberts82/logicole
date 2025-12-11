import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {EhrRequestQueueRecord} from '../../models/ehr-request-queue-record.model';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {DateRange} from '../../../../../models/date-range.model';

@Component({
  selector: 'lc-ehr-request-queue',
  templateUrl: './ehr-request-queue.component.html'
})
export class EhrRequestQueueComponent implements OnInit {

  public bsRangeValue: Date[];
  public dateRange: DateRange = new DateRange();
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  @ViewChild('requestQueueWrapper', { static: true })
  public requestQueueWrapperComponent: LcDataWrapperComponent;
  public requestQueueWrapperSettings: LcDataWrapperSettings = {
    id: 'requestQueueWrapper',
    title: 'EHR Request Queue',
    titleIcon: 'fas fa-cogs',
    filterSettings: {
      fields: [
        'requestDate',
        'requestType',
        'status',
        'notes',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'requestDate', label: 'Request Date'},
        {name: 'requestType', label: 'Request Type'},
        {name: 'status', label: 'Status'},
        {name: 'notes', label: 'Notes'},
      ],
      sortDirection: '-',
      defaultSortField: 'requestDate'
    },
    exportSettings: {
      columns: [
        {fieldName: 'requestDate', header: 'Request Date'},
        {fieldName: 'requestType', header: 'Request Type'},
        {fieldName: 'status', header: 'Status'},
        {fieldName: 'notes', header: 'Notes'},
      ],
      generateHeaders: true,
      fileName: 'requestQueueData',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true
  };

  constructor(private logger: LoggerService, private datePipe: DatePipe,
              private utilService: UtilService,
              public communicationsEhrService: CommunicationsEhrService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    this.communicationsEhrService.requestQueueWrapperComponent = this.requestQueueWrapperComponent;
    this.dateRange.endDate = new Date();
    this.dateRange.startDate = new Date();
    this.dateRange.startDate.setDate(this.dateRange.startDate.getDate() - 1);
    this.bsRangeValue = [this.dateRange.startDate, this.dateRange.endDate];
  }

  public getRequestQueueRecords(): void {
    this.communicationsEhrService.getRequests(this.dateRange);
  }

  public requestQueueRecordsDisplayUpdated(data: any): void {
    this.communicationsEhrService.requestQueueRecords = data.length ? data : [];
  }

  public trackActiveData(index: number, data: EhrRequestQueueRecord) {
    return data.id;
  }

  public activeDataSelected(data: EhrRequestQueueRecord): void {
    this.communicationsEhrService.selectedEhrRequestQueueRecord = data;
    this.navigationService.navigateTo(RouteConstants.EHR_REQUEST_QUEUE_DETAILS);
  }

  public setStartDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.dateRange.startDate = newValue;
    } else {
      this.dateRange.startDate = null;
    }
  }

  public setEndDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.dateRange.endDate = newValue;
    } else {
      this.dateRange.endDate = null;
    }
  }

  private isDateValid(dateValue?: Date) {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date') {
      return true;
    } else {
      return false;
    }
  }

  public onDateRangeChange(event) {
    if (event && event.length > 1) {
      this.bsRangeValue[0] = event[0];
      this.bsRangeValue[1] = event[1];
      this.setStartDate(this.bsRangeValue[0]);
      this.setEndDate(this.bsRangeValue[1]);
    } else {
      this.dateRange.startDate = null;
      this.dateRange.endDate = null;
    }
  }
}
