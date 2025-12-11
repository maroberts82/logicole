import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {EMPTY, Subject} from 'rxjs';
import {switchMap, takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RequirementRef} from '../../../../requirements/models/requirement-ref.model';
import {Project} from '../../../models/project.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {RequirementSummary} from '../../../../requirements/models/requirement-summary.model';
import {ProjectService} from '../../../../services/project.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {RequirementsService} from '../../../../services/requirements.service';

@Component({
  selector: 'lc-project-associated-requirements',
  templateUrl: './project-associated-requirements.component.html'
})
export class ProjectAssociatedRequirementsComponent implements OnInit, OnDestroy, OnChanges {

  @Input() public project: Project;
  @Input() public isEditing: boolean;
  @Input() public newProject: boolean = false;
  @Output() public savedRequirementRefs: EventEmitter<RequirementRef[]> = new EventEmitter<RequirementRef[]>();

  public requirementsCollapsed: boolean = false;
  public loadingRequirements: boolean = false;
  public isAllSelected: boolean = false;
  public allAvailableRequirements: RequirementSummary[] = [];
  public currentAvailableRequirements: RequirementSummary[] = [];
  public selectedRequirements: RequirementSummary[] = [];
  public associatedRequirementList: RequirementSummary[] = [];
  public canViewSelectedRequirements: boolean = false;
  public canEditAssociatedRequirements: boolean = false;
  public totalEstimateDesignAmount: number = 0;
  public totalEstimateWorkAmount: number = 0;
  public totalEstimateAmount: number = 0;
  public editingRequirements: boolean = false;

