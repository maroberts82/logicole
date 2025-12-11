import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceActivityComponent} from '../../component/base-maintenance-activity/base-maintenance-activity.component';
import {MaintenanceActivity} from '@lc-maintenance-activity-models';
import {Observable, of} from 'rxjs';
import {NgForm} from '@angular/forms';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {Transition} from '@uirouter/core';
import {catchError, takeUntil} from 'rxjs/operators';
import {RouteConstants} from '@lc-constants/*';
import {MaintenanceActivityApiService} from '../../services/maintenance-activity-api.service';
import {MaintenanceActivityService} from '../../services/maintenance-activity.service';


@Component({
  selector: 'lc-maintenance-activity-details',
  templateUrl: './maintenance-activity-details.component.html'
})
export class MaintenanceActivityDetailsComponent extends BaseMaintenanceActivityComponent<MaintenanceActivity> implements OnInit {
  public readonly pageTitle: string = 'Maintenance Activity Details';
  public activity$: Observable<MaintenanceActivity>;
  public activity: MaintenanceActivity;
  public id: string;

  @ViewChild('activityForm')
  public activityForm: NgForm;

  constructor(private maintenanceActivityApiService: MaintenanceActivityApiService,
              private maintenanceActivityService: MaintenanceActivityService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private transition: Transition) {
    super();
  }

  public ngOnInit(): void {
    if (this.transition.params() && this.transition.params().id) {
      this.id = this.transition.params().id;
      this.loadActivity();
    }
  }

  public loadActivity(): void {
    this.activity$ = this.maintenanceActivityApiService.findById(this.id).pipe(
      takeUntil(this.destroy$),
      catchError(error => this.processLoadError(error))
    );
  }


  private processLoadError(error: any): Observable<any> {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_ACTIVITY);
    return of(null);
  }

  public onBack(): void {
    this.navigationService.back();
  }
}
