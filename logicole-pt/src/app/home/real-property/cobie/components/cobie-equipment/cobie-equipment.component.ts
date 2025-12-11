import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {COBieEquipmentImport} from '../../models/cobie-equipment-import.model';
import {ElementConstants} from '../../../../../constants';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '../../../../../services/core';
import {PermissionService} from '../../../../../services/permission.service';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {SelectOption} from '../../../../../models/select-option.model';
import {UtilService} from '../../../../../services/util.service';
import {cloneDeep} from 'lodash';
import {COBieEquipmentImportIds} from '../../models/cobie-equipment-import-ids.model';
import {COBieComponentImport} from '../../models/cobie-component-import.model';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-cobie-equipment',
  templateUrl: './cobie-equipment.component.html'
})
export class COBieEquipmentComponent implements OnInit, OnDestroy {

  @Input() public cobieFileImport: COBieFileImport;
  @Output() public toggleEditMode: EventEmitter<boolean> = new EventEmitter();

  @ViewChild('cobieEquipmentImportForm') public cobieEquipmentImportForm: NgForm;

  public isEditing: boolean;
  public isLoading: boolean = false;

  public editRow: COBieEquipmentImport = null;

  public roomNumberList: Array<string> = [];
  public manufacturerNameList: Array<string> = [];
  public warrantyVendorList: Array<string> = [];
  public calendarTypeList: Array<string> = ['Days', 'Months', 'Years'];
  public facilitySystemList: Array<SelectOption> = [];
  public facilitySubsystemList: Array<SelectOption> = [];
  public assemblyCategoryList: Array<SelectOption> = [];
  public nomenclatureList: Array<SelectOption> = [];

  public roomNumberLoading: boolean = false;
  public manufacturerNameLoading: boolean = false;
  public warrantyVendorLoading: boolean = false;
  public facilitySystemLoading: boolean = false;
  public facilitySubsystemLoading: boolean = false;
  public assemblyCategoryLoading: boolean = false;
  public nomenclatureLoading: boolean = false;

  public allCobieEquipmentImports: Array<COBieEquipmentImport> = [];
  public displayedCobieEquipmentImports: Array<COBieEquipmentImport> = [];
  public originalCobieEquipmentImports: Array<COBieEquipmentImport> = [];

