import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';
import {ApiService} from '../../../../services/api.service';
import {AbiConfigurationSettings} from '../models/abi-configuration-settings.model';

@Injectable()
export class AbiConfigurationManagerApiService extends ApiService {

  private serviceName: String = 'ABiConfigurationManagerService';
  public configSettings: AbiConfigurationSettings = null;

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_CONFIGURATION_MANAGER_API, logger, http, authenticationService, loaderService);
    this.logger.debug('%s - Start', this.serviceName);
  }

  public getABiConfigurationSettings() {
    this.logger.debug('%s - Calling getABiConfigurationSettings REST method.', this.serviceName);
    return this.get('getABiConfigurationSettings');
  }

  public updateABiConfigurationSettings(settings: AbiConfigurationSettings) {
    this.logger.debug('%s - Calling updateABiConfigurationSettings REST method.', this.serviceName);
    return this.post('updateABiConfigurationSettings', settings);
  }
}
