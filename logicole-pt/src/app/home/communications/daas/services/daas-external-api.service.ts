import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {InboundTranslationResponse} from '../models/daas-inbound-transaction-response.model';
import {Observable} from 'rxjs';
import {HttpClient} from '@angular/common/http';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService} from '@lc-services/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';

@Injectable()
export class DaasExternalApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.DAAS_EXTERNAL_API, logger, http, authenticationService, loaderService);
  }

  public submitData(data: string): Observable<InboundTranslationResponse> {
    return this.post('sendData', data);
  }

}
