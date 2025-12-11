import {Injectable} from '@angular/core';
import {SystemNotification} from '../models/system-notification';
import {LoggerService} from '@lc-services/*';
import {SystemNotificationApiService} from './system-notification-api.service';
import {Observable} from 'rxjs';
import {groupBy, mergeMap, switchMap} from 'rxjs/operators';
import {StorageService} from '../../../../services/storage.service';

@Injectable({
  providedIn: 'root'
})
export class SystemNotificationService {

  private serviceName: String = 'SystemNotificationService';

  public activeNotifications: Array<SystemNotification> = [];

  public systemNotificationDisplayTypeOptions = ['New Feature', 'Information', 'Maintenance'];

  constructor(private logger: LoggerService, private systemNotificationApiService: SystemNotificationApiService,
              private storageService: StorageService) {
    this.logger.debug('%s - Start', this.serviceName);
  }

  public getGroupedSystemNotifications(): Observable<Array<SystemNotification>> {
    const groupedNotifications: Observable<Array<SystemNotification>> = this.getActiveSystemNotifications();
    groupedNotifications.pipe(
      switchMap(t => t),
      groupBy(t => t.displayType),
      mergeMap(t => t)
    );
    return groupedNotifications;

  }

  public getSystemNotifications(): Observable<Array<SystemNotification>> {
    return this.systemNotificationApiService.getAllSystemNotifications();
  }

  public getActiveSystemNotifications(): Observable<Array<SystemNotification>> {
    return this.systemNotificationApiService.getActiveSystemNotifications();
  }

  public getSystemNotificationById(id: string) {
    return this.systemNotificationApiService.getSystemNotificationById(id);
  }

  public createSystemNotification(systemNotification: SystemNotification) {
    return this.systemNotificationApiService.addSystemNotification(systemNotification);
  }

  public saveSystemNotification(systemNotification: SystemNotification) {
    return this.systemNotificationApiService.saveSystemNotification(systemNotification);
  }

  public setDismissed(id: string) {
    this.storageService.storeData(id, true, false);
  }

  public getDismissed(id: string): boolean {
    const obj = this.storageService.getData(id);
    return obj != null;
  }


}
