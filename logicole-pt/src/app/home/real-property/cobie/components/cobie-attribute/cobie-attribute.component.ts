import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '../../../../../constants';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {COBieAttributeImport} from '../../models/cobie-attribute-import.model';
import {cloneDeep} from 'lodash';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-cobie-attribute',
  templateUrl: './cobie-attribute.component.html'
})
export class COBieAttributeComponent implements OnInit, OnDestroy {

  @Input() public cobieFileImport: COBieFileImport;
  @Output() public toggleEditMode: EventEmitter<boolean> = new EventEmitter();

  @ViewChild('cobieAttributeImportForm') public cobieAttributeImportForm: NgForm;

  public isEditing: boolean;
  public isLoading: boolean = false;

  public editRow: COBieAttributeImport = null;

  public sheetNameList: Array<string> = ['COMPONENT', 'SPACE'];
  public componentAttributeTypeList: Array<string> = ['CAPACITY', 'HAZARD', 'SPEC'];
  public spaceAttributeTypeList: Array<string> = ['DATA', 'FEATURE', 'HAZARD', 'PHONE', 'SPACE'];

  public allCobieAttributeImports: Array<COBieAttributeImport> = [];
  public displayedCobieAttributeImports: Array<COBieAttributeImport> = [];
  public originalCobieAttributeImports: Array<COBieAttributeImport> = [];

