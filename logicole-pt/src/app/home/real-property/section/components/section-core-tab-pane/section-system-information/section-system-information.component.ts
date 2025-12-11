import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {FacilitySystemRef} from '../../../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {takeUntil} from 'rxjs/operators';
import {LoggerService, NotificationService} from '@lc-services/*';
import {SectionSystemInformationAndClassification} from '../../../models/section-system-information-and-classification.model';
import {AssemblyCategoryRef} from '../../../../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../../../../reference-data/sections-lookup/models/component-subtype-ref.model';
import {SectionService} from '../../../../services/section.service';
import {SectionApiService} from '../../../../services/section-api.service';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';

class FacilitySystemRefWrapper extends FacilitySystemRef {
  public text?: string;
}

class FacilitySubsystemRefWrapper extends FacilitySubsystemRef {
  public text?: string;
}

class AssemblyCategoryRefWrapper extends AssemblyCategoryRef {
  public text?: string;
}

class ComponentSubtypeRefWrapper extends ComponentSubtypeRef {
  public text?: string;
}

@Component({
  selector: 'lc-section-system-information',
  templateUrl: './section-system-information.component.html',
  styles: []
})
export class SectionSystemInformationComponent implements OnInit, OnDestroy {

  @ViewChild('editSystemInformationForm') public editSystemInformationForm: NgForm;
  @Input() public newSection: boolean = false;

