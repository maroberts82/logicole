import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {DatePipe} from '@angular/common';
import {UtilService} from '../../../../../services/util.service';
import {EhrPurchaseOrderHistory} from '../../models/ehr-purchase-order-history.model';
import {DateRange} from '../../../../../models/date-range.model';

@Component({
  selector: 'lc-ehr-outgoing-orders',
  templateUrl: './ehr-outgoing-orders.component.html',
  styleUrls: []
})
export class EhrOutgoingOrdersComponent implements OnInit {

  public selectedSite: string = null;
  public selectedCustomer: string = null;
  public bsRangeValue: Date[];
  public dateRange: DateRange = new DateRange();
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  @ViewChild('outgoingOrdersWrapper', { static: true })
  public outgoingOrdersWrapperComponent: LcDataWrapperComponent;
  public outgoingOrdersWrapperSettings: LcDataWrapperSettings = {
    id: 'outgoingOrdersWrapper',
    title: 'Outgoing Orders Data',
    titleIcon: 'fas fa-envelope-open',
    filterSettings: {
      fields: [
        'actionDateFormatted',
        'siteOrgId',
        'purchaseOrder.customerAccountId',
        'purchaseOrder.purchaseOrderNumber',
        'orderDateFormatted',
        'orderLineCount',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'actionDateFormatted', label: 'Action Date'},
        {name: 'siteOrgId', label: 'Site'},
        {name: 'purchaseOrder.customerAccountId', label: 'Customer'},
        {name: 'purchaseOrder.purchaseOrderNumber', label: 'PO Number'},
        {name: 'orderDateFormatted', label: 'Order Date'},
        {name: 'orderLineCount', label: 'Order Line Count'},
      ],
      sortDirection: '-',
      defaultSortField: 'actionDateFormatted'
    },
    exportSettings: {
      columns: [
        {fieldName: 'actionDateFormatted', header: 'Action Date'},
        {fieldName: 'siteOrgId', header: 'Site'},
        {fieldName: 'purchaseOrder.customerAccountId', header: 'Customer'},
        {fieldName: 'purchaseOrder.purchaseOrderNumber', header: 'PO Number'},
        {fieldName: 'orderDateFormatted', header: 'Order Date'},
        {fieldName: 'orderLineCount', header: 'Order Line Count'},
      ],
      generateHeaders: true,
      fileName: 'outgoingOrdersData',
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
    this.communicationsEhrService.outgoingOrdersWrapperComponent = this.outgoingOrdersWrapperComponent;
    this.dateRange.endDate = new Date();
    this.dateRange.startDate = new Date();
    this.dateRange.startDate.setDate(this.dateRange.startDate.getDate() - 1);
    this.bsRangeValue = [this.dateRange.startDate, this.dateRange.endDate];
  }

  public getPurchaseOrderMessages() {
    this.communicationsEhrService.getPurchaseOrderMessages(this.dateRange, this.selectedSite, this.selectedCustomer);
  }

  public outgoingOrdersDataDisplayUpdated(data: any): void {
    this.communicationsEhrService.outgoingOrdersData = data.length ? data : [];
  }

  public trackActiveData(index: number, data: EhrPurchaseOrderHistory) {
    return data.id;
  }

  public activeDataSelected(data: EhrPurchaseOrderHistory): void {
    this.communicationsEhrService.selectedOutgoingOrder = data;
    this.navigationService.navigateTo(RouteConstants.EHR_OUTGOING_ORDER_DETAILS);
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
