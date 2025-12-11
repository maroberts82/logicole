import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {ProjectService} from '../../../../services/project.service';
import {SpaceService} from '../../../../services/space.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '../../../../../../constants';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ProjectSummary} from '../../../../project/models/project-summary.model';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-space-projects',
  templateUrl: './space-projects.component.html',
  styles: []
})
export class SpaceProjectsComponent implements OnInit, OnDestroy {
  public roomProjectSummaries: ProjectSummary[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public canViewSelectedProjects: boolean = false;

  @ViewChild('projectsDataWrapper')
  public projectsDataWrapper: LcDataWrapperComponent;
  public projectsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'projectsDataWrapper',
    title: 'Related Projects',
    isInnerObject: true,
    isCollapsible: true,
    dataFields: [
      {label: 'Project Number', name: 'projectNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Project Title', name: 'projectTitle', sortable: true, filterable: true, exportable: true},
      {label: 'Project Type', name: 'projectType', sortable: true, filterable: true, exportable: true},
      {label: 'Project Code', name: 'projectCode', sortable: true, filterable: true, exportable: true},
      {label: 'Site Name', name: 'siteName', sortable: true, filterable: true, exportable: true},
      {label: 'Design Fiscal Year', name: 'designFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'Construction Fiscal Year', name: 'constructionFiscalYear', sortable: true, filterable: true, exportable: true},
      {label: 'Last Completed Milestone', name: 'lastCompletedMilestone', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {header: 'Project Number', fieldName: 'projectNumber'},
        {header: 'Project Title', fieldName: 'projectTitle'},
        {header: 'Project Type', fieldName: 'projectType'},
        {header: 'Project Code', fieldName: 'projectCode'},
        {header: 'Site Name', fieldName: 'siteName'},
        {header: 'Design Fiscal Year', fieldName: 'designFiscalYear'},
        {header: 'Construction Fiscal Year', fieldName: 'constructionFiscalYear'},
        {header: 'Last Completed Milestone', fieldName: 'lastCompletedMilestone'},
      ],
      generateHeaders: true,
      fileName: 'roomProjects',
      exportAsExcelCsv: false,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  @ViewChild('projectsTable', {static: true})
  public projectsTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public projectService: ProjectService,
              public spaceService: SpaceService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.canViewProjectDetails();
    this.loadRoomProjects();
    this.subscribeToProjectsAfterUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewProjectDetails() {
    this.canViewSelectedProjects = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_VIEW);
  }

  public subscribeToProjectsAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.spaceService.refreshProjectsList$,
      this.populateProjects.bind(this));
  }

  public loadRoomProjects() {
    this.populateProjects();
  }

  public populateProjects(): void {
    this.roomProjectSummaries = [];
    this.projectService.getProjectSummariesByRoomId(this.spaceService.selectedRoom.id).pipe(takeUntil(this.destroy$)).subscribe(summaries => {
      this.roomProjectSummaries = [];
      for (let i = 0; summaries != null && i < summaries.length; i++) {
        this.roomProjectSummaries.push(summaries[i]);
      }

      if (this.projectsDataWrapper) {
        this.projectsDataWrapper.populateDataList(this.roomProjectSummaries);
      }
    });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.roomProjectSummaries = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateProjects();
  }

  public selectProjectSummary(selectedProjectSummary: ProjectSummary): void {
    this.projectService.displaySingleProject(selectedProjectSummary);
  }
}
