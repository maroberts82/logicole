import {Component, ElementRef, OnDestroy, OnInit, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {RequirementsService} from '../../../services/requirements.service';
import {CdkDragDrop, moveItemInArray, transferArrayItem} from '@angular/cdk/drag-drop';
import {finalize, takeUntil} from 'rxjs/operators';
import {RequirementPrioritization} from '../../models/requirement-prioritization.model';
import {NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RequirementPriority} from '../../models/requirement-priority.model';
import {OrganizationRef, OrganizationTypeReference} from '@lc-app-models';
import {RequirementPrioritizationAction} from '../../models/requirement-prioritization-action.model';

@Component({
  selector: 'lc-requirements-prioritization',
  templateUrl: './requirements-prioritization.component.html'
})
export class RequirementsPrioritizationComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public prioritizedRequirements: RequirementPrioritization[] = [];
  public notPrioritizedRequirements: RequirementPrioritization[] = [];
  public allLcDataWrapperRequirements: RequirementPrioritization[] = [];
  public displayLcDataWrapperRequirements: RequirementPrioritization[] = [];
  public isLoadingFiscalYear: boolean = true;
  public isLoadingRequirements: boolean = true;
  public isEditing: boolean = false;
  public programFiscalYears: string[] = [];
  public selectedFiscalYear: string = '';
  public nodeTypeRef: OrganizationTypeReference = new OrganizationTypeReference();
  public currentNodeRef: OrganizationRef = new OrganizationRef();
  public prioritizedPanelCollapsed: boolean = false;
  public notPrioritizedPanelCollapsed: boolean = false;
  public isAllPrioritizedSelected: boolean = false;
  public isAllNotPrioritizedSelected: boolean = false;
  public prioritizedTableColspan: number = 15;

  @ViewChildren('moveUpButton', {read: ElementRef}) private moveUpButtons: QueryList<ElementRef>;
  @ViewChildren('moveDownButton', {read: ElementRef}) private moveDownButtons: QueryList<ElementRef>;

  @ViewChild('allRequirementsTableWrapper') public allRequirementsTableWrapperComponent: LcDataWrapperComponent;
  public allRequirementsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'allRequirementsTableWrapper',
    title: 'All',
    dataFields: [
      {name: 'requirementNumber', label: 'Requirement Number', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Title', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site', sortable: true, filterable: true, exportable: true},
      {name: 'programFiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'estimateDesignAmt', label: 'Estimated Design Amt', dataType: 'money', sortable: true, filterable: true, exportable: true},
      {name: 'estimateWorkAmt', label: 'Estimated Work Amt', dataType: 'money', sortable: true, filterable: true, exportable: true},
      {name: 'estimateTotal', label: 'Estimated Total Amt', dataType: 'money', sortable: true, filterable: true, exportable: true},
      {name: 'prioritySite', label: 'Site Priority', sortable: true, filterable: true, exportable: true},
      {name: 'priorityRegion', label: 'Region Priority', sortable: true, filterable: true, exportable: true},
      {name: 'priorityService', label: 'Service Priority', sortable: true, filterable: true, exportable: true},
      {name: 'priorityAgency', label: 'Agency Priority', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: true,
    paginationSettings: {
      itemsPerPage: 200
    },
    sortSettings: {
      defaultSortField: 'prioritySite',
      sortDirection: ''
    },
    isInnerObject: false
  };
  public allRequirementsPagingSelections: number[] = [25, 50, 100, 200, 500];

  constructor(public requirementsService: RequirementsService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.getProgramFiscalYears();
    this.selectedFiscalYear = this.utilService.getFiscalYear().toString();
    this.getUnfundedRequirements(this.selectedFiscalYear);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getUnfundedRequirements(fiscalYear: string) {
    this.isLoadingRequirements = true;
    this.resetAllArrays();
    this.requirementsService.getUnfundedRequirements(fiscalYear)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.isLoadingRequirements = false;
        })
      )
      .subscribe(prioritizationAction => {
        this.nodeTypeRef = new OrganizationTypeReference(prioritizationAction.nodeTypeRef);
        this.prioritizedTableColspan = this.prioritizedTableColspan - ([400,300,200,100].includes(this.nodeTypeRef.level) ? 1 : 0);
        this.currentNodeRef = new OrganizationRef(prioritizationAction.currentNodeRef);
        this.allRequirementsTableWrapperSettings.sortSettings.defaultSortField = this.getDefaultSortField();
        this.initializeRequirementArrays(prioritizationAction);
      });
  }

  private resetAllArrays() {
    this.allLcDataWrapperRequirements = [];
    this.prioritizedRequirements = [];
    this.notPrioritizedRequirements = [];
  }

  public trackById(index: number, requirement: RequirementPrioritization): string {
    return requirement.id;
  }

  public allDataUpdated(data: any): void {
    this.allLcDataWrapperRequirements = data.length ? data : [];
  }

  public displayDataUpdated(data: any): void {
    this.displayLcDataWrapperRequirements = data.length ? data : [];
  }

  public getProgramFiscalYears() {
    this.requirementsService.getProgramFiscalYears()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.isLoadingFiscalYear = false;
        })
      )
      .subscribe(fiscalYears => {
        this.programFiscalYears = fiscalYears;
      });
  }

  public onFiscalYearSelected(fiscalYear: string) {
    this.getUnfundedRequirements(fiscalYear);
  }

  public onSave(fiscalYear: string) {
    const prioritizationAction = new RequirementPrioritizationAction();
    prioritizationAction.nodeTypeRef = this.nodeTypeRef;
    prioritizationAction.currentNodeRef = this.currentNodeRef;
    prioritizationAction.programFiscalYear = fiscalYear;

    let i: number = 1;
    this.prioritizedRequirements.forEach(requirement => {
      const foundNode: number = requirement.priorityList.findIndex(requirementPriority => requirementPriority.nodeTypeRef.level === this.nodeTypeRef.level);
      if (foundNode >= 0) {
        requirement.priorityList[foundNode].priority = i;
      } else {
        requirement.priorityList.push(new RequirementPriority({
          nodeTypeRef: this.nodeTypeRef,
          priority: i
        }));
      }
      i++;
    });

    prioritizationAction.requirementPrioritization = this.prioritizedRequirements;

    this.requirementsService.saveRequirementPrioritization(prioritizationAction)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.isLoadingRequirements = false;
          this.isEditing = false;
        })
      )
      .subscribe(prioritizationAction => {
        this.initializeRequirementArrays(prioritizationAction);
        this.notificationService.successMsg('Priority order saved successfully.');
      });
  }

  public onResetOrder(fiscalYear: string) {
    this.getUnfundedRequirements(fiscalYear);
  }

  public requirementDropped(event: CdkDragDrop<RequirementPrioritization[]>): void {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      event.previousContainer.data[event.previousIndex].selected = false;
      transferArrayItem(event.previousContainer.data, event.container.data, event.previousIndex, event.currentIndex);
    }
  }

  public viewRequirement(mouseEvent: MouseEvent, requirement: RequirementPrioritization) {
    mouseEvent.preventDefault();
    this.requirementsService.goToRequirementDetails(requirement.id);
  }

  private initializeRequirementArrays(prioritizationAction: RequirementPrioritizationAction) {
    this.isLoadingRequirements = true;
    this.resetAllArrays();

    if (!this.utilService.isNullOrEmpty(prioritizationAction.requirementPrioritization)) {
      prioritizationAction.requirementPrioritization
        .forEach(requirement => {
          const newRequirement: RequirementPrioritization = new RequirementPrioritization(requirement);
          const foundNode: number = newRequirement.priorityList.findIndex(requirementPriority => requirementPriority.nodeTypeRef.level === prioritizationAction.nodeTypeRef.level);
          if (foundNode >= 0 && (newRequirement.priorityList[foundNode].priority || 0) > 0) {
            newRequirement.priorityToEdit = newRequirement.priorityList[foundNode].priority;
          } else {
            newRequirement.priorityToEdit = 0;
          }
          this.allLcDataWrapperRequirements.push(newRequirement);
        });

      this.populatePrioritizedRequirements(this.allLcDataWrapperRequirements);
      this.populateNotPrioritizedRequirements(this.allLcDataWrapperRequirements);

    }

    if (!this.utilService.isNullOrEmpty(this.allRequirementsTableWrapperComponent)) {
      this.allRequirementsTableWrapperComponent.populateDataList(this.allLcDataWrapperRequirements);
    }
  }

  private getDefaultSortField(): string {
    switch (this.nodeTypeRef.level) {
      case 400:
        return 'prioritySite';
      case 300:
        return 'priorityRegion';
      case 200:
        return 'priorityService';
      default:
        return 'priorityAgency';
    }
  }

  public onEdit() {
    this.populateNotPrioritizedRequirements(this.allLcDataWrapperRequirements);
    this.isEditing = true;
  }

  private populateNotPrioritizedRequirements(requirements: RequirementPrioritization[]) {
    this.notPrioritizedRequirements = [];
    requirements
      .filter(requirement => requirement.priorityToEdit === 0)
      .forEach(requirement => {
        this.notPrioritizedRequirements.push(requirement);
      });

    this.notPrioritizedPanelCollapsed = (this.notPrioritizedRequirements.length || 0) === 0;
  }

  private populatePrioritizedRequirements(requirements: RequirementPrioritization[]) {
    this.prioritizedRequirements = [];
    let i = 1;
    requirements
      .filter(requirement => requirement.priorityToEdit > 0)
      .sort((a, b) => a.priorityToEdit - b.priorityToEdit || (b.estimateTotal || 0) - (a.estimateTotal || 0))
      .forEach(requirement => {
        requirement.priorityToEdit = i;
        i++;
        this.prioritizedRequirements.push(requirement);
      });
  }

  public onCancel() {
    this.isEditing = false;
  }

  public onAddSelectedToPrioritized() {
    this.prioritizedPanelCollapsed = false;
    this.prioritizedRequirements
      .splice(0, 0,
        ...this.notPrioritizedRequirements
          .filter(requirement => requirement.selected)
          .map(requirement => {
            return {...requirement, selected: false};
          })
      );
    this.notPrioritizedRequirements = this.notPrioritizedRequirements.filter(requirement => !requirement.selected);
    this.isAllNotPrioritizedSelected = false;
  }

  public onRemoveSelectedFromPrioritized() {
    this.notPrioritizedPanelCollapsed = false;
    this.notPrioritizedRequirements
      .splice(0, 0,
        ...this.prioritizedRequirements
          .filter(requirement => requirement.selected)
          .map(requirement => {
            return {...requirement, selected: false};
          })
      );
    this.prioritizedRequirements = this.prioritizedRequirements.filter(requirement => !requirement.selected);
    this.isAllPrioritizedSelected = false;
  }

  public onCheckboxChange(selected: boolean, requirement: RequirementPrioritization) {
    requirement.selected = selected;
  }

  public onToggleAllCheckboxes(selected: boolean, requirementsList: RequirementPrioritization[]) {
    requirementsList.forEach(requirement => {
      requirement.selected = selected;
    });
  }

  public moveItemUp(list: RequirementPrioritization[], index: number) {
    const id = list[index].id;
    const newIndex = index - 1
    moveItemInArray(list, index, newIndex);
    setTimeout(() => {
      this.moveUpButtons.find(button => button.nativeElement.id === 'moveUpButton' + id)?.nativeElement.focus();
    });
  }

  public moveItemDown(list: RequirementPrioritization[], index: number) {
    const id = list[index].id;
    const newIndex = index + 1
    moveItemInArray(list, index, newIndex);
    setTimeout(() => {
      this.moveDownButtons.find(button => button.nativeElement.id === 'moveDownButton' + id)?.nativeElement.focus();
    });
  }
}
