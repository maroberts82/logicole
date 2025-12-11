import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {EMPTY, Subject} from 'rxjs';
import {finalize, switchMap, takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ProjectSummary} from '../../../models/project-summary.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ProjectService} from '../../../../services/project.service';
import {ProjectRef} from '../../../models/project-ref.model';
import {Project} from '../../../models/project.model';

@Component({
  selector: 'lc-project-associated-projects',
  templateUrl: './project-associated-projects.component.html'
})
export class ProjectAssociatedProjectsComponent implements OnInit, OnChanges, OnDestroy {

  @Input() public newRequirement: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;

  public canViewSelectedProjects: boolean = false;
  public canEditAssociatedProjects: boolean = false;
  public associatedProjectsCollapsed: boolean = false;
  public loadingProjects: boolean = false;
  public isAllSelected: boolean = false;
  public allAvailableProjects: ProjectSummary[] = [];
  public currentAvailableProjects: ProjectSummary[] = [];
  public selectedProjects: ProjectSummary[] = [];
  public associatedProjectList: ProjectSummary[] = [];
  public editingAssociatedProjects: boolean = false;

  @ViewChild('availableProjectsTableWrapper')
  public availableProjectsTableWrapperComponent: LcDataWrapperComponent;
  public availableProjectsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableProjectsTableWrapper',
    title: 'All Projects',
    dataFields: [
      {name: 'projectNumber', label: 'Project Number', sortable: true, filterable: true, exportable: true},
      {name: 'projectTitle', label: 'Project Title', sortable: true, filterable: true, exportable: true},
      {name: 'projectType', label: 'Project Type', sortable: true, filterable: true, exportable: true},
      {name: 'projectCode', label: 'Project Code', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'designFiscalYear', label: 'Design Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'constructionFiscalYear', label: 'Construction Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'lastCompletedMilestoneCode', label: 'Last Completed Milestone', sortable: true, filterable: true, exportable: true},
      {name: 'isProjectActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true},
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public availableProjectsPagingSelections: number[] = [10, 25, 50, 75, 100];

  private projectUpdated$: Subject<Project> = new Subject<Project>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (this.utilService.isNullOrEmpty(this.project.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
    }
    this.canViewSelectedProjects = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
    this.canEditAssociatedProjects = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ASSOCIATED_PROJECTS_UPDATE);
    this.populateAssociatedProjectList();
    this.projectUpdated$.next(this.project);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.projectUpdated$.next(changes.project.currentValue);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingAssociatedProjects = value;
    this.projectService.editingChanged$.next(value);
  }

  public populateAssociatedProjectList(): void {
    this.projectUpdated$
      .pipe(
        switchMap(project => {
          if (project.associatedProjectRefList) {
            return this.projectService.getProjectByIds(project.associatedProjectRefList);
          } else {
            return EMPTY;
          }
        }),
        takeUntil(this.destroy$)
      )
      .subscribe((projects: ProjectSummary[]) => {
        this.associatedProjectList = this.utilService.sortByName(projects, 'projectNumber')
          .map(project => new ProjectSummary({
            isProjectActiveFormatted: this.utilService.getActiveFormatted(project.isProjectActive),
            ...project
          }));
      });
  }

  public cancelEditProjects(): void {
    this.setEditing(false);
  }

  public editProjects(): void {
    this.setEditing(true);
    this.selectedProjects = [];
    this.loadProjects();
  }

  public loadProjects(): void {
    this.loadingProjects = true;
    this.allAvailableProjects = [];
    this.projectService.getProjectsByFacilityIds(this.project)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.loadingProjects = false;
          this.isAllSelected = false;
        })
      )
      .subscribe(projects => {
        this.allAvailableProjects = this.utilService.sortByName(projects, 'projectNumber')
          .map(project => new ProjectSummary({
            isProjectActiveFormatted: this.utilService.getActiveFormatted(project.isProjectActive),
            selected: this.associatedProjectList.findIndex(p => p.id === project.id) >= 0,
            ...project
          }));

        this.selectedProjects = this.allAvailableProjects.filter(project => project.selected).map(project => project);
        this.availableProjectsTableWrapperComponent.populateDataList(this.allAvailableProjects);
      });
  }

  public saveProjects(): void {
    const listToSend: ProjectRef[] = [];
    if (this.selectedProjects.length > 0) {
      for (let i = 0; i < this.selectedProjects.length; i++) {
        const ref: ProjectRef = new ProjectRef();
        ref.id = this.selectedProjects[i].id;
        ref.projectNumber = this.selectedProjects[i].projectNumber;
        ref.title = this.selectedProjects[i].projectTitle;
        listToSend.push(ref);
      }
    }
    this.projectService.saveProjectAssociatedProjects(listToSend, this.project.id)
      .pipe(takeUntil(this.destroy$), finalize(() => this.setEditing(false)))
      .subscribe();

    this.associatedProjectList = this.utilService.deepCopy(this.selectedProjects);
  }

  public trackById(index, project: ProjectSummary): string {
    return project.id;
  }

  public availableProjectsAllDataUpdated(data: any): void {
    this.allAvailableProjects = data.length ? data : [];
  }

  public availableProjectsDataUpdated(data: any): void {
    this.currentAvailableProjects = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, project: ProjectSummary): void {
    // Put the room in the list to display at the top
    if (selected) {
      this.selectedProjects.push(project);
    } else {
      // Uncheck the room in the table when dismissed from the top
      const selection = this.allAvailableProjects.filter(selection => selection.id === project.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedProjects.findIndex(x => x.id === project.id);
      if (index !== -1) {
        this.selectedProjects.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedProjects = [];
    }
    for (let i = 0; i < this.allAvailableProjects.length; i++) {
      this.allAvailableProjects[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.selectedProjects.findIndex(x => x.id === this.allAvailableProjects[i].id);
        if (index === -1) {
          this.selectedProjects.push(this.allAvailableProjects[i]);
        }
      }
    }
  }

  public onProjectSummaryClick(id: string) {
    if (id) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {
        'id': id,
      });
    }
  }

}
