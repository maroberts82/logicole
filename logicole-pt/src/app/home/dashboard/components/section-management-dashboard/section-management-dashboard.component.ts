import {Component, OnDestroy, OnInit} from '@angular/core';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {SectionReportNames} from '../../../real-property/section/models/section-report-names.enum';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-section-management-dashboard',
  templateUrl: './section-management-dashboard.component.html',
  styles: []
})
export class SectionManagementDashboardComponent implements OnInit, OnDestroy {

  public sectionElement: string = ElementConstants.REAL_PROPERTY_SECTION_MANAGEMENT;
  public sectionRoute: RouteInfo = RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT;
  public isLoading: boolean = false;

  public SectionReportNames = SectionReportNames;

  public view: number[] = [];
  public sectionColorScheme: any = ChartColorSchemeConstants.turnpike;
  public sectionBarChartData: any[] = [];

  public sectionBarChartAriaLabel: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.sectionElement)) {
      this.getSectionStats();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getSectionStats() {
    this.isLoading = true;
    this.dashboardService.getSectionDashboardStats()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(() => {
        const activeSections = this.dashboardService.sectionStats.activeSections;
        const sectionsLinkedToBuilder = this.dashboardService.sectionStats.sectionsLinkedToBuilder;
        const sectionsNotLinkedToBuilder = this.dashboardService.sectionStats.sectionsNotLinkedToBuilder;

        this.sectionBarChartData = [
          {
            'name': SectionReportNames.ACTIVE_SECTIONS,
            'value': activeSections
          },
          {
            'name': SectionReportNames.EXTERNAL_LINKED,
            'value': sectionsLinkedToBuilder
          },
          {
            'name': SectionReportNames.EXTERNAL_NOT_LINKED,
            'value': sectionsNotLinkedToBuilder
          }
        ];

        this.sectionBarChartAriaLabel = 'Sections bar chart, showing that there are '
          + activeSections + SectionReportNames.ACTIVE_SECTIONS + ', '
          + sectionsLinkedToBuilder + ' ' + SectionReportNames.EXTERNAL_LINKED + ', '
          + sectionsNotLinkedToBuilder + ' ' + SectionReportNames.EXTERNAL_NOT_LINKED;
      });
  }

  public onRefresh() {
    this.getSectionStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

  public goToSectionManagementBySelection(selection: string, chartClickedEvent?: any): void {
    let reportSelection: string = selection;
    if (chartClickedEvent != null) {
      if (typeof chartClickedEvent === 'object') {
        reportSelection = chartClickedEvent.name;
      } else if (typeof chartClickedEvent === 'string') {
        reportSelection = chartClickedEvent;
      }
    }

    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SECTION_REPORTS, {
      reportSelection: reportSelection
    });
  }
}
