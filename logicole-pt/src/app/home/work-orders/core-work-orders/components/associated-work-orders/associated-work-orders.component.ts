import {Component, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {WorkOrder} from '../../../models/work-order.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {LcDataWrapperHelperService} from '../../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {UtilService} from '../../../../../services/util.service';
import {PermissionService} from '../../../../../services/permission.service';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {AssociateWorkOrder} from '../../../models/associate-work-order';
import {CoreWorkOrderApiService} from '../../services/core-work-order-api.service';
import {BaseWorkOrderComponent} from '../base-work-order/base-work-order.component';

@Component({
  selector: 'lc-associated-work-orders',
  templateUrl: './associated-work-orders.component.html'
})
export class AssociatedWorkOrdersComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit, OnChanges {
  @Input()
  public editPermissionElement: string;
  public isDataLoaded: boolean = false;

  private editWorkOrdersHeaderButton: LcHeaderButton = {
    actionId: 'editWorkOrders',
    text: 'Edit',
    icon: 'fas fa-pencil-alt',
    isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Edit Work Order Selections',
      placement: 'right',
      ariaLabel: 'Edit Work Order Selections'
    },
    callback: () => this.editWorkOrders()
  };
  private cancelEditHeaderButton: LcHeaderButton = {
    actionId: 'cancelEditWorkOrders',
    text: 'Cancel',
    icon: 'fas fa-times',
    tooltipSettings: {
      text: 'Cancel Work Order Edit',
      placement: 'right',
      ariaLabel: 'Cancel Work Order Edit'
    },
    callback: () => this.cancelEditWorkOrders()
  };
  private saveWorkOrdersHeaderButton: LcHeaderButton = {
    actionId: 'saveWorkOrders',
    text: 'Save',
    icon: 'fas fa-save',
    tooltipSettings: {
      text: 'Save Work Order Selections',
      placement: 'right',
      ariaLabel: 'Save Work Order Selections'
    },
    callback: () => this.saveWorkOrders()
  };

  @ViewChild('associatedWorkOrdersDataWrapper', {static: true})
  public associatedWorkOrdersDataWrapper: LcDataWrapperComponent;
  public associatedWorkOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'associatedWorkOrdersDataWrapper',
    title: 'Associated Work Orders',
    isInnerObject: true,
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: true, filterable: true, exportable: true, clickCallback: (workOrder: WorkOrder) => this.onWorkOrderClicked(workOrder)},
      {name: 'requestDateDisplay', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'estimatedStartDateDisplay', label: 'Est. Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'priority', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'requesterName', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'classificationType', label: 'Classification', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'lastAction', label: 'Last Action', sortable: true, filterable: true, exportable: true}
    ],
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      fileName: 'associated-work-orders',
      exportAsExcelCsv: true
    }
  };

  public isLoading: boolean;
  public displayWorkOrders: WorkOrder[] = [];
  private originalAssociateWorkOrders: WorkOrder[];
  public isWorkOrdersBeingEdited = false;
  public allAvailableWorkOrders: WorkOrder[];
  public hasEditPermission: boolean;
  private originalWorkOrder: WorkOrder;

  constructor(private coreWorkOrderApiService: CoreWorkOrderApiService,
              private dmlesDatePipe: DmlesDatePipe,
              private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.hasEditPermission = this.permissionService.checkElements(this.editPermissionElement);
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes) {
      if (changes.workOrder && this.isDataLoaded) {
        this.loadData();
      }
      if (changes.isEditDisabled && !this.isWorkOrdersBeingEdited) {
        this.resetComponent();
      }
    }
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.resetComponent();
    this.loadAssociatedWorkOrders();
  }

  private loadAssociatedWorkOrders(): void {
    this.isLoading = true;
    this.coreWorkOrderApiService.getAssociateWorkOrders(this.workOrder.id).pipe(
      map(workOrders => workOrders.map(workOrder => this.mapToSimpleWorkOrderFields(workOrder))),
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe(associateWorkOrders => {
      this.originalAssociateWorkOrders = associateWorkOrders;
      this.associatedWorkOrdersDataWrapper.populateDataList(associateWorkOrders);
    });
  }

  public trackById(index: number, workOrder: WorkOrder): string {
    return workOrder.id;
  }

  public onWorkOrderClicked(workOrder: WorkOrder): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_CORE_DETAILS, {
      id: workOrder.id,
      ids: null
    });
  }

  private editWorkOrders(): void {
    this.loadAssociateAndNonAssociateWorkOrders();
  }

  private saveWorkOrders(): void {
    this.populateSelectedAssociatedWorkOrders();
    this.coreWorkOrderApiService.updateAssociateWorkOrder(this.workOrder).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isWorkOrdersBeingEdited = false)
    ).subscribe(() => {
      this.edit.emit(false);
      this.resetComponent();
      this.loadAssociatedWorkOrders();
      this.notificationService.successMsg('Associated Work Orders saved successfully');
    });
  }

  private cancelEditWorkOrders(): void {
    this.edit.emit(false);
    this.resetComponent();
    this.workOrder.associateWorkOrders = this.originalWorkOrder.associateWorkOrders;
    this.associatedWorkOrdersDataWrapper.populateDataList(this.originalAssociateWorkOrders);
  }

  private loadAssociateAndNonAssociateWorkOrders(): void {
    this.isLoading = true;
    this.coreWorkOrderApiService.getAssociateAndNonAssociateWorkOrders(this.workOrder.id).pipe(
      map(workOrders => workOrders.map(workOrder => this.mapToSimpleWorkOrderFields(workOrder))),
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe(allWorkOrders => {
      this.originalWorkOrder = this.utilService.deepCopy(this.workOrder);
      this.allAvailableWorkOrders = allWorkOrders;
      this.allAvailableWorkOrders.forEach(workOrder => workOrder['selected'] = this.isWorkOrderInList(workOrder, this.originalAssociateWorkOrders));
      this.associatedWorkOrdersDataWrapper.populateDataList(this.allAvailableWorkOrders);
      this.isWorkOrdersBeingEdited = true;
      this.edit.emit(true);
      this.lcDataWrapperHelperService.removeHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.editWorkOrdersHeaderButton);
      this.lcDataWrapperHelperService.addHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.saveWorkOrdersHeaderButton);
      this.lcDataWrapperHelperService.addHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.cancelEditHeaderButton);
    });
  }

  private resetComponent(): void {
    this.isWorkOrdersBeingEdited = false;
    this.associatedWorkOrdersDataWrapperSettings.headerButtons = [];
    if (this.hasEditPermission && !this.isEditDisabled) {
      this.lcDataWrapperHelperService.addHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.editWorkOrdersHeaderButton);
    }
  }

  private mapToSimpleWorkOrderFields(workOrder: WorkOrder) {
    return {
      ...workOrder,
      requestDateDisplay: this.dmlesDatePipe.transform(workOrder.requestDate),
      estimatedStartDateDisplay: this.dmlesDatePipe.transform(workOrder.estimatedStartDate),
      priority: workOrder.priorityGroupRef ? workOrder.priorityGroupRef.name : null,
      siteName: workOrder.siteRef ? workOrder.siteRef.name : null,
      facilityName: workOrder.facilityRef ? workOrder.facilityRef.name : null,
      facilityNumber: workOrder.facilityRef ? workOrder.facilityRef.facilityNumber : null,
      classificationType: workOrder.classificationTypeRef ? workOrder.classificationTypeRef.name : null,
      status: workOrder.workflowState && workOrder.workflowState.currentStep ? workOrder.workflowState.currentStep.name : 'Closed',
      lastAction: workOrder.workflowState && workOrder.workflowState.currentStep ? workOrder.workflowState.currentStep.previousActionName : null
    } as unknown as WorkOrder;
  }

  private populateSelectedAssociatedWorkOrders(): void {
    this.workOrder.associateWorkOrders = this.allAvailableWorkOrders.filter(workOrder => workOrder['selected']).map(workOrder => new AssociateWorkOrder(workOrder));
  }

  private isWorkOrderInList(workOrderToFind: WorkOrder, originalAssociateWorkOrders: WorkOrder[] | AssociateWorkOrder[]): boolean {
    return (originalAssociateWorkOrders || []).findIndex(associateWorkOrder => associateWorkOrder.workOrderNumber === workOrderToFind.workOrderNumber) > -1;
  }
}
