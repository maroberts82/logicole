import {Observable, of} from 'rxjs';
import {HttpEndpointLogRecord} from '../models/http-endpoint-log-record.model';
import {EhrPurchaseOrderHistory} from '../models/ehr-purchase-order-history.model';
import {DmlssEhrPurchaseOrderStatus} from '../models/dmlss-ehr-purchase-order-status.model';
import {EhrRequestResponse} from '../models/ehr-request-response.model';
import {EhrPurchaseOrderStatusHistory} from '../models/ehr-purchase-order-status-history.model';
import {EhrPurchaseOrder} from '../models/ehr-purchase-order.model';
import {WebServiceClientLogRecord} from '../models/web-service-client-log-record.model';
import {EhrRequestQueueRecord} from '../models/ehr-request-queue-record.model';
import {EhrTaskHistoryRecord} from '../models/ehr-task-history-record.model';
import {DmlssEhrPurchaseOrder} from '../models/dmlss-ehr-purchase-order.model';
import {PurchaseOrderStatus} from '../models/purchase-order-status.model';
import {EhrEndpoint} from '../../models/ehr-endpoint.model';
import {DateRange} from '../../../../models/date-range.model';

export class CommunicationsEhrApiServiceMock {

  constructor() {
  }

  public getIncomingTrafficRecords(dateRange: DateRange, responseCode?: number): Observable<Array<HttpEndpointLogRecord>> {
    return of([new HttpEndpointLogRecord()]);
  }

  public getIncomingTrafficResponseCodeList(): Observable<Array<number>> {
    return of([]);
  }

  public getPurchaseOrderStatusMessages(dateRange: DateRange, siteOrgId: string, customerOrgId: string): Observable<Array<EhrPurchaseOrderStatusHistory>> {
    const orderStatus: EhrPurchaseOrderStatusHistory = new EhrPurchaseOrderStatusHistory();
    orderStatus.dmlssOrderStatus = new DmlssEhrPurchaseOrderStatus();
    orderStatus.dmlssOrderStatus.OrderLineStatuses = [];
    orderStatus.ehrOrderStatus = new PurchaseOrderStatus();
    orderStatus.ehrOrderStatus.orderLineStatuses = [];
    return of([orderStatus]);
  }

  public getPurchaseOrderMessages(dateRange: DateRange, siteOrgId: string, customerOrgId: string): Observable<Array<EhrPurchaseOrderHistory>> {
    const outgoingOrder: EhrPurchaseOrderHistory = new EhrPurchaseOrderHistory();
    outgoingOrder.purchaseOrder = new EhrPurchaseOrder();
    outgoingOrder.purchaseOrder.orderLines = [];
    outgoingOrder.dmlssOrder = new DmlssEhrPurchaseOrder();
    outgoingOrder.dmlssOrder.OrderLines = [];
    return of([outgoingOrder]);
  }

  public resendOrderStatus(poStatusHistoryId: string): Observable<EhrRequestResponse> {
    return of(new EhrRequestResponse());
  }

  public getOutgoingTrafficRecords(dateRange: DateRange, responseCode?: number): Observable<Array<WebServiceClientLogRecord>> {
    return of([new WebServiceClientLogRecord()]);
  }

  public getOutgoingTrafficResponseCodeList(): Observable<Array<number>> {
    return of([]);
  }

  public deleteRequest(requestId: string): Observable<number> {
    return of(0);
  }

  public getRequests(dateRange: DateRange): Observable<Array<EhrRequestQueueRecord>> {
    return of([new EhrRequestQueueRecord()]);
  }

  public searchTaskHistory(dateRange: DateRange, category: string, startIndex: number, maxRowsToReturn: number): Observable<Array<EhrTaskHistoryRecord>> {
    return of([new EhrTaskHistoryRecord()]);
  }

  public getTaskHistoryCategories(): Observable<Array<string>> {
    return of(['']);
  }

  public getTaskHistoryByRequestId(requestId: string, startIndex: number, maxRowsToReturn: number): Observable<Array<EhrTaskHistoryRecord>> {
    return of([new EhrTaskHistoryRecord()]);
  }

  public getEhrEndpoint(): Observable<EhrEndpoint> {
    return of(new EhrEndpoint());
  }

  public saveEhrEndpoint(ehrEndpoint: EhrEndpoint): Observable<EhrEndpoint> {
    return of(new EhrEndpoint());
  }
}
