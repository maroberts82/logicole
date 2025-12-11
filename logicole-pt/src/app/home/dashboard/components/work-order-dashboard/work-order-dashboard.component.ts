import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {DashboardService} from '../../services/dashboard.service';
import {ElementConstants, RouteConstants, RouteInfo} from '../../../../constants';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {DatePipe} from '@angular/common';
import {WorkOrdersService} from '../../../work-orders/services/work-orders.service';

@Component({
  selector: 'lc-work-order-dashboard',
  templateUrl: './work-order-dashboard.component.html'
})
export class WorkOrderDashboardComponent implements OnInit, OnDestroy {
  public workOrderElement: string = ElementConstants.WORK_ORDERS_DASHBOARD;
  public workOrderRoute: RouteInfo = RouteConstants.WORK_ORDER_SEARCH;
  public flipWorkOrderDiv: boolean = false;
  public isLoadingWorkOrderData: boolean = false;
  public workOrderPieChartAriaLabel: string;
  public workOrderChartData = [];
  public workOrderColorScheme: any = ChartColorSchemeConstants.turnpike;
  public view: number[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private workLoadForNextMonthName: string;
  private readonly WORK_ORDERS_REQUIRING_REWORK_LABEL = 'Work Orders Requiring Rework';
  private readonly WORK_ORDERS_IN_FINAL_ACCEPTANCE_LABEL = 'Work Orders in Final Acceptance';
  private readonly WORK_ORDERS_IN_QUALITY_CONTROL_LABEL = 'Work Orders in Quality Control';
  private readonly WORK_ORDERS_IN_QUALITY_ASSURANCE_LABEL = 'Work Orders in Quality Assurance';
  private readonly ACTIVE_WORK_ORDERS = 'Work Orders Older Than [numberOfDays] Days';
  private readonly WORK_ORDERS_MARKED_FOR_FOLLOWUP_LABEL = 'Work Orders Marked For Followup';
  private readonly WORK_ORDERS_AWAITING_PARTS = 'Work Orders Awaiting Parts';

  public hasCmmsErrorsPermission: boolean;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService,
              private datePipe: DatePipe,
              public workOrdersService: WorkOrdersService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.workOrderElement)) {
      this.getWorkOrderStats();
    }
    this.hasCmmsErrorsPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_CMMS_ERRORS_MANAGE);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onWorkOrderFlipClick() {
    this.flipWorkOrderDiv = !this.flipWorkOrderDiv;
  }

  public getWorkOrderStats() {
    this.isLoadingWorkOrderData = true;

    const workOrderStatsObservable = this.dashboardService.getWorkOrderDashboardStats()
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.workLoadForNextMonthName = 'Scheduled Work Orders for the month of ' + this.datePipe.transform(this.dashboardService.workOrderStats.startOfWorkLoadMonth, 'MMMM');
        const workLoadForNextMonthValue = this.dashboardService.workOrderStats.workLoadForNextMonth;
        const workOrdersRequiringRework = this.dashboardService.workOrderStats.workOrdersRequiringRework;
        const workOrdersInFinalAcceptance = this.dashboardService.workOrderStats.workOrdersInFinalAcceptance;
        const workOrdersInQualityControl = this.dashboardService.workOrderStats.workOrdersInQualityControl;
        const workOrdersInQualityAssurance = this.dashboardService.workOrderStats.workOrdersInQualityAssurance;
        const workOrdersMarkedForFollowup = this.dashboardService.workOrderStats.workOrdersMarkedForFollowup;
        const activeWorkOrders = this.dashboardService.workOrderStats.activeOldWorkOrdersSize;
        const activeWorkOrderDays = this.dashboardService.workOrderStats.activeOldWorkOrdersDays;
        const activeWorkOrderLabel = this.ACTIVE_WORK_ORDERS.replace('[numberOfDays]', '' + activeWorkOrderDays);
        const workOrdersAwaitingParts = this.dashboardService.workOrderStats.workOrdersAwaitingParts;

        this.workOrderChartData = [{
          'name': this.workLoadForNextMonthName,
          'value': workLoadForNextMonthValue
        }, {
          'name': this.WORK_ORDERS_REQUIRING_REWORK_LABEL,
          'value': workOrdersRequiringRework
        }, {
          'name': this.WORK_ORDERS_IN_FINAL_ACCEPTANCE_LABEL,
          'value': workOrdersInFinalAcceptance
        }, {
          'name': this.WORK_ORDERS_IN_QUALITY_CONTROL_LABEL,
          'value': workOrdersInQualityControl
        }, {
          'name': this.WORK_ORDERS_IN_QUALITY_ASSURANCE_LABEL,
          'value': workOrdersInQualityAssurance
        }, {
          'name': this.WORK_ORDERS_MARKED_FOR_FOLLOWUP_LABEL,
          'value': workOrdersMarkedForFollowup
        }, {
          'name': activeWorkOrderLabel,
          'value': activeWorkOrders
        }, {
          'name': this.WORK_ORDERS_AWAITING_PARTS,
          'value': workOrdersAwaitingParts
        }
        ];

        this.workOrderPieChartAriaLabel = 'Work Order bar chart, showing that there are '
          + workLoadForNextMonthValue + ' ' + this.workLoadForNextMonthName
          + workOrdersRequiringRework + ' ' + this.WORK_ORDERS_REQUIRING_REWORK_LABEL
          + workOrdersInFinalAcceptance + ' ' + this.WORK_ORDERS_IN_FINAL_ACCEPTANCE_LABEL
          + workOrdersInQualityControl + ' ' + this.WORK_ORDERS_IN_QUALITY_CONTROL_LABEL
          + workOrdersInQualityAssurance + ' ' + this.WORK_ORDERS_IN_QUALITY_ASSURANCE_LABEL
          + workOrdersMarkedForFollowup + ' ' + this.WORK_ORDERS_MARKED_FOR_FOLLOWUP_LABEL
          + activeWorkOrders + ' ' + activeWorkOrderLabel
          + workOrdersAwaitingParts + ' ' + this.WORK_ORDERS_AWAITING_PARTS
        ;
      });

    workOrderStatsObservable.add(() => this.isLoadingWorkOrderData = false);
  }

  public onRefreshWorkOrder() {
    if (this.permissionService.checkElements(this.workOrderElement)) {
      this.getWorkOrderStats();
    }
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

  public onOpenMonthWorkLoad() {
    this.navigationService.navigateToState(RouteConstants.WORK_LOAD_FOR_NEXT_MONTH);
  }

  public onOpenWorkOrdersRequiringRework() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 3});
  }

  public onOpenWorkOrdersInQualityControl() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 4});
  }

  public onOpenWorkOrdersInQualityAssurance() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 5});
  }

  public onOpenWorkOrdersInFollowupAction() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 6});
  }

  public onOpenActiveOldWorkOrders() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 1, days: this.dashboardService.workOrderStats.activeOldWorkOrdersDays});
  }

  public onOpenWorkOrdersInFinalAcceptance() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 2});
  }

  public onOpenAwaitingPartsWorkOrders() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 7, days: this.dashboardService.workOrderStats.awaitingPartsDays});
  }

  public onOpenCmmsErrors(): void {
    this.navigationService.navigateToState(RouteConstants.CMMS_ERRORS);
  }

  public onChartClicked(event) {
    let name: string = '';

    if (event != null && typeof event === 'object') {
      name = event.name;
    } else if (event != null && typeof event === 'string') {
      name = event;
    }

    if (name === this.workLoadForNextMonthName) {
      this.onOpenMonthWorkLoad();
    }
  }

  public onOpenServiceRequestCancellationRequests(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 9});
  }

  public onOpenServiceRequestSubmittedRequests(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_SEARCH, {preDefinedSearch: 10});
  }
}
