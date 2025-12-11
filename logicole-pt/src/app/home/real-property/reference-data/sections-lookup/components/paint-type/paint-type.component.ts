import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {PaintType} from '../../models/paint-type.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-paint-type',
  templateUrl: './paint-type.component.html'
})
export class PaintTypeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Paint Type';
  public loadingData: boolean = false;
  public lookups: Array<PaintType>;
  public editLookups: Array<PaintType>;
  public editRow: PaintType = null;
  public lookup: PaintType = null;
  public lookupForDeletion: PaintType = new PaintType();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public paintTypePagingSelections: Array<number> = [25, 50, 100, 200, 500];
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
    title: 'Paint Type',
    dataFields: [
      {name: 'type', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Type', fieldName: 'type'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'paintTypeLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private sectionsLookupService: SectionsLookupService,
              private loginService: LoginService) {
  }

  public ngOnInit() {
    this.getAllLookups();
  }

  public  populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: PaintType[]): void {
    this.lookups = data || [];
  }

  public trackLookups(index: number, record: PaintType) {
    return record.id;
  }

  public isEditingThisRow(record: PaintType): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: PaintType): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new PaintType(obj));
  }

  public saveClicked(lookup: PaintType): void {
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
    this.sectionsLookupService.getAllPaintTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public setDeletionLookup(lookup: PaintType) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new PaintType();
    }
  }

  public deleteLookup(record: PaintType) {
    this.loadingData = true;
    this.sectionsLookupService.deletePaintType(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: PaintType) {
    this.loadingData = true;
    this.sectionsLookupService.updatePaintType(lookup)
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
    this.lookup = new PaintType();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.sectionsLookupService.createNewPaintType(this.lookup)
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
    return `Are you sure you want to delete ${this.lookupForDeletion.type}`;
  }
}

