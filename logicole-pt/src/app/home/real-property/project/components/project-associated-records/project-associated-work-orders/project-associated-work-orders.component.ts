import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Project} from '../../../models/project.model';
import {ButtonTypeEnum, LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {Subject} from 'rxjs';
import {ProjectService} from '../../../../services/project.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {finalize, switchMap, takeUntil} from 'rxjs/operators';
import {WorkOrder} from '../../../../../work-orders/models/work-order.model';
import {WorkOrderRef} from '../../../../../work-orders/models/work-order-ref.model';
import {ProjectWorkOrder} from '../../../models/project-work-order.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-project-associated-work-orders',
  templateUrl: './project-associated-work-orders.component.html'
})

export class ProjectAssociatedWorkOrdersComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public newWorkOrder: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;

  public canViewSelectedWorkOrders: boolean = false;
  public canEditAssociatedWorkOrders: boolean = false;
  public associatedWorkOrdersCollapsed: boolean = false;
  public loadingWorkOrders: boolean = false;
  public isAllSelected: boolean = false;
  public allAvailableWorkOrders: ProjectWorkOrder[] = [];
  public currentAvailableWorkOrders: ProjectWorkOrder[] = [];
  public selectedWorkOrders: ProjectWorkOrder[] = [];
  public associatedWorkOrders: ProjectWorkOrder[] = [];
  public editingAssociatedWorkOrders: boolean = false;

  @ViewChild('confirmSaveAssocWOBox', {static: true}) public confirmSaveAssocWOBox: LcMessageBox2Component;
  public confirmSaveAssocWOBoxConfiguration: MessageBoxConfiguration = {
    showYesNoButtons: true,
    modalSize: 'large',
    allowBackdropClickToClose: false
  };

  @ViewChild('availableWorkOrdersTableWrapper')
  public availableWorkOrdersTableWrapperComponent: LcDataWrapperComponent;
  public availableWorkOrdersTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableWorkOrdersTableWrapper',
    title: 'Available Work Orders',
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: true, filterable: true, exportable: true},
      {name: 'requestDate', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'priorityGroupRef.name', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'requesterName', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'classificationTypeRef.name', label: 'Classification', sortable: true, filterable: true, exportable: true},
      {name: 'isActive', label: 'Active', sortable: true, filterable: true, exportable: true},
      {name: 'workflowState.currentStep.name', label: 'Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public availableWorkOrdersPagingSelections: number[] = [10, 25, 50, 75, 100];

  private projectUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              private navigationService: StateNavigationService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.projectUpdated$.next(true);
    }
  }

  public ngOnInit(): void {
    if (this.utilService.isNullOrEmpty(this.project.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
    }
    this.canViewSelectedWorkOrders = this.permissionService.checkElements(ElementConstants.WORK_ORDERS);
    this.canEditAssociatedWorkOrders = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ASSOCIATED_WORK_ORDERS_UPDATE);
    this.populateAssociatedWorkOrderList();
    this.projectUpdated$.next(true);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingAssociatedWorkOrders = value;
    this.projectService.editingChanged$.next(value);
  }

  public populateAssociatedWorkOrderList(): void {
    this.projectUpdated$
      .pipe(
        switchMap(() => {
          this.associatedWorkOrders = [];
          if (this.project.workOrderRefList) {
            return this.projectService.getAssociatedWorkOrdersByIds(this.project.workOrderRefList);
          }
        }),
        takeUntil(this.destroy$)
      )
      .subscribe((workOrder: ProjectWorkOrder[]) => {
        this.associatedWorkOrders = workOrder;
      });
  }

  public cancelEditWorkOrders(): void {
    this.setEditing(false);
  }

  public editWorkOrders(): void {
    this.setEditing(true);
    this.selectedWorkOrders = [];
    this.loadWorkOrders();
  }

  public loadWorkOrders(): void {
    this.loadingWorkOrders = true;
    this.allAvailableWorkOrders = [];
    this.projectService.getAvailableWorkOrders(this.project)
      .pipe(takeUntil(this.destroy$))
      .subscribe(workOrder => {
          if (this.associatedWorkOrders.length > 0) {
            workOrder = workOrder.filter(availableWO => !this.associatedWorkOrders.some(associatedWO => availableWO.id === associatedWO.id));
          }
          this.allAvailableWorkOrders = this.utilService.sortByName(workOrder, 'id');
          this.availableWorkOrdersTableWrapperComponent.populateDataList(this.allAvailableWorkOrders);
          this.loadingWorkOrders = false;
          this.isAllSelected = false;
        },
        (error) => {
          console.log(error);
          this.loadingWorkOrders = false;
        });
  }

  public saveSelectedWorkOrders(): void {
    this.confirmSaveAssocWOBox.showDialog();
  }

  public trackById(index, workOrder: WorkOrder): string {
    return workOrder.id;
  }

  public availableWorkOrdersAllDataUpdated(data: any): void {
    this.allAvailableWorkOrders = data.length ? data : [];
  }

  public availableWorkOrdersDataUpdated(data: any): void {
    this.currentAvailableWorkOrders = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, workOrder: ProjectWorkOrder): void {
    if (selected) {
      this.selectedWorkOrders.push(workOrder);
    } else {
      // Uncheck the room in the table when dismissed from the top
      const selection = this.allAvailableWorkOrders.filter(selection => selection.id === workOrder.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedWorkOrders.findIndex(x => x.id === workOrder.id);
      if (index !== -1) {
        this.selectedWorkOrders.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedWorkOrders = [];
    }
    for (let i = 0; i < this.allAvailableWorkOrders.length; i++) {
      this.allAvailableWorkOrders[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.selectedWorkOrders.findIndex(x => x.id === this.allAvailableWorkOrders[i].id);
        if (index === -1) {
          this.selectedWorkOrders.push(this.allAvailableWorkOrders[i]);
        }
      }
    }
  }

  public selectWorkOrder(selectedWorkOrder: WorkOrder): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: selectedWorkOrder.id}, true);
  }

  public onConfirmSaveSelectedWorkOrdersBox(action: ButtonTypeEnum) {
    switch (action) {
      case ButtonTypeEnum.Yes:
        const workOrderRefs: WorkOrderRef[] = [];
        if (this.selectedWorkOrders.length > 0) {
          for (let i = 0; i < this.selectedWorkOrders.length; i++) {
            const ref: WorkOrderRef = new WorkOrderRef();
            ref.id = this.selectedWorkOrders[i].id;
            workOrderRefs.push(ref);
          }
        }
        this.projectService.saveAssociatedWorkOrders(workOrderRefs, this.project.id)
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => this.confirmSaveAssocWOBox.hideDialog())
          )
          .subscribe(_ => {
            this.setEditing(false);
            this.associatedWorkOrders = this.utilService.deepCopy(this.selectedWorkOrders);
          });
        break;
      case ButtonTypeEnum.No:
      default:
        this.confirmSaveAssocWOBox.hideDialog();
        break;
    }
  }
}
