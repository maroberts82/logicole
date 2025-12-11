import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {SystemNotification} from '../models/system-notification';
import {LoaderService} from '../../../../services/loader.service';
import {map} from 'rxjs/operators';

@Injectable(
  {providedIn: 'root'}
)
export class SystemNotificationApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SYSTEM_NOTIFICATION_API, logger, http, authenticationService, loaderService);

  }

  public getActiveSystemNotifications() {
    return this.get('getActiveSystemNotifications');
  }

  public getAllSystemNotifications() {
    return this.get('getAllSystemNotifications');
  }

  public addSystemNotification(systemNotification: SystemNotification) {
    return this.post('addSystemNotification', systemNotification).pipe(
      map((result) => {
        return result;
      })
    );
  }

  public saveSystemNotification(systemNotification: SystemNotification) {
    return this.post('saveSystemNotification', systemNotification).pipe(
      map((result) => {
        return result;
      })
    );
  }

  public getSystemNotificationById(id: string) {
    return this.get(`getSystemNotificationById?notificationId=${id}`);
  }


}
