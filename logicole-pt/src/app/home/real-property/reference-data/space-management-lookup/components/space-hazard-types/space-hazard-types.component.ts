import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {SpaceManagementLookupService} from '../../../../services/space-management-lookup.service';
import {SpaceHazardType} from '../../models/space-hazard-type.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-space-hazard-types',
  templateUrl: './space-hazard-types.component.html'
})
export class SpaceHazardTypesComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Space Hazard Type';
  public loadingData: boolean = false;
  public lookups: Array<SpaceHazardType>;
  public editLookups: Array<SpaceHazardType>;
  public editRow: SpaceHazardType = null;
  public lookup: SpaceHazardType = null;
  public lookupForDeletion: SpaceHazardType = new SpaceHazardType();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public spaceHazardTypesPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_SPACE_MANAGEMENT_UPDATE;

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
    title: 'Space Hazards',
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
      fileName: 'spaceHazardTypeLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private spaceManagementLookupService: SpaceManagementLookupService,
              private loginService: LoginService) { }

  public ngOnInit() {
    this.getAllLookups();
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: SpaceHazardType[]): void {
    this.lookups = data || [];
  }

  public trackLookups(index: number, record: SpaceHazardType) {
    return record.id;
  }

  public isEditingThisRow(record: SpaceHazardType): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: SpaceHazardType): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new SpaceHazardType(obj));
  }

  public saveClicked(lookup: SpaceHazardType): void {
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
    this.spaceManagementLookupService.getAllSpaceHazardTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public setDeletionLookup(lookup: SpaceHazardType) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new SpaceHazardType();
    }
  }

  public deleteLookup(record: SpaceHazardType) {
    this.loadingData = true;
    this.spaceManagementLookupService.deleteSpaceHazardType(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: SpaceHazardType): void {
    this.loadingData = true;
    this.spaceManagementLookupService.saveSpaceHazardType(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLookup() {
    this.lookup = new SpaceHazardType();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.spaceManagementLookupService.createNewSpaceHazardType(this.lookup)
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
