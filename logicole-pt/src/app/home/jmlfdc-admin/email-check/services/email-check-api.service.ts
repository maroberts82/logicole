import {Injectable} from '@angular/core';
import {LoggerService, AuthenticationService} from '@lc-services/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {EmailResponse} from '../models/emailResponse.model';

@Injectable()
export class EmailCheckApiService extends ApiService {

  private serviceName: string = 'EmailCheckApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SYSTEM_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }


  public getResponseByEmailId(emailId): Observable<EmailResponse> {
    return this.get('getResponseByEmailId?emailId=' + emailId);
  }
}
