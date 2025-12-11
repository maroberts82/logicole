import {Injectable} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {AssetAuthoritativeDataApiService} from './asset-authoritative-data-api.service';

@Injectable()
export class AssetAuthoritativeDataService {

  private serviceName: string = 'Asset Data Service';

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private assetAuthoritativeDataApiService: AssetAuthoritativeDataApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getMaxPostSize() {
    return this.assetAuthoritativeDataApiService.getMaxPostSize();
  }
}
