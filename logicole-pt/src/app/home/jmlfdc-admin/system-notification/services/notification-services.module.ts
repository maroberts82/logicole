import {ModuleWithProviders, NgModule} from '@angular/core';
import {SystemNotificationApiService} from './system-notification-api.service';
import {CommonModule} from '@angular/common';
import {SystemNotificationService} from './system-notification.service';

@NgModule({
  imports: [
    CommonModule
  ],
  declarations: [],
  providers: [
    SystemNotificationApiService
  ]
})
export class NotificationServicesModule {
  public static forRoot(): ModuleWithProviders {
    return {
      ngModule: NotificationServicesModule,
      providers: [
        SystemNotificationService
      ]
    };
  }
}
