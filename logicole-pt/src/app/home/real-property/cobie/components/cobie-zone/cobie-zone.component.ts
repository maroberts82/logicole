import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {COBieZoneImportSummary} from '../../models/cobie-zone-import-summary.model';
import {ElementConstants} from '../../../../../constants';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';
import {SpaceLookupApiService} from '../../../services/space-lookup-api.service';
import {SpaceApiService} from '../../../services/space-api.service';
import {cloneDeep} from 'lodash';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-cobie-zone',
  templateUrl: './cobie-zone.component.html'
})
export class COBieZoneComponent implements OnInit, OnDestroy {

  @Input() public cobieFileImport: COBieFileImport;
  @Output() public toggleEditMode: EventEmitter<boolean> = new EventEmitter();

  @ViewChild('cobieZoneImportForm') public cobieZoneImportForm: NgForm;

  public isEditing: boolean;
  public isLoading: boolean = false;

  public editRow: COBieZoneImportSummary = null;

  public zoneTypeList: Array<string> = [];
  public roomNumberList: Array<string> = [];

  public allCobieZoneImportSummaries: Array<COBieZoneImportSummary> = [];
  public displayedCobieZoneImportSummaries: Array<COBieZoneImportSummary> = [];
  public originalCobieZoneImportSummaries: Array<COBieZoneImportSummary> = [];

