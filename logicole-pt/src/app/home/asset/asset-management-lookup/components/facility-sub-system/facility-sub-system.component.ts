import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {FacilitySubsystemRef} from '../../../maintenance-procedures/models/facility-subsystem-ref.model';
import {takeUntil} from 'rxjs/operators';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {LoggerService} from '@lc-logger-service';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-facility-sub-system',
  templateUrl: './facility-sub-system.component.html'
})
export class FacilitySubSystemComponent implements OnInit, OnDestroy {


  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Facility Subsystem';
  public loadingData: boolean = false;
  public lookups: Array<FacilitySubsystemRef>;
  public editLookups: Array<FacilitySubsystemRef>;
  public editRow: FacilitySubsystemRef = null;
  public lookup: FacilitySubsystemRef = null;
  public tempOrgRef: OrganizationRef = new OrganizationRef();
  public lookupForDeletion: FacilitySubsystemRef = new FacilitySubsystemRef();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public canCreate: boolean;
  public canEdit: boolean;
  private createElement: string = ElementConstants.ASSET_REFERENCE_DATA_CREATE;
  private editElement: string = ElementConstants.ASSET_REFERENCE_DATA_EDIT;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };


  @ViewChild('facilitySubsystemLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Facility Subsystem',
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
      fileName: 'facilitySubsystemLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };


  constructor(private assetMaintenanceProceduresApiService: MaintenanceProceduresApiService,
              private permissionService: PermissionService,
              private loggerService: LoggerService,
              private loginService: LoginService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.createElement)){
      this.canCreate = true;
    }
    if (this.permissionService.checkElements(this.editElement)){
      this.canEdit = true;
    }
    this.getAllLookups();
  }

  public trackLookups(index: number, record: FacilitySubsystemRef) {
    return record.id;
  }

  public isEditingThisRow(record: FacilitySubsystemRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: FacilitySubsystemRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new FacilitySubsystemRef(obj));
  }

  public saveClicked(lookup: FacilitySubsystemRef): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.getAllFacilitySubsystems()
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

  public dataDisplayUpdated(data: FacilitySubsystemRef[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: FacilitySubsystemRef) {
    this.lookupForDeletion = lookup;
    this.loggerService.debug(`trying to show message box`);
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new FacilitySubsystemRef();
    }
  }

  public deleteLookup(record: FacilitySubsystemRef) {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.deleteFacilitySubsystem(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: FacilitySubsystemRef): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.updateFacilitySubsystem(lookup)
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
    this.lookup = new FacilitySubsystemRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.addFacilitySubsystem(this.lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe((value) => {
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

  public canEditByManagedByNode(lookup: FacilitySubsystemRef): boolean{
    if (lookup.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id){
      return true;
    } else {
      return false;
    }
  }

}
