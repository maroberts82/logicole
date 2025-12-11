import {Observable, of} from 'rxjs';
import {TransmitProperty} from '../comms-common-models/transmit-property.model';
import {DmlssAuthToken} from '../../../models/dmlss-auth-token.model';

export class CommunicationsTransmitApiServiceMock {

  constructor() {
  }

  public getTransmitPropertyRecord(): Observable<TransmitProperty> {
    return of();
  }

  public saveTransmitPropertyRecord(transmitProperty: TransmitProperty): Observable<TransmitProperty> {
    return of();
  }

  public getDmlssAuthTokenIgnoreCache(dodaac: string): Observable<DmlssAuthToken> {
    return of();
  }
}
