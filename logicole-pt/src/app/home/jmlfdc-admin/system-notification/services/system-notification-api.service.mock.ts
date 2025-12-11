import {Injectable} from '@angular/core';
import {SystemNotification} from '../models/system-notification';
import {of} from 'rxjs';

@Injectable()
export class SystemNotificationApiServiceMock {

    constructor() {

    }

    public getActiveSystemNotifications() {
        return of([new SystemNotification()]);
    }

    public getAllSystemNotifications() {
        return of([new SystemNotification()]);
    }

    public addSystemNotification(systemNotification: SystemNotification) {
        return of(new SystemNotification());
    }

    public saveSystemNotification(systemNotification: SystemNotification) {
        return of(new SystemNotification());
    }

    public getSystemNotificationById(id: string) {
        return of(new SystemNotification());
    }


}