  @ViewChild('cobieAttributeImportWrapper', {static: true})
  public cobieAttributeImportWrapper: LcDataWrapperComponent;
  public cobieAttributeImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieAttributeImportWrapper',
    title: 'Attributes',
    isInnerObject: true,
    dataFields: [
      {name: 'attributeName', label: 'Attribute Name', sortable: true, filterable: true, exportable: true},
      {name: 'cobieWorksheetName', label: 'Sheet Name', sortable: true, filterable: true, exportable: true},
      {name: 'cobieWorksheetRowNumber', label: 'Room Number / Equipment Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'attributeValue', label: 'Attribute Value', sortable: true, filterable: true, exportable: true},
      {name: 'attributeUnitCode', label: 'Attribute Unit', sortable: true, filterable: true, exportable: true},
      {name: 'attributeDescription', label: 'Attribute Description', sortable: true, filterable: true, exportable: true},
      {name: 'attributeCategoryName', label: 'Attribute Type', sortable: true, filterable: true, exportable: true},
      {name: 'processErrorMessage', label: 'Process Error Message', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieAttributeImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public canShowEditAttributes: boolean = false;
  public canShowProcessAttributes: boolean = false;
  public canShowDeleteAttributes: boolean = false;
  public canShowFindDuplicateAttributes: boolean = false;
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

  private processAttributesHeaderButton: LcHeaderButton = {
    text: 'Process',
    actionId: 'processAttributes',
    icon: 'fas fa-plus'
  };

  private deleteAttributesHeaderButton: LcHeaderButton = {
    text: 'Delete',
    actionId: 'deleteAttributes',
    icon: 'fas fa-trash'
  };

  private findDuplicateAttributesHeaderButton: LcHeaderButton = {
    text: 'Scan For Duplicates',
    actionId: 'findDuplicateAttributes',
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
    this.loadCOBieAttributeImports();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCOBieAttributeImports(): void {
    if (this.cobieFileImport) {
      this.isLoading = true;
      this.cobieApiService.getCOBieAttributeImportsByFileImportId(this.cobieFileImport.id)
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.allCobieAttributeImports = response;
            this.cobieAttributeImportWrapper.populateDataList(this.allCobieAttributeImports);

            for (let i: number = 0; i < this.allCobieAttributeImports.length; i++) {
              this.loadAttributeTypes(this.allCobieAttributeImports[i]);
            }
          }
        );
    }
  }

  public loadAttributeTypes(cobieAttributeImport: COBieAttributeImport): void {
    if (cobieAttributeImport.cobieWorksheetName === 'COMPONENT') {
      cobieAttributeImport.attributeTypeList = this.componentAttributeTypeList;
    } else if (cobieAttributeImport.cobieWorksheetName === 'SPACE') {
      cobieAttributeImport.attributeTypeList = this.spaceAttributeTypeList;
    }
  }

  public isEditingThisRow(record: COBieAttributeImport): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null || this.isEditing;
  }

  public editAttribute(cobieAttributeImport: COBieAttributeImport): void {
    this.editRow = cobieAttributeImport;
    this.originalCobieAttributeImports = cloneDeep(this.allCobieAttributeImports);
    this.setEditing(true);
    this.toggleEditMode.emit(true);
  }

  public cancelAttribute(): void {
    this.allCobieAttributeImports = this.originalCobieAttributeImports;
    this.setEditing(false);
    this.toggleEditMode.emit(false);
    this.cobieAttributeImportWrapper.populateDataList(this.allCobieAttributeImports);
  }

  public saveAttribute(cobieAttributeImport: COBieAttributeImport): void {
    if (this.cobieAttributeImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cobieAttributeImportForm));
    } else {
      this.saveCOBieAttributeImport(cobieAttributeImport);
      this.setEditing(false);
      this.toggleEditMode.emit(false);
    }
  }

  public allDataUpdated(data: COBieAttributeImport[]): void {
    this.allCobieAttributeImports = data || [];
  }

  public dataDisplayUpdated(data: COBieAttributeImport[]): void {
    this.displayedCobieAttributeImports = data || [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'processAttributes':
        this.processCOBieAttributeImports();
        break;
      case 'deleteAttributes':
        this.deleteCOBieAttributeImports();
        break;
      case 'findDuplicateAttributes':
        this.findDuplicateCOBieAttributeImports();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i: number = 0; i < this.allCobieAttributeImports.length; i++) {
      this.allCobieAttributeImports[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.cobieAttributeImportWrapper.populateDataList(this.allCobieAttributeImports);
  }

  public setEditing(value: boolean): void {
    if (this.isEditing !== value) {
      this.isEditing = value;

      if (value) {
        if (this.canShowProcessAttributes || this.canShowDeleteAttributes || this.canShowFindDuplicateAttributes) {
          this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      } else {
        this.editRow = null;

        if (this.canShowProcessAttributes || this.canShowDeleteAttributes || this.canShowFindDuplicateAttributes) {
          this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      }
    }
  }

  private canShowAdvancedOptions(): void {
    this.canShowEditAttributes = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ATTRIBUTE_SAVE);
    this.canShowProcessAttributes = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ATTRIBUTE_PROCESS);
    this.canShowDeleteAttributes = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ATTRIBUTE_DELETE);
    this.canShowFindDuplicateAttributes = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_ATTRIBUTE_FIND_DUPLICATES);

    if (this.canShowProcessAttributes || this.canShowDeleteAttributes || this.canShowFindDuplicateAttributes) {
      this.cobieAttributeImportWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = true;
    this.toggleEditMode.emit(this.isEditing);

    if (this.canShowProcessAttributes) {
      this.addHeaderButton(this.processAttributesHeaderButton);
    }
    if (this.canShowDeleteAttributes) {
      this.addHeaderButton(this.deleteAttributesHeaderButton);
    }
    if (this.canShowFindDuplicateAttributes) {
      this.addHeaderButton(this.findDuplicateAttributesHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = false;
    this.toggleEditMode.emit(this.isEditing);

    this.removeHeaderButton(this.processAttributesHeaderButton);
    this.removeHeaderButton(this.deleteAttributesHeaderButton);
    this.removeHeaderButton(this.findDuplicateAttributesHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieAttributeImportWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons: LcHeaderButton[] = this.cobieAttributeImportWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private saveCOBieAttributeImport(cobieAttributeImport: COBieAttributeImport): void {
    this.cobieApiService.saveCOBieAttributeImport(cobieAttributeImport)
      .pipe(
        finalize(() => {
          this.loadCOBieAttributeImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Attribute import record successfully saved.');
      });
  }

  private processCOBieAttributeImports(): void {
    const selectedCobieAttributeImports: string[] = this.getSelectedCOBieAttributeImportIds();

    if (selectedCobieAttributeImports.length > 0) {
      this.cobieApiService.processCOBieAttributeImports(selectedCobieAttributeImports)
        .pipe(
          finalize(() => {
            this.loadCOBieAttributeImports();
          }),
          takeUntil(this.destroy$))
        .subscribe((successes) => {
          if (successes === selectedCobieAttributeImports.length) {
            this.notificationService.successMsg(
              'All selected attribute records have been queued for processing. Press the refresh button to check status.');
          } else {
            this.notificationService.errorMsg('Some records could not be processed. See table for details.');
          }
        });
    } else {
      this.notificationService.errorMsg('Please select at least one attribute.');
    }
  }

  private deleteCOBieAttributeImports(): void {
    const selectedCobieAttributeImportIds: string[] = this.getSelectedCOBieAttributeImportIds();
    if (selectedCobieAttributeImportIds.length > 0) {
      this.cobieApiService.deleteCOBieAttributeImports(selectedCobieAttributeImportIds)
        .pipe(
          finalize(() => {
            this.loadCOBieAttributeImports();
          }),
          takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg(
            'All selected attribute records have been queued for deletion. Press the refresh button to check status.');
        });
    } else {
      this.notificationService.errorMsg('Please select at least one attribute.');
    }
  }

  private findDuplicateCOBieAttributeImports(): void {
    this.cobieApiService.findDuplicateCOBieAttributeImportsByFileImportId(this.cobieFileImport.id)
      .pipe(
        finalize(() => {
          this.loadCOBieAttributeImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('All attribute records have been queued for finding duplicates. Press the refresh button to check status.');
      });
  }

  private getSelectedCOBieAttributeImportIds(): string[] {
    const selectedCobieAttributeImportIds: string[] = [];
    for (let i: number = 0; i < this.allCobieAttributeImports.length; i++) {
      const cobieAttributeImport: COBieAttributeImport = this.allCobieAttributeImports[i];
      if (cobieAttributeImport.selected) {
        selectedCobieAttributeImportIds.push(cobieAttributeImport.id);
      }
    }
    return selectedCobieAttributeImportIds;
  }
}
