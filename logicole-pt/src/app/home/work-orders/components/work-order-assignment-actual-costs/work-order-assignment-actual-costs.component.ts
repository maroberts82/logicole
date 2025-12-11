import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {ActualCost} from '../../models/actual-cost.model';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {Subject} from 'rxjs';
import {Assignment} from '../../models/assignment.model';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';
import {CostType} from '../../constants/cost-type.enum';
import {RealPropertyFunding} from '../../../real-property/models/real-property-funding.model';

@Component({
  selector: 'lc-work-order-assignment-actual-costs',
  templateUrl: './work-order-assignment-actual-costs.component.html'
})
export class WorkOrderAssignmentActualCostsComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private readonly NEW_ACTUAL_COST_ACTION_ID: string = 'newActualCost';

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public assignment: Assignment;
  @Output()
  public costsUpdated: EventEmitter<void> = new EventEmitter<void>();
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  public isAllowedToAddCostsElement: boolean;
  public isAllowedToEditCostsElement: boolean;
  public isAllowedToRemoveCostsElement: boolean;
  public isAllowedToProrateCostsElement: boolean;

  public selectedAssetOption: string;
  // public selectedIndex: number;
  public selectedCost: ActualCost;
  public displayedActualCosts: ActualCost[];

  @ViewChild('assignmentCostDataWrapper', {static: true})
  public assignmentCostDataWrapper: LcDataWrapperComponent;
  public assignmentCostDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assignmentCostDataWrapper',
    title: 'Assignment - Actual Costs',
    isInnerObject: true,
    isCollapsible: true,
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 5
    },
    dataFields: [
      {name: 'costType', label: 'Cost Type', sortable: true, filterable: true, exportable: false},
      {name: 'assetDisplay', label: 'Equipment', sortable: true, filterable: true, exportable: false},
      {
        name: 'servicePerformedDateDisplay',
        label: 'Service Performed Date',
        sortable: true,
        filterable: true,
        exportable: false
      },
      {name: 'laborHours', label: 'Labor Hours', sortable: true, filterable: true, exportable: false},
      {name: 'laborCostDisplay', label: 'Labor Costs', sortable: true, filterable: true, exportable: false},
      {name: 'partsCostDisplay', label: 'Parts Costs', sortable: true, filterable: true, exportable: false},
      {name: 'materialCostDisplay', label: 'Material Costs', sortable: true, filterable: true, exportable: false},
      {name: 'totalCostDisplay', label: 'Total Costs', sortable: true, filterable: true, exportable: false}
    ]
  };

  public newButton: LcHeaderButton = {
    text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled, actionId: this.NEW_ACTUAL_COST_ACTION_ID
  };

  public costToProrate: ActualCost;

  constructor(private currencyPipe: CurrencyPipe,
              private datePipe: DmlesDatePipe,
              private notificationService: NotificationService,
              public workOrderService: WorkOrdersService,
              public workOrderApiService: WorkOrdersApiService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.assignment) {
      this.updateDataWrapper();
    }

    this.updatePermissions();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes) {
      if (changes.workOrder || (changes.assignment && !changes.assignment.isFirstChange())) {
        this.updateDataWrapper();

        if (this.selectedCost?.actualCostId) {
          this.selectedCost = this.assignment.actualCosts.find(cost => cost.actualCostId === this.selectedCost.actualCostId);
        } else {
          this.selectedCost = null;
        }

      }
      if (changes.isEditDisabled) {
        this.newButton.isDisabled = changes.isEditDisabled.currentValue;
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadButtons() {
    this.assignmentCostDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToAddCostsElement) {
      this.newButton.isDisabled = this.isEditDisabled;
      this.assignmentCostDataWrapperSettings.headerButtons.push(this.newButton);
    }
  }

  private updateDataWrapper(): void {
    this.assignment.actualCosts = this.mapDisplayFieldsForDataWrapper(this.assignment.actualCosts);
    this.assignmentCostDataWrapper.populateDataList(this.assignment.actualCosts);
  }

  private mapDisplayFieldsForDataWrapper(actualCosts: ActualCost[]) {
    return actualCosts.map(actualCost => {
      return {
        ...actualCost,
        assetDisplay: actualCost.assetRef ? actualCost.assetRef.identifier : '',
        servicePerformedDateDisplay: this.datePipe.transform(actualCost.servicePerformedDate),
        laborCostDisplay: this.currencyPipe.transform(actualCost.costSummary.labor),
        partsCostDisplay: this.currencyPipe.transform(actualCost.costSummary.parts),
        materialCostDisplay: this.currencyPipe.transform(actualCost.costSummary.material),
        totalCostDisplay: this.currencyPipe.transform(actualCost.costSummary.total)
      };
    });
  }

  public actualCostButtonClicked(actionId: string): void {
    if (actionId === this.NEW_ACTUAL_COST_ACTION_ID) {
      if (!this.assignment) {
        this.notificationService.errorMsg('Select an assignment before adding Actual Cost');
        return;
      }
      if (this.assignment.actualCosts.filter(cost => cost.inEdit || cost.isMarkedForDelete).length) {
        this.notificationService.errorMsg('Save before creating a new Actual Cost');
        return;
      }
      this.selectedAssetOption = null;
      this.selectedCost = new ActualCost();
      this.selectedCost.costType = this.getDefaultCostType();
      this.selectedCost.servicePerformedDate = new Date();

      if (this.selectedCost.costType === CostType.ACTUAL) {
        this.selectedCost.costSummary.laborFunding = new RealPropertyFunding(this.assignment.estimatedCosts?.laborFunding);
        this.selectedCost.costSummary.materialFunding = new RealPropertyFunding(this.assignment.estimatedCosts?.materialFunding);
        this.selectedCost.costSummary.partsFunding = new RealPropertyFunding(this.assignment.estimatedCosts?.partsFunding);
      }

      this.selectedCost.inEdit = true;
      this.editTriggered.emit(true);
    }
  }

  private getDefaultCostType(): string {
    let costType = CostType.ACTUAL.toString();

    if (this.workOrder.workflowState
      && this.workOrder.workflowState.stateProperties
      && this.workOrder.workflowState.stateProperties.length > 0) {
        costType = this.workOrder.workflowState.stateProperties[this.workOrder.workflowState.stateProperties.length - 1];
    }

    return costType;
  }

  public onDeleteActualCost(cost: ActualCost): void {
    if (this.assignment.actualCosts.filter(cost => cost.inEdit || cost.isMarkedForDelete).length) {
      this.notificationService.errorMsg('Save before deleting this Actual Cost');
      return;
    }
    this.isEditDisabled = true;
    this.editTriggered.emit(this.isEditDisabled);
    cost.isMarkedForDelete = true;
  }

  public onCancelDeleteActualCost(cost: ActualCost): void {
    cost.isMarkedForDelete = false;
    this.isEditDisabled = false;
    this.editTriggered.emit(this.isEditDisabled);
  }

  public onConfirmRemoveActualCost(cost: ActualCost): void {
    this.workOrderService.deleteActualCost(this.workOrder.id, this.assignment.assignmentId, cost).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.isEditDisabled = false;
      this.editTriggered.emit(this.isEditDisabled);
      this.workOrder = workOrder;
      this.costsUpdated.emit();
      this.notificationService.successMsg('Actual Cost successfully deleted');
    });
  }

  public onProrateCost(cost: ActualCost): void {
    this.costToProrate = cost;
    this.editTriggered.emit(true);
  }

  public onCancelProrateCost(): void {
    this.clearCostToProrate();
  }

  public onUpdateProrateCost(): void {
    this.clearCostToProrate();
    this.costsUpdated.emit();
  }

  private clearCostToProrate(): void {
    this.costToProrate = null;
    this.clearEdit();
    this.editTriggered.emit(false);
  }

  private clearEdit(): void {
    this.editTriggered.emit(false);
  }

  public cloneCost(cost: ActualCost): void {
    this.selectedCost = this.utilService.deepCopy(cost);
    this.selectedCost.actualCostId = null;
    this.selectedAssetOption = this.selectedCost.assetRef.id;
    this.selectedCost.inEdit = true;
    this.editTriggered.emit(true);
  }

  private updatePermissions(): void {
    this.isAllowedToAddCostsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_COSTS_ADD)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.isAllowedToEditCostsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_COSTS_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.isAllowedToRemoveCostsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_COSTS_REMOVE)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.isAllowedToProrateCostsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_COSTS_PRORATE)
      && this.workOrderService.isAllowedToEditWorkOrder;

    this.loadButtons();
  }

  public setSelectedCost(cost: ActualCost): void {
    this.selectedCost = cost;
  }

  public costRowClick(cost: ActualCost) {
    if (!this.isEditDisabled && cost.actualCostId !== this.selectedCost?.actualCostId) {
      this.editTriggered.emit(false);
      this.setSelectedCost(cost);
      return true;
    } else {
      return false;
    }
  }

  public onEditTriggered($event: boolean) {
    if (!$event) {
      this.selectedCost.inEdit = false;
    }
    if (!$event && !this.selectedCost?.actualCostId) {
      this.selectedCost = null;
    }
    this.editTriggered.emit($event);
  }
}
