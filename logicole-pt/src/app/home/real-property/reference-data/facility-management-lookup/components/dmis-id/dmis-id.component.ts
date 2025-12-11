import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService, NotificationService} from '@lc-services/*';
import {DmisId} from '../../../../models/dmis-id.model';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-dmis-id',
  templateUrl: './dmis-id.component.html'
})
export class DmisIdComponent implements OnInit, OnDestroy {
  public lookupTypeText = 'DMIS ID';
  public isLoading: boolean = false;
  public allLookups: Array<DmisId>;
  public displayLookups: Array<DmisId> = [];
  public editLookups: Array<DmisId> = [];
  public editRow: DmisId = null;
  public lookup: DmisId = null;
  public lookupForDeletion: DmisId = new DmisId();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public dmisIdPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public yesNoList: Array<string> = ['Y', 'N'];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_FACILITY_MANAGEMENT_UPDATE;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('dmisIdLookupWrapper', {static: true})
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'DMIS IDs',
    dataFields: [
      {name: 'dmisId', label: 'DMIS ID', sortable: true, filterable: true, exportable: true},
      {name: 'facilityTypeCode', label: 'Facility Type Code', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'dmisParentId', label: 'DMIS Parent ID', sortable: true, filterable: true, exportable: true},
      {name: 'authorizedTricareEnrollSiteInd', label: 'Authorized TRICARE Enrollment Site', sortable: true, filterable: true, exportable: true},
      {name: 'dhpCodeInd', label: 'DHP Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'dmisIds',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private realPropertyLookupApiService: RealPropertyLookupApiService,
              private loginService: LoginService,
              private notificationService: NotificationService) {

  }

  public ngOnInit() {
    this.getAllLookups();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllLookups(): void {
    this.isLoading = true;
    this.realPropertyLookupApiService.getAllDmis()
      .pipe(
        finalize(() => {
          this.isLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.allLookups = lookups;
        this.lookupWrapperComponent.populateDataList(this.allLookups);
      });
  }

  public createLookup(): void {
    this.realPropertyLookupApiService.createDmis(this.lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('DMIS ID successfully created.');
        this.lookup = null;
        this.getAllLookups();
      });
  }

  public updateLookup(lookup: DmisId): void {
    this.realPropertyLookupApiService.saveDmis(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('DMIS ID successfully saved.');
        this.editRow = null;
        this.editLookups = null;
        this.getAllLookups();
      });
  }

  public deleteLookup(record: DmisId): void {
    this.realPropertyLookupApiService.deleteDmis(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('DMIS ID successfully deleted.');
        this.getAllLookups();
      });
  }

  public dataDisplayUpdated(data: DmisId[]): void {
    this.displayLookups = data || [];
  }

  public trackLookups(index: number, record: DmisId) {
    return record.id;
  }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public addLookup(): void {
    this.lookup = new DmisId();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public cancelSaveNewLookup(): void {
    this.lookup = null;
  }

  public isEditingThisRow(record: DmisId): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: DmisId): void {
    this.editRow = record;
    this.editLookups = this.allLookups.map(obj => new DmisId(obj));
  }

  public saveClicked(lookup: DmisId): void {
    this.updateLookup(lookup);
  }

  public cancelClicked(): void {
    this.allLookups = this.editLookups;
    this.editRow = null;
  }

  public setDeletionLookup(lookup: DmisId): void {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value): void {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new DmisId();
    }
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.lookupForDeletion.dmisId}?`;
  }
}
