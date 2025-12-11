import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '../../../../services/core';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';
import {ApiService} from '../../../../services/api.service';

@Injectable()
export class AssetDataManagementApiService extends ApiService {

  private serviceName: String = 'Asset Data Management API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_DATA_IMPORT_PROCEDURES_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllAuthoritativeSourceRefs() {
    return this.get('getAllAuthoritativeSourceRefs');
  }

  public getMaxUploadSize() {
    return this.get('getMaxUploadSize');
  }

}
