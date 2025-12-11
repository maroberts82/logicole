import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {AssemblyCategoryRef} from '../../../maintenance-procedures/models/assembly-category-ref.model';
import {MessageBoxConfiguration} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LoggerService} from '@lc-logger-service';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-assembly-category',
  templateUrl: './assembly-category.component.html'
})
export class AssemblyCategoryComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Assembly Category';
  public loadingData: boolean = false;
  public lookups: Array<AssemblyCategoryRef>;
  public editLookups: Array<AssemblyCategoryRef>;
  public editRow: AssemblyCategoryRef = null;
  public lookup: AssemblyCategoryRef = null;
  public lookupForDeletion: AssemblyCategoryRef = new AssemblyCategoryRef();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public canCreate: boolean;
  public canEdit: boolean;
  private createElement: string = ElementConstants.ASSET_REFERENCE_DATA_CREATE;
  private editElement: string = ElementConstants.ASSET_REFERENCE_DATA_EDIT;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('assemblyCategoryLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Assembly Category',
    dataFields: [
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}

    ],
    exportSettings: {
      columns: [
        {header: 'Description', fieldName: 'description'},
        {header: 'Code', fieldName: 'Code'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}

      ],
      generateHeaders: true,
      fileName: 'assemblyCategoryLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  constructor(private assetMaintenanceProceduresApiService: MaintenanceProceduresApiService,
              private permissionService: PermissionService,
              private loggerService: LoggerService,
              private loginService: LoginService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.createElement)){
      this.canCreate = true;
    }
    if (this.permissionService.checkElements(this.editElement)){
      this.canEdit = true;
    }
    this.getAllLookups();
  }

  public trackLookups(index: number, record: AssemblyCategoryRef) {
    return record.id;
  }

  public isEditingThisRow(record: AssemblyCategoryRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: AssemblyCategoryRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new AssemblyCategoryRef(obj));
  }

  public saveClicked(lookup: AssemblyCategoryRef): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.getAllAssemblyCategories()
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

  public dataDisplayUpdated(data: AssemblyCategoryRef[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: AssemblyCategoryRef) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new AssemblyCategoryRef();
    }
  }

  public deleteLookup(record: AssemblyCategoryRef) {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.deleteAssemblyCategory(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }


  public saveLookup(lookup: AssemblyCategoryRef): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.updateAssemblyCategory(lookup)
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
    this.lookup = new AssemblyCategoryRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.addAssemblyCategory(this.lookup)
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
    return `Are you sure you want to delete ${this.lookupForDeletion.description}`;
  }

  public canEditByManagedByNode(lookup: AssemblyCategoryRef): boolean {
    if (lookup.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id) {
      return true;
    } else {
      return false;
    }
  }


}
