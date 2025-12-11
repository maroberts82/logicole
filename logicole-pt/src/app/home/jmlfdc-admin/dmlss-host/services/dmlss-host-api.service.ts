import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {Observable} from 'rxjs';
import {DmlssHost} from '../models/dmlss-host.model';

@Injectable()
export class DmlssHostApiService extends ApiService {

  private serviceName: string = 'DMLSS Host API Service';

  public refreshDmlssHostsRequired: boolean = false;

  constructor(authenticationService: AuthenticationService, http: HttpClient,
              logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ORG_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllDmlssHosts(): Observable<DmlssHost[]> {
    return this.get('getDmlssHosts');
  }

  public getDmlssHostById(id: string): Observable<DmlssHost> {
    return this.get('getDmlssHostById?id=' + id);
  }

  public getOrgLabelsNotInDmlssHost(): Observable<string[]> {
    return this.get('getOrgLabelsNotInDmlssHost');
  }

  public deleteDmlssHost(id: string): Observable<boolean> {
    return this.get('deleteDmlssHost?id=' + id);
  }

  public saveDmlssHost(dmlssHost: DmlssHost): Observable<DmlssHost> {
    return this.post('saveDmlssHost', dmlssHost);
  }

}

