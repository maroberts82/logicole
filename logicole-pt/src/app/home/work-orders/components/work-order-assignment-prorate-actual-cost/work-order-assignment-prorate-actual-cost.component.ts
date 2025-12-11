import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {ActualCost} from '../../models/actual-cost.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {Subject} from 'rxjs';
import {CurrencyPipe} from '@angular/common';
import {takeUntil} from 'rxjs/operators';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {NotificationService} from '../../../../services/core';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-assignment-prorate-actual-cost',
  templateUrl: './work-order-assignment-prorate-actual-cost.component.html'
})
export class WorkOrderAssignmentProrateActualCostComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public costToProrate: ActualCost;
  @Input()
  public assignmentId: string;
  @Output()
  public update: EventEmitter<void> = new EventEmitter<void>();
  @Output()
  public cancel: EventEmitter<void> = new EventEmitter<void>();

  public proratedCosts: ActualCost[];
  public displayProratedCosts: ActualCost[];
  public laborHoursPer: number;
  public laborHoursExcess: number;
  public laborCostsPer: number;
  public laborCostsExcess: number;
  public partsCostsPer: number;
  public partsCostsExcess: number;
  public materialCostsPer: number;
  public materialCostsExcess: number;
  public totalCostsPer: number;
  public totalCostsExcess: number;

  @ViewChild('proratedCostPreviewDataWrapper', {static: true})
  public proratedCostPreviewDataWrapper: LcDataWrapperComponent;
  public proratedCostPreviewDataWrapperSettings: LcDataWrapperSettings = {
    id: 'proratedCostPreviewDataWrapper',
    title: 'Preview',
    isInnerObject: true,
    isCollapsible: true,
    paginationSettings: {
      itemsPerPage: 5
    },
    sortSettings: {
      defaultSortField: 'totalCostDisplay',
      sortDirection: '-',
      sortFields: [
        {name: 'assetDisplay', label: 'Asset'},
        {name: 'servicePerformedDateDisplay', label: 'Service Performed Date'},
        {name: 'laborHours', label: 'Labor Hours'},
        {name: 'laborCostDisplay', label: 'Labor Costs'},
        {name: 'partsCostDisplay', label: 'Parts Costs'},
        {name: 'materialCostDisplay', label: 'Material Costs'},
        {name: 'totalCostDisplay', label: 'Total Costs'}
      ]
    },
    dataFields: [
      {name: 'assetDisplay', label: 'Asset', sortable: true, filterable: true, exportable: false},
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

  constructor(private currencyPipe: CurrencyPipe,
              private datePipe: DmlesDatePipe,
              private workOrderService: WorkOrdersService,
              private workOrderApiService: WorkOrdersApiService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    if (this.costToProrate) {
      this.createPreview();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private createPreview(): void {
    this.workOrderApiService.getProratedActualCost(this.workOrder.id, this.costToProrate)
      .pipe(takeUntil(this.destroy$))
      .subscribe(
        (actualCosts) => this.loadPreview(actualCosts),
        () => this.onCancelProrate());
  }

  private loadPreview(actualCosts: ActualCost[]) {
    this.proratedCosts = this.mapDisplayFieldsForDataWrapper(actualCosts);

    if (actualCosts.length > 0) {
      this.setPerRecordCosts();
      this.setExcessCosts();
    }
  }

  private setPerRecordCosts(): void {
    this.laborHoursPer = this.proratedCosts[1].laborHours;
    this.laborCostsPer = this.proratedCosts[1].costSummary.labor;
    this.partsCostsPer = this.proratedCosts[1].costSummary.parts;
    this.materialCostsPer = this.proratedCosts[1].costSummary.material;
    this.totalCostsPer = this.proratedCosts[1].costSummary.total;
  }

  private setExcessCosts(): void {
    this.laborHoursExcess = this.getExcessCostIfItExists(this.proratedCosts[0].laborHours, this.laborHoursPer);
    this.laborCostsExcess = this.getExcessCostIfItExists(this.proratedCosts[0].costSummary.labor, this.laborCostsPer);
    this.partsCostsExcess = this.getExcessCostIfItExists(this.proratedCosts[0].costSummary.parts, this.partsCostsPer);
    this.materialCostsExcess = this.getExcessCostIfItExists(this.proratedCosts[0].costSummary.material, this.materialCostsPer);
    this.totalCostsExcess = this.getExcessCostIfItExists(this.proratedCosts[0].costSummary.total, this.totalCostsPer);
  }

  private getExcessCostIfItExists(firstRecordCost: number, costPer: number): number {
    let excessCost: number = null;

    if (firstRecordCost !== costPer) {
      excessCost = firstRecordCost;
    }

    return excessCost;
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

  public onSaveProrate(): void {
    this.workOrderApiService.prorateCostAndHours(this.workOrder.id,
      this.assignmentId, this.costToProrate.actualCostId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(workOrder => {
        this.workOrder = workOrder;
        this.workOrderService.refreshCostAssignment$.next(true);
        this.update.emit();
        this.notificationService.successMsg('Actual Cost successfully prorated');
      });
  }

  public onCancelProrate(): void {
    this.cancel.emit();
  }

  public scrollToBottom() {
    window.scrollTo(0, document.body.scrollHeight);
  }

  public onUpdateDisplay($event) {
    this.displayProratedCosts = $event;
    this.scrollToBottom();
  }
}
