import {Component, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {MaintenanceActivity} from '@lc-maintenance-activity-models';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceActivityService} from '../../services/maintenance-activity.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {MaintenanceActivityApiService} from '../../services/maintenance-activity-api.service';
import {BaseMaintenanceActivityComponent} from '../../component/base-maintenance-activity/base-maintenance-activity.component';

@Component({
  selector: 'lc-maintenance-activity',
  templateUrl: './maintenance-activity.component.html'
})
export class MaintenanceActivityComponent extends BaseMaintenanceActivityComponent<MaintenanceActivity> implements OnInit {
  public readonly MAINTENANCE_ACTIVITY_CREATE = ElementConstants.MAINTENANCE_ACTIVITY_CREATE;

  public isLoading: boolean = false;
  @ViewChild(LcDataWrapperComponent, {static: true})
  public maintenanceActivityDataWrapper: LcDataWrapperComponent;
  public maintenanceActivityDataWrapperSettings: LcDataWrapperSettings = {
    id: 'maintenanceActivityDataWrapper',
    title: 'Maintenance Activity',
    sortSettings: {
      defaultSortField: 'serviceName'
    },
    dataFields: [
      {
        name: 'serviceName',
        label: 'Maintenance Activity Service Name',
        sortable: true,
        filterable: true,
        clickCallback: (activity: MaintenanceActivity) => this.viewActivity(activity.id)
      }
    ],
    showRefresh: true
  };

  constructor(
    private navigationService: StateNavigationService,
    private maintenanceActivityApiService: MaintenanceActivityApiService,
    private maintenanceActivityService: MaintenanceActivityService,
    private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.loadMaintenanceActivities();
    this.utilService.subscribeToRefresh(this.destroy$, this.maintenanceActivityService.refreshMaintenanceActivity$, this.loadMaintenanceActivities.bind(this));
  }

  public loadMaintenanceActivities(): void {
    this.isLoading = true;
    this.maintenanceActivityApiService.getMaintenanceActivities().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe(activities => this.maintenanceActivityDataWrapper.populateDataList(activities));
  }

  public viewActivity(id: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MAINTENANCE_ACTIVITY_DETAILS, {id});
  }

  public onNewActivity(): void {
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_ACTIVITY_NEW);
  }

}
