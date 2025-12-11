import {Component, OnDestroy, OnInit} from '@angular/core';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-classification-request-dashboard',
  templateUrl: './classification-request-dashboard.component.html'
})
export class ClassificationRequestDashboardComponent implements OnInit, OnDestroy {

  public view: number[] = [420, 190];

  public nomenclatureColorScheme: any = ChartColorSchemeConstants.metro;
  public manufacturerColorScheme: any = ChartColorSchemeConstants.metro;

  public equipmentClassificationRequestElement: string = ElementConstants.EQUIPMENT_CLASSIFICATION_REQUEST;
  public equipmentClassificationRequestRoute: RouteInfo = RouteConstants.EQUIPMENT_CLASSIFICATION_REQUEST;
  public flipClassificationRequestDiv: boolean = false;
  public isLoadingClassificationRequestData: boolean = false;

  public nomenclatureBarChartData: any[] = [];
  public nomenclatureBarChartAriaLabel: string;

  public manufacturerBarChartData: any[] = [];
  public manufacturerBarChartAriaLabel: string;

  private unsubscribe$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) { }

  public ngOnInit() {
    /*
    if (this.permissionService.checkElements(this.equipmentClassificationRequestElement)) {
      this.getClassificationRequestStats();
    }
    */
  }

  public ngOnDestroy() {
    this.unsubscribe$.next(true);
    this.unsubscribe$.complete();
  }

  private getClassificationRequestStats() {
    /*this.isLoadingClassificationRequestData = true;
    this.dashboardService.getClassificationRequestDashboardStats()
      .pipe(takeUntil(this.unsubscribe$))
      .subscribe( () => {
        const beingBuiltNomenclatureRequests = this.dashboardService.classificationRequestStats.beingBuiltNomenclatureRequests;
        const submittedForReviewNomenclatureRequests = this.dashboardService.classificationRequestStats.submittedForReviewNomenclatureRequests;
        const submittedForVotingNomenclatureRequests = this.dashboardService.classificationRequestStats.submittedForVotingNomenclatureRequests;
        const acceptedNomenclatureReuests = this.dashboardService.classificationRequestStats.acceptedNomenclatureRequests;
        const declinedNomenclatureRequests = this.dashboardService.classificationRequestStats.declinedNomenclatureRequests;

        const beingBuiltManufacturerRequests = this.dashboardService.classificationRequestStats.beingBuiltManufacturerRequests;
        const submittedForReviewManufacturerRequests = this.dashboardService.classificationRequestStats.submittedForReviewManufacturerRequests;
        const submittedForVotingManufacturerRequests = this.dashboardService.classificationRequestStats.submittedForVotingManufacturerRequests;
        const acceptedManufacturerRequests = this.dashboardService.classificationRequestStats.acceptedManufacturerRequests;
        const declinedManufacturerRequests = this.dashboardService.classificationRequestStats.declinedManufacturerRequests;

        this.nomenclatureBarChartData = [
          {
            'name': 'Being Built',
            'value': beingBuiltNomenclatureRequests
          },
          {
            'name': 'Review',
            'value': submittedForReviewNomenclatureRequests
          },
          {
            'name': 'Voting',
            'value': submittedForVotingNomenclatureRequests
          },
          {
            'name': 'Accepted',
            'value': acceptedNomenclatureReuests
          },
          {
            'name': 'Declined',
            'value': declinedNomenclatureRequests
          }
        ];

        this.nomenclatureBarChartAriaLabel = 'Nomenclature bar chart, showing '
          + this.pluralizeRequestLabel(beingBuiltNomenclatureRequests) + ' that ' + this.pluralizeVerbForLabel(beingBuiltNomenclatureRequests) + 'Being Built and '
          + this.pluralizeRequestLabel(submittedForReviewNomenclatureRequests) +  ' that ' + this.pluralizeVerbForLabel(submittedForReviewNomenclatureRequests) + 'Submitted for Review and '
          + this.pluralizeRequestLabel(submittedForVotingNomenclatureRequests) +  ' that ' + this.pluralizeVerbForLabel(submittedForVotingNomenclatureRequests) + 'Submitted for Voting and '
          + this.pluralizeRequestLabel(acceptedNomenclatureReuests) +  ' that ' + this.pluralizeVerbForLabel(acceptedNomenclatureReuests) + 'Accepted and '
          + this.pluralizeRequestLabel(declinedNomenclatureRequests) +  ' that ' + this.pluralizeVerbForLabel(declinedNomenclatureRequests) + 'Declined.';

        this.manufacturerBarChartData = [
          {
            'name': 'Being Built',
            'value': beingBuiltManufacturerRequests
          },
          {
            'name': 'Review',
            'value': submittedForReviewManufacturerRequests
          },
          {
            'name': 'Voting',
            'value': submittedForVotingManufacturerRequests
          },
          {
            'name': 'Accepted',
            'value': acceptedManufacturerRequests
          },
          {
            'name': 'Declined',
            'value': declinedManufacturerRequests
          }
        ];

        this.manufacturerBarChartAriaLabel = 'Nomenclature bar chart, showing '
          + this.pluralizeRequestLabel(beingBuiltManufacturerRequests) + ' that ' + this.pluralizeVerbForLabel(beingBuiltManufacturerRequests) + 'Being Built and '
          + this.pluralizeRequestLabel(submittedForReviewManufacturerRequests) +  ' that ' + this.pluralizeVerbForLabel(submittedForReviewManufacturerRequests) + 'Submitted for Review and '
          + this.pluralizeRequestLabel(submittedForVotingManufacturerRequests) +  ' that ' + this.pluralizeVerbForLabel(submittedForVotingManufacturerRequests) + 'Submitted for Voting and '
          + this.pluralizeRequestLabel(acceptedManufacturerRequests) +  ' that ' + this.pluralizeVerbForLabel(acceptedManufacturerRequests) + 'Accepted and '
          + this.pluralizeRequestLabel(declinedManufacturerRequests) +  ' that ' + this.pluralizeVerbForLabel(declinedManufacturerRequests) + 'Declined.';



        this.logger.debug('Equipment Classification Requests dashboard stats returned.');
        this.isLoadingClassificationRequestData = false;
    });*/
  }

  public onClassificationRequestFlipClick() {
    this.flipClassificationRequestDiv = !this.flipClassificationRequestDiv;
  }

  public onRefreshClassificationRequests() {
    this.getClassificationRequestStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

  private pluralizeRequestLabel(count: number) {
    if (count === 1) {
      return count + ' Request';
    } else {
      return count + ' Requests';
    }
  }

  private pluralizeVerbForLabel(count: number) {
    if (count === 1) {
      return 'is ';
    } else {
      return 'are ';
    }
  }

}
