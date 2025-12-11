import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {InputData} from '../models/input-data.model';
import {Observable} from 'rxjs';
import {InboundTranslationResult} from '../models/inbound-translation-result.model';

@Injectable({
  providedIn: 'root'
})
export class EdiTranslationApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.COMMUNICATIONS_TRANSLATION, logger, http, authenticationService, loaderService);
  }

  public translateInboundDocument(documentType: string, documentBody: string): Observable<InboundTranslationResult> {
    return this.post(`translateInboundDocument?documentType=${documentType}`, documentBody);
  }

  public translateOutboundData(documentType: string,
                               documentBody: InputData) {
    return this.post(`translateOutboundData?documentType=${documentType}`, documentBody, false, 'text');
  }


}
