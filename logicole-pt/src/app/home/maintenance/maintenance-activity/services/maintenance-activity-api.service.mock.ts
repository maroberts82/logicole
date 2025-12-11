import {Observable, of} from 'rxjs';
import {MaintenanceActivity} from '@lc-maintenance-activity-models';

export class MaintenanceActivityApiServiceMock {


  public findById(id: string): Observable<MaintenanceActivity> {
    return of(new MaintenanceActivity());
  }

  public createMaintenanceActivity(maintenanceActivity: MaintenanceActivity): Observable<MaintenanceActivity> {
    return of(maintenanceActivity);
  }

  public getMaintenanceActivities(maintenanceActivity: MaintenanceActivity): Observable<MaintenanceActivity> {
    return of(maintenanceActivity);
  }
}
