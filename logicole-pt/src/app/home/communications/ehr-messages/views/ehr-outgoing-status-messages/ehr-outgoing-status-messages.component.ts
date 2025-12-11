import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {DatePipe} from '@angular/common';
import {UtilService} from '../../../../../services/util.service';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {EhrPurchaseOrderStatusHistory} from '../../models/ehr-purchase-order-status-history.model';
import {DateRange} from '../../../../../models/date-range.model';

@Component({
  selector: 'lc-ehr-outgoing-status-messages',
  templateUrl: './ehr-outgoing-status-messages.component.html',
  styleUrls: []
})
export class EhrOutgoingStatusMessagesComponent implements OnInit {

  public selectedSite: string = null;
  public selectedCustomer: string = null;
  public bsRangeValue: Date[];
  public dateRange: DateRange = new DateRange();
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;
  public selectedResponseCode: number;

  @ViewChild('outgoingStatusMessagesWrapper', { static: true })
  public outgoingStatusMessagesWrapperComponent: LcDataWrapperComponent;
  public outgoingStatusMessagesWrapperSettings: LcDataWrapperSettings = {
    id: 'outgoingStatusMessagesWrapper',
    title: 'Outgoing Status Messages',
    titleIcon: 'far fa-envelope-open',
    filterSettings: {
      fields: [
        'actionDateFormatted',
        'siteOrgId',
        'dmlssOrderStatus.CustomerAccountId',
        'dmlssOrderStatus.PurchaseOrderNumber',
        'dmlssOrderStatus.OrderDate',
        'statusLineCount',
        'lastResponseCode'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'actionDateFormatted', label: 'Action Date'},
        {name: 'siteOrgId', label: 'Site'},
        {name: 'dmlssOrderStatus.CustomerAccountId', label: 'Customer'},
        {name: 'dmlssOrderStatus.PurchaseOrderNumber', label: 'PO Number'},
        {name: 'dmlssOrderStatus.OrderDate', label: 'Order Date'},
        {name: 'statusLineCount', label: 'Status Line Count'},
        {name: 'lastResponseCode', label: 'Last Response Code'}
      ],
      sortDirection: '-',
      defaultSortField: 'actionDateFormatted'
    },
    exportSettings: {
      columns: [
        {fieldName: 'actionDateFormatted', header: 'Action Date'},
        {fieldName: 'siteOrgId', header: 'Site'},
        {fieldName: 'dmlssOrderStatus.CustomerAccountId', header: 'Customer'},
        {fieldName: 'dmlssOrderStatus.PurchaseOrderNumber', header: 'PO Number'},
        {fieldName: 'dmlssOrderStatus.OrderDate', header: 'Order Date'},
        {fieldName: 'statusLineCount', header: 'Status Line Count'},
        {fieldName: 'lastResponseCode', header: 'Last Response Code'}
      ],
      generateHeaders: true,
      fileName: 'outgoingStatusMessagesData',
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
    this.communicationsEhrService.outgoingStatusMessagesWrapperComponent = this.outgoingStatusMessagesWrapperComponent;
    this.dateRange.endDate = new Date();
    this.dateRange.startDate = new Date();
    this.dateRange.startDate.setDate(this.dateRange.startDate.getDate() - 1);
    this.bsRangeValue = [this.dateRange.startDate, this.dateRange.endDate];
  }

  public getPurchaseOrderStatusMessages() {
    this.communicationsEhrService.getPurchaseOrderStatusMessages(this.dateRange, this.selectedSite, this.selectedCustomer, this.selectedResponseCode);
  }

  public outgoingStatusMessagesDisplayUpdated(data: any): void {
    this.communicationsEhrService.outgoingStatusMessages = data.length ? data : [];
  }

  public trackActiveData(index: number, data: EhrPurchaseOrderStatusHistory) {
    return data.id;
  }

  public activeDataSelected(data: EhrPurchaseOrderStatusHistory): void {
    this.communicationsEhrService.selectedOutgoingStatusMessage = data;
    this.navigationService.navigateTo(RouteConstants.EHR_OUTGOING_STATUS_MESSAGE_DETAILS);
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
