import {Injectable} from '@angular/core';
import {ApiService} from '../api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../loader.service';
import {HttpClient} from '@angular/common/http';
import {map} from 'rxjs/operators';
import {FeatureFlag} from '@lc-app-models';
import {ServiceToken} from '../service-token';

@Injectable({
  providedIn: 'root'
})
export class FeatureFlagApiService extends ApiService {


  private _selectedFeatureFlag: FeatureFlag;
  private _featureFlagList: FeatureFlag[];
  private _subSystems: string[];

  public get selectedFeatureFlag() {
    return this._selectedFeatureFlag;
  }

  public set selectedFeatureFlag(featureFlag: FeatureFlag) {
    this._selectedFeatureFlag = featureFlag;
  }

  public get featureFlagList() {
    if (this._featureFlagList) {
      return this._featureFlagList;
    } else {
      return [];
    }
  }

  public set featureFlagList(featureFlags: FeatureFlag[]) {
    this._featureFlagList = featureFlags;
  }

  protected constructor(
    serviceToken: ServiceToken,
    logger: LoggerService,
    http: HttpClient,
    authenticationService: AuthenticationService,
    protected loaderService: LoaderService) {
    super(serviceToken, logger, http, authenticationService, loaderService);
  }


  public getAllFeatureFlags() {
    return this.get('getAllFeatureFlags').pipe(
      map((response: FeatureFlag[]) => {
        return response;
      }, (errResponse: any) => {
        this.logger.debug(`Error retrieving feature flags: ${errResponse}`);
      })
    );
  }


  public getFeatureFlagById(id: string) {
    return this.get(`getFeatureFlagById?id=${id}`).pipe(
      map((response: FeatureFlag) => {
        return response;
      }, (errResponse: any) => {
        this.logger.debug(`Error retrieving feature flag with id: ${errResponse}`, id);
      })
    );
  }

  public createFeatureFlag(featureFlag: FeatureFlag) {
    return this.post('createFeatureFlag', featureFlag).pipe(
      map((response: FeatureFlag) => {
        return response;
      }, (errResponse: any) => {
        this.logger.debug(`Error creating feature flag: ${errResponse}`);
      })
    );
  }

  public deleteFeatureFlag(featureFlag: FeatureFlag) {
    return this.post('deleteFeatureFlag', featureFlag);
  }

  public updateFeatureFlag(featureFlag: FeatureFlag) {
    return this.post('updateFeatureFlag', featureFlag).pipe(
      map((response: FeatureFlag) => {
        return response;
      }, (errResponse: any) => {
        this.logger.debug(`Error updating feature flag: ${errResponse}`);
      })
    );
  }

  public isFeatureFlagActive(name: string) {
    return this.get(`isFeatureFlagActive?name=${name}`).pipe(
      map((response: boolean) => {
        return response;
      }, (errResponse: any) => {
        this.logger.debug(`Error getting is active feature flag: ${errResponse}`);
      })
    );
  }

}
