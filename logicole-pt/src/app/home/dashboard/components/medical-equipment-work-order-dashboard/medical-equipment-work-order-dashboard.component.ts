import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {DashboardService} from '../../services/dashboard.service';
import {ElementConstants, RouteConstants, RouteInfo} from '../../../../constants';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-medical-equipment-work-order-dashboard',
  templateUrl: './medical-equipment-work-order-dashboard.component.html'
})
export class MedicalEquipmentWorkOrderDashboardComponent implements OnInit, OnDestroy {
  public medicalEquipmentWorkOrderElement: string = ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_DASHBOARD;
  public medicalEquipmentWorkOrderRoute: RouteInfo = RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_SEARCH;
  public flipMedicalEquipmentWorkOrderDiv: boolean = false;
  public isLoadingMedicalEquipmentWorkOrderData: boolean = false;
  public medicalEquipmentWorkOrderPieChartAriaLabel: string;
  public medicalEquipmentWorkOrderChartData = [];
  public medicalEquipmentWorkOrderColorScheme: any = ChartColorSchemeConstants.turnpike;
  private acceptanceWorkOrders: string;
  public view: number[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private readonly ACCEPTANCE_WORK_ORDERS = 'Acceptance Work Orders';

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.medicalEquipmentWorkOrderElement)) {
      this.getWorkOrderStats();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onMedicalEquipmentWorkOrderFlipClick() {
    this.flipMedicalEquipmentWorkOrderDiv = !this.flipMedicalEquipmentWorkOrderDiv;
  }

  public getWorkOrderStats() {
    this.isLoadingMedicalEquipmentWorkOrderData = true;

    const medicalEquipmentWorkOrderStatsObservable = this.dashboardService.getMedicalEquipmentWorkOrderDashboardStats()
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {

        const acceptanceWorkOrders = this.dashboardService.medicalEquipmentWorkOrderStats.acceptanceWorkOrderSize;

        this.medicalEquipmentWorkOrderChartData = [{
          'name': this.ACCEPTANCE_WORK_ORDERS,
          'value': acceptanceWorkOrders
        }];

        this.medicalEquipmentWorkOrderPieChartAriaLabel = 'Medical Equipment Work Order bar chart, showing that there are '
          + acceptanceWorkOrders + ' ' + this.ACCEPTANCE_WORK_ORDERS;
      });

    medicalEquipmentWorkOrderStatsObservable.add(() => this.isLoadingMedicalEquipmentWorkOrderData = false);
  }

  public onRefreshMedicalEquipmentWorkOrder() {
    if (this.permissionService.checkElements(this.medicalEquipmentWorkOrderElement)) {
      this.getWorkOrderStats();
    }
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }


  public onChartClicked(event) {
    let name: string = '';

    if (event != null && typeof event === 'object') {
      name = event.name;
    } else if (event != null && typeof event === 'string') {
      name = event;
    }

    if (name === this.acceptanceWorkOrders) {
      this.onOpenAcceptanceWorkOrders();
    }
  }

  public onOpenAcceptanceWorkOrders() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_SEARCH, {preDefinedSearch: 1});
  }
}
