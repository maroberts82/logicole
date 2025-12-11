import {Component, OnDestroy, OnInit, ViewChild, ElementRef} from '@angular/core';
import {Subject} from 'rxjs';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {RegulatoryComplianceAction} from '../../../maintenance-procedures/models/regulatory-compliance-action.model';
import {LoginService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-assembly-category',
  templateUrl: './regulatory-compliance-action.component.html'
})
export class RegulatoryComplianceActionComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Regulatory Compliance Action';
  public loadingData: boolean = false;
  public lookups: Array<RegulatoryComplianceAction>;
  public editLookups: Array<RegulatoryComplianceAction>;
  public editRow: RegulatoryComplianceAction = null;
  public lookup: RegulatoryComplianceAction = null;
  public lookupForDeletion: RegulatoryComplianceAction = new RegulatoryComplianceAction();
  public lookupTitleText = `Add ${this.lookupTypeText}`;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('lookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;
  @ViewChild('lookupWrapper', { read: ElementRef, static: true })
  public lookupWrapperElement: ElementRef;
  public lookupWrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Regulatory Compliance Action',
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
      fileName: 'assemblyCategoryLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  public hasCreatePermission: boolean;
  public hasEditPermission: boolean;

  constructor(private assetMaintenanceProceduresApiService: MaintenanceProceduresApiService,
              private permissionService: PermissionService,
              private loginService: LoginService) { }

  public ngOnInit() {
    this.getAllLookups();
    this.hasCreatePermission = this.permissionService.checkElements('asset-maintenance-procedure-lookups-create');
    this.hasEditPermission = this.permissionService.checkElements('asset-maintenance-procedure-lookups-edit');
  }

  public trackLookups(index: number, record: RegulatoryComplianceAction) {
    return record.id;
  }

  public isEditingThisRow(record: RegulatoryComplianceAction): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: RegulatoryComplianceAction): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new RegulatoryComplianceAction(obj));
  }

  public saveClicked(lookup: RegulatoryComplianceAction): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.getRegulatoryComplianceActions()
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

  public dataDisplayUpdated(data: RegulatoryComplianceAction[]): void {
     this.lookups = data || [];
  }

  public setDeletionLookup(lookup: RegulatoryComplianceAction) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new RegulatoryComplianceAction();
    }
  }

  public deleteLookup(record: RegulatoryComplianceAction) {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.deleteRegulatoryComplianceAction(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }


  public saveLookup(lookup: RegulatoryComplianceAction): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.updateRegulatoryComplianceAction(lookup)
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
    this.lookup = new RegulatoryComplianceAction();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.addRegulatoryComplianceAction(this.lookup)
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


}
