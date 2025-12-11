import {Injectable} from '@angular/core';
import {SlepNsn} from '../../models/slep-nsn';
import {LoggerService} from '@lc-services/*';
import {NsnManagementApiService} from './nsn-management-api.service';

@Injectable()
export class NsnManagementStateService {

  public editSlepNsn: SlepNsn;

  private serviceName: string = 'NsnManagementStateService';

  constructor(private logger: LoggerService,
              private nsnManagementApiService: NsnManagementApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public reset(): void {
    this.editSlepNsn = null;
  }

  public getNsnList() {
    return this.nsnManagementApiService.getNsnList([], []);
  }
}
