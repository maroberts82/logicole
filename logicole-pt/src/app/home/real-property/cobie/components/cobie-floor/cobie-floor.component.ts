import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {ElementConstants} from '../../../../../constants';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../../services/permission.service';
import {COBieFloorImportSummary} from '../../models/cobie-floor-import-summary.model';
import {NotificationService} from '../../../../../services/core';
import {cloneDeep} from 'lodash';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-cobie-floor',
  templateUrl: './cobie-floor.component.html'
})
export class COBieFloorComponent implements OnInit, OnDestroy {

  @Input() public cobieFileImport: COBieFileImport;
  @Output() public toggleEditMode: EventEmitter<boolean> = new EventEmitter();

  @ViewChild('cobieFloorImportForm') public cobieFloorImportForm: NgForm;

  public isEditing: boolean;
  public isLoading: boolean = false;

  public editRow: COBieFloorImportSummary = null;

  public allCobieFloorImportSummaries: Array<COBieFloorImportSummary> = [];
  public displayedCobieFloorImportSummaries: Array<COBieFloorImportSummary> = [];
  public originalCobieFloorImportSummaries: Array<COBieFloorImportSummary> = [];

  @ViewChild('cobieFloorImportWrapper', {static: true})
  public cobieFloorImportWrapper: LcDataWrapperComponent;
  public cobieFloorImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieFloorImportWrapper',
    title: 'Floors',
    isInnerObject: true,
    dataFields: [
      {name: 'cobieFloorName', label: 'Floor Number', sortable: true, filterable: true, exportable: true},
      {name: 'floorDescription', label: 'Floor Description', sortable: true, filterable: true, exportable: true},
      {name: 'floorHeight', label: 'Floor Height', sortable: true, filterable: true, exportable: true},
      {name: 'floorElevation', label: 'Floor Elevation', sortable: true, filterable: true, exportable: true},
      {name: 'processErrorMessage', label: 'Process Error Message', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieFloorImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public canShowEditFloors: boolean = false;
  public canShowProcessFloors: boolean = false;
  public canShowDeleteFloors: boolean = false;
  public canShowFindDuplicateFloors: boolean = false;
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

  private processFloorsHeaderButton: LcHeaderButton = {
    text: 'Process',
    actionId: 'processFloors',
    icon: 'fas fa-plus'
  };

  private deleteFloorsHeaderButton: LcHeaderButton = {
    text: 'Delete',
    actionId: 'deleteFloors',
    icon: 'fas fa-trash'
  };

  private findDuplicateFloorsHeaderButton: LcHeaderButton = {
    text: 'Scan For Duplicates',
    actionId: 'findDuplicateFloors',
    icon: 'fas fa-search'
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.canShowAdvancedOptions();
    this.loadCOBieFloorImports();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCOBieFloorImports(): void {
    if (this.cobieFileImport) {
      this.isLoading = true;
      this.cobieApiService.getCOBieFloorImportSummariesByFileImportId(this.cobieFileImport.id)
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.allCobieFloorImportSummaries = response;
            this.cobieFloorImportWrapper.populateDataList(this.allCobieFloorImportSummaries);
          }
        );
    }
  }

  public isEditingThisRow(record: COBieFloorImportSummary): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null || this.isEditing;
  }

  public editFloor(cobieFloorImportSummary: COBieFloorImportSummary): void {
    this.editRow = cobieFloorImportSummary;
    this.originalCobieFloorImportSummaries = cloneDeep(this.allCobieFloorImportSummaries);
    this.setEditing(true);
    this.toggleEditMode.emit(true);
  }

  public cancelFloor(): void {
    this.allCobieFloorImportSummaries = this.originalCobieFloorImportSummaries;
    this.setEditing(false);
    this.toggleEditMode.emit(false);
    this.cobieFloorImportWrapper.populateDataList(this.allCobieFloorImportSummaries);
  }

