import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';

@Injectable()
export class SlepNsnStatusService {

  private SERVICE_NAME: string = 'SlepNsnStatusService';
  public ACTIVE: string;
  public TESTABLE: string;
  public INACTIVE: string;
  public nsnStatusList: Array<string> = [];

  constructor(private logger: LoggerService) {

    this.logger.debug(`${this.SERVICE_NAME} - Start`);

    this.ACTIVE = 'ACTIVE';
    this.TESTABLE = 'TESTABLE';
    this.INACTIVE = 'INACTIVE';

    this.nsnStatusList = [this.ACTIVE, this.TESTABLE, this.INACTIVE];
  }

}
