import {ApiService} from '../../../services/api.service';
import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../services/loader.service';

@Injectable()
export class AssetAuthoritativeDataApiService extends ApiService {

  private serviceName: String = 'Authoritative Data API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REALPROPERTY_AUTHORITATIVE_DATA_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getMaxPostSize() {
    return this.get('getMaxUploadSize');
  }

  public removeAttachment(fileId) {
    return this.get('removeAttachment?fileId=' + fileId);
  }
}