  @ViewChild('cobieEquipmentImportWrapper', {static: true})
  public cobieEquipmentImportWrapper: LcDataWrapperComponent;
  public cobieEquipmentImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieEquipmentImportWrapper',
    title: 'Equipment',
    isInnerObject: true,
    dataFields: [
      {name: 'componentImport.rpieIndexNumber', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.localRoomNumber', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.manufacturerName', label: 'Manufacturer Name', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.modelNumber', label: 'Model Number', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.manufacturerSerialNumber', label: 'Serial Number', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.installationDate', label: 'Install / Major Upgrade Date', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {name: 'componentImport.catalogNumber', label: 'Catalog Number', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.barCodeNumber', label: 'Barcode Number', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.purchaseOrderNumber', label: 'Purchase Order Number', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.acquisitionCost', label: 'Acquisition Cost', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.rpieReplacementCost', label: 'Replacement Cost', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.warrantyStartDate', label: 'Warranty Start Date', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {name: 'typeImport.partsWarrantyVendorName', label: 'Warranty Vendor', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.laborWarrantyDuration', label: 'Warranty Labor Duration', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.partsWarrantyDuration', label: 'Warranty Parts Duration', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.warrantyDurationUnit', label: 'Warranty Duration Unit', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.rpieLifeExpectancy', label: 'Life Expectancy', sortable: true, filterable: true, exportable: true},
      {name: 'typeImport.durationUnitCode', label: 'Duration Unit', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.facilitySystem', label: 'Facility System', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.facilitySubsystem', label: 'Facility Subsystem', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.assemblyCategory', label: 'Assembly Category', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.nomenclature', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'componentImport.processErrorMessage', label: 'Process Error Message', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieEquipmentImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public canShowEditEquipment: boolean = false;
  public canShowProcessEquipment: boolean = false;
  public canShowDeleteEquipment: boolean = false;
  public canShowFindDuplicateEquipment: boolean = false;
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

  private processEquipmentHeaderButton: LcHeaderButton = {
    text: 'Process',
    actionId: 'processEquipment',
    icon: 'fas fa-plus'
  };

  private deleteEquipmentHeaderButton: LcHeaderButton = {
    text: 'Delete',
    actionId: 'deleteEquipment',
    icon: 'fas fa-trash'
  };

  private findDuplicateEquipmentHeaderButton: LcHeaderButton = {
    text: 'Scan For Duplicates',
    actionId: 'findDuplicateEquipment',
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
    this.loadCOBieEquipmentImports();
    this.loadRoomNumbers();
    this.loadManufacturerNames();
    this.loadWarrantyVendors();
    this.loadFacilitySystems();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCOBieEquipmentImports(): void {
    if (this.cobieFileImport) {
      this.isLoading = true;
      this.cobieApiService.getCOBieEquipmentImportsByFileImportId(this.cobieFileImport.id)
        .pipe(
          finalize(() => {
            this.isLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.allCobieEquipmentImports = response;
            this.setNomenclatureDisplayFields(this.allCobieEquipmentImports);
            this.cobieEquipmentImportWrapper.populateDataList(this.allCobieEquipmentImports);
          }
        );
    }
  }

  public loadRoomNumbers(): void {
    if (this.cobieFileImport) {
      this.roomNumberLoading = true;

      this.cobieApiService.getRoomsByFacilityId(this.cobieFileImport.facilityRef.id)
        .pipe(
          finalize(() => {
            this.roomNumberLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(rooms => {
          this.roomNumberList = [];
          for (let i: number = 0; i < rooms.length; i++) {
            this.roomNumberList.push(rooms[i].identifier);
          }
          this.roomNumberList.sort();
        });
    }
  }

  public loadManufacturerNames(): void {
    this.manufacturerNameLoading = true;

    this.cobieApiService.getRPEManufacturerNames()
      .pipe(
        finalize(() => {
          this.manufacturerNameLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(manufacturers => {
        this.manufacturerNameList = [];
        for (let i: number = 0; i < manufacturers.length; i++) {
          this.manufacturerNameList.push(manufacturers[i].name);
        }
        this.manufacturerNameList.sort();
      });
  }

  public loadWarrantyVendors(): void {
    this.warrantyVendorLoading = true;

    this.cobieApiService.getBusinessContactRefs(true)
      .pipe(
        finalize(() => {
          this.warrantyVendorLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(businessContact => {
        this.warrantyVendorList = [];
        for (let i: number = 0; i < businessContact.length; i++) {
          this.warrantyVendorList.push(businessContact[i].name);
        }
        this.warrantyVendorList.sort();
      });
  }

  public loadFacilitySystems(): void {
    this.facilitySystemLoading = true;

    this.cobieApiService.getAllActiveFacilitySystems()
      .pipe(
        finalize(() => {
          this.facilitySystemLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(facilitySystems => {
        this.facilitySystemList = facilitySystems.map(facilitySystem => {
          return {
            text: facilitySystem.code + ' - ' + facilitySystem.description,
            value: facilitySystem.code
          };
        });
        this.facilitySystemList = this.utilService.sortByName(this.facilitySystemList, 'text');
      });
  }

  public identifierChanged(identifier: string, index: number): void {
    if (index != null) {
      const cobieEquipmentImport: COBieEquipmentImport = this.displayedCobieEquipmentImports[index];
      cobieEquipmentImport.typeImport.rpieIndexNumber = identifier;
    }
  }

  public facilitySystemChanged(facilitySystem: SelectOption, index: number): void {
    if (facilitySystem) {
      this.facilitySubsystemLoading = true;

      this.cobieApiService.getFacilitySubsystemForFacilitySystem(facilitySystem.value)
        .pipe(
          finalize(() => {
            this.facilitySubsystemLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(facilitySubsystems => {
          this.facilitySubsystemList = facilitySubsystems.map(facilitySubsystem => {
            return {
              text: facilitySubsystem.code + ' - ' + facilitySubsystem.description,
              value: facilitySubsystem.code
            };
          });
          this.facilitySubsystemList = this.utilService.sortByName(this.facilitySubsystemList, 'text');
        });
    }

    if (index != null) {
      const cobieEquipmentImport: COBieEquipmentImport = this.displayedCobieEquipmentImports[index];
      this.setFacilitySystemFields(cobieEquipmentImport.componentImport, facilitySystem);
      cobieEquipmentImport.componentImport.facilitySubsystemCode = null;
      cobieEquipmentImport.componentImport.assemblyCategoryCode = null;
      cobieEquipmentImport.componentImport.nomenclatureCode = null;
      cobieEquipmentImport.componentImport.fmSystemName = null;
    }
  }

  public facilitySubsystemChanged(facilitySubsystem: SelectOption, index: number): void {
    if (facilitySubsystem) {
      this.assemblyCategoryLoading = true;

      this.cobieApiService.getAssemblyCategoriesForFacilitySubsystem(facilitySubsystem.value)
        .pipe(
          finalize(() => {
            this.assemblyCategoryLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(assemblyCategories => {
          this.assemblyCategoryList = assemblyCategories.map(assemblyCategory => {
            return {
              text: assemblyCategory.code + ' - ' + assemblyCategory.description,
              value: assemblyCategory.code
            };
          });
          this.assemblyCategoryList = this.utilService.sortByName(this.assemblyCategoryList, 'text');
        });
    }

    if (index != null) {
      const cobieEquipmentImport: COBieEquipmentImport = this.displayedCobieEquipmentImports[index];
      this.setFacilitySubsystemFields(cobieEquipmentImport.componentImport, facilitySubsystem);
      cobieEquipmentImport.componentImport.assemblyCategoryCode = null;
      cobieEquipmentImport.componentImport.nomenclatureCode = null;
      cobieEquipmentImport.componentImport.fmSystemName = null;
    }
  }

  public assemblyCategoryChanged(assemblyCategory: SelectOption, index: number): void {
    if (assemblyCategory) {
      this.nomenclatureLoading = true;

      this.cobieApiService.getNomenclaturesByCode(assemblyCategory.value)
        .pipe(
          finalize(() => {
            this.nomenclatureLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(nomenclatures => {
          this.nomenclatureList = nomenclatures.map(nomenclature => {
            return {
              text: nomenclature.nomenclatureCode + ' - ' + nomenclature.nomenclatureText,
              value: nomenclature.nomenclatureCode
            };
          });
          this.nomenclatureList = this.utilService.sortByName(this.nomenclatureList, 'text');
        });
    }

    if (index != null) {
      const cobieEquipmentImport: COBieEquipmentImport = this.displayedCobieEquipmentImports[index];
      this.setAssemblyCategoryFields(cobieEquipmentImport.componentImport, assemblyCategory);
      cobieEquipmentImport.componentImport.nomenclatureCode = null;
      cobieEquipmentImport.componentImport.fmSystemName = null;
    }
  }

  public nomenclatureChanged(nomenclature: SelectOption, index: number): void {
    if (index != null) {
      const cobieEquipmentImport: COBieEquipmentImport = this.displayedCobieEquipmentImports[index];
      this.setNomenclatureFields(cobieEquipmentImport.componentImport, nomenclature);

      let fmSystemName: string = '';
      fmSystemName += this.getFacilitySystemName(cobieEquipmentImport.componentImport);
      fmSystemName += ' | ' + this.getFacilitySubsystemName(cobieEquipmentImport.componentImport);
      fmSystemName += ' | ' + this.getAssemblyCategoryName(cobieEquipmentImport.componentImport);
      fmSystemName += ' | ' + this.getNomenclatureName(cobieEquipmentImport.componentImport);

      cobieEquipmentImport.componentImport.fmSystemName = fmSystemName;
    }
  }

  public isEditingThisRow(record: COBieEquipmentImport): boolean {
    return this.editRow && this.editRow.componentImport.id === record.componentImport.id
      && this.editRow.typeImport.id === record.typeImport.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null || this.isEditing;
  }

  public editEquipment(cobieEquipmentImport: COBieEquipmentImport): void {
    this.editRow = cobieEquipmentImport;
    this.originalCobieEquipmentImports = cloneDeep(this.allCobieEquipmentImports);
    this.setEditing(true);
    this.toggleEditMode.emit(true);
  }

  public cancelEquipment(): void {
    this.allCobieEquipmentImports = this.originalCobieEquipmentImports;
    this.setEditing(false);
    this.toggleEditMode.emit(false);
    this.cobieEquipmentImportWrapper.populateDataList(this.allCobieEquipmentImports);
  }

  public saveEquipment(cobieEquipmentImport: COBieEquipmentImport): void {
    if (this.cobieEquipmentImportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cobieEquipmentImportForm));
    } else {
      this.saveCOBieEquipmentImports(cobieEquipmentImport);
      this.setEditing(false);
      this.toggleEditMode.emit(false);
    }
  }

  public allDataUpdated(data: COBieEquipmentImport[]): void {
    this.allCobieEquipmentImports = data || [];
  }

  public dataDisplayUpdated(data: COBieEquipmentImport[]): void {
    this.displayedCobieEquipmentImports = data || [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'processEquipment':
        this.processCOBieEquipmentImports();
        break;
      case 'deleteEquipment':
        this.deleteCOBieEquipmentImports();
        break;
      case 'findDuplicateEquipment':
        this.findDuplicateCOBieEquipmentImports();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.allCobieEquipmentImports.length; i++) {
      this.allCobieEquipmentImports[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.cobieEquipmentImportWrapper.populateDataList(this.allCobieEquipmentImports);
  }

  public setEditing(value: boolean): void {
    if (this.isEditing !== value) {
      this.isEditing = value;
      if (value) {
        if (this.canShowProcessEquipment || this.canShowDeleteEquipment || this.canShowFindDuplicateEquipment) {
          this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      } else {
        this.editRow = null;

        if (this.canShowProcessEquipment || this.canShowDeleteEquipment || this.canShowFindDuplicateEquipment) {
          this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
        }
      }
    }
  }

  private canShowAdvancedOptions(): void {
    this.canShowEditEquipment = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_EQUIPMENT_SAVE);
    this.canShowProcessEquipment = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_EQUIPMENT_PROCESS);
    this.canShowDeleteEquipment = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_EQUIPMENT_DELETE);
    this.canShowFindDuplicateEquipment = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_EQUIPMENT_FIND_DUPLICATES);

    if (this.canShowProcessEquipment || this.canShowDeleteEquipment || this.canShowFindDuplicateEquipment) {
      this.cobieEquipmentImportWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = true;
    this.toggleEditMode.emit(this.isEditing);

    if (this.canShowProcessEquipment) {
      this.addHeaderButton(this.processEquipmentHeaderButton);
    }
    if (this.canShowDeleteEquipment) {
      this.addHeaderButton(this.deleteEquipmentHeaderButton);
    }
    if (this.canShowFindDuplicateEquipment) {
      this.addHeaderButton(this.findDuplicateEquipmentHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.isEditing = false;
    this.toggleEditMode.emit(this.isEditing);

    this.removeHeaderButton(this.processEquipmentHeaderButton);
    this.removeHeaderButton(this.deleteEquipmentHeaderButton);
    this.removeHeaderButton(this.findDuplicateEquipmentHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.cobieEquipmentImportWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.cobieEquipmentImportWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private saveCOBieEquipmentImports(cobieEquipmentImport: COBieEquipmentImport): void {
    this.clearNomenclatureDisplayFields(cobieEquipmentImport);
    this.cobieApiService.saveCOBieEquipmentImport(cobieEquipmentImport)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.loadCOBieEquipmentImports();
        this.notificationService.successMsg('Equipment import record successfully saved.');
      });
  }

  private processCOBieEquipmentImports(): void {
    const selectedCobieEquipmentImportIds: COBieEquipmentImportIds[] = this.getSelectedCOBieEquipmentImportIds();

    if (selectedCobieEquipmentImportIds.length > 0) {
      this.cobieApiService.processCOBieEquipmentImports(selectedCobieEquipmentImportIds)
        .pipe(takeUntil(this.destroy$))
        .subscribe((successes) => {
          this.loadCOBieEquipmentImports();

          if (successes === selectedCobieEquipmentImportIds.length) {
            this.notificationService.successMsg('All selected equipment records have been queued for processing. Press the refresh button to check status.');
          } else {
            this.notificationService.errorMsg('Some records could not be processed. See table for details.');
          }
        });
    } else {
      this.notificationService.errorMsg('Please select at least one equipment row.');
    }
  }

  private deleteCOBieEquipmentImports(): void {
    const selectedCobieEquipmentImportIds: COBieEquipmentImportIds[] = this.getSelectedCOBieEquipmentImportIds();
    if (selectedCobieEquipmentImportIds.length > 0) {
      this.cobieApiService.deleteCOBieEquipmentImports(selectedCobieEquipmentImportIds)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.loadCOBieEquipmentImports();
          this.notificationService.successMsg('All selected equipment records have been queued for deletion. Press the refresh button to check status.');
        });
    } else {
      this.notificationService.errorMsg('Please select at least one equipment row.');
    }
  }

  private findDuplicateCOBieEquipmentImports(): void {
    this.cobieApiService.findDuplicateCOBieEquipmentImportsByFileImportId(this.cobieFileImport.id)
      .pipe(
        finalize(() => {
          this.loadCOBieEquipmentImports();
        }),
        takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('All equipment records have been queued for finding duplicates. Press the refresh button to check status.');
      });
  }

  private getSelectedCOBieEquipmentImportIds(): COBieEquipmentImportIds[] {
    const selectedCobieEquipmentImports: COBieEquipmentImportIds[] = [];
    for (let i: number = 0; i < this.allCobieEquipmentImports.length; i++) {
      const cobieEquipmentImport: COBieEquipmentImport = this.allCobieEquipmentImports[i];
      if (cobieEquipmentImport.selected) {
        const cobieEquipmentImportIds: COBieEquipmentImportIds = new COBieEquipmentImportIds();
        cobieEquipmentImportIds.cobieComponentImportId = cobieEquipmentImport.componentImport.id;
        cobieEquipmentImportIds.cobieTypeImportId = cobieEquipmentImport.typeImport.id;
        selectedCobieEquipmentImports.push(cobieEquipmentImportIds);
      }
    }

    return selectedCobieEquipmentImports;
  }

  private getFacilitySystemName(componentImport: COBieComponentImport): string {
    return componentImport.facilitySystemCode + ' - ' + componentImport.facilitySystemDescription;
  }

  private getFacilitySubsystemName(componentImport: COBieComponentImport): string {
    return componentImport.facilitySubsystemCode + ' - ' + componentImport.facilitySubsystemDescription;
  }

  private getAssemblyCategoryName(componentImport: COBieComponentImport): string {
    return componentImport.assemblyCategoryCode + ' - ' + componentImport.assemblyCategoryDescription;
  }

  private getNomenclatureName(componentImport: COBieComponentImport): string {
    return componentImport.nomenclatureCode + ' - ' + componentImport.nomenclatureText;
  }

  private getDescription(text: string): string {
    let description: string = text;
    if (text) {
      const dashIndex = text.indexOf('-');
      if (dashIndex >= 0) {
        description = text.substring(dashIndex + 1).trim();
      }
    }
    return description;
  }

  private setFacilitySystemFields(componentImport: COBieComponentImport, facilitySystem: SelectOption): void {
    if (facilitySystem) {
      componentImport.facilitySystemCode = facilitySystem.value;
      componentImport.facilitySystemDescription = this.getDescription(facilitySystem.text);
    } else {
      componentImport.facilitySystemCode = null;
      componentImport.facilitySystemDescription = null;
    }
  }

  private setFacilitySubsystemFields(componentImport: COBieComponentImport, facilitySubsystem: SelectOption): void {
    if (facilitySubsystem) {
      componentImport.facilitySubsystemCode = facilitySubsystem.value;
      componentImport.facilitySubsystemDescription = this.getDescription(facilitySubsystem.text);
    } else {
      componentImport.facilitySubsystemCode = null;
      componentImport.facilitySubsystemDescription = null;
    }
  }

  private setAssemblyCategoryFields(componentImport: COBieComponentImport, assemblyCategory: SelectOption): void {
    if (assemblyCategory) {
      componentImport.assemblyCategoryCode = assemblyCategory.value;
      componentImport.assemblyCategoryDescription = this.getDescription(assemblyCategory.text);
    } else {
      componentImport.assemblyCategoryCode = null;
      componentImport.assemblyCategoryDescription = null;
    }
  }

  private setNomenclatureFields(componentImport: COBieComponentImport, nomenclature: SelectOption): void {
    if (nomenclature) {
      componentImport.nomenclatureCode = nomenclature.value;
      componentImport.nomenclatureText = this.getDescription(nomenclature.text);
    } else {
      componentImport.nomenclatureCode = null;
      componentImport.nomenclatureText = null;
    }
  }

  private setNomenclatureDisplayFields(cobieEquipmentImports: COBieEquipmentImport[]): void {
    if (cobieEquipmentImports) {
      cobieEquipmentImports.forEach((record) => {
        const component: COBieComponentImport = record.componentImport;
        component.facilitySystem = this.getFacilitySystemName(component);
        component.facilitySubsystem = this.getFacilitySubsystemName(component);
        component.assemblyCategory = this.getAssemblyCategoryName(component);
        component.nomenclature = this.getNomenclatureName(component);
      });
    }
  }

  private clearNomenclatureDisplayFields(cobieEquipmentImport: COBieEquipmentImport): void {
    if (cobieEquipmentImport) {
      const component: COBieComponentImport = cobieEquipmentImport.componentImport;
      delete component.facilitySystem;
      delete component.facilitySubsystem;
      delete component.assemblyCategory;
      delete component.nomenclature;
    }
  }
}

