import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {FacilitySystemRef} from '../../../maintenance-procedures/models/facility-system-ref.model';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {LoginService} from '@lc-services/*';
import {MessageBoxConfiguration} from '@lc-app-models';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-facility-system',
  templateUrl: './facility-system.component.html'
})
export class FacilitySystemComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Facility System';
  public loadingData: boolean = false;
  public lookups: Array<FacilitySystemRef>;
  public editLookups: Array<FacilitySystemRef>;
  public editRow: FacilitySystemRef = null;
  public lookup: FacilitySystemRef = null;
  public lookupForDeletion: FacilitySystemRef = new FacilitySystemRef();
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


  @ViewChild('facilitySystemLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Facility System',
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
      fileName: 'facilitySystemLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  constructor(private assetMaintenanceProceduresApiService: MaintenanceProceduresApiService,
              private permissionService: PermissionService,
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

  public trackLookups(index: number, record: FacilitySystemRef) {
    return record.id;
  }


  public isEditingThisRow(record: FacilitySystemRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: FacilitySystemRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new FacilitySystemRef(obj));
  }

  public saveClicked(lookup: FacilitySystemRef): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.getAllFacilitySystems()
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

  public dataDisplayUpdated(data: FacilitySystemRef[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: FacilitySystemRef) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new FacilitySystemRef();
    }
  }

  private deleteLookup(record: FacilitySystemRef) {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.deleteFacilitySystem(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: FacilitySystemRef): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.updateFacilitySystem(lookup)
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
    this.lookup = new FacilitySystemRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.addFacilitySystem(this.lookup)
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

  public canEditByManagedByNode(lookup: FacilitySystemRef): boolean {
    if (lookup.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id) {
      return true;
    } else {
      return false;
    }
  }


}
