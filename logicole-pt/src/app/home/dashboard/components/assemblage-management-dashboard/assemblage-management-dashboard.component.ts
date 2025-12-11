import {Component, ElementRef, HostListener, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {AssemblageManagementStats} from '../../models/assemblage-management-stats';
import {ElementAssemblageConstants} from '../../../assemblage/constants/element-assemblage.constants';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteAssemblageConstants} from '../../../assemblage/constants/route-assemblage.constants';
import {finalize, takeUntil} from 'rxjs/operators';
import {LoginService, ProfileApiService} from '@lc-services/*';
import {UserProfile} from '@lc-app-models';
import {DashboardConfiguration} from '../../../../models/dashboard-configuration/dashboard-configuration.model';
import {AssemblageDashboardConfiguration} from '../../../../models/dashboard-configuration/assemblage-dashboard-configuration.model';
import {AssemblageApiService} from '../../../assemblage/services/assemblage-api.service';
import {AssemblageDashboardService} from '../../../assemblage/services/assemblage-dashboard.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {AssemblageService} from '../../../assemblage/services/assemblage.service';

@Component({
  selector: 'lc-assemblage-management-dashboard',
  templateUrl: './assemblage-management-dashboard.component.html'
})
export class AssemblageManagementDashboardComponent implements OnInit, OnDestroy {

  public isLoading: boolean = true;
  public displayAssemblagesWithoutBuildControlNumber: boolean = false;
  public displayInventoryCycle: boolean = false;
  public displayFund: boolean = false;

  public barChartData: any[] = [ ];
  public view: number[] = [100, 100];
  public colorScheme = ChartColorSchemeConstants.metro;

  public userProfile: UserProfile;
  public stats: AssemblageManagementStats = new AssemblageManagementStats();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @HostListener('window:resize') onResize(): void { this.setChartSizes() };

  @ViewChild('cardWrapperComponent', {read: ElementRef}) public cardWrapper: ElementRef

