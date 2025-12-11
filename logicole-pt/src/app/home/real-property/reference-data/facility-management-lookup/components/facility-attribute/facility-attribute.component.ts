import {Component, OnInit, OnDestroy, ViewChild} from '@angular/core';
import {ElementConstants} from '../../../../../../constants';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {Subject} from 'rxjs';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {LoginService, NotificationService} from '../../../../../../services/core';
import {takeUntil} from 'rxjs/operators';
import {FacilityAttribute} from '../../../../models/facility-attribute.model';

@Component({
  selector: 'lc-facility-attribute',
  templateUrl: './facility-attribute.component.html'
})
export class FacilityAttributeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Facility Attribute';
  public loadingData: boolean = false;
  public lookups: Array<FacilityAttribute>;
  public editLookups: Array<FacilityAttribute>;
  public editRow: FacilityAttribute = null;
  public lookup: FacilityAttribute = null;
  public lookupForDeletion: FacilityAttribute = new FacilityAttribute();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public facilityAttributePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_FACILITY_MANAGEMENT_UPDATE;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };


  @ViewChild('facilityAttributeLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Facility Attribute',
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
      fileName: 'facilityAttributeLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };


  constructor(private realPropertyLookupApiService: RealPropertyLookupApiService,
              private loginService: LoginService,
              private notificationService: NotificationService) {

  }

  public ngOnInit() {
    this.getAllLookups();
  }

  public trackLookups(index: number, record: FacilityAttribute) {
    return record.id;
  }

  public isEditingThisRow(record: FacilityAttribute): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: FacilityAttribute): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new FacilityAttribute(obj));
  }

  public saveClicked(lookup: FacilityAttribute): void {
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
    this.realPropertyLookupApiService.getFacilityAttributes()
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

  public dataDisplayUpdated(data: FacilityAttribute[]): void {
    this.lookups = data || [];
  }

  public setDeletionLookup(lookup: FacilityAttribute) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new FacilityAttribute();
    }
  }

  public deleteLookup(record: FacilityAttribute) {
    this.loadingData = true;
    this.realPropertyLookupApiService.deleteFacilityAttribute(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: FacilityAttribute): void {
    this.loadingData = true;
    this.realPropertyLookupApiService.saveFacilityAttribute(lookup)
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
    this.lookup = new FacilityAttribute();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.realPropertyLookupApiService.createFacilityAttribute(this.lookup)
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


}
