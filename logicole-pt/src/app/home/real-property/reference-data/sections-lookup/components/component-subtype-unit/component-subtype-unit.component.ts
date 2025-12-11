import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {LoginService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {ComponentSubtypeUnit} from '../../models/component-subtype-unit.model';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-component-subtype-unit',
  templateUrl: './component-subtype-unit.component.html'
})
export class ComponentSubtypeUnitComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Component Subtype Unit';
  public loadingData: boolean = false;
  public lookups: Array<ComponentSubtypeUnit>;
  public editLookups: Array<ComponentSubtypeUnit>;
  public editRow: ComponentSubtypeUnit = null;
  public lookup: ComponentSubtypeUnit = null;
  public lookupForDeletion: ComponentSubtypeUnit = new ComponentSubtypeUnit();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public paintTypePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editPermission: boolean;
  public currentUserNodeRefId: string = '';

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('lookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Component Subtype Unit',
    dataFields: [
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Code', fieldName: 'code'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'componentSubtypeUnits',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private sectionsLookupService: SectionsLookupService,
              private loginService: LoginService,
              private permissionService: PermissionService) { }

  public ngOnInit(): void {
    this.currentUserNodeRefId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
    this.editPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REFERENCE_DATA_SECTIONS_UPDATE);
    this.getAllLookups();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: ComponentSubtypeUnit[]): void {
    this.lookups = data || [];
  }

  public trackLookups(index: number, record: ComponentSubtypeUnit) {
    return record.id;
  }

  public isEditingThisRow(record: ComponentSubtypeUnit): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: ComponentSubtypeUnit): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new ComponentSubtypeUnit(obj));
  }

  public saveClicked(lookup: ComponentSubtypeUnit): void {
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
    this.sectionsLookupService.getAllComponentSubtypeUnits()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public setDeletionLookup(lookup: ComponentSubtypeUnit) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new ComponentSubtypeUnit();
    }
  }

  public deleteLookup(record: ComponentSubtypeUnit) {
    this.loadingData = true;
    this.sectionsLookupService.deleteComponentSubtypeUnit(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: ComponentSubtypeUnit) {
    this.loadingData = true;
    this.sectionsLookupService.updateComponentSubtypeUnit(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public addLookup() {
    this.lookup = new ComponentSubtypeUnit();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.sectionsLookupService.createComponentSubtypeUnit(this.lookup)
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
    return `Are you sure you want to delete ${this.lookupForDeletion.code} - ${this.lookupForDeletion.description}`;
  }

}