  constructor(private assemblageApiService: AssemblageApiService,
              private assemblageDashboardService: AssemblageDashboardService,
              private assemblageService: AssemblageService,
              public dashboardService: DashboardService,
              private logger: LoggerService,
              private loginService: LoginService,
              private permissionService: PermissionService,
              private profileApiService: ProfileApiService,
              private stateNavigationService: StateNavigationService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementAssemblageConstants.ASSEMBLAGE_VIEW)) {
      this.assemblageService.configureMenu();
      this.buildDashboard();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToButtonClicked() {
    this.stateNavigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGES);
  }

  public refreshButtonClicked() {
    this.getDashboardStats();
  }

  public buildControlNumberClicked() {
    this.stateNavigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGE_DASHBOARD_MISSING_BUILD_CONTROL_NUMBER);
  }

  public missingInventoryCycleClicked() {
    this.stateNavigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGE_DASHBOARD_MISSING_INVENTORY_CYCLE);
  }

  public inventoryCycleClicked(dueInTime: number) {
    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteAssemblageConstants.ASSEMBLAGE_DASHBOARD_UPCOMING_INVENTORIES, {'dueInTime': dueInTime});
  }

  public missingFundClicked(ownedBy: string) {
    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteAssemblageConstants.ASSEMBLAGE_DASHBOARD_MISSING_FUND, {'ownedBy': ownedBy});
  }

  public goToPageBySelection(chartClickedEvent?: any): void {

    if (chartClickedEvent) {
      const selection = chartClickedEvent.name;

      if (selection === 'Missing Build Control Number') {
        this.buildControlNumberClicked();
      } else if (selection === 'Missing Inventory Cycle') {
        this.missingInventoryCycleClicked();
      } else if (selection === 'Inventories Due in 30 Days') {
        this.inventoryCycleClicked(30);
      } else if (selection === 'Inventories Due in 60 Days') {
        this.inventoryCycleClicked(60);
      } else if (selection === 'Inventories Due in 90 Days') {
        this.inventoryCycleClicked(90);
      } else if (selection === 'Inventories Due in 180 Days') {
        this.inventoryCycleClicked(180);
      } else if (selection === 'Inventories Due in 12 Months') {
        this.inventoryCycleClicked(12);
      } else if (selection === 'Inventories Due in 24 Months') {
        this.inventoryCycleClicked(24);
      } else if (selection === 'Missing Fund - LOG') {
        this.missingFundClicked('LOG');
      }
    }
  }

  private buildDashboard() {
    this.profileApiService.getUserProfileById(this.loginService.getCurrentUser().profile.id)
      .pipe(
        finalize(() => {
          this.setupDashboard();
          this.getDashboardStats();
        }),
        takeUntil(this.destroy$))
      .subscribe(userProfile => {
        this.userProfile = userProfile;
      });
  }

  private setupDashboard() {
    if (this.userProfile.dashboardConfiguration === null || !this.userProfile.dashboardConfiguration) {
      this.userProfile.dashboardConfiguration = new DashboardConfiguration();
    }

    if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration === null || !this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration) {
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration = new AssemblageDashboardConfiguration();
    }

    if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutBuildControlNumber) {
      this.displayAssemblagesWithoutBuildControlNumber = true;
    }

    if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn30Days ||
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn60Days ||
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn90Days ||
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn180Days ||
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn12Months ||
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn24Months ||
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithPastDueInventories ||
      this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutInventoryCycle) {
      this.displayInventoryCycle = true;
    }

    if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutFundLog) {
      this.displayFund = true;
    }
  }

  private getDashboardStats() {
    this.isLoading = true;

    const statsSubscription = this.dashboardService.getAssemblageDashboardStats().subscribe(() => {

      this.barChartData = [];

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutBuildControlNumber) {
        this.addToBarChart('Missing Build Control Number', this.dashboardService.assemblageManagementStats.buildControlNumberCount);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutInventoryCycle) {
        this.addToBarChart('Missing Inventory Cycle', this.dashboardService.assemblageManagementStats.inventoryCycleCount);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn30Days) {
        this.addToBarChart('Due in 30 Days', this.dashboardService.assemblageManagementStats.inventoryCycleCount30Day);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn60Days) {
        this.addToBarChart('Due in 60 Days', this.dashboardService.assemblageManagementStats.inventoryCycleCount60Day);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn90Days) {
        this.addToBarChart('Due in 90 Days', this.dashboardService.assemblageManagementStats.inventoryCycleCount90Day);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn180Days) {
        this.addToBarChart('Due in 180 Days', this.dashboardService.assemblageManagementStats.inventoryCycleCount180Day);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn12Months) {
        this.addToBarChart('Due in 12 Months', this.dashboardService.assemblageManagementStats.inventoryCycleCount12Month);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblageInventoriesDueIn24Months) {
        this.addToBarChart('Due in 24 Months', this.dashboardService.assemblageManagementStats.inventoryCycleCount24Month);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithPastDueInventories) {
        this.addToBarChart('Past Due', this.dashboardService.assemblageManagementStats.inventoryCycleCountPastDue);
      }

      if (this.userProfile.dashboardConfiguration.assemblageDashboardConfiguration.assemblagesWithoutFundLog) {
        this.addToBarChart('Missing Fund - LOG', this.dashboardService.assemblageManagementStats.missingFundCountLog);
      }
    });

    statsSubscription.add(() => this.isLoading = false);
  }

  private addToBarChart(name: string, value: number) {
    this.barChartData.push(
      {
        'name': name,
        'value': value
      });
  }

  public setChartSizes() {
    const cardBody = this.cardWrapper.nativeElement.getElementsByClassName('card-body');

    if ((cardBody?.length || 0) > 0) {
      const width: number = cardBody[0].clientWidth;
      const height: number = cardBody[0].clientHeight;
      if (width > 0 && height > 0) {
        this.view = [width - 10, height - 10];
      }
    }
  }
}
