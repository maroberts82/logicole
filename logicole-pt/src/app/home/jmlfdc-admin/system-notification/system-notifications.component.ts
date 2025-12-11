import {Component, OnInit, ViewChild} from '@angular/core';
import {SystemNotification} from './models/system-notification';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {SystemNotificationService} from './services/system-notification.service';

import {FormsModule} from '@angular/forms';
import {RouteConstants} from '@lc-constants/*';
import {JmlfdcAdminService} from '../jmlfdc-admin-service.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'app-system-notifications',
  templateUrl: './system-notifications.component.html',
  providers: [SystemNotificationService, FormsModule]
})
export class SystemNotificationsComponent implements OnInit {

  public notifications: Array<SystemNotification> = [];

  @ViewChild('notificationWrapper', { static: true })
  private notificationWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'notificationWrapper',
    title: 'System Notifications',
    filterSettings: {
      fields: [
        'displayType',
        'name',
        'content',
        'startDate',
        'endDate',
        'updateBy',
        'updateDate',
        'isActive'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'displayType', label: 'Type'},
        {name: 'name', label: 'Name'},
        {name: 'content', label: 'Content'},
        {name: 'startDate', label: 'Start Date'},
        {name: 'endDate', label: 'End Date'},
        {name: 'updateBy', label: 'Updated By'},
        {name: 'updateDate', label: 'Updated Date'},
        {name: 'isActive', label: 'Active'},
      ],
      sortDirection: '-',
      defaultSortField: 'startDate'
    },
    exportSettings: {
      columns: [
        {
          header: 'Type',
          fieldName: 'displayType'
        },
        {
          header: 'Name',
          fieldName: 'name'
        },
        {
          header: 'Content',
          fieldName: 'content'
        },
        {
          header: 'Start Date',
          fieldName: 'startDate'
        },
        {
          header: 'End Date',
          fieldName: 'endDate'
        },
        {
          header: 'Updated By',
          fieldName: 'updateBy'
        },
        {
          header: 'Updated Date',
          fieldName: 'updateDate'
        },
        {
          header: 'Active',
          fieldName: 'isActive'
        }
      ],
      generateHeaders: true,
      fileName: 'systemNotifications',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    showDisableActions: true
  };


  public notificationPagingSelections: Array<number> = [10, 25, 50, 75, 100];
  public tableClickable: string = 'table-clickable';

  private isDataEnabled: boolean;


  constructor(private logger: LoggerService,
              public systemNotificationService: SystemNotificationService,
              private navigationService: StateNavigationService,
              private jmlfdcAdminService: JmlfdcAdminService) {
  }

  public ngOnInit() {
    this.loadData();

  }

  public loadData() {
    this.notifications = [];
    this.systemNotificationService.getSystemNotifications().subscribe((result) => {
      this.notifications = result;
      if (this.notificationWrapperComponent && this.notificationWrapperComponent.populateDataList) {
        this.notificationWrapperComponent.populateDataList(this.notifications);
      }
    });
  }

  public goToAddNotification() {
    this.navigationService.navigateTo(RouteConstants.NOTIFICATIONS_ADD);
  }

  public goToEditNotification(systemNotification) {
    if (this.isDataEnabled) {
      this.systemNotificationService.getSystemNotificationById(systemNotification.id).toPromise().then((data) => {
        this.jmlfdcAdminService.systemNotification = data;
        this.navigationService.navigateTo(RouteConstants.NOTIFICATIONS_EDIT);
      });
    }
  }

  public onDataEnabledChanged(data: boolean) {
    this.isDataEnabled = data;
    this.tableClickable = this.isDataEnabled ? 'table-clickable' : null;
  }

  public notificationDataDisplayUpdated(data: any): void {
    this.notifications = data.length ? data : [];
  }

  public trackNotifications(index: number, notification: SystemNotification) {
    return notification.id;
  }

}
