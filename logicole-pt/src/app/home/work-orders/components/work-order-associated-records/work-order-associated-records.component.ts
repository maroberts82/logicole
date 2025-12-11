import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {WorkOrder} from '../../models/work-order.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {WorkOrdersService} from '../../services/work-orders.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {ProjectRef} from '../../../real-property/project/models/project-ref.model';
import {Requirement} from '../../../real-property/requirements/models/requirement.model';
import {LcDataWrapperHelperService} from '../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';

@Component({
  selector: 'lc-work-order-associated-records',
  templateUrl: './work-order-associated-records.component.html'
})
export class WorkOrderAssociatedRecordsComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public projectCollapsed: boolean;
  public requirementCollapsed: boolean;

  private EDIT_WORK_ORDERS_ACTION_ID = 'editWorkOrders';
  private CANCEL_EDIT_WORK_ORDERS_ACTION_ID = 'cancelEditWorkOrders';
  private SAVE_WORK_ORDERS_ACTION_ID = 'saveWorkOrders';

  private editWorkOrdersHeaderButton: LcHeaderButton = {
    actionId: this.EDIT_WORK_ORDERS_ACTION_ID,
    text: 'Edit',
    icon: 'fas fa-pencil-alt',
    isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Edit Work Order Selections',
      placement: 'right',
      ariaLabel: 'Edit Work Order Selections'
    }
  };
  private cancelEditHeaderButton: LcHeaderButton = {
    actionId: this.CANCEL_EDIT_WORK_ORDERS_ACTION_ID,
    text: 'Cancel',
    icon: 'fas fa-times',
    tooltipSettings: {
      text: 'Cancel Work Order Edit',
      placement: 'right',
      ariaLabel: 'Cancel Work Order Edit'
    }
  };
  private saveWorkOrdersHeaderButton: LcHeaderButton = {
    actionId: this.SAVE_WORK_ORDERS_ACTION_ID,
    text: 'Save',
    icon: 'fas fa-save',
    tooltipSettings: {
      text: 'Save Work Order Selections',
      placement: 'right',
      ariaLabel: 'Save Work Order Selections'
    }
  };

  @ViewChild('associatedWorkOrdersDataWrapper', {static: true})
  public associatedWorkOrdersDataWrapper: LcDataWrapperComponent;
  public associatedWorkOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'associatedWorkOrdersDataWrapper',
    title: 'Associated Work Orders',
    isInnerObject: true,
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: true, filterable: true, exportable: true},
      {name: 'requestDateDisplay', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'estimatedDateDisplay', label: 'Est. Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'priorityGroupRef.name', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'requesterName', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'classificationTypeRef.name', label: 'Classification', sortable: true, filterable: true, exportable: true},
      {name: 'workflowState.currentStep.name', label: 'Status', sortable: true, filterable: true, exportable: true},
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
  public isAllSelected: boolean;

  public displayWorkOrders: WorkOrder[] = [];
  private originalAssociateWorkOrders: WorkOrder[];
  public workOrdersBeingEdited = false;
  public allAvailableWorkOrders: WorkOrder[] = [];
  public areAllWorkOrdersSelected: boolean;
  public hasEditPermission: boolean;
  public hasViewSelectedProjectPermission: boolean;
  public hasViewSelectedRequirementPermission: boolean;

  public associatedRequirement: Requirement;
  public details: any = RouteConstants.WORK_ORDER_DETAILS.name;

  public isDataLoaded: boolean = false;

  constructor(private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              public workOrdersService: WorkOrdersService) {
  }

  public ngOnInit(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes) {
      if (changes.workOrder && this.isDataLoaded) {
        this.loadData();
      }
      if (changes.isEditDisabled) {
        this.editWorkOrdersHeaderButton.isDisabled = changes.isEditDisabled.currentValue;
      }
    }

    if (changes && changes.isEditDisabled) {
      if (changes.isEditDisabled.currentValue) {
        this.lcDataWrapperHelperService.removeHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.editWorkOrdersHeaderButton);
      } else if (this.hasEditPermission) {
        this.lcDataWrapperHelperService.addHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.editWorkOrdersHeaderButton);
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.resetComponent();
    this.loadAssociatedWorkOrders();
    this.updatePermissions();
    this.loadAssociatedRequirement();
  }

  private loadAssociatedWorkOrders(): void {
    this.workOrdersService.getAssociateWorkOrders(this.workOrder.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(associateWorkOrders => {
      this.originalAssociateWorkOrders = associateWorkOrders;
      this.associatedWorkOrdersDataWrapper.populateDataList(associateWorkOrders);
    });
  }

  private loadAssociatedRequirement(): void {
    this.associatedRequirement = null;
    this.workOrdersService.getRequirementFromWorkOrderId(this.workOrder.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(requirement => {
      this.associatedRequirement = requirement;
    });
  }

  public onSelectAllSwitchClick(): void {
    this.displayWorkOrders.forEach(workOrder => {
      workOrder['selected'] = this.areAllWorkOrdersSelected;
      this.onWorkOrderSelectedChange(workOrder.workOrderNumber, this.areAllWorkOrdersSelected);
    });
  }

  public onWorkOrderSelectedChange(workOrderNumber: string, selected: boolean): void {
    if (selected) {
      const workOrder = this.allAvailableWorkOrders.find(workOrder => workOrder.workOrderNumber === workOrderNumber);
      this.workOrdersService.addAssociateWorkOrderToEditWorkOrder(workOrder);
    } else {
      this.workOrdersService.removeAssociateWorkOrderFromEditWorkOrder(workOrderNumber);
    }
  }

  public onAssociateWorkOrderHeaderButtonClick(actionId: string): void {
    if (actionId === this.EDIT_WORK_ORDERS_ACTION_ID) {
      this.editWorkOrders();
    } else if (actionId === this.SAVE_WORK_ORDERS_ACTION_ID) {
      this.saveWorkOrders();
    } else if (actionId === this.CANCEL_EDIT_WORK_ORDERS_ACTION_ID) {
      this.cancelEditWorkOrders();
    }
  }

  public trackById(index: number, workOrder: WorkOrder): string {
    return workOrder.id;
  }

  public onWorkOrderClicked($event, workOrder: WorkOrder): void {
    $event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: workOrder.id, ids: null});
  }

  private resetWorkOrdersButtons(): void {
    this.lcDataWrapperHelperService.removeHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.saveWorkOrdersHeaderButton);
    this.lcDataWrapperHelperService.removeHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.cancelEditHeaderButton);
  }

  private editWorkOrders(): void {
    this.lcDataWrapperHelperService.removeHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.editWorkOrdersHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.saveWorkOrdersHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.cancelEditHeaderButton);

    this.workOrdersService.editWorkOrder = this.utilService.deepCopy(this.workOrder);
    this.workOrdersBeingEdited = true;
    this.editTriggered.emit(true);

    this.loadAssociateAndNonAssociateWorkOrders();
  }

  private saveWorkOrders(): void {
    this.workOrdersService.updateAssociateWorkOrder().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.workOrdersBeingEdited = false)
    ).subscribe(workOrder => {
      this.workOrder.associateWorkOrders = workOrder.associateWorkOrders;
      this.resetWorkOrdersButtons();
      this.displayWorkOrders = [];
      this.loadAssociatedWorkOrders();
      this.notificationService.successMsg('Work order space information saved successfully');
      this.editTriggered.emit(false);
    });
  }

  private cancelEditWorkOrders(): void {
    this.resetWorkOrdersButtons();
    this.associatedWorkOrdersDataWrapper.populateDataList(this.originalAssociateWorkOrders);
    this.workOrdersBeingEdited = false;
    this.editTriggered.emit(false);
  }

  private loadAssociateAndNonAssociateWorkOrders(): void {
    this.isLoading = true;

    this.workOrdersService.getAssociateAndNonAssociateWorkOrders(this.workOrder.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(allWorkOrders => {
        this.allAvailableWorkOrders = allWorkOrders.map(workOrder => {
          workOrder['selected'] = this.workOrdersService.isWorkOrderInList(workOrder, this.originalAssociateWorkOrders);
          return workOrder;
        });
        this.associatedWorkOrdersDataWrapper.populateDataList(this.allAvailableWorkOrders);
      });
  }

  public onOpenProject(project: ProjectRef): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {id: project.id});
  }

  public onOpenRequirement(requirement: Requirement): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS, {id: requirement.id});
  }

  private updatePermissions(): void {
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ASSOCIATED_WORK_ORDERS_EDIT)
      && this.workOrdersService.isAllowedToEditWorkOrder;
    this.hasViewSelectedProjectPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_VIEW);
    this.hasViewSelectedRequirementPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW);

    this.associatedWorkOrdersDataWrapperSettings.headerButtons = [];

    if (this.hasEditPermission && !this.isEditDisabled) {
      this.lcDataWrapperHelperService.addHeaderButton(this.associatedWorkOrdersDataWrapperSettings, this.editWorkOrdersHeaderButton);
    }
  }

  private resetComponent(): void {
    this.isAllSelected = false;
    this.workOrdersBeingEdited = false;
  }
}
