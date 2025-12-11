import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {SpaceManagementLookupService} from '../../../../services/space-management-lookup.service';
import {SpaceType} from '../../models/space-type.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceCode} from '../../../../space/models/space-code.model';
import {ElementConstants} from '../../../../../../constants';


@Component({
  selector: 'lc-room-type',
  templateUrl: './space-type.component.html'
})
export class SpaceTypeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Space Type';
  public loadingData: boolean = false;
  public lookups: Array<SpaceType>;
  public editLookups: Array<SpaceType>;
  public editRow: SpaceType = null;
  public lookup: SpaceType = null;
  public lookupForDeletion: SpaceType = new SpaceType();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public spaceTypePagingSelections: Array<number> = [25, 50, 100, 200, 500];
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
    title: 'Space Types',
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'spaceCodeList', label: 'Subtypes', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Subtypes', fieldName: 'spaceCodeList'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'spaceTypeLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(public spaceManagementLookupService: SpaceManagementLookupService,
              private loginService: LoginService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.getAllLookups();
  }

  public populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: SpaceType[]): void {
    this.lookups = data || [];
  }

  public trackLookups(index: number, record: SpaceType) {
    return record.id;
  }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public isEditingThisRow(record: SpaceType): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public setSpaceCodeList(record: SpaceType) {
    record.spaceCodeList = '';
    const semiColonChar = '; ';
    if (record.subtypes) {
      for (let i: number = 0; i < record.subtypes.length; i++) {
        record.spaceCodeList = record.spaceCodeList + record.subtypes[i].code + ' - ' + record.subtypes[i].description + semiColonChar;
      }
    }
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: SpaceType): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new SpaceType(obj));
  }

  public saveClicked(lookup: SpaceType): void {
    this.saveLookup(lookup);
  }

  public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
  }

  public getAllLookups(): void {
    this.loadingData = true;
    this.spaceManagementLookupService.getAllRoomTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public setDeletionLookup(lookup: SpaceType) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new SpaceType();
    }
  }

  public deleteLookup(record: SpaceType) {
    this.loadingData = true;
    this.spaceManagementLookupService.deleteRoomType(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: SpaceType): void {
    this.loadingData = true;
    this.spaceManagementLookupService.saveRoomType(lookup)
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
    this.lookup = new SpaceType();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.spaceManagementLookupService.createNewRoomType(this.lookup)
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

  public setSpaceCodes(spaceCode: any): void {
    if (typeof spaceCode === 'string') {
      for (let i: number = 0; this.spaceManagementLookupService.spaceCodeOptions.length; i++) {
        const selectedSpaceCodeStr: string = this.spaceManagementLookupService.spaceCodeOptions[i].code;
        if (selectedSpaceCodeStr === spaceCode) {
          spaceCode = this.spaceManagementLookupService.spaceCodeOptions[i];
          break;
        }
      }
    }

    if (!this.utilService.isNullOrEmpty(this.spaceManagementLookupService.listOfSpaceCodes)) {
      for (let i: number = 0; i < this.spaceManagementLookupService.listOfSpaceCodes.length; i++) {
         if ( this.spaceManagementLookupService.listOfSpaceCodes[i].code === spaceCode.code) {
           const code: SpaceCode = new SpaceCode();
           code.code = this.spaceManagementLookupService.listOfSpaceCodes[i].code;
           code.description = this.spaceManagementLookupService.listOfSpaceCodes[i].description;
           this.lookup.subtypes.push(spaceCode);
         }
      }
    }
  }

}
