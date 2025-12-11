import {LoggerService, NotificationService} from '@lc-services/*';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {HttpEndpointLogRecord} from '../models/http-endpoint-log-record.model';
import {WebServiceClientLogRecord} from '../models/web-service-client-log-record.model';
import {EhrTaskHistoryRecord} from '../models/ehr-task-history-record.model';
import {EhrRequestQueueRecord} from '../models/ehr-request-queue-record.model';
import {UtilService} from '../../../../services/util.service';
import {DatePipe} from '@angular/common';
import {LcDataWrapperComponent} from '@lc-common-components';
import {EhrPurchaseOrderHistory} from '../models/ehr-purchase-order-history.model';
import {EhrPurchaseOrderStatusHistory} from '../models/ehr-purchase-order-status-history.model';
import {EhrRequestResponse} from '../models/ehr-request-response.model';
import {CommunicationsEhrApiService} from './communications-ehr-api.service';
import {DmlssEhrPurchaseOrderStatus} from '../models/dmlss-ehr-purchase-order-status.model';
import {EhrPurchaseOrder} from '../models/ehr-purchase-order.model';
import {ContentConstants} from '../../../../constants/index';
import {DateRange} from '../../../../models/date-range.model';

@Injectable()
export class CommunicationsEhrService {

  private serviceName: string = 'Communications Electronic Health Record Service';

  public outgoingTrafficData: Array<WebServiceClientLogRecord> = [];
  public incomingTrafficData: Array<HttpEndpointLogRecord> = [];
  public taskHistorySearchResults: Array<EhrTaskHistoryRecord> = [];
  public requestQueueRecords: Array<EhrRequestQueueRecord> = [];
  public outgoingOrdersData: Array<EhrPurchaseOrderHistory> = [];
  public outgoingStatusMessages: Array<EhrPurchaseOrderStatusHistory> = [];
  public selectedIncomingTrafficRecord: HttpEndpointLogRecord = new HttpEndpointLogRecord();
  public currentIncomingTrafficRecords: Map<number, HttpEndpointLogRecord> = new Map();

  public selectedOutgoingTrafficRecord: WebServiceClientLogRecord = new WebServiceClientLogRecord();
  public selectedEhrRequestQueueRecord: EhrRequestQueueRecord = new EhrRequestQueueRecord();
  public selectedOutgoingOrder: EhrPurchaseOrderHistory = new EhrPurchaseOrderHistory();
  public selectedOutgoingStatusMessage: EhrPurchaseOrderStatusHistory = new EhrPurchaseOrderStatusHistory();

