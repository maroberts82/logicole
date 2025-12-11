import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceActivityComponent} from '../../component/base-maintenance-activity/base-maintenance-activity.component';
import {MaintenanceActivity} from '@lc-maintenance-activity-models';
import {NgForm} from '@angular/forms';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {RouteConstants} from '@lc-constants/*';
import {MaintenanceActivityApiService} from '../../services/maintenance-activity-api.service';
import {MaintenanceActivityService} from '../../services/maintenance-activity.service';


@Component({
  selector: 'lc-maintenance-activity-new',
  templateUrl: './maintenance-activity-new.component.html'
})
export class MaintenanceActivityNewComponent extends BaseMaintenanceActivityComponent<MaintenanceActivity> implements OnInit, OnDestroy {

  public readonly pageTitle: string = 'New Maintenance Activity';
  public newActivity: MaintenanceActivity = new MaintenanceActivity();
  public laborRateSelection: string = 'shop';

  @ViewChild('activityForm')
  public activityForm: NgForm;

  constructor(private maintenanceActivityApiService: MaintenanceActivityApiService,
              private maintenanceActivityService: MaintenanceActivityService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.newActivity.laborRate.isShop = true;
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onSave(): void {
    if (this.activityForm.valid) {
      this.createActivity();
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.activityForm));
    }
  }

  private createActivity(): void {
    this.newActivity.isActive = true;
    this.maintenanceActivityApiService.createMaintenanceActivity(this.newActivity).pipe(
      takeUntil(this.destroy$)
    ).subscribe(activity => {
      this.maintenanceActivityService.refreshMaintenanceActivity$.next(true);
      this.notificationService.successMsg('Activity created successfully');
      const id = activity.id;
      this.navigationService.navigateToStateWithDataAndOptions(RouteConstants.MAINTENANCE_ACTIVITY_DETAILS, {id}, {location: 'replace'});
    });
  }

  public laborRateChange(value: string) {
    this.newActivity.laborRate.isShop = value === 'shop';
    this.newActivity.laborRate.isEmployeeType = value === 'employeeType';
  }

  public shopSelected(value: string) {
    this.laborRateChange(value);
    this.newActivity.laborRate.militaryRate = 0;
    this.newActivity.laborRate.contractorRate = 0;
    this.newActivity.laborRate.localNationalRate = 0;
    this.newActivity.laborRate.civilianRate = 0;
  }

  public employeeTypeSelected(value: string) {
    this.laborRateChange(value);
    this.newActivity.laborRate.shopRate = 0;
  }

}
