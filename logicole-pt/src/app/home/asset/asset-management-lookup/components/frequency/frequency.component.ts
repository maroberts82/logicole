import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {FrequencyRef} from '../../../maintenance-procedures/models/frequency-ref.model';
import {takeUntil} from 'rxjs/operators';
import {LoggerService} from '@lc-logger-service';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-frequency',
  templateUrl: './frequency.component.html'
})
export class FrequencyComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Frequency';
  public loadingData: boolean = false;
  public lookups: Array<FrequencyRef>;
  public editLookups: Array<FrequencyRef>;
  public editRow: FrequencyRef = null;
  public lookup: FrequencyRef = null;
  public lookupForDeletion: FrequencyRef = new FrequencyRef();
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

  @ViewChild('frequencyLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Frequency',
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'recurEvery', label: 'Recur Every', sortable: true, filterable: true, exportable: true},
      {name: 'recurrenceType', label: 'Recurrence Type', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}

    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Recur Every', fieldName: 'recurEvery'},
        {header: 'Recurrence', fieldName: 'recurrenceType'},
        {header: 'Managed By', fieldName: 'managedNodeRef.name'}

      ],
      generateHeaders: true,
      fileName: 'frequencyLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  public recurrenceCollection: Array<any> = [
    {text: 'DAILY', value: 'DAILY'},
    {text: 'WEEKLY', value: 'WEEKLY'},
    {text: 'MONTHLY', value: 'MONTHLY'},
    {text: 'ANNUALLY', value: 'ANNUALLY'}
  ];

  constructor(private assetMaintenanceProceduresApiService: MaintenanceProceduresApiService,
              private permissionService: PermissionService,
              private loggerService: LoggerService,
              private loginService: LoginService) { }

  public ngOnInit() {
    this.getAllLookups();
    this.canCreate = this.permissionService.checkElements(this.createElement);
    this.canEdit = this.permissionService.checkElements(this.editElement);
  }

  public trackLookups(index: number, record: FrequencyRef) {
    return record.id;
  }

  public isEditingThisRow(record: FrequencyRef): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: FrequencyRef): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new FrequencyRef(obj));
  }

  public saveClicked(lookup: FrequencyRef): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.getAllFrequencyRefs()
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

  public dataDisplayUpdated(data: FrequencyRef[]): void {
      this.lookups = data || [];
  }

  public setDeletionLookup(lookup: FrequencyRef) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new FrequencyRef();
    }
  }

  private deleteLookup(record: FrequencyRef) {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.deleteFrequency(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }


  public saveLookup(lookup: FrequencyRef): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.updateFrequency(lookup)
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
    this.lookup = new FrequencyRef();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.addFrequency(this.lookup)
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

  public canEditByManagedByNode(lookup: FrequencyRef) {
    if (lookup.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id) {
      return true;
    } else {
      return false;
    }
  }


}
