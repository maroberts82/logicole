import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {Observable} from 'rxjs';
import {HttpEndpointLogRecord} from '../models/http-endpoint-log-record.model';
import {EhrPurchaseOrderHistory} from '../models/ehr-purchase-order-history.model';
import {EhrRequestResponse} from '../models/ehr-request-response.model';
import {EhrPurchaseOrderStatusHistory} from '../models/ehr-purchase-order-status-history.model';
import {WebServiceClientLogRecord} from '../models/web-service-client-log-record.model';
import {EhrRequestQueueRecord} from '../models/ehr-request-queue-record.model';
import {EhrTaskHistoryRecord} from '../models/ehr-task-history-record.model';
import {EhrEndpoint} from '../../models/ehr-endpoint.model';
import {DateRange} from '../../../../models/date-range.model';

@Injectable()
export class CommunicationsEhrApiService extends ApiService {

  private serviceName: string = 'CommunicationsEhrApiService';

  constructor(private datePipe: DmlesDatePipe,
              logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.COMMUNICATIONS_EHR_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getIncomingTrafficRecords(dateRange: DateRange, responseCode?: number): Observable<Array<HttpEndpointLogRecord>> {
    let url = 'getIncomingTrafficRecords';
    let params = '';

    params = this.addParam(params, 'responseCode', responseCode);

    if (params.length > 0) {
      url = url + '?' + params;
    }

    return this.post(url, dateRange);
  }

  public getIncomingTrafficResponseCodeList(): Observable<Array<number>> {
    return this.get('getIncomingTrafficResponseCodeList');
  }

  public getPurchaseOrderStatusMessages(dateRange: DateRange, siteOrgId: string, customerOrgId: string, responseCode: number)
    : Observable<Array<EhrPurchaseOrderStatusHistory>> {
    let url = 'getPurchaseOrderStatusMessages';
    let params = '';

    params = this.addParam(params, 'siteOrgId', siteOrgId);
    params = this.addParam(params, 'customerOrgId', customerOrgId);
    params = this.addParam(params, 'responseCode', responseCode);

    if (params.length > 0) {
      url = url + '?' + params;
    }

    return this.post(url, dateRange);
  }

  public getPurchaseOrderMessages(dateRange: DateRange, siteOrgId: string, customerOrgId: string): Observable<Array<EhrPurchaseOrderHistory>> {
    let url = 'getPurchaseOrderMessages';
    let params = '';

    params = this.addParam(params, 'siteOrgId', siteOrgId);
    params = this.addParam(params, 'customerOrgId', customerOrgId);

    if (params.length > 0) {
      url = url + '?' + params;
    }

    return this.post(url, dateRange);
  }

  public resendOrderStatus(poStatusHistoryId: string): Observable<EhrRequestResponse> {
    return this.get('resendOrderStatus?poStatusHistoryId=' + poStatusHistoryId);
  }

  public getOutgoingTrafficRecords(dateRange: DateRange, responseCode?: number): Observable<Array<WebServiceClientLogRecord>> {
    let url = 'getOutgoingTrafficRecords';
    let params = '';

    params = this.addParam(params, 'responseCode', responseCode);

    if (params.length > 0) {
      url = url + '?' + params;
    }

    return this.post(url, dateRange);
  }

  public getOutgoingTrafficResponseCodeList(): Observable<Array<number>> {
    return this.get('getOutgoingTrafficResponseCodeList');
  }

  public deleteRequest(requestId: string): Observable<number> {
    return this.get(`deleteRequest?requestId=${requestId}`);
  }

  public getRequests(dateRange: DateRange): Observable<Array<EhrRequestQueueRecord>> {
    return this.post('getRequests', dateRange);
  }

  public searchTaskHistory(dateRange: DateRange, category: string, startIndex: number, maxRowsToReturn: number): Observable<Array<EhrTaskHistoryRecord>> {
    let url = 'searchTaskHistory';
    let params = '';

    params = this.addParam(params, 'category', category);
    params = this.addParam(params, 'startIndex', startIndex);
    params = this.addParam(params, 'maxRowsToReturn', maxRowsToReturn);

    if (params.length > 0) {
      url = url + '?' + params;
    }

    return this.post(url, dateRange);
  }

  public getTaskHistoryCategories(): Observable<Array<string>> {
    return this.get('getTaskHistoryCategories');
  }

  public getTaskHistoryByRequestId(requestId: string, startIndex: number, maxRowsToReturn: number): Observable<Array<EhrTaskHistoryRecord>> {
    let url = 'getTaskHistoryByRequestId';
    let params = '';

    params = this.addParam(params, 'requestId', requestId);
    params = this.addParam(params, 'startIndex', startIndex);
    params = this.addParam(params, 'maxRowsToReturn', maxRowsToReturn);

    url = url + '?' + params;

    return this.get(url);
  }

  public downloadTaskHistoryFile(requestId: string) {
    return this.getArrayBuffer(`downloadTaskHistoryFile?requestId=${requestId}`);
  }

  public getEhrEndpoint(): Observable<EhrEndpoint> {
    return this.get('getEhrEndpoint');
  }

  public saveEhrEndpoint(ehrEndpoint: EhrEndpoint): Observable<EhrEndpoint> {
    return this.post('saveEhrEndpoint', ehrEndpoint);
  }

  private addParam(params: string, fieldName: string, value: any) {
    if (value) {
      if (params.length > 0) {
        params += '&';
      }
      params += fieldName + '=' + value;
    }

    return params;
  }
}
