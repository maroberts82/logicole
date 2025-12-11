import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';

@Injectable()
export class EditInventoryStateService {

  public gridData: Array<any> = [];
  public originalGridData: Array<any> = [];
  public currentDodaac: any = null;
  public gridHasUnsavedChanges: boolean = false;
  public repopulateNeeded: boolean;
  public skipDataSort: boolean = false;
  private serviceName: string = 'EditInventoryStateService';

  constructor(private logger: LoggerService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public reset(): void {
    this.gridData = [];
    this.currentDodaac = null;
    this.gridHasUnsavedChanges = false;
  }

  public setGridDirtyValue(): void {
    this.gridHasUnsavedChanges = true;
  }
}
