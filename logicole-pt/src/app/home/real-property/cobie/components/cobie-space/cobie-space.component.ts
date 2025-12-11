import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ElementConstants} from '../../../../../constants';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '../../../../../services/core';
import {COBieSpaceImportSummary} from '../../models/cobie-space-import-summary.model';
import {SpaceApiService} from '../../../services/space-api.service';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {SpaceLookupApiService} from '../../../services/space-lookup-api.service';
import {SpaceCode} from '../../../space/models/space-code.model';
import {Occupant} from '../../../space/models/occupant.model';
import {cloneDeep} from 'lodash';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-cobie-space',
  templateUrl: './cobie-space.component.html'
})
export class COBieSpaceComponent implements OnInit, OnDestroy {

  @Input() public cobieFileImport: COBieFileImport;
  @Output() public toggleEditMode: EventEmitter<boolean> = new EventEmitter();

  @ViewChild('cobieSpaceImportForm') public cobieSpaceImportForm: NgForm;

  public isEditing: boolean;
  public isLoading: boolean = false;

  public editRow: COBieSpaceImportSummary = null;

  public allCobieSpaceImportSummaries: Array<COBieSpaceImportSummary> = [];
  public displayedCobieSpaceImportSummaries: Array<COBieSpaceImportSummary> = [];
  public originalCobieSpaceImportSummaries: Array<COBieSpaceImportSummary> = [];

  public floorNumberList: Array<string> = [];
  public occupantList: Array<Occupant> = [];
  public departmentNameList: Array<string> = [];
  public roomCodeList: Array<string> = [];

  public floorNumberLoading: boolean = false;
  public departmentNameLoading: boolean = false;
  public roomCodeLoading: boolean = false;

