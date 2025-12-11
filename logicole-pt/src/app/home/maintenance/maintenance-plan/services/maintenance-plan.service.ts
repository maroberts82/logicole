import {Injectable} from '@angular/core';
import {BehaviorSubject} from 'rxjs';

@Injectable()
export class MaintenancePlanService {

  public refreshMaintenancePlans$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor() {
  }


}
