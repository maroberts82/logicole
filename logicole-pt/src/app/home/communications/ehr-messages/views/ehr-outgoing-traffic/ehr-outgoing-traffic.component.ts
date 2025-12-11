import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DatePipe} from '@angular/common';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {WebServiceClientLogRecord} from '../../models/web-service-client-log-record.model';
import {DateRange} from '../../../../../models/date-range.model';

@Component({
  selector: 'lc-ehr-outgoing-traffic',
  templateUrl: './ehr-outgoing-traffic.component.html'
})
export class EhrOutgoingTrafficComponent implements OnInit {

  public bsRangeValue: Date[];
  public dateRange: DateRange = new DateRange();
  public selectedResponseCode: number;
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  @ViewChild('outgoingTrafficWrapper', { static: true })
  public outgoingTrafficWrapperComponent: LcDataWrapperComponent;
  public outgoingTrafficWrapperSettings: LcDataWrapperSettings = {
    id: 'outgoingTrafficWrapper',
    title: 'Outgoing Traffic Data',
    titleIcon: 'fas fa-cloud-upload-alt',
    filterSettings: {
      fields: [
        'actionDateFormatted',
        'webServiceUrl',
        'destinationSiteOrgId',
        'requestBody',
        'responseBody',
        'responseCode',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'actionDateFormatted', label: 'Action Date'},
        {name: 'webServiceUrl', label: 'Web Service Url'},
        {name: 'destinationSiteOrgId', label: 'Destination Site Org Id'},
        {name: 'requestBody', label: 'Request Body'},
        {name: 'responseBody', label: 'Response Body'},
        {name: 'responseCode', label: 'Response Code'},
      ],
      sortDirection: '-',
      defaultSortField: 'actionDateFormatted'
    },
    exportSettings: {
      columns: [
        {fieldName: 'actionDateFormatted', header: 'Action Date'},
        {fieldName: 'webServiceUrl', header: 'Web Service Url'},
        {fieldName: 'destinationSiteOrgId', header: 'Destination Site Org Id'},
        {fieldName: 'requestBody', header: 'Request Body'},
        {fieldName: 'responseBody', header: 'Response Body'},
        {fieldName: 'responseCode', header: 'Response Code'},
      ],
      generateHeaders: true,
      fileName: 'outgoingTrafficData',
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
    this.communicationsEhrService.outgoingTrafficWrapperComponent = this.outgoingTrafficWrapperComponent;
    this.dateRange.endDate = new Date();
    this.dateRange.startDate = new Date();
    this.dateRange.startDate.setDate(this.dateRange.startDate.getDate() - 1);
    this.bsRangeValue = [this.dateRange.startDate, this.dateRange.endDate];
  }

  public searchOutgoingTraffic(): void {
    this.communicationsEhrService.getOutgoingTrafficRecords(this.dateRange, this.selectedResponseCode);
  }

  public outgoingTrafficDataDisplayUpdated(data: any): void {
    this.communicationsEhrService.outgoingTrafficData = data.length ? data : [];
  }

  public trackActiveData(index: number, data: WebServiceClientLogRecord) {
    return data.id;
  }

  public activeDataSelected(data: WebServiceClientLogRecord): void {
    this.communicationsEhrService.selectedOutgoingTrafficRecord = data;
    this.navigationService.navigateTo(RouteConstants.EHR_OUTGOING_TRAFFIC_DETAILS);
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

