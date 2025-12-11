import {Observable, of} from 'rxjs';
import {InboundTranslationResponse} from '../models/daas-inbound-transaction-response.model';

export class DaasExternalApiServiceMock {

  constructor() {
  }

  public submitData(data: string): Observable<InboundTranslationResponse> {
    return of(new InboundTranslationResponse());
  }
}
