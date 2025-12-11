import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {HttpEndpointLogRecord} from '../../models/http-endpoint-log-record.model';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {DateRange} from '../../../../../models/date-range.model';

@Component({
  selector: 'lc-ehr-incoming-traffic',
  templateUrl: './ehr-incoming-traffic.component.html'
})
export class EhrIncomingTrafficComponent implements OnInit {

  public bsRangeValue: Date[];
  public dateRange: DateRange = new DateRange();
  public selectedResponseCode: number;
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  @ViewChild('incomingTrafficWrapper', { static: true })
  public incomingTrafficWrapperComponent: LcDataWrapperComponent;
  public incomingTrafficWrapperSettings: LcDataWrapperSettings = {
    id: 'incomingTrafficWrapper',
    title: 'Incoming Traffic Data',
    titleIcon: 'fas fa-cloud-download-alt',
    filterSettings: {
      fields: [
        'actionDateFormatted',
        'requestUrl',
        'pkiDn',
        'requestSize',
        'request',
        'responseSize',
        'response',
        'httpResponseCode',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'actionDateFormatted', label: 'Action Date'},
        {name: 'requestUrl', label: 'Request Url'},
        {name: 'pkiDn', label: 'PkiDn'},
        {name: 'requestSize', label: 'Request Size'},
        {name: 'request', label: 'Request'},
        {name: 'responseSize', label: 'Response Size'},
        {name: 'response', label: 'Response'},
        {name: 'httpResponseCode', label: 'Http Response Code'},
      ],
      sortDirection: '-',
      defaultSortField: 'actionDateFormatted'
    },
    exportSettings: {
      columns: [
        {fieldName: 'actionDateFormatted', header: 'Action Date'},
        {fieldName: 'requestUrl', header: 'Request Url'},
        {fieldName: 'pkiDn', header: 'PkiDn'},
        {fieldName: 'requestSize', header: 'Request Size'},
        {fieldName: 'request', header: 'Request'},
        {fieldName: 'responseSize', header: 'Response Size'},
        {fieldName: 'response', header: 'Response'},
        {fieldName: 'httpResponseCode', header: 'Http Response Code'},
      ],
      generateHeaders: true,
      fileName: 'incomingTrafficData',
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
    this.communicationsEhrService.incomingTrafficWrapperComponent = this.incomingTrafficWrapperComponent;
    this.dateRange.endDate = new Date();
    this.dateRange.startDate = new Date();
    this.dateRange.startDate.setDate(this.dateRange.startDate.getDate() - 1);
    this.bsRangeValue = [this.dateRange.startDate, this.dateRange.endDate];
  }

  public searchIncomingTraffic(): void {
    this.communicationsEhrService.getIncomingTrafficRecords(this.dateRange, this.selectedResponseCode);
  }

  public incomingTrafficDataDisplayUpdated(data: any): void {
    this.communicationsEhrService.incomingTrafficData = data.length ? data : [];
  }

  public trackActiveData(index: number, data: HttpEndpointLogRecord) {
    return data.id;
  }

  public activeDataSelected(data: HttpEndpointLogRecord): void {
    this.communicationsEhrService.currentIncomingTrafficRecords = this.incomingTrafficWrapperComponent.orderedDataMap;
    this.communicationsEhrService.selectedIncomingTrafficRecord = data;
    this.navigationService.navigateTo(RouteConstants.EHR_INCOMING_TRAFFIC_DETAILS);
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
