import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {Observable} from 'rxjs';
import {MaintenanceActivity} from '@lc-maintenance-activity-models';

@Injectable({
  providedIn: 'root'
})
export class MaintenanceActivityApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.MAINTENANCE_ACTIVITY_API, logger, http, authenticationService, loaderService);
  }

  public findById(id: string): Observable<MaintenanceActivity> {
    return this.get(`findById?id=${id}`);
  }

  public createMaintenanceActivity(maintenanceActivity: MaintenanceActivity): Observable<MaintenanceActivity> {
    return this.post('createMaintenanceActivity', maintenanceActivity);
  }

  public getMaintenanceActivities(): Observable<MaintenanceActivity[]> {
    return this.get(`getMaintenanceActivities`);
  }
}