  @ViewChild('availableRequirementsTableWrapper')
  public availableRequirementsTableWrapperComponent: LcDataWrapperComponent;
  public availableRequirementsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableRequirementsTableWrapper',
    title: 'All Requirements',
    dataFields: [
      {name: 'requirementNumber', label: 'Requirement Number', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'requester', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'requestDateFormatted', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'requirementType', label: 'Requirement Type', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Title', sortable: true, filterable: true, exportable: true},
      {name: 'estimateDesignAmt', label: 'Design Estimate', sortable: true, filterable: true, exportable: true},
      {name: 'estimateWorkAmt', label: 'Work Estimate', sortable: true, filterable: true, exportable: true},
      {name: 'totalEstimate', label: 'Total Estimate', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public availableRequirementsPagingSelections: number[] = [10, 25, 50, 75, 100];

  private projectUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              public requirementService: RequirementsService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private datePipe: DmlesDatePipe,
              public utilService: UtilService) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.projectUpdated$.next(true);
    }
  }
  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.project.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
    } else {
      this.populateRequirementFacility();
    }

    this.canViewSelectedRequirements = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW);
    this.canEditAssociatedRequirements = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ASSOCIATED_REQUIREMENTS_UPDATE);
    this.projectUpdated$.next(true);
  }

  public setEditing(value: boolean) {
    this.editingRequirements = value;
    this.projectService.editingChanged$.next(value);
  }

  public populateRequirementFacility() {
    this.projectUpdated$
      .pipe(
        switchMap(() => {
          this.associatedRequirementList = [];
          if (this.project.requirementRefList) {
            return this.projectService.getRequirementSummariesByProject(this.project);
          } else {
            return EMPTY;
          }
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(requirements => {
        this.totalEstimateDesignAmount = 0;
        this.totalEstimateWorkAmount = 0;
        this.totalEstimateAmount = 0;
        this.associatedRequirementList = this.utilService.sortByName(requirements, 'requirementNumber');
        for (const requirement of this.associatedRequirementList) {
          requirement.isRecordActiveFormatted = this.utilService.getActiveFormatted(requirement.recordStatus);
          requirement.requestDateFormatted = this.datePipe.transform(requirement.requestDate);
          requirement.totalEstimate = requirement.estimateDesignAmt + requirement.estimateWorkAmt;

          this.totalEstimateDesignAmount += requirement.estimateDesignAmt;
          this.totalEstimateWorkAmount += requirement.estimateWorkAmt;
        }
        this.totalEstimateAmount = this.totalEstimateDesignAmount + this.totalEstimateWorkAmount;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelEditRequirements(): void {
    this.setEditing(false);
  }

  public editProjectRequirements(): void {
    this.setEditing(true);
    this.selectedRequirements = [];
    this.loadRequirements();
  }

  public loadRequirements(): void {
    this.loadingRequirements = true;
    this.allAvailableRequirements = [];
    this.projectService.getAvailableRequirementsForProject(this.project)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requirements => {
          this.allAvailableRequirements = this.utilService.sortByName(requirements, 'requirementNumber');
          this.setSelectedRequirements();
          for (let i = 0; i < this.allAvailableRequirements.length; i++) {
            this.allAvailableRequirements[i].isRecordActiveFormatted = this.utilService.getActiveFormatted(this.allAvailableRequirements[i].recordStatus);
            // If the value has already been selected we want it to be checked.
            this.allAvailableRequirements[i].selected = this.selectedRequirements.filter(selection => selection.id === this.allAvailableRequirements[i].id).length > 0;
            this.allAvailableRequirements[i].requestDateFormatted = this.datePipe.transform(this.allAvailableRequirements[i].requestDate);
            this.allAvailableRequirements[i].totalEstimate = this.allAvailableRequirements[i].estimateDesignAmt + this.allAvailableRequirements[i].estimateWorkAmt;
          }
          this.availableRequirementsTableWrapperComponent.populateDataList(this.allAvailableRequirements);
          this.loadingRequirements = false;
          this.isAllSelected = false;
        },
        (error) => {
          console.log(error);
          this.loadingRequirements = false;
        });
  }

  public setSelectedRequirements(): void {
    if (this.utilService.isArrayNullOrEmpty(this.associatedRequirementList)) {
      return;
    }

    this.totalEstimateDesignAmount = 0;
    this.totalEstimateWorkAmount = 0;
    this.totalEstimateAmount = 0;
    for (let i = 0; i < this.associatedRequirementList.length; i++) {
      const requirement: RequirementSummary = new RequirementSummary();
      requirement.id = this.associatedRequirementList[i].id;
      requirement.requirementNumber = this.associatedRequirementList[i].requirementNumber;
      requirement.title = this.associatedRequirementList[i].title;
      requirement.requirementType = this.associatedRequirementList[i].requirementType;
      requirement.siteName = this.associatedRequirementList[i].siteName;
      requirement.facilityName = this.associatedRequirementList[i].facilityName;
      requirement.facilityNumber = this.associatedRequirementList[i].facilityNumber;
      requirement.facilityRpuid = this.associatedRequirementList[i].facilityRpuid;
      requirement.requester = this.associatedRequirementList[i].requester;
      requirement.requestDateFormatted = this.associatedRequirementList[i].requestDateFormatted;
      requirement.requirementPriority = this.associatedRequirementList[i].requirementPriority;
      requirement.isRecordActiveFormatted = this.utilService.getActiveFormatted(this.associatedRequirementList[i].recordStatus);
      requirement.requestDateFormatted = this.datePipe.transform(this.associatedRequirementList[i].requestDate);
      requirement.estimateDesignAmt = this.associatedRequirementList[i].estimateDesignAmt;
      requirement.estimateWorkAmt = this.associatedRequirementList[i].estimateWorkAmt;
      requirement.totalEstimate = this.associatedRequirementList[i].totalEstimate;

      this.totalEstimateDesignAmount += requirement.estimateDesignAmt;
      this.totalEstimateWorkAmount += requirement.estimateWorkAmt;
      const index: number = this.selectedRequirements.findIndex(x => x.id === requirement.id);
      if (index === -1) {
        this.selectedRequirements.push(requirement);
      }
    }
    this.totalEstimateAmount = this.totalEstimateDesignAmount + this.totalEstimateWorkAmount;
  }

  public saveRequirements(): void {
    this.projectService.requirementRefListToSend = [];
    if (this.selectedRequirements.length > 0) {
      for (let i = 0; i < this.selectedRequirements.length; i++) {
        const ref: RequirementRef = new RequirementRef();
        ref.id = this.selectedRequirements[i].id;
        ref.requirementNumber = this.selectedRequirements[i].requirementNumber;
        ref.title = this.selectedRequirements[i].title;
        this.projectService.requirementRefListToSend.push(ref);
      }
    }
    this.projectService.saveProjectRequirements(this.project.id, this.projectService.requirementRefListToSend)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => this.setEditing(false));
    this.associatedRequirementList = this.utilService.deepCopy(this.selectedRequirements);
  }

  public trackById(index, requirement: RequirementSummary): string {
    return requirement.id;
  }

  public availableRequirementsAllDataUpdated(data: any): void {
    this.allAvailableRequirements = data.length ? data : [];
  }

  public availableRequirementsDataUpdated(data: any): void {
    this.currentAvailableRequirements = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, requirement: RequirementSummary): void {
    if (selected) {
      this.selectedRequirements.push(requirement);
    } else {
      // Uncheck the room in the table when dismissed from the top
      const selection = this.allAvailableRequirements.filter(selection => selection.id === requirement.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedRequirements.findIndex(x => x.id === requirement.id);
      if (index !== -1) {
        this.selectedRequirements.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedRequirements = [];
    }
    for (let i = 0; i < this.allAvailableRequirements.length; i++) {
      this.allAvailableRequirements[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.selectedRequirements.findIndex(x => x.id === this.allAvailableRequirements[i].id);
        if (index === -1) {
          this.selectedRequirements.push(this.allAvailableRequirements[i]);
        }
      }
    }
  }

  public onRequirementSummaryClick(id: string): void {
    if (id !== null) {
      this.requirementService.goToRequirementDetails(id);
    }
  }
}
