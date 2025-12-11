import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {CommunicationsDmlssHost} from '../models/communications-dmlss-host.model';
import {Observable} from 'rxjs';
import {EhrRequestResponse} from '../../../communications/ehr-messages/models/ehr-request-response.model';

@Injectable()
export class CommunicationsDmlssApiService extends ApiService {
  private serviceName: string = 'CommunicationsDmlssHostApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.COMMUNICATIONS_EHR_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getCommunicationsDmlssHostList(): Observable<Array<CommunicationsDmlssHost>> {
    return this.get('getCommunicationsDmlssHostList');
  }

  public checkAllDmlssConnectivity(): Observable<EhrRequestResponse> {
    return this.get('checkAllDmlssConnectivity');
  }

  public checkDmlssConnectivity(dodaacs: Array<string>) {
    return this.post('checkDmlssConnectivity', dodaacs);
  }
}
