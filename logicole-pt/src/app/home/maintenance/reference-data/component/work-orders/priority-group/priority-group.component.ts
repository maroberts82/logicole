import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LoginService} from '@lc-services/*';
import {WorkOrdersService} from '../../../../../work-orders/services/work-orders.service';
import {ElementConstants} from '@lc-constants/*';
import {PriorityGroup} from '../../../../../work-orders/models/priority-group.model';

@Component({
  selector: 'lc-priority-group',
  templateUrl: './priority-group.component.html'
})
export class PriorityGroupComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Priority Group';
  public loadingData: boolean = false;
  public lookups: Array<PriorityGroup>;
  public editLookups: Array<PriorityGroup>;
  public editRow: PriorityGroup = null;
  public lookup: PriorityGroup = null;
  public lookupForDeletion: PriorityGroup = new PriorityGroup();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public updateWorkOrderRefDataElement: string = ElementConstants.WORK_ORDERS_REFERENCE_DATA_UPDATE;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };


  @ViewChild('workOrderLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Priority Group',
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
      fileName: 'priorityGroupsLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public priorityPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private workOrdersService: WorkOrdersService, private loginService: LoginService) { }

  public ngOnInit() {
    this.getAllLookups();
  }

  public trackLookups(index: number, record: PriorityGroup) {
    return record.id;
  }

  public isEditingThisRow(record: PriorityGroup): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: PriorityGroup): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new PriorityGroup(obj));
  }

  public saveClicked(lookup: PriorityGroup): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.workOrdersService.getPriorityGroupsRefs()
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

  public dataDisplayUpdated(data: PriorityGroup[]): void {
    this.lookups = data || [];
  }


  public setDeletionLookup(lookup: PriorityGroup) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new PriorityGroup();
    }
  }

  private deleteLookup(record: PriorityGroup) {
    this.loadingData = true;
    this.workOrdersService.deletePriorityGroup(record)
     .pipe(takeUntil(this.destroy$))
     .subscribe(_ => {
       this.getAllLookups();
       this.loadingData = false;
     });
  }



  public saveLookup(lookup: PriorityGroup): void {
    this.loadingData = true;
    this.workOrdersService.updatePriorityGroup(lookup)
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
    this.lookup = new PriorityGroup();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.workOrdersService.addPriorityGroup(this.lookup)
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

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }
}
