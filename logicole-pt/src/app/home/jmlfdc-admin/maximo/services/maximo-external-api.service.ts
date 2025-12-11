import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {Observable} from 'rxjs';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';

@Injectable()
export class MaximoExternalApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.MAXIMO_EXTERNAL_API, logger, http, authenticationService, loaderService);
  }

  public submitWO(wo: string): Observable<string> {

    const headers = new HttpHeaders()
      .set(ApiConstants.LC_CONTENT_TYPE_HEADER_KEY, ApiConstants.LC_CONTENT_TYPE_HEADER_XML_VALUE)
      .set(ApiConstants.LC_ACCEPT_HEADER_KEY, ApiConstants.LC_ACCEPT_TEXT_PLAIN_VALUE);

    return this.post('acceptMaximoWorkOrder', wo, true, 'text', headers);
  }

  public submitWOAsJson(wo: string): Observable<string> {
    const headers = new HttpHeaders()
      .set(ApiConstants.LC_ACCEPT_HEADER_KEY, ApiConstants.LC_ACCEPT_TEXT_PLAIN_VALUE);

    return this.post('acceptMaximoWorkOrderAsJson', wo, true, 'text', headers);
  }
}
