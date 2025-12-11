import {NotificationProfile} from './notification-profile';

export class ApplicationNotification {
  public id: any = null;
  public displayType: string;
  public priority: string;
  public subSystem: string;
  public name: string;
  public content: string;
  public startDate: Date;
  public endDate: Date;
  public updateBy: string;
  public updateDate: Date;
  public isActive: boolean;
  public profiles: NotificationProfile[];
}
