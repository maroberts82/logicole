import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AssetDataManagementApiService} from './asset-data-management-api.service';

@Injectable()
export class AssetDataManagementService {

  private serviceName: string = 'Asset Data Management Service';

  constructor(private logger: LoggerService,
              private assetDataManagementApiService: AssetDataManagementApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllAuthoritativeSourceRefs() {
    return this.assetDataManagementApiService.getAllAuthoritativeSourceRefs();
  }

  public getMaxUploadSize() {
    return this.assetDataManagementApiService.getMaxUploadSize();
  }

}
