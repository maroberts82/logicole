import { Injectable } from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {TransmitProperty} from '../comms-common-models/transmit-property.model';
import {CommunicationResponse} from '../models/communication-response';
import {OrderInformation} from '../../order/view-orders/models/order-information.model';

@Injectable({
  providedIn: 'root'
})
export class CommunicationsSubmitRequestApiService extends ApiService{

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.COMMUNICATIONS_SUBMIT_REQUEST_API, logger, http, authenticationService, loaderService);
  }

  public processOrderResubmit(orderId: string): Observable<CommunicationResponse> {
    return this.get(`processOrderResubmit?orderId=${orderId}`);
  }

  public getDlaGsaOrderList(): Observable<OrderInformation[]> {
    return this.get(`getDlaGsaOrderList`);
  }

}
