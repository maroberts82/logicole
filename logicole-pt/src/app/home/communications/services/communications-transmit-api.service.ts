import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {TransmitProperty} from '../comms-common-models/transmit-property.model';
import {DmlssAuthToken} from '../../../models/dmlss-auth-token.model';

@Injectable()
export class CommunicationsTransmitApiService extends ApiService {
  private serviceName: string = 'CommunicationsTransmitApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.COMMUNICATIONS_TRANSMIT_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getTransmitPropertyRecord(): Observable<TransmitProperty> {
    return this.get(`getTransmitPropertyRecord`);
  }

  public saveTransmitPropertyRecord(transmitProperty: TransmitProperty): Observable<TransmitProperty> {
    return this.post(`saveTransmitPropertyRecord`, transmitProperty);
  }

  public getDmlssAuthTokenIgnoreCache(dodaac: string): Observable<DmlssAuthToken> {
    return this.post(`getDmlssAuthTokenIgnoreCache?dodaac=${dodaac}`, {});
  }
}