  public saveFloor(cobieFloorImportSummary: COBieFloorImportSummary): void {
    if (this.cobieFloorImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cobieFloorImportForm));
    } else {
      this.saveCOBieFloorImport(cobieFloorImportSummary);
      this.setEditing(false);
      this.toggleEditMode.emit(false);
    }
  }

  public allDataUpdated(data: COBieFloorImportSummary[]): void {
    this.allCobieFloorImportSummaries = data || [];
  }

  public dataDisplayUpdated(data: COBieFloorImportSummary[]): void {
    this.displayedCobieFloorImportSummaries = data || [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'processFloors':
        this.processCOBieFloorImports();
        break;
      case 'deleteFloors':
        this.deleteCOBieFloorImports();
        break;
      case 'findDuplicateFloors':
        this.findDuplicateCOBieFloorImports();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i: number = 0; i < this.allCobieFloorImportSummaries.length; i++) {
      this.allCobieFloorImportSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.cobieFloorImportWrapper.populateDataList(this.allCobieFloorImportSummaries);
  }

  public setEditing(value: boolean): void {
    if (this.isEditing !== value) {
      this.isEditing = value;

      if (value) {
        if (this.canShowProcessFloors || this.canShowDeleteFloors || this.canShowFindDuplicateFloors) {
          this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      } else {
        this.editRow = null;

        if (this.canShowProcessFloors || this.canShowDeleteFloors || this.canShowFindDuplicateFloors) {
          this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      }
    }
  }

  private canShowAdvancedOptions(): void {
    this.canShowEditFloors = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_FLOOR_SAVE);
    this.canShowProcessFloors = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_FLOOR_PROCESS);
    this.canShowDeleteFloors = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_FLOOR_DELETE);
    this.canShowFindDuplicateFloors = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_FLOOR_FIND_DUPLICATES);

    if (this.canShowProcessFloors || this.canShowDeleteFloors || this.canShowFindDuplicateFloors) {
      this.cobieFloorImportWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = true;
    this.toggleEditMode.emit(this.isEditing);

    if (this.canShowProcessFloors) {
      this.addHeaderButton(this.processFloorsHeaderButton);
    }
    if (this.canShowDeleteFloors) {
      this.addHeaderButton(this.deleteFloorsHeaderButton);
    }
    if (this.canShowFindDuplicateFloors) {
      this.addHeaderButton(this.findDuplicateFloorsHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = false;
    this.toggleEditMode.emit(this.isEditing);

    this.removeHeaderButton(this.processFloorsHeaderButton);
    this.removeHeaderButton(this.deleteFloorsHeaderButton);
    this.removeHeaderButton(this.findDuplicateFloorsHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieFloorImportWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieFloorImportWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private saveCOBieFloorImport(cobieFloorImportSummary: COBieFloorImportSummary): void {
    this.cobieApiService.saveCOBieFloorImportSummary(cobieFloorImportSummary)
      .pipe(
        finalize(() => {
          this.loadCOBieFloorImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Floor import record successfully saved.');
      });
  }

  private processCOBieFloorImports(): void {
    const selectedCobieFloorImportIds: string[] = this.getSelectedCOBieFloorImportIds();

    if (selectedCobieFloorImportIds.length > 0) {
      this.cobieApiService.processCOBieFloorImports(selectedCobieFloorImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieFloorImports();
          }),
          takeUntil(this.destroy$))
        .subscribe((successes) => {
          if (successes === selectedCobieFloorImportIds.length) {
            this.notificationService.successMsg('All selected floor records have been queued for processing. Press the refresh button to check status.');
          } else {
            this.notificationService.errorMsg('Some records could not be processed. See table for details.');
          }
        });
    } else {
      this.notificationService.errorMsg('Please select at least one floor.');
    }
  }

  private deleteCOBieFloorImports(): void {
    const selectedCobieFloorImportIds: string[] = this.getSelectedCOBieFloorImportIds();

    if (selectedCobieFloorImportIds.length > 0) {
      this.cobieApiService.deleteCOBieFloorImports(selectedCobieFloorImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieFloorImports();
          }),
          takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('All selected floor records have been queued for deletion. Press the refresh button to check status.');
        });
    } else {
      this.notificationService.errorMsg('Please select at least one floor.');
    }
  }

  private findDuplicateCOBieFloorImports(): void {
    this.cobieApiService.findDuplicateCOBieFloorImportsByFileImportId(this.cobieFileImport.id)
      .pipe(
        finalize(() => {
          this.loadCOBieFloorImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('All floor records have been queued for finding duplicates. Press the refresh button to check status.');
      });
  }

  private getSelectedCOBieFloorImportIds(): string[] {
    const selectedCobieFloorImportIds: string[] = [];
    for (let i: number = 0; i < this.allCobieFloorImportSummaries.length; i++) {
      const cobieFloorImportSummary: COBieFloorImportSummary = this.allCobieFloorImportSummaries[i];
      if (cobieFloorImportSummary.selected) {
        selectedCobieFloorImportIds.push(cobieFloorImportSummary.id);
      }
    }

    return selectedCobieFloorImportIds;
  }
}
