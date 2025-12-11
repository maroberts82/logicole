import {Component, OnDestroy, OnInit, ViewChild, ElementRef} from '@angular/core';
import {Subject} from 'rxjs';
import {MaintenanceProceduresApiService} from '../../../maintenance-procedures/services/maintenance-procedures-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {RegulatoryComplianceCode} from '../../../maintenance-procedures/models/regulatory-compliance-code.model';
import {LoginService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-assembly-category',
  templateUrl: './regulatory-compliance-code.component.html'
})
export class RegulatoryComplianceCodeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Regulatory Compliance Code';
  public loadingData: boolean = false;
  public lookups: Array<RegulatoryComplianceCode>;
  public editLookups: Array<RegulatoryComplianceCode>;
  public editRow: RegulatoryComplianceCode = null;
  public lookup: RegulatoryComplianceCode = null;
  public lookupForDeletion: RegulatoryComplianceCode = new RegulatoryComplianceCode();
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
    title: 'Regulatory Compliance Code',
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

  public trackLookups(index: number, record: RegulatoryComplianceCode) {
    return record.id;
  }

  public isEditingThisRow(record: RegulatoryComplianceCode): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: RegulatoryComplianceCode): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new RegulatoryComplianceCode(obj));
  }

  public saveClicked(lookup: RegulatoryComplianceCode): void {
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
    this.assetMaintenanceProceduresApiService.getRegulatoryComplianceCodes()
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

  public dataDisplayUpdated(data: RegulatoryComplianceCode[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: RegulatoryComplianceCode) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new RegulatoryComplianceCode();
    }
  }

  public deleteLookup(record: RegulatoryComplianceCode) {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.deleteRegulatoryComplianceCode(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }


  public saveLookup(lookup: RegulatoryComplianceCode): void {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.updateRegulatoryComplianceCode(lookup)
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
    this.lookup = new RegulatoryComplianceCode();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.assetMaintenanceProceduresApiService.addRegulatoryComplianceCode(this.lookup)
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
