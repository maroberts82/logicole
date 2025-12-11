import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';

@Injectable()
export class SlepUnsavedChangesService {

  private serviceName: string = 'SlepUnsavedChangesService';

  constructor(private logger: LoggerService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public checkForUnsavedEdits(formControls: any, gridHasUnsavedChanges?: boolean): boolean {
    let hasUnsavedChanges: boolean = false;

    // Check form for updates
    if (formControls != null) {
      for (const key in formControls) {
        if (formControls.hasOwnProperty(key)) {
          const control = formControls[key];

          if (control.dirty) {
            hasUnsavedChanges = true;
          }
        }
      }
    }

    // Check grid for updates
    if (gridHasUnsavedChanges) {
      hasUnsavedChanges = true;
    }

    return hasUnsavedChanges;
  }
}