  public loadingTaskHistory: boolean = false;
  public taskHistoryWrapperComponent: LcDataWrapperComponent;
  public loadingIncomingTraffic: boolean = false;
  public incomingTrafficWrapperComponent: LcDataWrapperComponent;
  public loadingOutgoingTraffic: boolean = false;
  public outgoingTrafficWrapperComponent: LcDataWrapperComponent;
  public loadingRequestQueueRecords: boolean = false;
  public requestQueueWrapperComponent: LcDataWrapperComponent;
  public loadingOutgoingOrders: boolean = false;
  public outgoingOrdersWrapperComponent: LcDataWrapperComponent;
  public loadingOutgoingMessages: boolean = false;
  public outgoingStatusMessagesWrapperComponent: LcDataWrapperComponent;


  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private communicationsEhrApiService: CommunicationsEhrApiService,
              private utilService: UtilService,
              private datePipe: DatePipe) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getIncomingTrafficRecords(dateRange: DateRange, responseCode?: number): void {
    if (dateRange == null
      || dateRange.startDate == null
      || dateRange.endDate == null) {
      this.notificationService.errorMsg('Start/End Dates are required and must be valid dates');
    } else {
      this.formatStartEndDate(dateRange);
      this.incomingTrafficData = [];
      this.loadingIncomingTraffic = true;
      this.communicationsEhrApiService.getIncomingTrafficRecords(dateRange, responseCode).subscribe((records) => {
        for (const record of records) {
          if (!this.utilService.isNullOrEmpty(record.actionDate)) {
            record.actionDateFormatted = this.datePipe.transform(record.actionDate, ContentConstants.FORMAT_DATE_TIME);
          } else {
            record.actionDateFormatted = null;
          }
          if (this.utilService.isNullOrEmpty(record.response)) {
            record.responseTruncated = '';
          } else {
            record.responseTruncated = record.response.substr(0, 10) + '...';
          }
          if (this.utilService.isNullOrEmpty(record.request)) {
            record.requestTruncated = '';
          } else {
            record.requestTruncated = record.request.substr(0, 10) + '...';
          }
          this.incomingTrafficData.push(record);
        }
        this.incomingTrafficWrapperComponent.populateDataList(this.incomingTrafficData);
        this.loadingIncomingTraffic = false;
      }, () => {
        this.loadingIncomingTraffic = false;
      });
    }
  }

  public getIncomingTrafficResponseCodeList(): Observable<Array<number>> {
    return this.communicationsEhrApiService.getIncomingTrafficResponseCodeList();
  }

  public getOutgoingTrafficRecords(dateRange: DateRange, responseCode?: number): void {
    if (dateRange == null
      || dateRange.startDate == null
      || dateRange.endDate == null) {
      this.notificationService.errorMsg('Start/End Dates are required and must be valid dates');
    } else {
      this.formatStartEndDate(dateRange);
      this.outgoingTrafficData = [];
      this.loadingOutgoingTraffic = true;
      this.communicationsEhrApiService.getOutgoingTrafficRecords(dateRange, responseCode).subscribe((records) => {
        for (const record of records) {
          if (this.utilService.isNullOrEmpty(record.actionDate)) {
            record.actionDateFormatted = null;
          } else {
            record.actionDateFormatted = this.datePipe.transform(record.actionDate, ContentConstants.FORMAT_DATE_TIME);
          }
          if (this.utilService.isNullOrEmpty(record.responseBody)) {
            record.responseBodyTruncated = '';
          } else {
            record.responseBodyTruncated = record.responseBody.substr(0, 15) + '...';
          }
          if (this.utilService.isNullOrEmpty(record.requestBody)) {
            record.requestBodyTruncated = '';
          } else {
            record.requestBodyTruncated = record.requestBody.substr(0, 15) + '...';
          }
          this.outgoingTrafficData.push(record);
        }
        this.outgoingTrafficWrapperComponent.populateDataList(this.outgoingTrafficData);
        this.loadingOutgoingTraffic = false;
      }, () => {
        this.loadingOutgoingTraffic = false;
      });
    }
  }

  public getOutgoingTrafficResponseCodeList(): Observable<Array<number>> {
    return this.communicationsEhrApiService.getOutgoingTrafficResponseCodeList();
  }

  public searchTaskHistory(dateRange: DateRange, category: string, startIndex: number, maxRowsToReturn: number): void {
    if (dateRange == null
      || dateRange.startDate == null
      || dateRange.endDate == null) {
      this.notificationService.errorMsg('Start/End Dates are required and must be valid dates');
    } else {
      this.formatStartEndDate(dateRange);
      this.taskHistorySearchResults = [];
      this.loadingTaskHistory = true;
      this.communicationsEhrApiService.searchTaskHistory(dateRange, category, startIndex, maxRowsToReturn).subscribe((records) => {
        for (const record of records) {
          if (this.utilService.isNullOrEmpty(record.entryDate)) {
            record.entryDateFormatted = null;
          } else {
            record.entryDateFormatted = this.datePipe.transform(record.entryDate, ContentConstants.FORMAT_DATE_TIME);
          }
          this.taskHistorySearchResults.push(record);
        }

        this.taskHistoryWrapperComponent.populateDataList(this.taskHistorySearchResults);
        this.loadingTaskHistory = false;
      }, () => {
        this.loadingTaskHistory = false;
      });
    }
  }

  public getTaskHistoryCategories(): Observable<Array<string>> {
    return this.communicationsEhrApiService.getTaskHistoryCategories();
  }

  public getTaskHistoryByRequestId(requestId: string, startIndex: number, maxRowsToReturn: number): Observable<Array<EhrTaskHistoryRecord>> {
    return this.communicationsEhrApiService.getTaskHistoryByRequestId(requestId, startIndex, maxRowsToReturn);
  }

  public deleteRequest(requestId: string): Observable<number> {
    return this.communicationsEhrApiService.deleteRequest(requestId);
  }

  public getRequests(dateRange: DateRange): void {
    if (dateRange == null
      || dateRange.startDate == null
      || dateRange.endDate == null) {
      this.notificationService.errorMsg('Start/End Dates are required and must be valid dates');
    } else {
      this.formatStartEndDate(dateRange);
      this.requestQueueRecords = [];
      this.loadingRequestQueueRecords = true;
      this.communicationsEhrApiService.getRequests(dateRange).subscribe((records) => {
        for (const record of records) {
          if (this.utilService.isNullOrEmpty(record.requestDate)) {
            record.requestDateFormatted = null;
          } else {
            record.requestDateFormatted = this.datePipe.transform(record.requestDate, ContentConstants.FORMAT_DATE_TIME);
          }

          this.requestQueueRecords.push(record);
        }
        this.requestQueueWrapperComponent.populateDataList(this.requestQueueRecords);
        this.loadingRequestQueueRecords = false;
      }, () => {
        this.loadingRequestQueueRecords = false;
      });
    }
  }

  public getPurchaseOrderStatusMessages(dateRange: DateRange, siteOrgId: string, customerOrgId: string, responseCode: number): void {
    if (dateRange == null
      || dateRange.startDate == null
      || dateRange.endDate == null) {
      this.notificationService.errorMsg('Start/End Dates are required and must be valid dates');
    } else {
      this.formatStartEndDate(dateRange);
      this.outgoingStatusMessages = [];
      this.loadingOutgoingMessages = true;
      this.communicationsEhrApiService.getPurchaseOrderStatusMessages(dateRange, siteOrgId, customerOrgId, responseCode).subscribe((records) => {
        for (const record of records) {
          if (this.utilService.isNullOrEmpty(record.actionDate)) {
            record.actionDateFormatted = null;
          } else {
            record.actionDateFormatted = this.datePipe.transform(record.actionDate, ContentConstants.FORMAT_DATE_TIME);
          }

          if (this.utilService.isObjectEmpty(record.dmlssOrderStatus)) {
            record.dmlssOrderStatus = new DmlssEhrPurchaseOrderStatus();
            record.orderDateFormatted = null;
            record.statusLineCount = 0;
          } else {
            if (this.utilService.isNullOrEmpty(record.dmlssOrderStatus.OrderDate)) {
              record.orderDateFormatted = null;
            } else {
              record.orderDateFormatted = this.datePipe.transform(record.dmlssOrderStatus.OrderDate, ContentConstants.FORMAT_DATE_TIME);
            }

            if (this.utilService.isArrayNullOrEmpty(record.dmlssOrderStatus.OrderLineStatuses)) {
              record.statusLineCount = 0;
            } else {
              record.statusLineCount = record.dmlssOrderStatus.OrderLineStatuses.length;
            }
          }

          this.outgoingStatusMessages.push(record);
        }
        this.outgoingStatusMessagesWrapperComponent.populateDataList(this.outgoingStatusMessages);
        this.loadingOutgoingMessages = false;
      }, () => {
        this.loadingOutgoingMessages = false;
      });
    }
  }

  public getPurchaseOrderMessages(dateRange: DateRange, siteOrgId: string, customerOrgId: string): void {
    if (dateRange == null
      || dateRange.startDate == null
      || dateRange.endDate == null) {
      this.notificationService.errorMsg('Start/End Dates are required and must be valid dates');
    } else {
      this.formatStartEndDate(dateRange);
      this.outgoingOrdersData = [];
      this.loadingOutgoingOrders = true;
      this.communicationsEhrApiService.getPurchaseOrderMessages(dateRange, siteOrgId, customerOrgId).subscribe((records) => {
        for (const record of records) {
          if (this.utilService.isNullOrEmpty(record.actionDate)) {
            record.actionDateFormatted = null;
          } else {
            record.actionDateFormatted = this.datePipe.transform(record.actionDate, ContentConstants.FORMAT_DATE_TIME);
          }

          if (this.utilService.isObjectEmpty(record.purchaseOrder)) {
            record.purchaseOrder = new EhrPurchaseOrder();
            record.orderDateFormatted = null;
            record.orderLineCount = 0;
          } else {
            if (this.utilService.isNullOrEmpty(record.purchaseOrder.orderDate)) {
              record.orderDateFormatted = null;
            } else {
              record.orderDateFormatted = this.datePipe.transform(record.purchaseOrder.orderDate, ContentConstants.FORMAT_DATE_TIME);
            }

            if (this.utilService.isArrayNullOrEmpty(record.purchaseOrder.orderLines)) {
              record.orderLineCount = 0;
            } else {
              record.orderLineCount = record.purchaseOrder.orderLines.length;
            }
          }

          this.outgoingOrdersData.push(record);
        }
        this.outgoingOrdersWrapperComponent.populateDataList(this.outgoingOrdersData);
        this.loadingOutgoingOrders = false;
      }, () => {
        this.loadingOutgoingOrders = false;
      });
    }
  }

  public resendOrderStatus(poStatusHistoryId: string): Observable<EhrRequestResponse> {
    return this.communicationsEhrApiService.resendOrderStatus(poStatusHistoryId);
  }

  public downloadTaskHistoryFile(requestId: string) {
    return this.communicationsEhrApiService.downloadTaskHistoryFile(requestId);
  }

  public formatStartEndDate(dateRange: DateRange): void {
    dateRange.startDate.setHours(0, 0, 0, 0);
    dateRange.endDate.setHours(23, 59, 59, 99);
  }
}
