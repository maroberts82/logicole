import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent} from '@lc-common-components';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../services/util.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ProjectService} from '../../../services/project.service';
import {ProjectSummary} from '../../models/project-summary.model';
import {PermissionService} from '../../../../../services/permission.service';
import {Transition} from '@uirouter/core';
import {ProjectBulkUpdateService} from '../../../services/project-bulk-update.service';
import {SearchLength} from '../../../constants/search-length.constants';

@Component({
  selector: 'lc-project-management',
  templateUrl: './project-management.component.html',
  styles: []
})
export class ProjectManagementComponent implements OnInit, OnDestroy {

  @ViewChild('projectsWrapper')
  public projectsWrapperComponent: LcDataWrapperComponent;
  public projectsWrapperSettings: LcDataWrapperSettings = {
    id: 'projectsWrapper',
    title: 'Projects',
    dataFields: [
      {name: 'projectNumber', label: 'Project Number', sortable: true, filterable: true, exportable: true},
      {name: 'projectTitle', label: 'Project Title', sortable: true, filterable: true, exportable: true},
      {name: 'projectType', label: 'Project Type', sortable: true, filterable: true, exportable: true},
      {name: 'rpirProjectType', label: 'Government Agency Project Type', sortable: true, filterable: true, exportable: true},
      {name: 'projectCode', label: 'Project Code', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'designFiscalYear', label: 'Design Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'constructionFiscalYear', label: 'Construction Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'lastCompletedMilestoneCode', label: 'Last Completed Milestone', sortable: true, filterable: true, exportable: true},
      {name: 'workflowCurrentStepName', label: 'Current Status', sortable: true, filterable: true, exportable: true},
      {name: 'workflowPreviousActionName', label: 'Last Action', sortable: true, filterable: true, exportable: true},
      {name: 'isProjectActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    exportSettings: {
      generateHeaders: true,
      fileName: 'projects',
      exportAsExcelCsv: false,
    },
    filterSettings: {
      placeholder: 'Filter Projects',
      ariaLabel: 'Filter Projects'
    },
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true
  };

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

  private viewSelectedProjectsHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  private graphicalSearchHeaderButton: LcHeaderButton = {
    text: 'Graphical Search',
    actionId: 'graphicalSearch',
    icon: 'fas fa-search'
  };

  private setActiveHeaderButton: LcHeaderButton = {
    text: 'Set Active',
    actionId: 'setActive',
    icon: 'fas fa-book-open'
  };

  private setInactiveHeaderButton: LcHeaderButton = {
    text: 'Set Inactive',
    actionId: 'setInactive',
    icon: 'fas fa-book'
  };

  public canShowAdvanced: boolean = false;
  public canShowViewSelectedRooms: boolean = false;
  public canShowGraphicalSearch: boolean = false;
  public canShowEditActive: boolean = false;
  public canShowEditInActive: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  public searchOptionsCollapsed: boolean = false;
  public maxRecordInfoMessage: string = '';

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Project Type',
        aggregationIdentifier: 'projectType',
        elasticSearchFieldName: 'projectType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Government Agency Project Type',
        aggregationIdentifier: 'rpirProjectType',
        elasticSearchFieldName: 'rpirProjectType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Project Code',
        aggregationIdentifier: 'projectCode',
        elasticSearchFieldName: 'projectCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Construction Fiscal Year',
        aggregationIdentifier: 'workFiscalYear',
        elasticSearchFieldName: 'workFiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Milestone',
        aggregationIdentifier: 'milestoneCode',
        elasticSearchFieldName: 'milestoneCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Assignment Organization Name',
        aggregationIdentifier: 'assignmentOrg',
        elasticSearchFieldName: 'assignmentOrg',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Assignment POC Name',
        aggregationIdentifier: 'assignmentPoc',
        elasticSearchFieldName: 'assignmentPoc',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Assignment Reason',
        aggregationIdentifier: 'assignmentReason',
        elasticSearchFieldName: 'assignmentReason',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Priority',
        aggregationIdentifier: 'priority',
        elasticSearchFieldName: 'priority',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Name',
        aggregationIdentifier: 'facilityName',
        elasticSearchFieldName: 'facilityName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Number',
        aggregationIdentifier: 'facilityNumber',
        elasticSearchFieldName: 'facilityNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Room Number',
        aggregationIdentifier: 'roomNumber',
        elasticSearchFieldName: 'roomNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Work Order Number',
        aggregationIdentifier: 'workOrderNumber',
        elasticSearchFieldName: 'workOrderNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Current Status',
        aggregationIdentifier: 'workflowCurrentStepName',
        elasticSearchFieldName: 'workflowCurrentStepName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Last Action',
        aggregationIdentifier: 'workflowPreviousActionName',
        elasticSearchFieldName: 'workflowPreviousActionName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Legacy Identifier',
        aggregationIdentifier: 'dmlssProjectNumber',
        elasticSearchFieldName: 'dmlssProjectNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcStatusFilterComponent, {static: true})
  public lcStatusFilterComponent: LcStatusFilterComponent;
  public projectSummary: ProjectSummary = new ProjectSummary();

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private searchRoomId: string;
  private searchRoomNumber: string;

  public projectsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchText: string = '';
  public searchButtonClicked: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private arraySortPipe: ArraySortPipePipe,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public projectService: ProjectService,
              public projectBulkUpdateService: ProjectBulkUpdateService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private transition: Transition,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.resetProjectArrays();
    if (this.transition.params()) {
      this.searchRoomId = this.transition.params().searchRoomId;
      this.searchRoomNumber = this.transition.params().searchRoomNumber;

      if (this.searchRoomId && this.searchRoomNumber) {
        this.executeSearch(this.searchRoomNumber);
      }

      this.searchRoomId = '';
      this.searchRoomNumber = '';
    }

    this.canShowAdvancedOptions();
    if (this.canShowAdvanced) {
      this.projectsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
    this.subscribeToRefreshProjectManagementData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private resetProjectArrays() {
    this.projectService.allProjectSummaries = [];
    this.projectService.displayedProjectSummaries = [];
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    // If status is Active or Inactive, add filter
    // If status is All, no need for filter
    if (this.lcStatusFilterComponent.isFilterRequired()) {
      const statusFilter = this.lcStatusFilterComponent.buildFilter();
      searchCriteria.push(statusFilter);
    }

    // get the array of search filters that is output from lc-search-filters common component
    const lcSearchFilters = this.getLcSearchFilters();
    // convert the filters from lc-search-filters format to the new PT/BT request API format
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    // this.logger.debug(`buildSearchCriteria() returned searchCriteria: ${JSON.stringify(searchCriteria)}`);
    return searchCriteria;
  }

  public clearSearchInput(): void {
    this.searchText = '';
    this.resetSearchFilters();
  }

  public executeSearch(search: string): void {
    this.searchText = (search || '').trim();
    if (this.searchText.length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getProjectSearchResultsAndAggregations();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least ' + SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM.toString() + ' characters');
    }
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];

    // retrieve the category and facet filters from the lc-search-filters common component
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  public getProjectSearchResultsAndAggregations(): void {
    this.projectService.areProjectsLoading = true;
    this.resetProjectArrays();
    this.projectService.getProjectSearchResultsAndAggregations(
      this.searchText,
      this.buildSearchCriteria(),
      this.searchRoomId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.isAllSelected = false;
        this.processSearchResponse(response);
      });
  }

  public goToNewProjectView() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_PROJECT);
  }

  private processSearchResponse(response) {
    const projectSummaries = response.results;
    for (let i = 0; i < projectSummaries.length; i++) {
      this.projectService.allProjectSummaries[i] = new ProjectSummary(projectSummaries[i]);
      this.projectService.allProjectSummaries[i].isProjectActiveFormatted = this.utilService.getActiveFormatted(projectSummaries[i].isProjectActive);
    }
    this.projectsWrapperComponent.populateDataList(this.projectService.allProjectSummaries);

    this.evaluateRecordLimits(response.total, response.limit);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.projectService.areProjectsLoading = false;
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  private refreshSummaryTableAndRestoreCompleteState(): void {
    if (this.searchText && this.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.projectService.areProjectsLoading = true;
      this.projectService.isProjectJournalTabActive = false;

      const selectedIds: string[] = [];
      this.projectService.allProjectSummaries.forEach(project => project.selected && selectedIds.push(project.id));

      this.resetProjectArrays();
      this.projectService.getProjectSearchResultsAndAggregations(this.searchText, this.buildSearchCriteria(), this.searchRoomId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
          this.processSearchResponse(response);

          // After refreshing the Project Management Table, re-select the selected Projects
          this.projectService.allProjectSummaries.forEach(project => project.selected = selectedIds.includes(project.id));
        });
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public resetSearchOptions(): void {
    this.lcStatusFilterComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getProjectSearchResultsAndAggregations();
  }

  private subscribeToRefreshProjectManagementData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.projectService.refreshProjectManagementDataRequired$,
      this.refreshSummaryTableAndRestoreCompleteState.bind(this)
    );
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackActiveProjectSummary(index: number, projectSummary: ProjectSummary) {
    return projectSummary.id;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'viewSelected':
        this.goToViewSelectedProjects();
        break;
      case 'graphicalSearch':
        this.goToGraphicalSearch();
        break;
      case 'setActive':
        this.goToSetRecordStatus('ACTIVE');
        break;
      case 'setInactive':
        this.goToSetRecordStatus('INACTIVE');
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.projectService.allProjectSummaries.length; i++) {
      this.projectService.allProjectSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.projectsWrapperComponent.populateDataList(this.projectService.allProjectSummaries);

    if (this.isAllSelected !== selected) {
      this.isAllSelected = selected;
    }
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;
    this.canShowViewSelectedRooms = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_VIEW);
    this.canShowGraphicalSearch = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_GRAPHICAL_SEARCH);
    this.canShowEditActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_BULK_ACTIVE);
    this.canShowEditInActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_BULK_INACTIVE);

    this.canShowAdvanced = (this.canShowViewSelectedRooms || this.canShowGraphicalSearch || this.canShowEditActive);
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    if (this.canShowViewSelectedRooms) {
      this.addHeaderButton(this.viewSelectedProjectsHeaderButton);
    }
    if (this.canShowGraphicalSearch) {
      this.addHeaderButton(this.graphicalSearchHeaderButton);
    }
    if (this.canShowEditActive) {
      this.addHeaderButton(this.setActiveHeaderButton);
    }
    if (this.canShowEditInActive) {
      this.addHeaderButton(this.setInactiveHeaderButton);
    }
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedProjectsHeaderButton);
    this.removeHeaderButton(this.graphicalSearchHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.projectsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.projectsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public goToViewSelectedProjects() {
    this.projectService.selectedProjectSummaries = [];
    for (let i: number = 0; i < this.projectService.allProjectSummaries.length; i++) {
      const projectSummary: ProjectSummary = this.projectService.allProjectSummaries[i];
      if (projectSummary.selected) {
        this.projectService.selectedProjectSummaries.push(projectSummary);
      }
    }
    if (this.projectService.selectedProjectSummaries.length > 0) {
      this.projectService.currentProjectPosition = 0;
      this.projectService.isProjectJournalTabActive = false;
      this.projectService.goToProject(this.projectService.selectedProjectSummaries[this.projectService.currentProjectPosition]);
    } else {
      this.notificationService.errorMsg('Please select at least one project.');
    }
  }

  private goToGraphicalSearch(): void {
    const graphicalSearchRoomIds: Array<string> = [];

    for (let i: number = 0; i < this.projectService.allProjectSummaries.length; i++) {
      const projectSummary: ProjectSummary = this.projectService.allProjectSummaries[i];
      if (projectSummary.selected) {
        for (let j: number = 0; j < projectSummary.roomIdList.length; j++) {
          const roomId: string = projectSummary.roomIdList[j];

          if (graphicalSearchRoomIds.indexOf(roomId) < 0) {
            graphicalSearchRoomIds.push(roomId);
          }
        }
      }
    }

    if (graphicalSearchRoomIds.length > 0) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_GRAPHICAL_SEARCH, {roomIds: graphicalSearchRoomIds});
    } else {
      this.notificationService.errorMsg('Please select at least one project with a room.');
    }
  }

  public goToSetRecordStatus(state: string) {
    const selectedProjectIds: string[] = [];
    this.projectService.selectedProjectSummaries = [];
    this.projectService.allProjectSummaries.forEach(projectSummary => {
      if (projectSummary.selected) {
        this.projectService.selectedProjectSummaries.push(projectSummary);
        selectedProjectIds.push(projectSummary.id);
      }
    });
    if (selectedProjectIds.length === 0) {
      this.notificationService.errorMsg('At least one project must be selected to do a set ' + (state === 'ACTIVE' ? 'active' : 'inactive') + '.');
    } else {
      this.projectBulkUpdateService.setRecordStatus(state, selectedProjectIds);
    }
  }

  public displaySingleProject(projectSummary: ProjectSummary) {
    this.projectService.displaySingleProject(projectSummary);
  }
}
