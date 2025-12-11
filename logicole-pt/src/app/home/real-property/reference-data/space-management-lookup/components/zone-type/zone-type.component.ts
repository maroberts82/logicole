import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {SpaceManagementLookupService} from '../../../../services/space-management-lookup.service';
import {ZoneType} from '../../models/zone-type.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-zone-type',
  templateUrl: './zone-type.component.html'
})
export class ZoneTypeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Zone Type';
  public loadingData: boolean = false;
  public lookups: Array<ZoneType>;
  public editLookups: Array<ZoneType>;
  public editRow: ZoneType = null;
  public lookup: ZoneType = null;
  public lookupForDeletion: ZoneType = new ZoneType();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public zoneTypePagingSelections: Array<number> = [25, 50, 100, 200, 500];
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
    title: 'Zone Types',
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'zoneTypeLookups',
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

  public dataDisplayUpdated(data: ZoneType[]): void {
    this.lookups = data || [];
  }

  public trackLookups(index: number, record: ZoneType) {
    return record.id;
  }

  public isEditingThisRow(record: ZoneType): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: ZoneType): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new ZoneType(obj));
  }

  public saveClicked(lookup: ZoneType): void {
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
    this.spaceManagementLookupService.getAllZoneTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public setDeletionLookup(lookup: ZoneType) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new ZoneType();
    }
  }

  public deleteLookup(record: ZoneType) {
    this.loadingData = true;
    this.spaceManagementLookupService.deleteZoneType(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }


  public saveLookup(lookup: ZoneType): void {
    this.loadingData = true;
    this.spaceManagementLookupService.saveZoneType(lookup)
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
    this.lookup = new ZoneType();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.spaceManagementLookupService.createNewZoneType(this.lookup)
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
