import {Injectable} from '@angular/core';
import {BehaviorSubject} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class MaintenanceActivityService {
  public refreshMaintenanceActivity$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor() {
  }


}
