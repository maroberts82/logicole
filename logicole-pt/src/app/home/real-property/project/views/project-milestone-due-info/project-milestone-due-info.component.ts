import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ProjectMilestoneDue} from '../../models/project-milestone-due-model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ProjectService} from '../../../services/project.service';
import {ProjectApiService} from '../../../services/project-api.service';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil, tap} from 'rxjs/operators';
import {ProjectDetailsTabs, TabGroups, TabManagerService} from '../../../../../services/tab-manager.service';

@Component({
  selector: 'lc-project-milestone-due-info',
  templateUrl: './project-milestone-due-info.component.html'
})
export class ProjectMilestoneDueInfoComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public projectMilestoneDueList: Array<ProjectMilestoneDue> = [];
  public isLoading: boolean = false;
  public projectManagementElement: string = ElementConstants.REAL_PROPERTY_PROJECT_MANAGEMENT;

  @ViewChild('projectMilestoneDueDataWrapper', {static: true})
  public projectMilestoneDueDataWrapper: LcDataWrapperComponent;
  public projectMilestoneDueDataSettings: LcDataWrapperSettings = {
    id: 'projectMilestoneDueDataWrapper',
    title: 'Project Milestones Due Info',
    headerButtons: [],
    dataFields: [
      {name: 'projectNumber', label: 'Project Number', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Project Title', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'milestoneRef.code', label: 'Milestone', sortable: true, filterable: true, exportable: true},
      {name: 'startDate', label: 'Projected Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'projectedCompletionDate', label: 'Projected Completion Date', sortable: true, filterable: true, exportable: true},
      {name: 'percentComplete', label: 'Percent Complete', sortable: true, filterable: true, exportable: true},
      {name: 'constructionFiscalYear', label: 'Construction Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActive', label: 'Record Status', sortable: true, filterable: true, exportable: true}
      ],
    sortSettings: {
      sortFields: [
        {name: 'projectNumber', label: 'Project Number'},
        {name: 'title', label: 'Project Title'},
        {name: 'siteName', label: 'Site name'},
        {name: 'milestoneRef.code', label: 'Milestone'},
        {name: 'startDate', label: 'Projected Start Date'},
        {name: 'projectedCompletionDate', label: 'Projected Completion Date'},
        {name: 'percentComplete', label: 'Percent Complete'},
        {name: 'constructionFiscalYear', label: 'Construction Fiscal Year'},
        {name: 'isRecordActive', label: 'Record Status'}
      ],
      sortDirection: '',
      defaultSortField: 'projectedCompletionDate'
    },
    exportSettings: {
      columns: [
        {header: 'Project Number', fieldName: 'projectNumber'},
        {header: 'Project Title', fieldName: 'title'},
        {header: 'Site Name', fieldName: 'siteName'},
        {header: 'Milestone', fieldName: 'milestoneRef.code'},
        {header: 'Projected Start Date', fieldName: 'startDate', dataType: 'date'},
        {header: 'Projected Completion Date', fieldName: 'projectedCompletionDate', dataType: 'date'},
        {header: 'Percent Complete', fieldName: 'percentComplete'},
        {header: 'Construction Fiscal Year', fieldName: 'constructionFiscalYear'},
        {header: 'Record Status', fieldName: 'isRecordActive'}
      ],
      generateHeaders: true,
      fileName: 'projectMilestoneDueInfo',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    isInnerObject: true
  };

  constructor(private projectService: ProjectService,
              private projectApiService: ProjectApiService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private tabManagerService: TabManagerService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.projectManagementElement)) {
      this.loadData();
      this.subscribeToRefresh();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public dataDisplayUpdated(data: ProjectMilestoneDue[]): void {
    if (data && data.length > 0) {
      this.projectMilestoneDueList = data || [];
    }
  }

  public onMilestoneDueClick(project: ProjectMilestoneDue) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {
      id: project.id
    }).then(_ => {
        this.tabManagerService.setSelectedTab(TabGroups.RP_PROJECTS, ProjectDetailsTabs.workflowTab.id);
    });
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public onRefresh() {
    this.loadData();
  }

  public trackActions(index: number, record: ProjectMilestoneDue) {
    return record.id;
  }

  private loadData() {
    this.isLoading = true;

    this.projectApiService.getProjectProjectedMilestoneDueDateInfo().pipe(
      tap(() => {
        this.isLoading = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((projectMilestoneDues: []) => {
      this.projectMilestoneDueList = projectMilestoneDues;
      if (this.projectMilestoneDueDataWrapper) {
        this.projectMilestoneDueDataWrapper.populateDataList(this.projectMilestoneDueList);
      }

    });

  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.projectService.refreshMilestoneDueStats$,
      this.loadData.bind(this));
  }
}

