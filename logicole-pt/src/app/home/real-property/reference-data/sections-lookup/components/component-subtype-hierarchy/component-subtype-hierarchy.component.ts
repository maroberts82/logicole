import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {ComponentSubtypeHierarchy} from '../../models/component-subtype-hierarchy.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {FacilitySystemRef} from '../../../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../../models/component-subtype-ref.model';
import {ElementConstants} from '../../../../../../constants';

@Component({
  selector: 'lc-component-subtype-hierarchy',
  templateUrl: './component-subtype-hierarchy.component.html'
})
export class ComponentSubtypeHierarchyComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Component Subtype Hierarchy';
  public loadingData: boolean = false;
  public lookups: Array<ComponentSubtypeHierarchy>;
  public editLookups: Array<ComponentSubtypeHierarchy>;
  public editRow: ComponentSubtypeHierarchy = null;
  public lookup: ComponentSubtypeHierarchy = null;
  public lookupForDeletion: ComponentSubtypeHierarchy = new ComponentSubtypeHierarchy();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public facilitySystemsList: Array<any> = [];
  public facilitySubsystemsList: Array<any> = [];
  public assemblyCategoriesList: Array<any> = [];
  public componentSubtypeList: Array<any> = [];
  public tempFacSystem: FacilitySystemRef = new FacilitySystemRef();
  public tempFacSubsystem: FacilitySubsystemRef = new FacilitySubsystemRef();
  public tempAssemblyCategory: AssemblyCategoryRef = new AssemblyCategoryRef();
  public tempComponentSubtype: ComponentSubtypeRef = new ComponentSubtypeRef();
  public componentSubtypeHierarchyPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_SECTIONS_UPDATE;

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
    title: 'Component Subtype Hierarchy',
    dataFields: [
      {name: 'systemRef.code', label: 'System Code', sortable: true, filterable: true, exportable: true},
      {name: 'systemRef.description', label: 'System Description', sortable: true, filterable: true, exportable: true},
      {name: 'subsystemRef.code', label: 'Subsystem Code', sortable: true, filterable: true, exportable: true},
      {name: 'subsystemRef.description', label: 'Subsystem Description', sortable: true, filterable: true, exportable: true},
      {name: 'assemblyCategoryRef.code', label: 'Assembly Code', sortable: true, filterable: true, exportable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly Description', sortable: true, filterable: true, exportable: true},
      {name: 'componentSubtypeRef.description', label: 'Subtype Description', sortable: true, filterable: true, exportable: true},
      {name: 'componentSubtypeRef.measurement', label: 'Subtype Unit Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true }
    ],
    exportSettings: {
      columns: [
        {header: 'System Code', fieldName: 'systemRef.code'},
        {header: 'System Description', fieldName: 'systemRef.description'},
        {header: 'Subsystem Code', fieldName: 'subsystemRef.code'},
        {header: 'Subsystem Description', fieldName: 'subsystemRef.description'},
        {header: 'Assembly Code', fieldName: 'assemblyCategoryRef.code'},
        {header: 'Assembly Description', fieldName: 'assemblyCategoryRef.description'},
        {header: 'Subtype Description', fieldName: 'componentSubtypeRef.description'},
        {header: 'Subtype Unit Code', fieldName: 'componentSubtypeRef.measurementUnit'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'componentSubtypeHierarchyLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(public sectionsLookupService: SectionsLookupService,
              private loginService: LoginService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.initFacilitySystems();
    this.initFacilitySubsystems();
    this.initAssemblyCategories();
    this.initComponentSubtypes();
    this.getAllLookups();
  }

  public  populateDataWrapper() {
    this.lookupWrapperComponent.populateDataList(this.lookups);
  }

  public dataDisplayUpdated(data: ComponentSubtypeHierarchy[]): void {
     this.lookups = data || [];
  }

  public allDataUpdated(allData: any[]): void {

  }

  public trackLookups(index: number, record: ComponentSubtypeHierarchy) {
    return record.id;
  }

  public isEditingThisRow(record: ComponentSubtypeHierarchy): boolean {
    return this.editRow && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow !== null;
  }

  public editClicked(record: ComponentSubtypeHierarchy): void {
    this.editRow = record;
    this.editLookups = this.lookups.map(obj => new ComponentSubtypeHierarchy(obj));
  }

  public saveClicked(lookup: ComponentSubtypeHierarchy): void {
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
    this.sectionsLookupService.getComponentSubtypeHierarchies()
      .pipe(takeUntil(this.destroy$))
      .subscribe(lookups => {
        this.lookups = lookups;
        this.populateDataWrapper();
        this.loadingData = false;
      });
  }

  public setDeletionLookup(lookup: ComponentSubtypeHierarchy) {
    this.lookupForDeletion = lookup;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteLookup(this.lookupForDeletion);
    } else {
      this.lookupForDeletion = new ComponentSubtypeHierarchy();
    }
  }

  public deleteLookup(record: ComponentSubtypeHierarchy) {
    this.loadingData = true;
    this.sectionsLookupService.deleteComponentSubtypeHierarchy(record)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllLookups();
        this.loadingData = false;
      });
  }

  public saveLookup(lookup: ComponentSubtypeHierarchy) {
    this.loadingData = true;
    this.sectionsLookupService.updateComponentSubtypeHierarchy(lookup)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.editRow = null;
        this.editLookups = null;
        this.getAllLookups();
        this.loadingData = false;
      });
  }
  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLookup() {
    this.lookup = new ComponentSubtypeHierarchy();
  }

  public addingLookup(): boolean {
    return this.lookup === null;
  }

  public saveNewLookup() {
    this.loadingData = true;
    this.lookup.systemRef = new FacilitySystemRef(this.tempFacSystem);
    this.lookup.componentSubtypeRef = new ComponentSubtypeRef(this.tempComponentSubtype);
    this.lookup.assemblyCategoryRef = new AssemblyCategoryRef(this.tempAssemblyCategory);
    this.lookup.subsystemRef = new FacilitySubsystemRef(this.tempFacSubsystem);
    this.sectionsLookupService.createComponentSubtypeHierarchy(this.lookup)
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
    return `Are you sure you want to delete this ${this.lookupTypeText}`;
  }

  public initFacilitySystems(): void {
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.facilitySystems)) {
      for (let i: number = 0; i < this.sectionsLookupService.facilitySystems.length; i++) {
        this.facilitySystemsList.push({
          optionValue: this.sectionsLookupService.facilitySystems[i].code,
          code: this.sectionsLookupService.facilitySystems[i].code
        });
      }
    }
  }

  public setNewFacilitySystems(facilitySystemsCode: any): void {
    if (typeof facilitySystemsCode === 'string') {
      for (let i: number = 0; i < this.facilitySystemsList.length; i++) {
        if (this.facilitySystemsList[i].optionValue === facilitySystemsCode) {
          facilitySystemsCode = this.facilitySystemsList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.facilitySystems)) {
      for (let i: number = 0; i < this.sectionsLookupService.facilitySystems.length; i++) {
        if (this.sectionsLookupService.facilitySystems[i].code === facilitySystemsCode.code) {
          this.tempFacSystem.code = this.sectionsLookupService.facilitySystems[i].code;
          this.tempFacSystem.description = this.sectionsLookupService.facilitySystems[i].description;
          break;
        }
      }
    }
  }

  public setNewFacilitySubsystems(facilitySystemsCode: any): void {
    if (typeof facilitySystemsCode === 'string') {
      for (let i: number = 0; i < this.facilitySubsystemsList.length; i++) {
        if (this.facilitySubsystemsList[i].optionValue === facilitySystemsCode) {
          facilitySystemsCode = this.facilitySubsystemsList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.facilitySubsystems)) {
      for (let i: number = 0; i < this.sectionsLookupService.facilitySubsystems.length; i++) {
        if (this.sectionsLookupService.facilitySubsystems[i].code === facilitySystemsCode.code) {
          this.tempFacSubsystem.code = this.sectionsLookupService.facilitySubsystems[i].code;
          this.tempFacSubsystem.description = this.sectionsLookupService.facilitySubsystems[i].description;
          break;
        }
      }
    }
  }

  public setNewAssemblyCategory(assemblyCode: any): void {
    if (typeof assemblyCode === 'string') {
      for (let i: number = 0; i < this.assemblyCategoriesList.length; i++) {
        if (this.assemblyCategoriesList[i].optionValue === assemblyCode) {
          assemblyCode = this.assemblyCategoriesList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.assemblyCategories)) {
      for (let i: number = 0; i < this.sectionsLookupService.assemblyCategories.length; i++) {
        if (this.sectionsLookupService.assemblyCategories[i].code === assemblyCode.code) {
          this.tempAssemblyCategory.code = this.sectionsLookupService.assemblyCategories[i].code;
          this.tempAssemblyCategory.description = this.sectionsLookupService.assemblyCategories[i].description;
          break;
        }
      }
    }
  }

  public setNewSubtype(subtypeDesc: any): void {
    if (typeof subtypeDesc === 'string') {
      for (let i: number = 0; i < this.componentSubtypeList.length; i++) {
        if (this.componentSubtypeList[i].optionValue === subtypeDesc) {
          subtypeDesc = this.componentSubtypeList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.componentSubtypes)) {
      for (let i: number = 0; i < this.sectionsLookupService.componentSubtypes.length; i++) {
        if (this.sectionsLookupService.componentSubtypes[i].description === subtypeDesc.description) {
          this.tempComponentSubtype.description = this.sectionsLookupService.componentSubtypes[i].description;
//          this.tempComponentSubtype.measurementUnit = this.sectionsLookupService.componentSubtypes[i].measurementUnit;
          break;
        }
      }
    }
  }

  public setFacilitySystems(facilitySystemsCode: any): void {
    if (typeof facilitySystemsCode === 'string') {
      for (let i: number = 0; i < this.facilitySystemsList.length; i++) {
        if (this.facilitySystemsList[i].optionValue === facilitySystemsCode) {
          facilitySystemsCode = this.facilitySystemsList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.facilitySystems)) {
      for (let i: number = 0; i < this.sectionsLookupService.facilitySystems.length; i++) {
          if (this.sectionsLookupService.facilitySystems[i].code === facilitySystemsCode.code) {
            this.editRow.systemRef.code = this.sectionsLookupService.facilitySystems[i].code;
            this.editRow.systemRef.description = this.sectionsLookupService.facilitySystems[i].description;
            break;
          }
       }
    }
  }

  public initFacilitySubsystems(): void {
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.facilitySubsystems)) {
      for (let i: number = 0; i < this.sectionsLookupService.facilitySubsystems.length; i++) {
        this.facilitySubsystemsList.push({
          optionValue: this.sectionsLookupService.facilitySubsystems[i].code,
          code: this.sectionsLookupService.facilitySubsystems[i].code
        });
      }
    }
  }

  public setFacilitySubsystems(facilitySubsystemsCode: any): void {
    if (typeof facilitySubsystemsCode === 'string') {
      for (let i: number = 0; i < this.facilitySubsystemsList.length; i++) {
        if (this.facilitySubsystemsList[i].optionValue === facilitySubsystemsCode) {
          facilitySubsystemsCode = this.facilitySubsystemsList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.facilitySubsystems)) {
      for (let i: number = 0; i < this.sectionsLookupService.facilitySubsystems.length; i++) {
        if (this.sectionsLookupService.facilitySubsystems[i].code === facilitySubsystemsCode.code) {
          this.editRow.subsystemRef.code = this.sectionsLookupService.facilitySubsystems[i].code;
          this.editRow.subsystemRef.description = this.sectionsLookupService.facilitySubsystems[i].description;
          break;
        }
      }
    }
  }

  public initAssemblyCategories(): void {
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.assemblyCategories)) {
      for (let i: number = 0; i < this.sectionsLookupService.assemblyCategories.length; i++) {
        this.assemblyCategoriesList.push({
          optionValue: this.sectionsLookupService.assemblyCategories[i].code,
          code: this.sectionsLookupService.assemblyCategories[i].code
        });
      }
    }
  }

  public setAssemblyCategory(assemblyCode: any): void {
    if (typeof assemblyCode === 'string') {
      for (let i: number = 0; i < this.assemblyCategoriesList.length; i++) {
        if (this.assemblyCategoriesList[i].optionValue === assemblyCode) {
          assemblyCode = this.assemblyCategoriesList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.assemblyCategories)) {
      for (let i: number = 0; i < this.sectionsLookupService.assemblyCategories.length; i++) {
        if (this.sectionsLookupService.assemblyCategories[i].code === assemblyCode.code) {
          this.editRow.assemblyCategoryRef.code = this.sectionsLookupService.assemblyCategories[i].code;
          this.editRow.assemblyCategoryRef.description = this.sectionsLookupService.assemblyCategories[i].description;
          break;
        }
      }
    }
  }

  public initComponentSubtypes(): void {
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.componentSubtypes)) {
      for (let i: number = 0; i < this.sectionsLookupService.componentSubtypes.length; i++) {
        this.componentSubtypeList.push({
          optionValue: this.sectionsLookupService.componentSubtypes[i].description,
          description: this.sectionsLookupService.componentSubtypes[i].description
        });
      }
    }
  }

  public setComponentSubtype(componentSubtype: any): void {
    if (typeof componentSubtype === 'string') {
      for (let i: number = 0; i < this.componentSubtypeList.length; i++) {
        if (this.componentSubtypeList[i].optionValue === componentSubtype) {
          componentSubtype = this.componentSubtypeList[i];
          break;
        }
      }
    }
    if (!this.utilService.isNullOrEmpty(this.sectionsLookupService.componentSubtypes)) {
      for (let i: number = 0; i < this.sectionsLookupService.componentSubtypes.length; i++) {
        if (this.sectionsLookupService.componentSubtypes[i].description === componentSubtype.description) {
          this.editRow.componentSubtypeRef.description = this.sectionsLookupService.componentSubtypes[i].description;
//          this.editRow.componentSubtypeRef.measurementUnit = this.sectionsLookupService.componentSubtypes[i].measurementUnit;
          break;
        }
      }
    }
  }


}
