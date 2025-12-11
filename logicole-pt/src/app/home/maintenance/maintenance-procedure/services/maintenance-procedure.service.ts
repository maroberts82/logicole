import {Injectable} from '@angular/core';
import {BehaviorSubject} from 'rxjs';

@Injectable()
export class MaintenanceProcedureService {

  public refreshMaintenanceProcedures$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor() {}
}