  @ViewChild('confirmAssemblageCategoryBox', {static: true}) public confirmAssemblageCategoryBox: LcMessageBox2Component;
  public confirmAssemblageCategoryBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
    modalSize: 'small',
    allowBackdropClickToClose: false
  };

  public sectionSystemInformationEdit: SectionSystemInformationAndClassification;
  public collapsed: boolean = false;

  public minConditionValue: number = 0;
  public maxConditionValue: number = 100;

  public loadingSystemRefs: boolean = false;
  public currentSystemRef: FacilitySystemRef = null;
  public currentSystem: FacilitySystemRefWrapper;

  public loadingSubsystemRefs: boolean = false;
  public currentSubsystemRef: FacilitySubsystemRef = null;
  public currentSubsystem: FacilitySubsystemRefWrapper;

  public loadingAssemblyCategories: boolean = false;
  public preSelectedAssemblyCategories: AssemblyCategoryRefWrapper[] = [];
  public selectedAssemblyCategories: AssemblyCategoryRefWrapper[] = [];
  public currentAssemblyCategory: AssemblyCategoryRefWrapper;

  public loadingComponentSubtypes: boolean = false;
  public preSelectedComponentSubtypes: ComponentSubtypeRefWrapper[] = [];
  public selectedComponentSubtypes: ComponentSubtypeRefWrapper[] = [];
  public currentComponentSubtype: ComponentSubtypeRefWrapper;

  public wrappedSystems: FacilitySystemRefWrapper[] = [];
  public wrappedSubsystems: FacilitySubsystemRefWrapper[] = [];
  public wrappedAssemblyCategories: AssemblyCategoryRefWrapper[] = [];
  public wrappedComponentSubtypes: ComponentSubtypeRefWrapper[] = [];

  public newSubsystemConditionIndex: number = 0;
  public newSystemConditionIndex: number = 0;
  public newSystemReplacementCost: number = 0.00;
  public newSubsystemReplacementCost: number = 0.00;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private previousAssemblyCategory: AssemblyCategoryRefWrapper;

  constructor(public utilService: UtilService,
              public logger: LoggerService,
              public sectionService: SectionService,
              public sectionApiService: SectionApiService,
              public sectionsLookupService: SectionsLookupService,
              public notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.sectionService.editingSystemInformation = false;
    if (this.newSection) {
      this.wrapSystemRefs(this.sectionsLookupService.facilitySystems);
      this.sectionSystemInformationEdit = new SectionSystemInformationAndClassification();

      if (this.sectionService.addingNewSectionLikeSelectedSection) {
        // if this component is being displayed on the New Section view when doing a "clone"
        this.setCurrentSystemInformation();
        this.getFacilitySubsystemsByFacilitySystemId();
        this.getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId();
        this.getComponentSubtypesBySystemHierarchyIds();
        this.sectionSystemInformationEdit.systemRef = this.sectionService.selectedSection.systemRef;
        this.sectionSystemInformationEdit.subsystemRef = this.sectionService.selectedSection.subsystemRef;
        this.sectionSystemInformationEdit.assemblyCategoryRef = this.sectionService.selectedSection.assemblyCategoryRef;
        this.sectionSystemInformationEdit.componentSubtypeRef = this.sectionService.selectedSection.componentSubtypeRef;
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onConfirmAssemblageCategoryBox(action: ButtonTypeEnum) {
    switch (action) {
      case ButtonTypeEnum.No:
        this.currentAssemblyCategory = this.previousAssemblyCategory;
        this.confirmAssemblageCategoryBox.hideDialog();
        break;
      case ButtonTypeEnum.Yes:
        // this.sectionService.selectedSection.assetRefList = [];
        // this.sectionService.newSectionAssemblyCategoryRef = this.currentAssemblyCategory;
        this.currentComponentSubtype = null;
        this.loadComponentSubtypes();
        break;
    }
  }

  private setCurrentSystemInformation() {
    this.currentSystem = this.getFacilitySystemRefWrapper(
      this.sectionService.selectedSection.systemRef.id,
      this.sectionService.selectedSection.systemRef.code,
      this.sectionService.selectedSection.systemRef.description,
      this.sectionService.selectedSection.systemRef.managedByNodeRef);

    this.currentSubsystem = this.getFacilitySubsystemRefWrapper(
      this.sectionService.selectedSection.subsystemRef.id,
      this.sectionService.selectedSection.subsystemRef.code,
      this.sectionService.selectedSection.subsystemRef.description,
      this.sectionService.selectedSection.subsystemRef.managedByNodeRef);

    this.currentAssemblyCategory = this.getAssemblyCategoryRefWrapper(
      this.sectionService.selectedSection.assemblyCategoryRef.id,
      this.sectionService.selectedSection.assemblyCategoryRef.code,
      this.sectionService.selectedSection.assemblyCategoryRef.description);

    this.currentComponentSubtype = this.getComponentSubtypeRefWrapper(
      this.sectionService.selectedSection.componentSubtypeRef.id,
      this.sectionService.selectedSection.componentSubtypeRef.description,
      this.sectionService.selectedSection.componentSubtypeRef.measurementUnit);
  }

  // used by new section component
  public getSectionSystemInformationEdit() {
    this.sectionSystemInformationEdit = new SectionSystemInformationAndClassification();
    this.sectionSystemInformationEdit.systemRef = this.getSystemRef(this.currentSystem);
    this.sectionSystemInformationEdit.subsystemRef = this.getSubsystemRef(this.currentSubsystem);
    this.sectionSystemInformationEdit.assemblyCategoryRef = this.getAssemblyCategoryRef(this.currentAssemblyCategory);
    this.sectionSystemInformationEdit.componentSubtypeRef = this.getComponentSubtypeRef(this.currentComponentSubtype);
    return this.sectionSystemInformationEdit;
  }

  public editSystemInfo(): void {
    this.collapsed = false;
    this.sectionSystemInformationEdit = new SectionSystemInformationAndClassification(this.sectionService.selectedSection);
    this.currentSystemRef = this.sectionService.selectedSection.systemRef;
    this.currentSubsystemRef = this.sectionService.selectedSection.subsystemRef;

    this.loadAssemblyCategories();

    if (this.sectionService.selectedSection.assetRefList.length === 0) {
      this.wrapSystemRefs(this.sectionsLookupService.facilitySystems);
      this.setCurrentSystemInformation();
      this.getFacilitySubsystemsByFacilitySystemId();
      this.getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId();
      this.getComponentSubtypesBySystemHierarchyIds();
    }

    this.preSelectedComponentSubtypes = [];
    this.preSelectedComponentSubtypes.push(this.getComponentSubtypeRefWrapper(this.sectionService.selectedSection.componentSubtypeRef.id,
      this.sectionService.selectedSection.componentSubtypeRef.description, this.sectionService.selectedSection.componentSubtypeRef.measurementUnit));
    this.currentComponentSubtype = this.getComponentSubtypeRefWrapper(this.sectionService.selectedSection.componentSubtypeRef.id,
      this.sectionService.selectedSection.componentSubtypeRef.description, this.sectionService.selectedSection.componentSubtypeRef.measurementUnit);
    this.sectionService.editingSystemInformation = true;
    this.sectionService.editingAnyComponent = true;

    this.previousAssemblyCategory = this.getAssemblyCategoryRefWrapper(
      this.sectionService.selectedSection.assemblyCategoryRef.id,
      this.sectionService.selectedSection.assemblyCategoryRef.code,
      this.sectionService.selectedSection.assemblyCategoryRef.description);
  }

  public cancelEditSystemInfo(): void {
    this.sectionService.editingSystemInformation = false;
    this.sectionService.editingAnyComponent = false;
  }

  public save(): void {
    this.saveSystemInfo();
  }

  public saveSystemInfo(): void {
    if (this.isValid()) {
      this.sectionSystemInformationEdit.systemRef = this.sectionService.newSectionSystemRef;
      this.sectionSystemInformationEdit.subsystemRef = this.sectionService.newSectionSubsystemRef;
      this.sectionSystemInformationEdit.assemblyCategoryRef = this.getAssemblyCategoryRef(this.currentAssemblyCategory);
      this.sectionSystemInformationEdit.componentSubtypeRef = this.getComponentSubtypeRef(this.currentComponentSubtype);

      this.sectionApiService.updateSectionSystemInformation(this.sectionSystemInformationEdit).pipe(takeUntil(this.destroy$)).subscribe(section => {
        this.sectionService.setSelectedSection(section);
        this.notificationService.successMsg('Section System Information has been updated');
        this.sectionService.editingSystemInformation = false;
        this.sectionService.editingAnyComponent = false;

        this.sectionService.refreshAssetListRequired$.next(true);
        // refresh Section Summaries list
        this.sectionService.refreshSectionManagementDataRequired$.next(true);
      });
    }
  }

  public isValid(): boolean {
    let valid: boolean = true;
    if (this.editSystemInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editSystemInformationForm));
      valid = false;
    }
    return valid;

  }

  private loadAssemblyCategories() {
    this.loadingAssemblyCategories = true;
    const assemblyCategoriesSubscription = this.sectionApiService.getAssemblyCategoriesForSection(this.sectionService.selectedSection.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((assemblyCategories) => {
        this.processAssemblyCategories(assemblyCategories);
      });
    assemblyCategoriesSubscription.add(() => this.loadingAssemblyCategories = false);
  }

  private wrapSystemRefs(systemRefs) {
    const systemRefList = this.utilService.sortByName(systemRefs, 'code');
    this.wrappedSystems = systemRefList.map(systemRef => this.getFacilitySystemRefWrapper(systemRef.id, systemRef.code, systemRef.description, systemRef.managedByNodeRef));
  }

  private wrapSubsystemRefs(subsystemRefs) {
    const subsystemRefList = this.utilService.sortByName(subsystemRefs, 'code');
    this.wrappedSubsystems = subsystemRefList.map(subsystemRef => this.getFacilitySubsystemRefWrapper(subsystemRef.id, subsystemRef.code, subsystemRef.description, subsystemRef.managedByNodeRef));
  }

  private wrapAssemblyCategoryRefs(assemblyCategoryRefs) {
    const assemblyCategoryList = this.utilService.sortByName(assemblyCategoryRefs, 'code');
    this.wrappedAssemblyCategories =
      assemblyCategoryList.map(assemblyCategoryRef => this.getAssemblyCategoryRefWrapper(assemblyCategoryRef.id, assemblyCategoryRef.code, assemblyCategoryRef.description));
  }

  private wrapComponentSubtypeRefs(componentSubtypeRefs) {
    const componentSubtypeList = this.utilService.sortByName(componentSubtypeRefs, 'description');
    this.wrappedComponentSubtypes =
      componentSubtypeList.map(componentSubtypeRef => this.getComponentSubtypeRefWrapper(componentSubtypeRef.id, componentSubtypeRef.description, componentSubtypeRef.measurementUnit));
    // this.logger.debug(`wrapComponentSubtypeRefs() this.wrappedComponentSubtypes: ${JSON.stringify(this.wrappedComponentSubtypes)}`);
  }

  private processAssemblyCategories(assemblyCategories) {
    const assemblyList = this.utilService.sortByName(assemblyCategories, 'code');
    this.selectedAssemblyCategories = assemblyList.map(assembly => this.getAssemblyCategoryRefWrapper(assembly.id, assembly.code, assembly.description));
    this.preSelectedAssemblyCategories = [];
    this.preSelectedAssemblyCategories.push(this.getAssemblyCategoryRefWrapper(this.sectionService.selectedSection.assemblyCategoryRef.id,
      this.sectionService.selectedSection.assemblyCategoryRef.code,
      this.sectionService.selectedSection.assemblyCategoryRef.description));
    this.currentAssemblyCategory = this.getAssemblyCategoryRefWrapper(this.sectionService.selectedSection.assemblyCategoryRef.id,
      this.sectionService.selectedSection.assemblyCategoryRef.code,
      this.sectionService.selectedSection.assemblyCategoryRef.description);
    if (!this.newSection || (this.newSection && this.sectionService.addingNewSectionLikeSelectedSection)) {
      // doing edit of existing section or cloning an existing section
      this.loadComponentSubtypes();
    }
  }

  private loadComponentSubtypes() {
    this.loadingComponentSubtypes = true;
    const categorySubtypesSubscription = this.sectionApiService.getComponentSubtypesForSectionAssemblyCategory(this.sectionService.selectedSection.id,
      this.getAssemblyCategoryRef(this.currentAssemblyCategory))
      .pipe(takeUntil(this.destroy$))
      .subscribe((componentSubtypes) => {
        this.processComponentSubtypes(componentSubtypes);
      });
    categorySubtypesSubscription.add(() => this.loadingComponentSubtypes = false);
  }

  private processComponentSubtypes(categorySubtypes) {
    const subtypeList = this.utilService.sortByName(categorySubtypes, 'description');
    if (!this.newSection || (this.newSection && this.sectionService.addingNewSectionLikeSelectedSection)) {
      // doing edit of existing section or cloning an existing section
      this.selectedComponentSubtypes = subtypeList.map(subtype => this.getComponentSubtypeRefWrapper(subtype.id, subtype.description, subtype.measurementUnit));
    } else {
      // creating a new section
      this.wrappedComponentSubtypes = subtypeList.map(subtype => this.getComponentSubtypeRefWrapper(subtype.id, subtype.description, subtype.measurementUnit));
    }
  }

  private getSystemRef(ref: FacilitySystemRefWrapper) {
    const systemRef: FacilitySystemRef = new FacilitySystemRef();
    if (ref) {
      systemRef.id = ref.id;
      systemRef.code = ref.code;
      systemRef.description = ref.description;
      systemRef.managedByNodeRef = ref.managedByNodeRef;
    }
    return systemRef;
  }

  private getSubsystemRef(ref: FacilitySubsystemRefWrapper) {
    const subsystemRef: FacilitySubsystemRef = new FacilitySubsystemRef();
    if (ref) {
      subsystemRef.id = ref.id;
      subsystemRef.code = ref.code;
      subsystemRef.description = ref.description;
      subsystemRef.managedByNodeRef = ref.managedByNodeRef;
    }
    return subsystemRef;
  }

  private getAssemblyCategoryRef(ref: AssemblyCategoryRefWrapper) {
    const categoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();
    if (ref) {
      categoryRef.id = ref.id;
      categoryRef.code = ref.code;
      categoryRef.description = ref.description;
    }
    return categoryRef;
  }

  private getComponentSubtypeRef(ref: ComponentSubtypeRef) {
    const subtypeRef: ComponentSubtypeRef = new ComponentSubtypeRef();
    if (ref) {
      subtypeRef.id = ref.id;
      subtypeRef.description = ref.description;
      subtypeRef.measurementUnit = ref.measurementUnit;
    }
    return subtypeRef;
  }

  private getFacilitySystemRefWrapper(id: string, code: string, description: string, managedByNodeRef: OrganizationRef): FacilitySystemRefWrapper {
    return {
      id: id,
      code: code,
      description: description,
      managedByNodeRef: managedByNodeRef,
      text: code + ' - ' + description,
    } as FacilitySystemRefWrapper;
  }

  private getFacilitySubsystemRefWrapper(id: string, code: string, description: string, managedByNodeRef: OrganizationRef): FacilitySubsystemRefWrapper {
    return {
      id: id,
      code: code,
      description: description,
      managedByNodeRef: managedByNodeRef,
      text: code + ' - ' + description,
    } as FacilitySubsystemRefWrapper;
  }

  private getAssemblyCategoryRefWrapper(id: string, code: string, description: string): AssemblyCategoryRefWrapper {
    return {
      id: id,
      code: code,
      description: description,
      text: code + ' - ' + description,
    } as AssemblyCategoryRefWrapper;
  }

  private getComponentSubtypeRefWrapper(id: string, description: string, measurementUnit: string): ComponentSubtypeRefWrapper {
    return {
      id: id,
      description: description,
      measurementUnit: measurementUnit,
      text: description,
    } as ComponentSubtypeRefWrapper;
  }

  public newFacilitySystemChanged(): void {
    this.currentSubsystem = null;
    this.wrappedSubsystems = [];
    this.currentAssemblyCategory = null;
    this.wrappedAssemblyCategories = [];
    this.currentComponentSubtype = null;
    this.wrappedComponentSubtypes = [];
    this.sectionService.newSectionSystemRef = this.currentSystem;
    this.getFacilitySubsystemsByFacilitySystemId();
  }

  public newFacilitySubsystemChanged(): void {
    this.currentAssemblyCategory = null;
    this.wrappedAssemblyCategories = [];
    this.currentComponentSubtype = null;
    this.wrappedComponentSubtypes = [];
    this.sectionService.newSectionSubsystemRef = this.currentSubsystem;
    this.getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId();
  }

  public onNewAssemblyCategoryChanged(data: any): void {
    this.logger.info('onNewAssemblyCategoryChanged');
    this.currentComponentSubtype = null;
    this.wrappedComponentSubtypes = [];
    this.sectionService.newSectionAssemblyCategoryRef = this.currentAssemblyCategory;
    this.getComponentSubtypesBySystemHierarchyIds();
    // TODO:  Need to revisit and refactor "Create New Section"
  }

  public newComponentSubtypeChanged(): void {
    this.sectionService.newSectionComponentSubtypeRef = this.currentComponentSubtype;
    this.sectionService.setMeasurementUnitPerSelectedComponentSubtype(this.currentComponentSubtype ? this.currentComponentSubtype.measurementUnit : null);
    this.sectionService.refreshMeasurementUnitRequired$.next(true);
  }

  public onAssemblyCategoryChanged(data: any): void {
    if (this.sectionService.selectedSection.assetRefList) {
      this.confirmAssemblageCategoryBox.showDialog();
    }
  }

  public componentSubtypeChanged(): void {
    this.sectionService.newSectionComponentSubtypeRef = this.currentComponentSubtype;
    this.sectionService.setMeasurementUnitPerSelectedComponentSubtype(this.currentComponentSubtype ? this.currentComponentSubtype.measurementUnit : null);
    this.sectionService.refreshMeasurementUnitRequired$.next(true);
  }

  public getFacilitySubsystemsByFacilitySystemId() {
    this.sectionApiService.getFacilitySubsystemsByFacilitySystemId(this.currentSystem ? this.currentSystem.id : null)
      .pipe(takeUntil(this.destroy$))
      .subscribe((facilitySubsystemRefs) => {
        this.wrapSubsystemRefs(facilitySubsystemRefs);
      });
  }

  public getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId() {
    this.sectionApiService.getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId(
      this.currentSystem ? this.currentSystem.id : null,
      this.currentSubsystem ? this.currentSubsystem.id : null
    )
      .pipe(takeUntil(this.destroy$))
      .subscribe((assemblyCategoryRefs) => {
        this.wrapAssemblyCategoryRefs(assemblyCategoryRefs);
      });
  }

  public getComponentSubtypesBySystemHierarchyIds() {
    this.sectionApiService.getComponentSubtypesBySystemHierarchyIds(
      this.currentSystem ? this.currentSystem.id : null,
      this.currentSubsystem ? this.currentSubsystem.id : null,
      this.currentAssemblyCategory ? this.currentAssemblyCategory.id : null
    )
      .pipe(takeUntil(this.destroy$))
      .subscribe((componentSubtypeRefs) => {
        this.wrapComponentSubtypeRefs(componentSubtypeRefs);
      });
  }

  public onChange(event: Event, name: string) {
    const value = parseInt(((event.target as HTMLInputElement).value), 0);
    if (isNaN(value)) {
      switch (name) {
        case 'systemConditionIndex':
          this.sectionSystemInformationEdit.systemConditionIndex = 0;
          break;
        case 'subsystemConditionIndex':
          this.sectionSystemInformationEdit.subsystemConditionIndex = 0;
          break;
        case 'newSystemConditionIndex':
          this.newSystemConditionIndex = 0;
          break;
        case 'newSubsystemConditionIndex':
          this.newSubsystemConditionIndex = 0;
          break;
        default:
          this.logger.error('section-system-information.onChange - invalid field name passed: ' + name);
          break;
      }
    }
  }
}
