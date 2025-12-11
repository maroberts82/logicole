import {Component, OnInit, OnDestroy} from '@angular/core';
import {UserProfile} from '@lc-app-models';
import {LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {DashboardConfiguration} from '../../../../models/dashboard-configuration/dashboard-configuration.model';
import {AssemblageDashboardConfiguration} from '../../../../models/dashboard-configuration/assemblage-dashboard-configuration.model';

@Component({
  selector: 'lc-assemblage-dashboard-configuration',
  templateUrl: './assemblage-dashboard-configuration.component.html'
})
export class AssemblageDashboardConfigurationComponent implements OnInit, OnDestroy {

  public editing: boolean = false;
  public displayDashboard: boolean = false;

  public userProfile: UserProfile;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public loginService: LoginService,
              private notificationService: NotificationService,
              private profileApiService: ProfileApiService) { }

  public ngOnInit() {
    this.profileApiService.getUserProfileById(this.loginService.getCurrentUser().profile.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(userProfile => {
        this.userProfile = userProfile;
        this.setUpDashboard();
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public edit() {
    this.editing = true;
  }

  public save() {
    this.profileApiService.updateMyProfileInfo(this.userProfile)
      .subscribe(() => {
        this.notificationService.successMsg('Assemblage dashboard configuration changes saved');
        this.editing = false;
    });
  }

  public cancel() {
    this.editing = false;
  }

  public selectAll(selected: boolean): void {
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn30Days = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn60Days = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn90Days = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn180Days = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn12Months = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn24Months = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithPastDueInventories = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutBuildControlNumber = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutInventoryCycle = selected;
    this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutFundLog = selected;
  }

  private setUpDashboard() {
    if (this.userProfile) {
      if (this.userProfile.dashboardConfiguration === null || !this.userProfile.dashboardConfiguration) {
        this.userProfile.dashboardConfiguration = new DashboardConfiguration();
      }
      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration === null || !this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration) {
        this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration = new AssemblageDashboardConfiguration();
      }
      if (this.userProfile.dashboardConfiguration && this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration) {
        this.displayDashboard = true;
      }
    }
  }
}
