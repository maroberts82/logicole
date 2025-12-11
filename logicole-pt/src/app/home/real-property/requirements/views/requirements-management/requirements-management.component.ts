import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementSummary} from '../../models/requirement-summary.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Requirement} from '../../models/requirement.model';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {Transition} from '@uirouter/core';
import {RequirementsBulkUpdateService} from '../../../services/requirements-bulk-update.service';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {SearchLength} from '../../../constants/search-length.constants';

@Component({
  selector: 'lc-requirements-management',
  templateUrl: './requirements-management.component.html'
})
export class RequirementsManagementComponent implements OnInit, OnDestroy {

  @ViewChild('requirementsWrapper')
  public requirementsWrapperComponent: LcDataWrapperComponent;
  public requirementsWrapperSettings: LcDataWrapperSettings = {
    id: 'requirementsWrapper',
    title: 'Requirements',
    dataFields: [
      {name: 'requirementNumber', label: 'Requirement Number', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {
        name: 'interimFacilityNumber',
        label: 'Interim Facility Number',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {name: 'facilityRpuid', label: 'RPUID', sortable: true, filterable: true, exportable: true},
      {name: 'requester', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'requestDateFormatted', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'requirementType', label: 'Requirement Type', sortable: true, filterable: true, exportable: true},
      {name: 'requirementPriority', label: 'Requirement Priority', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Title', sortable: true, filterable: true, exportable: true},
      {name: 'packageNumber', label: 'Associated Package Number', sortable: true, filterable: true, exportable: true},
      {name: 'localProjectNumber', label: 'Local Project Number', sortable: true, filterable: true, exportable: true},
      {name: 'programFiscalYear', label: 'Work Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'workflowCurrentStepName', label: 'Current Status', sortable: true, filterable: true, exportable: true},
      {name: 'workflowPreviousActionName', label: 'Last Action', sortable: true, filterable: true, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Requirement Number', fieldName: 'requirementNumber'},
        {header: 'Title', fieldName: 'title'},
        {header: 'Requirement Type', fieldName: 'requirementType'},
        {header: 'Site Name', fieldName: 'siteName'},
        {header: 'Facility Name', fieldName: 'facilityName'},
        {header: 'Facility Number', fieldName: 'facilityNumber'},
        {header: 'Interim Facility Number', fieldName: 'interimFacilityNumber'},
        {header: 'RPUID', fieldName: 'facilityRpuid'},
        {header: 'Requester', fieldName: 'requester'},
        {header: 'Request Date', fieldName: 'requestDateFormatted'},
        {header: 'Requirement Priority', fieldName: 'requirementPriority'},
        {header: 'Associated Package Number', fieldName: 'packageNumber'},
        {header: 'Local Project Number', fieldName: 'localProjectNumber'},
        {header: 'Work Fiscal Year', fieldName: 'programFiscalYear'},
        {header: 'Current Status', fieldName: 'workflowCurrentStepName'},
        {header: 'Last Action', fieldName: 'workflowPreviousActionName'},
        {header: 'Record Status', fieldName: 'isRecordActiveFormatted'}
      ],
      generateHeaders: true,
      fileName: 'requirements',
      exportAsExcelCsv: false,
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

  private createPackageHeaderButton: LcHeaderButton = {
    text: 'Create Package',
    actionId: 'createPackage',
    icon: 'fas fa-box-open'
  };

  private graphicalSearchHeaderButton: LcHeaderButton = {
    text: 'Graphical Search',
    actionId: 'graphicalSearch',
    icon: 'fas fa-search'
  };

  private viewSelectedRequirementsHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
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

  private formGenerationButton: LcHeaderButton = {
    text: 'Generate Forms',
    actionId: 'generateForms',
    icon: 'fas fa-file-pdf'
  };

  public canShowAdvanced: boolean = false;
  public canShowCreatePackage: boolean = false;
  public canShowGraphicalSearch: boolean = false;
  public canShowViewSelectedRequirements: boolean = false;
  public canShowEditActive: boolean = false;
  public canShowEditInActive: boolean = false;
  public canShowGenerateForms: boolean = false;
  public createReqElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENT_CREATE;

  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  public currentRequirementSummariesList: Array<RequirementSummary> = [];

  public requirementsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchText: string = '';
  public searchButtonClicked: boolean = false;
  public searchOptionsCollapsed: boolean = false;
  public maxRecordInfoMessage: string = '';

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Requirement Type',
        aggregationIdentifier: 'requirementType',
        elasticSearchFieldName: 'requirementType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Requirement Code',
        aggregationIdentifier: 'requirementCode',
        elasticSearchFieldName: 'requirementCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Requirement Class',
        aggregationIdentifier: 'requirementClass',
        elasticSearchFieldName: 'requirementClass',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Priority',
        aggregationIdentifier: 'requirementPriority',
        elasticSearchFieldName: 'requirementPriority',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Work Fiscal Year',
        aggregationIdentifier: 'programFiscalYear',
        elasticSearchFieldName: 'programFiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Interim Facility Number',
        aggregationIdentifier: 'interimFacilityNumber',
        elasticSearchFieldName: 'interimFacilityNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Local Project Number',
        aggregationIdentifier: 'localProjectNumber',
        elasticSearchFieldName: 'localProjectNumber',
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
        aggregationIdentifier: 'dmlssRequirementNumber',
        elasticSearchFieldName: 'dmlssRequirementNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcStatusFilterComponent, {static: true})
  public lcStatusFilterComponent: LcStatusFilterComponent;

  @ViewChild(LcYesNoFilterComponent, {static: true})
  public lcPackageFilterComponent: LcYesNoFilterComponent;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private searchRoomId: string;
  private searchRoomNumber: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public requirementsService: RequirementsService,
              private requirementsBulkUpdateService: RequirementsBulkUpdateService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private transition: Transition,
              private utilService: UtilService,
              private datePipe: DmlesDatePipe) {

  }

  public ngOnInit() {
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
      this.requirementsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
    this.subscribeToRefresh();
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.requirementsService.refreshRequirementManagement$,
      this.refreshSummaryTableAndRestoreCompleteState.bind(this));
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    // If status is Active or Inactive, add filter
    // If status is All, no need for filter
    if (this.lcStatusFilterComponent.isFilterRequired()) {
      const statusFilter = this.lcStatusFilterComponent.buildFilter();
      searchCriteria.push(statusFilter);
    }

    // If package is Yes or No, add filter
    // If package is All, no need for filter
    if (this.lcPackageFilterComponent.isFilterRequired()) {
      const packageFilter = this.lcPackageFilterComponent.buildFilter();
      searchCriteria.push(packageFilter);
    }

    // get the array of search filters that is output from lc-search-filters common component
    const lcSearchFilters = this.getLcSearchFilters();
    // convert the filters from lc-search-filters format to the new PT/BT request API format
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchText = '';
    this.resetSearchFilters();
  }

  public executeSearch(search: string): void {
    if (search) {
      this.searchText = search;
    }  else {
      this.searchText = '';
    }
    if (this.searchText && this.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getRequirementsSearchResultsAndAggregations();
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

  public getRequirementsSearchResultsAndAggregations(): void {
    this.requirementsService.areRequirementSummariesLoading = true;
    this.requirementsService.allRequirementSummariesList = [];
    this.requirementsService.requirementSelections = [];
    this.requirementsService.getRequirementsSearchResultsAndAggregations(
      this.searchText,
      this.buildSearchCriteria(),
      this.searchRoomId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
          this.requirementsWrapperComponent.populateDataList(this.requirementsService.allRequirementSummariesList);

          this.evaluateRecordLimits(response.total, response.limit);

          if (response.aggregations) {
            this.updateSearchFilters(response.aggregations);
          }
          this.requirementsService.areRequirementSummariesLoading = false;
          this.isAllSelected = false;
        }
      );
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public goToNewRequirementView() {
    this.requirementsService.requirementSelections = [];
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_REQUIREMENT);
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
        this.goToViewSelectedRequirements();
        break;
      case 'createPackage':
        this.goToCreatePackage();
        break;
      case 'graphicalSearch':
        this.goToGraphicalSearch();
        break;
      case 'generateForms':
        this.goToFormGeneration();
        break;
      case 'setActive':
        this.goToSetRecordStatus('ACTIVE');
        break;
      case 'setInactive':
        this.goToSetRecordStatus('INACTIVE');
        break;
      default:
        break;
    }
  }

  public onRequirementSummaryClick(mouseEvent: MouseEvent, id: string): void {
    mouseEvent.preventDefault();
    this.requirementsService.requirementSelections = [];
    this.requirementsService.goToRequirementDetails(id);
  }

  private processSearchResponse(response) {
    this.requirementsService.allRequirementSummariesList = response.results.map(req => new RequirementSummary({
      isRecordActiveFormatted: this.utilService.getActiveFormatted(req.recordStatus),
      requestDateFormatted: this.datePipe.transform(req.requestDate),
      ...req
    }));

    this.requirementsWrapperComponent.populateDataList(this.requirementsService.allRequirementSummariesList);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.requirementsService.areRequirementSummariesLoading = false;
  }

  private refreshSummaryTableAndRestoreCompleteState(): void {
    if (this.searchText && this.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.requirementsService.areRequirementSummariesLoading = true;

      const selectedIds: string[] = [];
      this.requirementsService.allRequirementSummariesList.forEach(req => req.selected && selectedIds.push(req.id));

      this.requirementsService.allRequirementSummariesList = [];
      this.requirementsService.getRequirementsSearchResultsAndAggregations(
        this.searchText,
        this.buildSearchCriteria(),
        this.searchRoomId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
            this.processSearchResponse(response);

            // After refreshing the Requirement Management Summary Table, re-select the selected Requirements
            this.requirementsService.allRequirementSummariesList.forEach(req => req.selected = selectedIds.includes(req.id));
          });
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public resetSearchOptions(): void {
    this.lcStatusFilterComponent.reset();
    this.lcPackageFilterComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getRequirementsSearchResultsAndAggregations();
  }

  public toggleAllCheckboxes(selected: boolean): void {
    this.requirementsService.allRequirementSummariesList.forEach(req => {
      req.selected = selected;
    });

    // This is necessary to select the checkboxes on the other pages
    this.requirementsWrapperComponent.populateDataList(this.requirementsService.allRequirementSummariesList);
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackById(index: number, requirement: RequirementSummary) {
    return requirement.id;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;

    this.canShowViewSelectedRequirements = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW);
    this.canShowCreatePackage = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_CREATE_PACKAGE);
    this.canShowGraphicalSearch = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_GRAPHICAL_SEARCH);
    this.canShowEditActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_BULK_ACTIVE);
    this.canShowEditInActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_BULK_INACTIVE);
    this.canShowGenerateForms = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_GENERATE_FORMS);

    if (this.canShowViewSelectedRequirements || this.canShowCreatePackage || this.canShowGraphicalSearch || this.canShowGenerateForms) {
      this.canShowAdvanced = true;
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    if (this.canShowViewSelectedRequirements) {
      this.addHeaderButton(this.viewSelectedRequirementsHeaderButton);
    }
    if (this.canShowCreatePackage) {
      this.addHeaderButton(this.createPackageHeaderButton);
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
    if (this.canShowGenerateForms) {
      this.addHeaderButton(this.formGenerationButton);
    }
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedRequirementsHeaderButton);
    this.removeHeaderButton(this.createPackageHeaderButton);
    this.removeHeaderButton(this.graphicalSearchHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.removeHeaderButton(this.formGenerationButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.requirementsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.requirementsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public goToViewSelectedRequirements() {
    this.populateRequirementSelections();

    if (this.requirementsService.requirementSelections.length > 0) {
      this.requirementsService.goToRequirementDetails(this.requirementsService.requirementSelections[0].id);
    } else {
      this.notificationService.errorMsg('Please select at least one requirement.');
    }
  }

  private goToCreatePackage() {
    this.populateRequirementSelections();
    if (this.requirementsService.requirementSelections.length === 0) {
      this.notificationService.warningMsg('At least one requirement must be selected to create a package.  Please select at least one requirement.');
      return;
    }
    if (this.utilService.isNullOrEmpty(this.requirementsService.requirementSelections[0].facilityNumber)) {
      this.notificationService.warningMsg('Please select a requirement that belongs to a Facility.');
      return;
    }
    if (this.utilService.isNullOrEmpty(this.requirementsService.requirementSelections[0].managedByNodeRef)) {
      this.notificationService.warningMsg('Please select a requirement that belongs to a Organization.');
      return;
    }

    for (let i = 0; i < this.requirementsService.requirementSelections.length; i++) {
      if (this.utilService.isNullOrEmpty(this.requirementsService.requirementSelections[i].facilityNumber)) {
        this.notificationService.warningMsg('Requirements must belong to a Facility. Please modify your selections.');
        return;
      }

      if ( this.utilService.isNullOrEmpty(this.requirementsService.requirementSelections[i].managedByNodeRef) ||
              this.requirementsService.requirementSelections[0].managedByNodeRef.id !== this.requirementsService.requirementSelections[i].managedByNodeRef.id) {
        this.notificationService.warningMsg('Requirements must belong to the same Responsible Organization. Please modify your selections.');
        return;
      }

      if (this.requirementsService.requirementSelections[0].siteName !== this.requirementsService.requirementSelections[i].siteName) {
        this.notificationService.warningMsg('Requirements must belong to the same Site. Please modify your selection to the same Site');
        return;
      }

      if (!this.requirementsService.requirementSelections[i].recordStatus) {
        this.notificationService.warningMsg('Requirements must Active to create package. Please modify your selection to the same Facility');
        return;
      }
      if (this.requirementsService.requirementSelections[i].isPackageInd ||
        !this.utilService.isNullOrEmpty(this.requirementsService.requirementSelections[i].packageRefId)) {
        this.notificationService.warningMsg('One or more requirements are already part of a package. Please modify your selections.');
        return;
      }

      if (  !this.utilService.isNullOrEmpty(this.requirementsService.requirementSelections[i].workflowCurrentStepName) &&
              this.requirementsService.requirementSelections[i].workflowCurrentStepName === 'Assigned') {
        this.notificationService.warningMsg('One or more requirements are already associated with project or work order. Please modify your selections.');
        return;
      }
    }
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_NEW_REQUIREMENT, {
      'requirement': {isPackageInd: true, isRecordActive: true} as Requirement,
    });
  }

  private goToGraphicalSearch(): void {
    const graphicalSearchRoomIds: Array<string> = [];

    for (let i: number = 0; i < this.requirementsService.allRequirementSummariesList.length; i++) {
      const requirementSummary: RequirementSummary = this.requirementsService.allRequirementSummariesList[i];
      if (requirementSummary.selected && requirementSummary.roomIdList) {
        for (let j: number = 0; j < requirementSummary.roomIdList.length; j++) {
          const roomId: string = requirementSummary.roomIdList[j];

          if (graphicalSearchRoomIds.indexOf(roomId) < 0) {
            graphicalSearchRoomIds.push(roomId);
          }
        }
      }
    }

    if (graphicalSearchRoomIds.length > 0) {
      this.navigationService.navigateToStateWithDataParameters(
        RouteConstants.REAL_PROPERTY_REQUIREMENT_GRAPHICAL_SEARCH, {roomIds: graphicalSearchRoomIds});
    } else {
      this.notificationService.errorMsg('Please select at least one requirement with a room.');
    }
  }

  private goToFormGeneration(): void {
    this.populateRequirementSelections();
    if (this.requirementsService.requirementSelections.length > 0) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_REQUIREMENT_FORM_GENERATION, {requirementSummaries: this.requirementsService.requirementSelections});
    } else {
      this.notificationService.errorMsg('Please select at least one requirement');
    }
  }

  private populateRequirementSelections() {
    this.requirementsService.requirementSelections = this.requirementsService.allRequirementSummariesList.filter(req => req.selected).map(req => req);
  }

  public goToSetRecordStatus(state: string) {
    this.populateRequirementSelections();
    if (this.requirementsService.requirementSelections.length === 0) {
      this.notificationService.errorMsg('At least one requirement must be selected to do a set ' + (state === 'ACTIVE' ? 'active' : 'inactive') + '.');
    } else {
      this.requirementsBulkUpdateService.setRecordStatus(state);
    }
  }
}