  @ViewChild('cobieSpaceImportWrapper', {static: true})
  public cobieSpaceImportWrapper: LcDataWrapperComponent;
  public cobieSpaceImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieSpaceImportWrapper',
    title: 'Spaces',
    isInnerObject: true,
    dataFields: [
      {name: 'localRoomNumber', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'roomFloorNumber', label: 'Floor Number', sortable: true, filterable: true, exportable: true},
      {name: 'signageName', label: 'Signage Name', sortable: true, filterable: true, exportable: true},
      {name: 'roomSize', label: 'Size', sortable: true, filterable: true, exportable: true},
      {name: 'roomPerimeter', label: 'Perimeter', sortable: true, filterable: true, exportable: true},
      {name: 'architectRoomName', label: 'Room Name', sortable: true, filterable: true, exportable: true},
      {name: 'departmentName', label: 'Department Name', sortable: true, filterable: true, exportable: true},
      {name: 'serviceName', label: 'Service Name', sortable: true, filterable: true, exportable: true},
      {name: 'roomCode', label: 'Room Code', sortable: true, filterable: true, exportable: true},
      {name: 'processErrorMessage', label: 'Process Error Message', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieSpaceImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public canShowEditSpaces: boolean = false;
  public canShowProcessSpaces: boolean = false;
  public canShowDeleteSpaces: boolean = false;
  public canShowFindDuplicateSpaces: boolean = false;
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

  private processSpacesHeaderButton: LcHeaderButton = {
    text: 'Process',
    actionId: 'processSpaces',
    icon: 'fas fa-plus'
  };

  private deleteSpacesHeaderButton: LcHeaderButton = {
    text: 'Delete',
    actionId: 'deleteSpaces',
    icon: 'fas fa-trash'
  };

  private findDuplicateSpacesHeaderButton: LcHeaderButton = {
    text: 'Scan For Duplicates',
    actionId: 'findDuplicateSpaces',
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
    this.loadCOBieSpaceImports();
    this.loadFloors();
    this.loadDepartmentNames();
    this.loadRoomCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCOBieSpaceImports(): void {
    if (this.cobieFileImport) {
      this.isLoading = true;
      this.cobieApiService.getCOBieSpaceImportSummariesByFileImportId(this.cobieFileImport.id)
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
          this.allCobieSpaceImportSummaries = response;
          this.cobieSpaceImportWrapper.populateDataList(this.allCobieSpaceImportSummaries);
          this.setFloorNumber();
          this.setDepartmentName();
          this.setServiceName();
          this.setRoomCode();
        });
    }
  }

  public loadFloors(): void {
    if (this.cobieFileImport) {
      this.floorNumberLoading = true;

      this.spaceApiService.getFloorsByFacilityId(this.cobieFileImport.facilityRef.id)
        .pipe(
          finalize(() => {
            this.floorNumberLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(floors => {
          this.floorNumberList = [];
          for (let i: number = 0; i < floors.length; i++) {
            this.floorNumberList.push(floors[i].identifier);
          }
          this.floorNumberList.sort();
          this.setFloorNumber();
        });
    }
  }

  public loadDepartmentNames(): void {
    if (this.cobieFileImport) {
      this.departmentNameLoading = true;

      this.spaceApiService.getActiveOccupantsBySite(this.cobieFileImport.siteRef.id)
        .pipe(
          finalize(() => {
            this.departmentNameLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(occupants => {
          this.occupantList = occupants;
          this.departmentNameList = [];

          for (let i: number = 0; i < occupants.length; i++) {
            const occupant: Occupant = occupants[i];
            let needsAdded: boolean = true;
            for (let j: number = 0; j < this.departmentNameList.length; j++) {
              if (this.departmentNameList[j].toUpperCase() === occupant.departmentName.toUpperCase()) {
                needsAdded = false;
              }
            }

            if (needsAdded) {
              this.departmentNameList.push(occupant.departmentName);
            }
          }

          this.departmentNameList.sort();

          this.setDepartmentName();
        });
    }
  }

  public loadServiceNames(cobieSpaceImportSummary: COBieSpaceImportSummary): void {
    cobieSpaceImportSummary.serviceNameList = [];

    for (let i: number = 0; i < this.occupantList.length; i++) {
      const occupant: Occupant = this.occupantList[i];

      if (cobieSpaceImportSummary.departmentName === null || cobieSpaceImportSummary.departmentName.toUpperCase() === occupant.departmentName.toUpperCase()) {
        let needsAdded: boolean = true;
        for (let j: number = 0; j < cobieSpaceImportSummary.serviceNameList.length; j++) {
          if (cobieSpaceImportSummary.serviceNameList[j].toUpperCase() === occupant.customerName.toUpperCase()) {
            needsAdded = false;
          }
        }

        if (needsAdded) {
          cobieSpaceImportSummary.serviceNameList.push(occupant.customerName);
        }
      }
    }

    cobieSpaceImportSummary.serviceNameList.sort();
  }

  public loadRoomCodes(): void {
    this.roomCodeLoading = true;

    this.spaceLookupApiService.getRoomTypes()
      .pipe(
        finalize(() => {
          this.roomCodeLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(roomCodes => {
        this.roomCodeList = [];
        for (let i: number = 0; i < roomCodes.length; i++) {
          const subtypes: SpaceCode[] = roomCodes[i].subtypes;
          if (subtypes) {
            for (let j: number = 0; j < subtypes.length; j++) {
              this.roomCodeList.push(subtypes[j].code);
            }
          }
        }
        this.roomCodeList.sort();
        this.setRoomCode();
      });
  }

  public isEditingThisRow(record: COBieSpaceImportSummary): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null || this.isEditing;
  }

  public editSpace(cobieSpaceImportSummary: COBieSpaceImportSummary): void {
    this.editRow = cobieSpaceImportSummary;
    this.originalCobieSpaceImportSummaries = cloneDeep(this.allCobieSpaceImportSummaries);
    this.setEditing(true);
    this.toggleEditMode.emit(true);
  }

  public cancelSpace(): void {
    this.allCobieSpaceImportSummaries = this.originalCobieSpaceImportSummaries;
    this.setEditing(false);
    this.toggleEditMode.emit(false);
    this.cobieSpaceImportWrapper.populateDataList(this.allCobieSpaceImportSummaries);
  }

  public saveSpace(cobieSpaceImportSummary: COBieSpaceImportSummary): void {
    if (this.cobieSpaceImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cobieSpaceImportForm));
    } else {
      this.saveCOBieSpaceImport(cobieSpaceImportSummary);
      this.setEditing(false);
      this.toggleEditMode.emit(false);
    }
  }

  public allDataUpdated(data: COBieSpaceImportSummary[]): void {
    this.allCobieSpaceImportSummaries = data || [];
  }

  public dataDisplayUpdated(data: COBieSpaceImportSummary[]): void {
    this.displayedCobieSpaceImportSummaries = data || [];
  }

  public departmentChanged(cobieSpaceImportSummary: COBieSpaceImportSummary): void {
    cobieSpaceImportSummary.serviceName = '';
    this.loadServiceNames(cobieSpaceImportSummary);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'processSpaces':
        this.processCOBieSpaceImports();
        break;
      case 'deleteSpaces':
        this.deleteCOBieSpaceImports();
        break;
      case 'findDuplicateSpaces':
        this.findDuplicateCOBieSpaceImports();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i: number = 0; i < this.allCobieSpaceImportSummaries.length; i++) {
      this.allCobieSpaceImportSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.cobieSpaceImportWrapper.populateDataList(this.allCobieSpaceImportSummaries);
  }

  public setEditing(value: boolean): void {
    if (this.isEditing !== value) {
      this.isEditing = value;
      if (value) {
        if (this.canShowProcessSpaces || this.canShowDeleteSpaces || this.canShowFindDuplicateSpaces) {
          this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      } else {
        this.editRow = null;

        if (this.canShowProcessSpaces || this.canShowDeleteSpaces || this.canShowFindDuplicateSpaces) {
          this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      }
    }
  }

  private canShowAdvancedOptions(): void {
    this.canShowEditSpaces = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_SPACE_SAVE);
    this.canShowProcessSpaces = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_SPACE_PROCESS);
    this.canShowDeleteSpaces = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_SPACE_DELETE);
    this.canShowFindDuplicateSpaces = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_SPACE_FIND_DUPLICATES);

    if (this.canShowProcessSpaces || this.canShowDeleteSpaces || this.canShowFindDuplicateSpaces) {
      this.cobieSpaceImportWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = true;
    this.toggleEditMode.emit(this.isEditing);

    if (this.canShowProcessSpaces) {
      this.addHeaderButton(this.processSpacesHeaderButton);
    }
    if (this.canShowDeleteSpaces) {
      this.addHeaderButton(this.deleteSpacesHeaderButton);
    }
    if (this.canShowFindDuplicateSpaces) {
      this.addHeaderButton(this.findDuplicateSpacesHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = false;
    this.toggleEditMode.emit(this.isEditing);

    this.removeHeaderButton(this.processSpacesHeaderButton);
    this.removeHeaderButton(this.deleteSpacesHeaderButton);
    this.removeHeaderButton(this.findDuplicateSpacesHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieSpaceImportWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieSpaceImportWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private setFloorNumber(): void {
    for (let i: number = 0; i < this.allCobieSpaceImportSummaries.length; i++) {
      const cobieSpaceImportSummary: COBieSpaceImportSummary = this.allCobieSpaceImportSummaries[i];

      if (cobieSpaceImportSummary.roomFloorNumber != null && this.floorNumberList.length > 0) {
        let foundMatch: boolean = false;
        for (let i: number = 0; i < this.floorNumberList.length; i++) {
          const floorNumber: string = this.floorNumberList[i];
          if (floorNumber.toUpperCase() === cobieSpaceImportSummary.roomFloorNumber.toUpperCase()) {
            cobieSpaceImportSummary.roomFloorNumber = floorNumber;
            foundMatch = true;
          }
        }

        if (!foundMatch) {
          cobieSpaceImportSummary.roomFloorNumber = null;
        }
      }
    }
  }

  private setDepartmentName(): void {
    for (let i: number = 0; i < this.allCobieSpaceImportSummaries.length; i++) {
      const cobieSpaceImportSummary: COBieSpaceImportSummary = this.allCobieSpaceImportSummaries[i];

      if (cobieSpaceImportSummary.departmentName != null && this.departmentNameList.length > 0) {
        for (let i: number = 0; i < this.departmentNameList.length; i++) {
          const departmentName: string = this.departmentNameList[i];
          if (departmentName.toUpperCase() === cobieSpaceImportSummary.departmentName.toUpperCase()) {
            cobieSpaceImportSummary.departmentName = departmentName;
          }
        }
      }

      this.loadServiceNames(cobieSpaceImportSummary);
    }

    this.setServiceName();
  }

  private setServiceName(): void {
    for (let i: number = 0; i < this.allCobieSpaceImportSummaries.length; i++) {
      const cobieSpaceImportSummary: COBieSpaceImportSummary = this.allCobieSpaceImportSummaries[i];

      if (cobieSpaceImportSummary.serviceName != null && cobieSpaceImportSummary.serviceNameList.length > 0) {
        for (let i: number = 0; i < cobieSpaceImportSummary.serviceNameList.length; i++) {
          const serviceName: string = cobieSpaceImportSummary.serviceNameList[i];
          if (serviceName.toUpperCase() === cobieSpaceImportSummary.serviceName.toUpperCase()) {
            cobieSpaceImportSummary.serviceName = serviceName;
          }
        }
      }
    }
  }

  private setRoomCode(): void {
    for (let i: number = 0; i < this.allCobieSpaceImportSummaries.length; i++) {
      const cobieSpaceImportSummary: COBieSpaceImportSummary = this.allCobieSpaceImportSummaries[i];

      if (cobieSpaceImportSummary.roomCode != null && this.roomCodeList.length > 0) {
        for (let i: number = 0; i < this.roomCodeList.length; i++) {
          const roomCode: string = this.roomCodeList[i];
          if (roomCode.toUpperCase() === cobieSpaceImportSummary.roomCode.toUpperCase()) {
            cobieSpaceImportSummary.roomCode = roomCode;
          }
        }
      }
    }
  }

  private saveCOBieSpaceImport(cobieSpaceImportSummary: COBieSpaceImportSummary): void {
    this.cobieApiService.saveCOBieSpaceImportSummary(cobieSpaceImportSummary)
      .pipe(
        finalize(() => {
          this.loadCOBieSpaceImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Space import record successfully saved.');
      });
  }

  private processCOBieSpaceImports(): void {
    const selectedCobieSpaceImportIds: string[] = this.getSelectedCOBieSpaceImportIds();

    if (selectedCobieSpaceImportIds.length > 0) {
      this.cobieApiService.processCOBieSpaceImports(selectedCobieSpaceImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieSpaceImports();
          }),
          takeUntil(this.destroy$))
        .subscribe((successes) => {
          if (successes === selectedCobieSpaceImportIds.length) {
            this.notificationService.successMsg('All selected space records have been queued for processing. Press the refresh button to check status.');
          } else {
            this.notificationService.errorMsg('Some records could not be processed. See table for details.');
          }
        });
    } else {
      this.notificationService.errorMsg('Please select at least one space.');
    }
  }

  private deleteCOBieSpaceImports(): void {
    const selectedCobieSpaceImportIds: string[] = this.getSelectedCOBieSpaceImportIds();
    if (selectedCobieSpaceImportIds.length > 0) {
      this.cobieApiService.deleteCOBieSpaceImports(selectedCobieSpaceImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieSpaceImports();
          }),
          takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('All selected space records have been queued for deletion. Press the refresh button to check status.');
        });
    } else {
      this.notificationService.errorMsg('Please select at least one space.');
    }
  }

  private findDuplicateCOBieSpaceImports(): void {
    this.cobieApiService.findDuplicateCOBieSpaceImportsByFileImportId(this.cobieFileImport.id)
      .pipe(
        finalize(() => {
          this.loadCOBieSpaceImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('All space records have been queued for finding duplicates. Press the refresh button to check status.');
      });
  }

  private getSelectedCOBieSpaceImportIds(): string[] {
    const selectedCobieSpaceImportIds: string[] = [];
    for (let i: number = 0; i < this.allCobieSpaceImportSummaries.length; i++) {
      const cobieSpaceImportSummary: COBieSpaceImportSummary = this.allCobieSpaceImportSummaries[i];
      if (cobieSpaceImportSummary.selected) {
        selectedCobieSpaceImportIds.push(cobieSpaceImportSummary.id);
      }
    }

    return selectedCobieSpaceImportIds;
  }
}
