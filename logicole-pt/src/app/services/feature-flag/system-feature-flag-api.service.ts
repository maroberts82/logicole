import { Injectable } from '@angular/core';
import {map} from 'rxjs/operators';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../loader.service';
import {ApiConstants} from '@lc-constants/*';
import {FeatureFlagApiService} from './feature-flag-api.service';
import {FeatureFlag} from '@lc-app-models';

@Injectable({
  providedIn: 'root'
})
export class SystemFeatureFlagApiService extends FeatureFlagApiService {

  constructor(
    logger: LoggerService,
    http: HttpClient,
    authenticationService: AuthenticationService,
    protected loaderService: LoaderService) {
    super(ApiConstants.SYSTEM_FEATURE_FLAG_API, logger, http, authenticationService, loaderService);
  }


  public getActiveFeatureFlags() {
    return this.get(`getActiveFeatureFlags`).pipe(
      map((response: FeatureFlag[]) => {
        return response;
      }, (errResponse: any) => {
        this.logger.debug(`Error retrieving active feature flags: ${errResponse}`);
      })
    );
  }

}
