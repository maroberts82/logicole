import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {Subject} from 'rxjs';
import {NonCatalogPart} from '../../models/non-catalog-part.model';
import {ElementConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {CurrencyPipe} from '@angular/common';
import {WorkOrdersService} from '../../services/work-orders.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {UtilService} from '../../../../services/util.service';
import {take, takeUntil} from 'rxjs/operators';
import {PartOption} from '../../models/part-option.model';
import {ProvidedBy} from '../../constants/provided-by.enum';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-non-catalog-parts',
  templateUrl: './work-order-non-catalog-parts.component.html'
})
export class WorkOrderNonCatalogPartsComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public newPart: NonCatalogPart;
  public partsInEdit: Map<string, NonCatalogPart> = new Map<string, NonCatalogPart>();
  public displayParts: Array<NonCatalogPart> = [];
  public exportPartDataList: any[];
  public isAllowedToAddPartsElement: boolean;
  public isAllowedToUpdatePartsElement: boolean;
  public isAllowedToRemovePartsElement: boolean;
  public showDeleteActions: boolean = false;
  public partOptions: PartOption[];
  public sourceOptions: string[];
  public providedByOptions: any[];
  public providedByEnum = ProvidedBy;
  public grandTotal: number;
  public grandTotalExportColumns: { fieldName: string, include: boolean, currency: boolean }[] = [
    {fieldName: 'partDescription', include: false, currency: false},
    {fieldName: 'partNumber', include: false, currency: false},
    {fieldName: 'providedByDisplay', include: false, currency: false},
    {fieldName: 'source', include: false, currency: false},
    {fieldName: 'quantityUsed', include: false, currency: false},
    {fieldName: 'unitCost', include: false, currency: true},
    {fieldName: 'totalCost', include: true, currency: true},
  ];
  public partDescriptionOptions: string[] = [];
  public partNumberOptions: string[] = [];

  @ViewChild(LcDataWrapperComponent)
  private partsDataWrapperComponent: LcDataWrapperComponent;

  private partsExportSettings: LcExportSettings = {
    generateHeaders: true,
    extraRows: [],
    fileName: 'workOrderNonCatalogParts',
    columns: [
      {header: 'Part Description', fieldName: 'partDescription'},
      {header: 'Part Number', fieldName: 'partNumber'},
      {header: 'Provided By', fieldName: 'providedByDisplay'},
      {header: 'Source', fieldName: 'source'},
      {header: 'Quantity Used', fieldName: 'quantityUsed'},
      {header: 'Unit Cost', fieldName: 'unitCostDisplay'},
      {header: 'Total Cost', fieldName: 'totalCostDisplay'}
    ],
    exportAsExcelCsv: true
  };

  private newPartHeaderButton: LcHeaderButton = {
    actionId: 'newPartsAndMaterial', text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Add New Parts and Material',
      placement: 'top',
      ariaLabel: 'Add New Parts and Material'
    }
  };

  public partDataWrapperSettings: LcDataWrapperSettings = {
    id: 'nonCatalogPartDataWrapper',
    title: 'Non-Catalog Parts',
    headerButtons: [],
    isInnerObject: true,
    sortSettings: {
      sortFields: [
        {name: 'partDescription', label: 'Part Description'},
        {name: 'partNumber', label: 'Part Number'},
        {name: 'providedByDisplay', label: 'Provided By'},
        {name: 'source', label: 'Source'},
        {name: 'quantityUsed', label: 'Quantity Used'},
        {name: 'unitCost', label: 'Unit Cost'},
        {name: 'totalCost', label: 'Total Cost'}
      ],
    },
    dataFields: [
      {label: 'Part Description', name: 'partDescription', filterable: true, sortable: false, exportable: true},
      {label: 'Part Number', name: 'partNumber', filterable: true, sortable: false, exportable: true},
      {label: 'Provided By', name: 'providedByDisplay', filterable: true, sortable: false, exportable: true},
      {label: 'Source', name: 'source', filterable: true, sortable: true, exportable: false},
      {label: 'Quantity Used', name: 'quantityUsed', filterable: true, sortable: false, exportable: true},
      {label: 'Unit Cost', name: 'unitCostDisplay', filterable: true, sortable: false, exportable: true},
      {label: 'Total Cost', name: 'totalCostDisplay', filterable: true, sortable: false, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.partsExportSettings,
    showRefresh: true
  };


  constructor(public workOrdersService: WorkOrdersService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private currencyPipe: CurrencyPipe) {
  }

  public ngOnInit() {
    this.providedByOptions = [];

    Object.keys(ProvidedBy).forEach(key => {
      this.providedByOptions.push({
        value: key,
        text: ProvidedBy[key].valueOf()
      });
    });

    this.updatePermissions();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && changes.isEditDisabled) {
      this.newPartHeaderButton.isDisabled = changes.isEditDisabled.currentValue;
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private refreshPartOptions() {
    this.workOrdersService.findPartOptions()
      .pipe(
        take(1),
      )
      .subscribe(partOptions => {
        this.partDescriptionOptions = [];
        this.partNumberOptions = [];
        this.partOptions = partOptions;
        this.partOptions.forEach(part => {
          if ((part.partDescription || '') !== '' && !this.partDescriptionOptions.includes(part.partDescription)) {
            this.partDescriptionOptions.push(part.partDescription);
          }
          if ((part.partNumber || '') !== '' && !this.partNumberOptions.includes(part.partNumber)) {
            this.partNumberOptions.push(part.partNumber);
          }
        });
      });
  }

  private refreshSourceOptions() {
    this.workOrdersService.findSourceOptions()
      .pipe(
        take(1)
      )
      .subscribe(sourceOptions => {
        this.sourceOptions = sourceOptions.filter(option => (option || '') !== '');
      });
  }

  public updateDataWrapperButtons(): void {
    this.partDataWrapperSettings.headerButtons = [];

    if (!this.newPart && this.isAllowedToAddPartsElement) {
      this.newPartHeaderButton.isDisabled = this.isEditDisabled;
      this.partDataWrapperSettings.headerButtons.push(this.newPartHeaderButton);
    }
  }

  public onPartsDisplayUpdated(parts: NonCatalogPart[]): void {
    if (parts) {
      this.refreshPartOptions();
      this.refreshSourceOptions();
      this.displayParts = parts;
      this.displayParts.forEach((part, index) => {
        this.displayParts[index]['totalCost'] = this.calculateTotalCost(part);
        this.displayParts[index]['unitCostDisplay'] = this.currencyPipe.transform(part.unitCost);
        this.displayParts[index]['totalCostDisplay'] = this.currencyPipe.transform(part.totalCost);
        this.displayParts[index]['providedByDisplay'] = ProvidedBy[part.providedBy];
      });
      this.exportPartDataList = [].concat(this.partsDataWrapperComponent.workingDataList);
      this.calculateGrandTotalCost();
    }
  }

  public onNewPart(): void {
    this.newPart = new NonCatalogPart();
    this.editTriggered.emit(true);
  }

  public onRefreshParts(): void {
    this.workOrdersService.findById(this.workOrder.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.partsDataWrapperComponent.populateDataList(workOrder.nonCatalogParts);
    });
  }

  public onEditPart(part: NonCatalogPart): void {
    this.partsInEdit.set(part.id, this.utilService.deepCopy(part));
    this.showDeleteActions = true;
  }

  public onRemovePart(part: NonCatalogPart): void {
    part.isMarkedForDelete = true;
    this.showDeleteActions = true;
  }

  public onCancelRemove(part: NonCatalogPart): void {
    part.isMarkedForDelete = false;
    this.showDeleteActions = false;
  }

  public onConfirmRemove(part: NonCatalogPart): void {
    this.workOrdersService.removeNonCatalogPart(this.workOrder.id, part).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.showDeleteActions = false;
      this.workOrder = workOrder;
      this.partsDataWrapperComponent.populateDataList(workOrder.nonCatalogParts);
      this.notificationService.successMsg('Non-Catalog part removed successfully');
    });
  }

  public onAddPart(): void {
    if (this.newPart) {
      this.workOrdersService.addNonCatalogPart(this.workOrder.id, this.newPart)
        .pipe(takeUntil(this.destroy$))
        .subscribe(workOrder => {
          this.workOrder = workOrder;
          this.newPart = null;
          this.partsDataWrapperComponent.populateDataList(workOrder.nonCatalogParts);
          this.notificationService.successMsg('Non-Catalog Part added successfully');
          this.editTriggered.emit(false);
        });
    } else {
      this.notificationService.errorMsg('Non-Catalog Part could not be added');
    }
  }

  public onCancelNewPart(): void {
    this.newPart = null;
    this.editTriggered.emit(false);
  }

  public onUpdatePart(part: NonCatalogPart): void {
    this.workOrdersService.updateNonCatalogPart(this.workOrder.id, part)
      .pipe(takeUntil(this.destroy$))
      .subscribe(workOrder => {
        this.showDeleteActions = false;
        this.workOrder = workOrder;
        this.partsInEdit.delete(part.id);
        this.partsDataWrapperComponent.populateDataList(workOrder.nonCatalogParts);
        this.notificationService.successMsg('Non-Catalog Part updated successfully');
      });
    this.editTriggered.emit(false);
  }

  public onCancelUpdate(part: NonCatalogPart): void {
    this.partsInEdit.delete(part.id);
    this.editTriggered.emit(false);
    this.showDeleteActions = false;
  }

  public bindQuantityUsed(part: NonCatalogPart, event: number) {
    part.quantityUsed = event;
    part.totalCost = this.calculateTotalCost(part);
  }

  public bindUnitCost(part: NonCatalogPart, event: number) {
    part.unitCost = event;
    part.totalCost = this.calculateTotalCost(part);
  }

  public calculateTotalCost(part: NonCatalogPart): number {
    if (part.quantityUsed && part.unitCost) {
      return part.unitCost * part.quantityUsed;
    } else {
      return 0;
    }
  }

  public calculateGrandTotalCost(): void {
    this.grandTotal = 0;
    this.displayParts.forEach(part => {
      this.grandTotal += part.totalCost;
    });
    this.partsDataWrapperComponent.workingDataList = this.displayParts;
    this.createGrandTotalRow(this.displayParts);
  }

  private createGrandTotalRow(data: any[]) {
    const grandTotalRow = {};
    this.partsExportSettings.extraRows = [];
    this.grandTotalExportColumns.forEach(column => {
      if (column.include) {
        let propertyTotal = 0;
        data.forEach(dataRow => {
          if (dataRow.hasOwnProperty(column.fieldName) && typeof dataRow[column.fieldName] === 'number') {
            propertyTotal += dataRow[column.fieldName];
          }
        });
        if (column.currency) {
          grandTotalRow[column.fieldName] = this.currencyPipe.transform(propertyTotal);
        } else {
          grandTotalRow[column.fieldName] = propertyTotal;
        }
      } else {
        grandTotalRow[column.fieldName] = '';
      }
    });
    grandTotalRow[Object.keys(grandTotalRow)[0]] = 'Grand Total Cost';
    this.partsExportSettings.extraRows.push(grandTotalRow);
  }

  public onLCDropdownChange(part: NonCatalogPart, event, element) {
    if (event) {
      part[element.name] = event[element.name] ? event[element.name] : event;
    }
  }

  private updatePermissions(): void {
    this.isAllowedToUpdatePartsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_NON_CATALOG_PARTS_UPDATE)
      && this.workOrdersService.isAllowedToEditWorkOrder;
    this.isAllowedToRemovePartsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_NON_CATALOG_PARTS_REMOVE)
      && this.workOrdersService.isAllowedToEditWorkOrder;
    this.isAllowedToAddPartsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_NON_CATALOG_PARTS_ADD)
      && this.workOrdersService.isAllowedToEditWorkOrder;

    this.updateDataWrapperButtons();
  }
}
