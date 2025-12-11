import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {ComponentSubtype} from '../../models/component-subtype.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {MeasurementUnit} from '../../models/measurement-unit.model';
import {val} from '@uirouter/core';

@Component({
  selector: 'lc-component-sub-type',
  templateUrl: './component-sub-type.component.html'
})
export class ComponentSubtypeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Component Subtype';
  public loadingData: boolean = false;
  public lookups: Array<ComponentSubtype>;
  public editLookups: Array<ComponentSubtype>;
  public editRow: ComponentSubtype = null;
  public lookup: ComponentSubtype = null;
  public lookupForDeletion: ComponentSubtype = new ComponentSubtype();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public componentSubTypePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_SECTIONS_UPDATE;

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
    title: 'Component Subtype',
    dataFields: [
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'measurementUnit', label: 'Measurement Unit', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true }
    ],
    exportSettings: {
      columns: [
        {header: 'Description', fieldName: 'description'},
        {header: 'Measurement Unit', fieldName: 'measurementUnit'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'componentSubtypeLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  public measurementUnitCollection: Array<any> = Object
    .keys(MeasurementUnit)
    .map(key => ({
      text: key,
      value: MeasurementUnit[key]
    }));

  constructor(private sectionsLookupService: SectionsLookupService,
              private loginService: LoginService) {
  }

  public ngOnInit() {
    this.getAllLookups();
  }

  public  populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: ComponentSubtype[]): void {
    this.lookups = data || [];
  }

  public trackLookups(index: number, record: ComponentSubtype) {
    return record.id;
  }

  public isEditingThisRow(record: ComponentSubtype): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: ComponentSubtype): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new ComponentSubtype(obj));
  }

  public saveClicked(lookup: ComponentSubtype): void {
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
    this.sectionsLookupService.getAllComponentSubtypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public setDeletionLookup(lookup: ComponentSubtype) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new ComponentSubtype();
    }
  }

  public deleteLookup(record: ComponentSubtype) {
    this.loadingData = true;
    this.sectionsLookupService.deleteComponentSubtype(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: ComponentSubtype) {
    this.loadingData = true;
    this.sectionsLookupService.updateComponentSubtype(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.getAllLookups();
        this.loadingData = false;
      });
  }
  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLookup() {
    this.lookup = new ComponentSubtype();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.sectionsLookupService.createNewComponentSubtype(this.lookup)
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
}
