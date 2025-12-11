import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';

@Injectable({
  providedIn: 'root'
})
export class MaintenanceProcedureServiceMock {


  constructor(public maintenanceProcedureServiceMock: MaintenanceProcedureServiceMock) {
  }


  public updateGeneralTabInformation(): Observable<MaintenanceProcedure> {
    return of();
  }

}