  @ViewChild('cobieZoneImportWrapper', {static: true})
  public cobieZoneImportWrapper: LcDataWrapperComponent;
  public cobieZoneImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieZoneImportWrapper',
    title: 'Zones',
    isInnerObject: true,
    dataFields: [
      {name: 'zoneName', label: 'Zone Name', sortable: true, filterable: true, exportable: true},
      {name: 'zoneCategory', label: 'Zone Type', sortable: true, filterable: true, exportable: true},
      {name: 'spaceNames', label: 'Room Numbers', sortable: true, filterable: true, exportable: true},
      {name: 'zoneDescription', label: 'Zone Description', sortable: true, filterable: true, exportable: true},
      {name: 'zoneDescription', label: 'Zone Description', sortable: true, filterable: true, exportable: true},
      {name: 'processErrorMessage', label: 'Process Error Message', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieZoneImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public canShowEditZones: boolean = false;
  public canShowProcessZones: boolean = false;
  public canShowDeleteZones: boolean = false;
  public canShowFindDuplicateZones: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private processZonesHeaderButton: LcHeaderButton = {
    text: 'Process',
    actionId: 'processZones',
    icon: 'fas fa-plus'
  };

  private deleteZonesHeaderButton: LcHeaderButton = {
    text: 'Delete',
    actionId: 'deleteZones',
    icon: 'fas fa-trash'
  };

  private findDuplicateZonesHeaderButton: LcHeaderButton = {
    text: 'Scan For Duplicates',
    actionId: 'findDuplicateZones',
    icon: 'fas fa-search'
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private spaceApiService: SpaceApiService,
              private spaceLookupApiService: SpaceLookupApiService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.canShowAdvancedOptions();
    this.loadCOBieZoneImports();
    this.loadZoneTypes();
    this.loadRoomNumbers();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCOBieZoneImports(): void {
    if (this.cobieFileImport) {
      this.isLoading = true;
      this.cobieApiService.getCOBieZoneImportSummariesByFileImportId(this.cobieFileImport.id)
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.allCobieZoneImportSummaries = response;
            this.cobieZoneImportWrapper.populateDataList(this.allCobieZoneImportSummaries);
          }
        );
    }
  }

  public loadZoneTypes(): void {
    this.spaceLookupApiService.getAllZoneType()
      .pipe(takeUntil(this.destroy$))
      .subscribe(zoneTypes => {
        this.zoneTypeList = [];
        for (let i: number = 0; i < zoneTypes.length; i++) {
          this.zoneTypeList.push(zoneTypes[i].name);
        }
        this.zoneTypeList.sort();
        this.setZoneType();
      });
  }

  public loadRoomNumbers(): void {
    if (this.cobieFileImport) {
      this.spaceApiService.getRoomsByFacilityId(this.cobieFileImport.facilityRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(rooms => {
          this.roomNumberList = [];
          for (let i: number = 0; i < rooms.length; i++) {
            this.roomNumberList.push(rooms[i].identifier);
          }
          this.roomNumberList.sort();
        });
    }
  }

  public isEditingThisRow(record: COBieZoneImportSummary): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null || this.isEditing;
  }

  public editZone(cobieZoneImportSummary: COBieZoneImportSummary): void {
    this.editRow = cobieZoneImportSummary;
    this.originalCobieZoneImportSummaries = cloneDeep(this.allCobieZoneImportSummaries);
    this.setEditing(true);
    this.toggleEditMode.emit(true);
  }

  public cancelZone(): void {
    this.allCobieZoneImportSummaries = this.originalCobieZoneImportSummaries;
    this.setEditing(false);
    this.toggleEditMode.emit(false);
    this.cobieZoneImportWrapper.populateDataList(this.allCobieZoneImportSummaries);
  }

  public saveZone(cobieZoneImportSummary: COBieZoneImportSummary): void {
    if (this.cobieZoneImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cobieZoneImportForm));
    } else {
      this.saveCOBieZoneImport(cobieZoneImportSummary);
      this.setEditing(false);
      this.toggleEditMode.emit(false);
    }
  }

  public allDataUpdated(data: COBieZoneImportSummary[]): void {
    this.allCobieZoneImportSummaries = data || [];
  }

  public dataDisplayUpdated(data: COBieZoneImportSummary[]): void {
    this.displayedCobieZoneImportSummaries = data || [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'processZones':
        this.processCOBieZoneImports();
        break;
      case 'deleteZones':
        this.deleteCOBieZoneImports();
        break;
      case 'findDuplicateZones':
        this.findDuplicateCOBieZoneImports();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i: number = 0; i < this.allCobieZoneImportSummaries.length; i++) {
      this.allCobieZoneImportSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.cobieZoneImportWrapper.populateDataList(this.allCobieZoneImportSummaries);
  }

  public setEditing(value: boolean): void {
    if (this.isEditing !== value) {
      this.isEditing = value;
      if (value) {
        if (this.canShowProcessZones || this.canShowDeleteZones || this.canShowFindDuplicateZones) {
          this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      } else {
        this.editRow = null;
        if (this.canShowProcessZones || this.canShowDeleteZones || this.canShowFindDuplicateZones) {
          this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      }
    }
  }

  private canShowAdvancedOptions(): void {
    this.canShowEditZones = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ZONE_SAVE);
    this.canShowProcessZones = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ZONE_PROCESS);
    this.canShowDeleteZones = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ZONE_DELETE);
    this.canShowFindDuplicateZones = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ZONE_FIND_DUPLICATES);

    if (this.canShowProcessZones || this.canShowDeleteZones || this.canShowFindDuplicateZones) {
      this.cobieZoneImportWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = true;
    this.toggleEditMode.emit(this.isEditing);

    if (this.canShowProcessZones) {
      this.addHeaderButton(this.processZonesHeaderButton);
    }
    if (this.canShowDeleteZones) {
      this.addHeaderButton(this.deleteZonesHeaderButton);
    }
    if (this.canShowFindDuplicateZones) {
      this.addHeaderButton(this.findDuplicateZonesHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = false;
    this.toggleEditMode.emit(this.isEditing);

    this.removeHeaderButton(this.processZonesHeaderButton);
    this.removeHeaderButton(this.deleteZonesHeaderButton);
    this.removeHeaderButton(this.findDuplicateZonesHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieZoneImportWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieZoneImportWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private setZoneType(): void {
    for (let i: number = 0; i < this.allCobieZoneImportSummaries.length; i++) {
      const cobieZoneImportSummary: COBieZoneImportSummary = this.allCobieZoneImportSummaries[i];

      if (cobieZoneImportSummary.zoneCategory != null && this.zoneTypeList.length > 0) {
        let foundMatch: boolean = false;
        for (let i: number = 0; i < this.zoneTypeList.length; i++) {
          const zoneType: string = this.zoneTypeList[i];
          if (zoneType.toUpperCase() === cobieZoneImportSummary.zoneCategory.toUpperCase()) {
            cobieZoneImportSummary.zoneCategory = zoneType;
            foundMatch = true;
          }
        }

        if (!foundMatch) {
          cobieZoneImportSummary.zoneCategory = null;
        }
      }
    }
  }

  private saveCOBieZoneImport(cobieZoneImportSummary: COBieZoneImportSummary): void {
    this.cobieApiService.saveCOBieZoneImportSummary(cobieZoneImportSummary)
      .pipe(
        finalize(() => {
          this.loadCOBieZoneImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Zone import record successfully saved.');
      });
  }

  private processCOBieZoneImports(): void {
    const selectedCobieZoneImportIds: string[] = this.getSelectedCOBieZoneImportIds();

    if (selectedCobieZoneImportIds.length > 0) {
      this.cobieApiService.processCOBieZoneImports(selectedCobieZoneImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieZoneImports();
          }),
          takeUntil(this.destroy$))
        .subscribe((successes) => {
          if (successes === selectedCobieZoneImportIds.length) {
            this.notificationService.successMsg('All selected zone records have been queued for processing. Press the refresh button to check status.');
          } else {
            this.notificationService.errorMsg('Some records could not be processed. See table for details.');
          }
        });
    } else {
      this.notificationService.errorMsg('Please select at least one zone.');
    }
  }

  private deleteCOBieZoneImports(): void {
    const selectedCobieZoneImportIds: string[] = this.getSelectedCOBieZoneImportIds();

    if (selectedCobieZoneImportIds.length > 0) {
      this.cobieApiService.deleteCOBieZoneImports(selectedCobieZoneImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieZoneImports();
          }),
          takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('All selected zone records have been queued for deletion. Press the refresh button to check status.');
        });
    } else {
      this.notificationService.errorMsg('Please select at least one zone.');
    }
  }

  private findDuplicateCOBieZoneImports(): void {
    this.cobieApiService.findDuplicateCOBieZoneImportsByFileImportId(this.cobieFileImport.id)
      .pipe(
        finalize(() => {
          this.loadCOBieZoneImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('All zone records have been queued for finding duplicates. Press the refresh button to check status.');
      });
  }

  private getSelectedCOBieZoneImportIds(): string[] {
    const selectedCobieZoneImportIds: string[] = [];
    for (let i: number = 0; i < this.allCobieZoneImportSummaries.length; i++) {
      const cobieZoneImportSummary: COBieZoneImportSummary = this.allCobieZoneImportSummaries[i];
      if (cobieZoneImportSummary.selected) {
        selectedCobieZoneImportIds.push(cobieZoneImportSummary.id);
      }
    }

    return selectedCobieZoneImportIds;
  }
}
