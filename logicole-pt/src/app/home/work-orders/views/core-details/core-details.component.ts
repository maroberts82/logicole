import {Component, OnInit, ViewChild} from '@angular/core';
import {Transition} from '@uirouter/core';
import {takeUntil} from 'rxjs/operators';
import {WorkOrder} from '../../models/work-order.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {WorkOrderApiServiceFactory} from '../../factory/work-order-api-service.factory';
import {PermissionService} from '../../../../services/permission.service';
import {LcTabsComponent} from '../../../../common-components/lc-tabs/lc-tabs.component';
import {RealPropertyWorkOrderHeaderComponent} from '../../real-property/components/real-property-work-order-header/real-property-work-order-header.component';
import {WorkOrderDomain} from '../../models/work-order-domain.enum';
import {WorkOrderServiceFactory} from '../../factory/work-order-service.factory';
import {CoreWorkOrderService} from '../../core-work-orders/services/core-work-order.service';
import {WorkOrderApiService} from '../../core-work-orders/services/work-order-api.service';
import {BaseWorkOrderComponent} from '../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrderService} from '../../core-work-orders/services/work-order.service';

@Component({
  selector: 'lc-core-details',
  templateUrl: './core-details.component.html'
})
export class CoreDetailsComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit {
  public selectedWorkOrderIds: string[] = [];
  public isChildInEdit: boolean = false;
  public isEdit: boolean;
  public isHeaderEditable: boolean;
  public workOrderService: WorkOrderService;
  public workOrderApi: WorkOrderApiService;
  @ViewChild(LcTabsComponent)
  public tabs: LcTabsComponent;
  @ViewChild(RealPropertyWorkOrderHeaderComponent)
  public realPropertyHeader: RealPropertyWorkOrderHeaderComponent;
  public editElement: string;
  public activeTab: string;
  public editAssociatedWorkOrdersElement: string = ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_ASSOCIATED_WORK_ORDERS_EDIT;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private transition: Transition,
              private workOrderApiFactoryService: WorkOrderApiServiceFactory,
              private workOrderFactoryService: WorkOrderServiceFactory,
              public coreWorkOrderService: CoreWorkOrderService,
              private permissionService: PermissionService) {
    super();
  }

  public ngOnInit(): void {
    if (this.transition.params()) {
      let id = this.transition.params().id;
      if (id === 'multi') {
        this.selectedWorkOrderIds = this.coreWorkOrderService.pagedWorkOrderIds;

        if (this.selectedWorkOrderIds && this.selectedWorkOrderIds.length > 0) {
          id = this.coreWorkOrderService.pagedWorkOrderIds[this.coreWorkOrderService.currentPage - 1];
        } else {
          this.navigationService.navigateToState(RouteConstants.WORK_ORDER_CORE_SEARCH);
        }
      }

      this.determineDomain(id);
    }
  }

  private loadServicesForDomain(domain: string): void {
    this.workOrderService = this.workOrderFactoryService.getService(domain);
    this.workOrderApi = this.workOrderApiFactoryService.getApi(domain);
  }

  private determineDomain(id: string): void {
    // TODO - Once the ME Work Order model is remove this should be factored to a single findById call to the core
    this.workOrderApiFactoryService.getApi(WorkOrderDomain.CORE).findById(id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.loadWorkOrder(workOrder);
    }, error => this.processLoadError(error));
  }

  public loadWorkOrder(workOrder: WorkOrder): void {
    this.loadServicesForDomain(workOrder.workOrderDomain);
    this.isHeaderEditable = this.permissionService.checkElements(this.editElement);
    this.updateActiveTab(workOrder);

    this.workOrderApiFactoryService.getApi(workOrder.workOrderDomain).findById(workOrder.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.updatePermissions();
    }, error => this.processLoadError(error));
  }

  private updateActiveTab(workOrder: WorkOrder): void {
    this.activeTab = workOrder.workOrderDomain === WorkOrderDomain.REAL_PROPERTY ? 'details' : 'main';
  }

  private processLoadError(error: any) {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.WORK_ORDER_CORE_SEARCH);
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public onPage(pageNumber: number): void {
    this.isChildInEdit = false;
    this.coreWorkOrderService.currentPage = pageNumber;
    this.determineDomain(this.selectedWorkOrderIds[this.coreWorkOrderService.currentPage - 1]);
  }

  public onGenerateForm() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS_FORM_GENERATION, {id: [this.workOrder.id]});
  }

  private updatePermissions(): void {
    const hasEditDetailsElementPermission: boolean = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_DETAILS_EDIT);
    if (hasEditDetailsElementPermission && this.workOrder && this.workOrder.workOrderDomain === WorkOrderDomain.REAL_PROPERTY) {
      this.workOrderService.checkIfAllowedToEditWorkOrder(this.workOrder.id).pipe(takeUntil(this.destroy$)).subscribe((isEditable) => {
        this.isEditable = isEditable;
      });
    }
  }
}
