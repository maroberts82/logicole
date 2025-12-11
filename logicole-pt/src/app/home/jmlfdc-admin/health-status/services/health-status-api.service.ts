import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {Observable} from 'rxjs';
import {HealthCheckResult} from '../models/health-check-result.model';

@Injectable()
export class HealthStatusApiService extends ApiService {

  private serviceName: string = 'Health Check API Service';

  constructor(authenticationService: AuthenticationService, http: HttpClient,
              logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.SYSTEM_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getHealthCheck(): Observable<HealthCheckResult> {
    return this.get('getHealthCheck');
  }

}

