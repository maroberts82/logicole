import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {SlepSite} from '../../models/slep-site';

@Injectable()
export class SiteManagementStateService {

  public allSites: Array<SlepSite> = [];
  public displayedSites: Array<SlepSite> = [];

  private serviceName: string = 'SiteManagementStateService';

  constructor(private logger: LoggerService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }
}
