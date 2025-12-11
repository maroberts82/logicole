import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {Impact} from '../../models/impact.model';
import {WorkOrderImpactDetailsComponent} from '../work-order-impact-details/work-order-impact-details.component';
import {Subject} from 'rxjs';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-impact',
  templateUrl: './work-order-impact.component.html'
})
export class WorkOrderImpactComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('workOrderImpactDetails')
  public workOrderImpactDetails: WorkOrderImpactDetailsComponent;
  public collapsed: boolean = false;
  public canEditImpacts: boolean = false;
  public isEditMode: boolean;

  public isDataLoaded: boolean = false;

  constructor(public workOrdersService: WorkOrdersService,
              public permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
      this.resetComponent();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder && this.isDataLoaded) {
      this.resetComponent();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.updatePermissions();
    this.isEditMode = this.utilService.isNullOrEmpty(this.workOrdersService.currentImpact) ? false : !this.workOrdersService.currentImpact.id;
  }

  public onAddNew() {
    this.workOrdersService.currentImpact = new Impact();
    this.workOrdersService.editingImpacts = true;
    this.workOrdersService.displayImpactDetails = true;
    this.editTriggered.emit(true);
  }

  public onRemove() {
    this.workOrderImpactDetails.onRemove();
    this.workOrdersService.editingImpacts = false;
    this.editTriggered.emit(false);
  }

  public onEdit() {
    this.isEditMode = true;
    this.workOrdersService.editingImpacts = true;
    this.workOrderImpactDetails.onEdit();
    this.editTriggered.emit(true);
  }

  public onSave(): void {
    if (this.utilService.isNullOrEmpty(this.workOrdersService.currentImpact.id)) {
      this.workOrderImpactDetails.onAdd();
    } else {
      this.workOrderImpactDetails.onSave();
    }
    this.editTriggered.emit(false);
  }

  public onCancel() {
    this.workOrdersService.displayImpactDetails = false;
    this.workOrdersService.editingImpacts = false;
    this.isEditMode = false;
    this.editTriggered.emit(false);
  }

  private updatePermissions(): void {
    this.canEditImpacts = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_IMPACTS_UPDATE)
      && this.workOrdersService.isAllowedToEditWorkOrder;
  }

  private resetComponent(): void {
    this.isEditMode = false;
    this.workOrdersService.currentImpact = null;
    this.workOrdersService.editingImpacts = false;
    this.workOrdersService.displayImpactDetails = false;
  }
}


