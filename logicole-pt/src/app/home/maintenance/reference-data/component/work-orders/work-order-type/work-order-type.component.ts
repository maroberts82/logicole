import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LoginService} from '@lc-services/*';
import {WorkOrderType} from '../../../../../work-orders/models/work-order-type.model';
import {ElementConstants} from '@lc-constants/*';
import {WorkOrdersApiService} from '../../../../../work-orders/services/work-orders-api.service';

@Component({
  selector: 'lc-work-order-type',
  templateUrl: './work-order-type.component.html'
})
export class WorkOrderTypeComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Work Order Type';
  public loadingData: boolean = false;
  public lookups: Array<WorkOrderType>;
  public editLookups: Array<WorkOrderType>;
  public editRow: WorkOrderType = null;
  public lookup: WorkOrderType = null;
  public lookupForDeletion: WorkOrderType = new WorkOrderType();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public updateWorkOrderRefDataElement: string = ElementConstants.WORK_ORDERS_REFERENCE_DATA_UPDATE;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('workOrderTypeLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Work Order Type',
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'workOrderTypeLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public workOrderPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private workOrdersApiService: WorkOrdersApiService, private loginService: LoginService) { }

  public ngOnInit(): void {
    this.getAllLookups();
  }

  public trackLookups(index: number, record: WorkOrderType) {
    return record.id;
  }

  public isEditingThisRow(record: WorkOrderType): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: WorkOrderType): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new WorkOrderType(obj));
  }

  public saveClicked(lookup: WorkOrderType): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.workOrdersApiService.getWorkOrderTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: WorkOrderType[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: WorkOrderType) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new WorkOrderType();
    }
  }

  public deleteLookup(record: WorkOrderType) {
    this.loadingData = true;
    this.workOrdersApiService.deleteWorkOrderType(record.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: WorkOrderType): void {
    this.loadingData = true;
    this.workOrdersApiService.updateWorkOrderType(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.loadingData = false;
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLookup() {
    this.lookup = new WorkOrderType();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.workOrdersApiService.createWorkOrderType(this.lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe((val) => {
        this.lookup = null;
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public cancelSaveNewLookup() {
    this.lookup = null;
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.lookupForDeletion.name}`;
  }

  public hasManagedPermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }
}
