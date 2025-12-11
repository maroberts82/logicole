import {Observable, of} from 'rxjs';
import {CommunicationResponse} from '../models/communication-response';
import {OrderInformation} from '../../order/view-orders/models/order-information.model';

export class CommunicationsSubmitRequestApiServiceMock {

  constructor() {
  }

  public getDlaGsaOrderList(): Observable<OrderInformation[]> {
    return of();
  }

  public processOrderResubmit(orderId: String): Observable<CommunicationResponse> {
    return of();
  }
}
