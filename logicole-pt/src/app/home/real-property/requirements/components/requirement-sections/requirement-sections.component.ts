import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {from, Subject} from 'rxjs';
import {switchMap, takeUntil, tap} from 'rxjs/operators';
import {RequirementsService} from '../../../services/requirements.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {Requirement} from '../../models/requirement.model';
import {PermissionService} from '../../../../../services/permission.service';
import {ButtonTypeEnum, LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {SectionRef} from '../../../section/models/section-ref.model';
import {LoggerService, NotificationService} from '@lc-services/*';
import {SectionSummary} from '../../../section/models/section-summary.model';
import {Section} from '../../../section/models/section.model';

@Component({
  selector: 'lc-requirement-sections',
  templateUrl: './requirement-sections.component.html'
})
export class RequirementSectionsComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public requirement: Requirement;
  @Input() public newRequirement: boolean = false;
  @Input() public sectionsCollapsed: boolean = false;
  @Input() public isEditable: boolean = true;
  @Input() public hasInterimFacilityNumber: boolean = true;

  @Output() public saveSectionsClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public sectionChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  public editingSections: boolean = false;
  public loadingSections: boolean = false;
  public isAllSelected: boolean = false;
  public canEditSections = false;
  public canViewSections = false;
  public sections: SectionSummary[] = [];
  public sectionList: SectionSummary[] = [];
  public currentAvailableSections: SectionSummary[] = [];
  public allAvailableSections: SectionSummary[] = [];
  public selectedSections: SectionSummary[] = [];

  @ViewChild('availableSectionsTableWrapper')
  public availableSectionsTableWrapper: LcDataWrapperComponent;
  public availableSectionsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableSectionsTableWrapper',
    title: 'All Sections',
    dataFields: [
      {name: 'sectionName', label: 'Section Name', sortable: true, filterable: true, exportable: true},
      {name: 'installYear', label: 'Install Year', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility', sortable: true, filterable: true, exportable: true},
      {name: 'systemRef.description', label: 'Facility System', sortable: true, filterable: true, exportable: true},
      {name: 'subsystemRef.description', label: 'Facility Subsystem', sortable: true, filterable: true, exportable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly Category', sortable: true, filterable: true, exportable: true},
      {name: 'componentSubtypeRef.description', label: 'Component Subtype', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public availableSectionsPagingSelections: number[] = [10, 25, 50, 75, 100];

  private requirementUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              private requirementsApiService: RequirementsApiService,
              public requirementsService: RequirementsService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    }
    this.canViewSections = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
    this.canEditSections = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_SECTION_UPDATE);
    this.populateSectionList();
    this.requirementUpdated$.next(true);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.requirement && !changes.requirement.firstChange) {
      if (!this.utilService.compareObjectArraysById(changes.requirement.currentValue.sectionRefList, changes.requirement.previousValue.sectionRefList)) {
        this.requirementUpdated$.next(true);
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingSections = value;
    this.requirementsService.editingAnyComponent = value;
  }

  public editSections(): void {
    this.setEditing(true);
    this.selectedSections = [];
    this.loadSections();
  }

  public cancelEditSections(): void {
    this.setEditing(false);
  }

  public populateSectionList(): void {
    this.requirementUpdated$
      .pipe(
        switchMap(() => {
          this.sectionList = [];
          if (this.requirement.sectionRefList) {
            return this.requirementsApiService.getSectionsByIds(this.requirement.sectionRefList);
          } else {
            return from([]);
          }
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(sections => {
        this.sectionList = [];
        for (let i: number = 0; i < sections.length; i++) {
          const section: Section = sections[i];
          const sectionSummary = new SectionSummary();
          sectionSummary.id = section.id;
          sectionSummary.sectionName = section.sectionName;
          sectionSummary.isRecordActive = section.isRecordActive;
          sectionSummary.installYear = section.installYear;
          sectionSummary.facilityRef = section.facilityRef;
          sectionSummary.systemRef = section.systemRef;
          sectionSummary.subsystemRef = section.subsystemRef;
          sectionSummary.assemblyCategoryRef = section.assemblyCategoryRef;
          sectionSummary.componentSubtypeRef = section.componentSubtypeRef;
          sectionSummary.isRecordActiveFormatted = this.utilService.getActiveFormatted(section.isRecordActive);
          this.sectionList.push(sectionSummary);
        }
        this.sectionList = this.utilService.sortByName(this.sectionList, 'sectionName');
      });
  }

  public loadSections(): void {
    this.allAvailableSections = [];

    const facilityIds: string[] = [];

    if (this.requirement.isPackageInd) {
      if (this.requirementsService.associatedRequirementsForPackage.length > 0) {
        this.requirementsService.associatedRequirementsForPackage.forEach(requirement => {
          facilityIds.push(requirement.facilityRef.id);
        });
      }
    } else {
      if (!this.utilService.isNullOrEmpty(this.requirement.facilityRef)) {
        facilityIds.push(this.requirement.facilityRef.id);
      }
    }

    if (facilityIds.length > 0) {
      this.loadingSections = true;
      this.requirementsApiService.getSectionSummariesByFacilityIds(facilityIds)
        .pipe(
          tap(() => {
            this.loadingSections = false;
          }),
          takeUntil(this.destroy$)
        )
        .subscribe(sections => {
          this.allAvailableSections = this.utilService.sortByName(sections, 'sectionName');
          this.setSelectedSections();
          for (let i = 0; i < this.allAvailableSections.length; i++) {
            this.allAvailableSections[i].isRecordActiveFormatted = this.utilService.getActiveFormatted(this.allAvailableSections[i].isRecordActive);
            this.allAvailableSections[i].selected = this.selectedSections.filter(selection => selection.id === this.allAvailableSections[i].id).length > 0;
          }
          this.availableSectionsTableWrapper.populateDataList(this.allAvailableSections);
          this.isAllSelected = false;
        });
    }
  }

  public setSelectedSections(): void {
    if (this.utilService.isArrayNullOrEmpty(this.sectionList)) {
      return;
    }
    for (let i = 0; i < this.sectionList.length; i++) {
      const section: SectionSummary = this.sectionList[i];
      const index: number = this.selectedSections.findIndex(x => x.id === section.id);
      if (index === -1) {
        this.selectedSections.push(section);
      }
    }
  }

  public onConfirmSaveSections(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveSectionsClicked.emit();
    } else {
      this.saveSections(ButtonTypeEnum.OK);
    }
  }

  public saveSections(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      const listToSend: SectionRef[] = [];
      if (this.selectedSections.length > 0) {
        for (let i = 0; i < this.selectedSections.length; i++) {
          const ref: SectionRef = new SectionRef();
          ref.id = this.selectedSections[i].id;
          ref.installYear = this.selectedSections[i].installYear;
          ref.sectionName = this.selectedSections[i].sectionName;
          ref.subtype = this.selectedSections[i].componentSubtypeRef.description;
          listToSend.push(ref);
        }
      }
      this.requirementsService.saveRequirementSections(this.requirement, listToSend)
        .pipe(takeUntil(this.destroy$))
        .subscribe(requirement => {
          this.availableSectionsTableWrapper.populateDataList([]);
          this.setEditing(false);
          this.sectionList = this.utilService.sortByName(this.selectedSections, 'sectionName');
          this.sectionChanges.next(requirement);
        });
    } else {
      this.availableSectionsTableWrapper.populateDataList([]);
      this.setEditing(false);
    }
  }

  public trackById(index, section: SectionSummary): string {
    return section.id;
  }

  public availableSectionsAllDataUpdated(data: any): void {
    this.allAvailableSections = data.length ? data : [];
  }

  public availableSectionsDataUpdated(data: any): void {
    this.currentAvailableSections = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, section: SectionSummary): void {
    // Put the section in the list to display at the top
    if (selected) {
      this.selectedSections.push(section);
    } else {
      // Uncheck the room in the table when dismissed from the top
      const selection = this.allAvailableSections.filter(selection => selection.id === section.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedSections.findIndex(x => x.id === section.id);
      if (index !== -1) {
        this.selectedSections.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedSections = [];
    }
    for (let i = 0; i < this.allAvailableSections.length; i++) {
      this.allAvailableSections[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.selectedSections.findIndex(x => x.id === this.allAvailableSections[i].id);
        if (index === -1) {
          this.selectedSections.push(this.allAvailableSections[i]);
        }
      }
    }
  }

  public selectSectionSummary(sectionSummary: SectionSummary): void {
    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': sectionSummary.id});
  }
}
