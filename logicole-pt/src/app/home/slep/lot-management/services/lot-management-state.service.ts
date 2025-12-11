import {Injectable} from '@angular/core';
import {SlepLot} from '../../models/slep-lot';
import {LoggerService} from '@lc-services/*';

@Injectable()
export class LotManagementStateService {

  public lotStatusList: Array<any> = [];

  public allSlepLots: Array<SlepLot> = [];
  public displayedSlepLots: Array<SlepLot> = [];
  public selectedSlepLots: Array<SlepLot> = [];

  private serviceName: string = 'LotManagementStateService';

  constructor(private logger: LoggerService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }
}
