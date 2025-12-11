import {
  AfterViewInit, Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output, QueryList,
  SimpleChanges,
  ViewChild, ViewChildren
} from '@angular/core';
import {Subject, Subscription} from 'rxjs';
import {WorkOrder} from '../../models/work-order.model';
import {UtilService} from '../../../../services/util.service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {ActualCost} from '../../models/actual-cost.model';
import {takeUntil} from 'rxjs/operators';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {Assignment} from '../../models/assignment.model';
import {CostType} from '../../constants/cost-type.enum';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {PopoverDirective} from 'ngx-bootstrap/popover';
import {RealPropertyFunding} from '../../../real-property/models/real-property-funding.model';

@Component({
  selector: 'lc-work-order-assignment-edit-actual-cost',
  templateUrl: './work-order-assignment-edit-actual-cost.component.html'
})
export class WorkOrderAssignmentEditActualCostComponent implements OnInit, OnChanges, OnDestroy, AfterViewInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public assignment: Assignment;
  @Input()
  public cost: ActualCost;
  @Input()
  public isEditDisabled: boolean;

  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public costsUpdated: EventEmitter<void> = new EventEmitter<void>();

  @ViewChild(NgForm)
  public actualCostsForm: NgForm;
  @ViewChildren(PopoverDirective)
  public popovers: QueryList<PopoverDirective>;

  public actualCostCollapsed: boolean = false;

  public isAllowedToAddCostsElement: boolean;
  public isAllowedToEditCostsElement: boolean;
  public isAllowedToRemoveCostsElement: boolean;
  public isAllowedToProrateCostsElement: boolean;

  public costTypeOptions: string[];
  public availableAssetOptions: any[];
  public selectedAssetOption: string;

  public popoverSubscriptions: Subscription[] = [];

  public CostType = CostType;

  constructor(
    public workOrderService: WorkOrdersService,
    public workOrderApiService: WorkOrdersApiService,
    private notificationService: NotificationService,
    private permissionService: PermissionService,
    private utilService: UtilService) {
  }

  public ngOnInit(): void {

    this.updatePermissions();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && changes.cost) {
      this.cost = new ActualCost(this.cost);
      if (this.cost.inEdit) {
        this.onEditActualCost();
      }
    }
  }

  public ngAfterViewInit() {
    this.processPopoverChanges(this.popovers);

    this.popovers.changes
      .pipe(takeUntil(this.destroy$))
      .subscribe(popovers => {
        this.processPopoverChanges(popovers);
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private processPopoverChanges(popovers: QueryList<PopoverDirective>): void {
    this.popoverSubscriptions.forEach(subscription => subscription.unsubscribe());
    this.popoverSubscriptions = [];

    popovers.forEach((popover: PopoverDirective) => {
      this.popoverSubscriptions.push(popover.onShown
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          popovers
            .filter(p => p !== popover)
            .forEach(p => p.hide());
        }));
    });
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
  }

  public onEditActualCost(): void {
    this.loadAvailableAssetOptions();
    this.loadCostTypes();
    this.cost.inEdit = true;
    if (this.cost.assetRef) {
      this.selectedAssetOption = this.cost.assetRef.id;
    } else {
      this.selectedAssetOption = null;
    }
    this.cost.backupLaborHours = this.cost.laborHours;
    this.cost.backupServicePerformedDate = this.cost.servicePerformedDate;
    this.cost.backupCostSummary = this.utilService.deepCopy(this.cost.costSummary);
    this.cost.backupIsLaborCostOverride = this.cost.isLaborCostOverride;
    this.cost.backupAssetRef = this.utilService.deepCopy(this.cost.assetRef);
    this.cost.backupCostType = this.cost.costType;
    this.editTriggered.emit(true);
  }

  public onSaveActualCosts() {
    if (this.actualCostsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.actualCostsForm));
    } else {
      if (this.utilService.isNullOrEmpty(this.cost.servicePerformedDate) && (this.cost.costSummary.labor > 0 || this.cost.costSummary.material > 0 || this.cost.costSummary.parts > 0)) {
        this.notificationService.errorMsg('Service Performed Date requires a value when a cost is applied');
        return;
      }

      if (this.cost.costType !== CostType.ACTUAL) {
        this.setFundingObjects(this.cost.costType);
      }

      let saveMethod;
      if (this.cost.actualCostId) {
        saveMethod = this.workOrderService.updateActualCost(this.workOrder.id, this.assignment.assignmentId, this.cost);
      } else {
        saveMethod = this.workOrderService.addActualCost(this.workOrder.id, this.assignment.assignmentId, this.cost);
      }
      saveMethod.pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder = workOrder;
        this.notificationService.successMsg('Actual Cost saved successfully');
        this.cost.inEdit = false;
        this.costsUpdated.emit();
        this.editTriggered.emit(false);
      });
    }
  }

  public onCancelActualCosts() {
    this.cost.laborHours = this.cost.backupLaborHours;
    this.cost.servicePerformedDate = this.cost.backupServicePerformedDate;
    this.cost.costSummary = this.utilService.deepCopy(this.cost.backupCostSummary);
    this.cost.isLaborCostOverride = this.cost.backupIsLaborCostOverride;
    this.cost.assetRef = this.utilService.deepCopy(this.cost.backupAssetRef);
    this.cost.costType = this.cost.backupCostType;
    this.cost.inEdit = false;
    this.editTriggered.emit(false);
  }

  public onOverrideLaborCost(): void {
    this.cost.isLaborCostOverride = true;
  }

  private loadCostTypes(): void {
    this.workOrderApiService.getAvailableCostTypes(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((costTypeOptions) => this.costTypeOptions = costTypeOptions);
  }

  private loadAvailableAssetOptions(): void {
    this.availableAssetOptions = this.workOrder.assetRefs.map(assetRef => {
      return {text: assetRef.identifier, value: assetRef.id};
    });
  }

  public costTypeSelected(costType: string): void {
    this.setFundingObjects(costType);
  }

  private setFundingObjects(costType: string) {
    switch (costType) {
      case CostType.ACTUAL:
        this.cost.costSummary.laborFunding = new RealPropertyFunding(this.assignment.estimatedCosts?.laborFunding);
        this.cost.costSummary.materialFunding = new RealPropertyFunding(this.assignment.estimatedCosts?.materialFunding);
        this.cost.costSummary.partsFunding = new RealPropertyFunding(this.assignment.estimatedCosts?.partsFunding);
        break;
      case CostType.QUALITY_CONTROL_REWORK:
      case CostType.QUALITY_ASSURANCE_REWORK:
      case CostType.FINAL_ACCEPTANCE_REWORK:
      default:
        this.cost.costSummary.partsFunding = null;
        this.cost.costSummary.materialFunding = null;
        this.cost.costSummary.laborFunding = null;
        break;
    }
  }

  public assetSelected(value: string): void {
    this.cost.assetRef = this.workOrder.assetRefs.find(assetRef => assetRef.id === value);
  }

  public onLaborHours(cost: ActualCost): void {
    const laborRate = this.assignment.personnel.laborRate;
    if (laborRate != null) {
      cost.costSummary.labor = cost.laborHours * laborRate;
    } else {
      this.workOrderApiService.getBusinessContact(this.assignment.businessContactRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((businessContact) => {
          const defaultLaborRate = (businessContact.services?.find(service => service.skillRef.id === this.assignment.skillRef.id)?.defaultLaborRate || 0);
          cost.costSummary.labor = cost.laborHours * defaultLaborRate;
        });
    }
    cost.isLaborCostOverride = false;
  }
}
