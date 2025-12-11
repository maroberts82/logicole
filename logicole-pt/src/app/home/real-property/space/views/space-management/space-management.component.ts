import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SpaceService} from '../../../services/space.service';
import {SpaceApiService} from '../../../services/space-api.service';
import {Room} from '../../models/space.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {FacilityApiService} from '../../../services/facility-api.service';
import {RoomSummary} from '../../models/room-summary.model';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {FacilityService} from '../../../services/facility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {UtilService} from '../../../../../services/util.service';
import {SpaceBulkUpdateService} from '../../../services/space-bulk-update.service';
import {PermissionService} from '../../../../../services/permission.service';
import {SpaceSizeFilterComponent} from '../../components/space-size-filter/space-size-filter.component';
import {SpaceVacantFilterComponent} from '../../components/space-vacant-filter/space-vacant-filter.component';
import {SpaceAuditFilterComponent} from '../../components/space-audit-filter/space-audit-filter.component';
import {SearchLength} from '../../../constants/search-length.constants';

@Component({
  selector: 'lc-space-management',
  templateUrl: './space-management.component.html',
  styles: []
})
export class SpaceManagementComponent implements OnInit, OnDestroy {

  @ViewChild('roomsWrapper')
  public roomsWrapperComponent: LcDataWrapperComponent;
  public roomsWrapperSettings: LcDataWrapperSettings = {
    id: 'roomsWrapper',
    title: 'Rooms and Spaces',
    dataFields: [
      {name: 'roomNumber', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'floorNumber', label: 'Floor Number', sortable: true, filterable: true, exportable: true},
      {name: 'zoneRefName', label: 'Zone', sortable: true, filterable: true, exportable: true},
      {name: 'roomName', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'roomType', label: 'Current Type', sortable: true, filterable: true, exportable: true},
      {name: 'localRoomNumber', label: 'Local Number', sortable: true, filterable: true, exportable: true},
      {name: 'primaryRoomSize', label: 'Size (Primary)', sortable: true, filterable: true, exportable: true},
      {name: 'primaryOrganizationName', label: 'Service (Primary)', sortable: true, filterable: true, exportable: true},
      {name: 'dmisName', label: 'DMIS ID - Name', sortable: true, filterable: true, exportable: true},
      {name: 'isRoomActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Room Number',
          fieldName: 'roomNumber'
        },
        {
          header: 'Site Name',
          fieldName: 'siteName'
        },
        {
          header: 'Facility Name',
          fieldName: 'facilityName'
        },
        {
          header: 'Facility Number',
          fieldName: 'facilityNumber'
        },
        {
          header: 'Floor Number',
          fieldName: 'floorNumber'
        },
        {
          header: 'Zone',
          fieldName: 'zoneRefName'
        },
        {
          header: 'Name',
          fieldName: 'roomName'
        },
        {
          header: 'Current Type',
          fieldName: 'roomType'
        },
        {
          header: 'Local Number',
          fieldName: 'localRoomNumber'
        },
        {
          header: 'Size (Primary)',
          fieldName: 'primaryRoomSize'
        },
        {
          header: 'Service (Primary)',
          fieldName: 'primaryOrganizationName'
        },
        {
          header: 'DMIS ID - Name',
          fieldName: 'dmisName'
        },
        {
          header: 'Record Status',
          fieldName: 'isRoomActiveFormatted'
        },
      ],
      generateHeaders: true,
      fileName: 'rooms',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 200
    }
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

  private viewSelectedRoomsHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  private graphicalSearchHeaderButton: LcHeaderButton = {
    text: 'Graphical Search',
    actionId: 'graphicalSearch',
    icon: 'fas fa-search'
  };

  private bulkUpdateHeaderButton: LcHeaderButton = {
    text: 'Bulk Update',
    actionId: 'bulkUpdate',
    icon: 'fas fa-edit'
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
  public canShowBulkUpdate: boolean = false;
  public canSetActive: boolean = false;
  public canSetInactive: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;
  public MAX_BULK_UPDATE_ROOMS: number = 100;

  public roomsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchText: string = '';
  public searchButtonClicked: boolean = false;
  public searchOptionsCollapsed: boolean = false;
  public maxRecordInfoMessage: string = '';

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Attribute',
        aggregationIdentifier: 'attribute',
        elasticSearchFieldName: 'attribute',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Category Code',
        aggregationIdentifier: 'categoryCode',
        elasticSearchFieldName: 'categoryCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Cleaning Requirement',
        aggregationIdentifier: 'cleaningReqCode',
        elasticSearchFieldName: 'cleaningReqCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Current Type',
        aggregationIdentifier: 'roomType',
        elasticSearchFieldName: 'roomType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Defense Medical Information System ID - Name',
        aggregationIdentifier: 'dmisName',
        elasticSearchFieldName: 'dmisName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Floor Number',
        aggregationIdentifier: 'floorNumber',
        elasticSearchFieldName: 'floorNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Hazard',
        aggregationIdentifier: 'hazard',
        elasticSearchFieldName: 'hazard',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'MEPRS Code',
        aggregationIdentifier: 'primaryMeprsCode',
        elasticSearchFieldName: 'primaryMeprsCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Name',
        aggregationIdentifier: 'roomName',
        elasticSearchFieldName: 'roomName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Service (Primary)',
        aggregationIdentifier: 'primaryOrgName',
        elasticSearchFieldName: 'primaryOrgName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Signage Name',
        aggregationIdentifier: 'signageName',
        elasticSearchFieldName: 'signageName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Zone',
        aggregationIdentifier: 'zone',
        elasticSearchFieldName: 'zone',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Tags',
        aggregationIdentifier: 'tags',
        elasticSearchFieldName: 'tags',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
  ];

  @ViewChild(LcStatusFilterComponent, {static: true})
  public lcStatusFilterComponent: LcStatusFilterComponent;

  @ViewChild(SpaceSizeFilterComponent, {static: true})
  public spaceSizeFilterComponent: SpaceSizeFilterComponent;

  @ViewChild(SpaceVacantFilterComponent, {static: true})
  public spaceVacantFilterComponent: SpaceVacantFilterComponent;

  @ViewChild(SpaceAuditFilterComponent, {static: true})
  public spaceAuditFilterComponent: SpaceAuditFilterComponent;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private arraySortPipe: ArraySortPipePipe,
              public facilityApiService: FacilityApiService,
              public facilityService: FacilityService,
              public installationSiteApiService: InstallationSiteApiService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public realPropertyLookupService: RealPropertyLookupService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              public spaceApiService: SpaceApiService,
              public spaceBulkUpdateService: SpaceBulkUpdateService,
              public spaceService: SpaceService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.canShowAdvancedOptions();
    if (this.canShowAdvanced) {
      this.roomsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
    this.subscribeToRefreshSpaceManagementData();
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

    if (this.spaceSizeFilterComponent.isRangeSelected()) {
      const spaceSizeFilter = this.spaceSizeFilterComponent.buildFilter();
      searchCriteria.push(spaceSizeFilter);
    }

    if (this.spaceVacantFilterComponent.isFilterRequired()) {
      const statusFilter = this.spaceVacantFilterComponent.buildFilter();
      searchCriteria.push(statusFilter);
    }

    if (this.spaceAuditFilterComponent.isOverdueSelected() || this.spaceAuditFilterComponent.isDueInSelected()) {
      const spaceAuditFilter = this.spaceAuditFilterComponent.buildFilter();
      searchCriteria.push(spaceAuditFilter);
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
    this.searchButtonClicked = false;
    this.searchText = '';
    this.roomsWrapperComponent.populateDataList([]);
    this.resetSearchFilters();
  }

  public onClickSearch(search?: string) {
    this.executeSearch(search);
  }

  public executeSearch(search: string): void {
    if (search) {
      this.searchText = search;
    } else {
      this.searchText = '';
    }
    if (this.searchText && this.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getRoomSearchResultsAndAggregations();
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

  public getRoomSearchResultsAndAggregations(): void {
    this.spaceService.areRoomsLoading = true;
    this.spaceService.allRoomSummaries = [];

    this.spaceService.getRoomSearchResultsAndAggregations(
      this.searchText,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  public goToNewRoomView() {
    this.spaceService.editingAnyRoomComponent = false;
    this.spaceService.addingNewSpaceLikeSelectedSpace = false;
    this.spaceService.selectedRoom = new Room();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SPACE);
  }

  private processSearchResponse(response) {
    const roomSummaries = response.results;
    this.spaceService.allRoomSummaries = [];
    for (let i = 0; i < roomSummaries.length; i++) {
      this.spaceService.allRoomSummaries[i] = new RoomSummary(roomSummaries[i]);
      this.spaceService.allRoomSummaries[i].isRoomActiveFormatted = this.utilService.getActiveFormatted(roomSummaries[i].isRoomActive);
    }
    this.roomsWrapperComponent.populateDataList(this.spaceService.allRoomSummaries);

    this.evaluateRecordLimits(response.total, response.limit);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.spaceService.areRoomsLoading = false;
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public refreshSummaryTableAndRestoreCompleteState(): void {
    if (this.searchText && this.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.spaceService.areRoomsLoading = true;
      this.spaceService.allRoomSummaries = [];

      this.spaceService.getRoomSearchResultsAndAggregations(
        this.searchText,
        this.buildSearchCriteria())
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
            this.processSearchResponse(response);

            // After refreshing the Space Management Summary Table
            // we must then re-select the selected rooms prior to the
            // refresh to put the state of the table back to what it was
            for (let i: number = 0; i < this.spaceService.selectedRoomSummaries.length; i++) {
              for (let j: number = 0; j < this.spaceService.allRoomSummaries.length; j++) {
                if (this.spaceService.selectedRoomSummaries[i].id === this.spaceService.allRoomSummaries[j].id) {
                  this.spaceService.allRoomSummaries[j].selected = true;
                  break;
                }
              }
            }
          }
        );
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public resetSearchOptions(): void {
    this.lcStatusFilterComponent.reset();
    this.spaceSizeFilterComponent.reset();
    this.spaceVacantFilterComponent.reset();
    this.spaceAuditFilterComponent.reset();
  }

  public roomsAllDataUpdated(roomSummaries: RoomSummary[]): void {
    this.spaceService.allRoomSummaries = roomSummaries.length ? roomSummaries : [];
  }

  public roomsDataDisplayUpdated(roomSummaries: RoomSummary[]): void {
    this.spaceService.displayedRoomSummaries = roomSummaries.length ? roomSummaries : [];
  }

  public searchFacetsUpdated(): void {
    this.getRoomSearchResultsAndAggregations();
  }

  private subscribeToRefreshSpaceManagementData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.spaceService.refreshSpaceManagementDataRequired$,
      this.refreshSummaryTableAndRestoreCompleteState.bind(this)
    );
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackActiveRoomSummary(index: number, roomSummary: RoomSummary) {
    return roomSummary.id;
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
        this.goToViewSelectedRooms();
        break;
      case 'graphicalSearch':
        this.goToGraphicalSearch();
        break;
      case 'bulkUpdate':
        this.goToBulkUpdateViewSelectFields();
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
    for (let i = 0; i < this.spaceService.allRoomSummaries.length; i++) {
      this.spaceService.allRoomSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.roomsWrapperComponent.populateDataList(this.spaceService.allRoomSummaries);
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;

    this.canShowViewSelectedRooms = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_VIEW);
    this.canShowBulkUpdate = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_SELECT_FIELDS);
    this.canSetActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_BULK_ACTIVE);
    this.canSetInactive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_BULK_INACTIVE);
    this.canShowGraphicalSearch = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_GRAPHICAL_SEARCH);

    if (this.canShowViewSelectedRooms || this.canShowBulkUpdate || this.canSetActive || this.canSetInactive || this.canShowGraphicalSearch) {
      this.canShowAdvanced = true;
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;

    if (this.canShowViewSelectedRooms) {
      this.addHeaderButton(this.viewSelectedRoomsHeaderButton);
    }
    if (this.canShowGraphicalSearch) {
      this.addHeaderButton(this.graphicalSearchHeaderButton);
    }
    if (this.canShowBulkUpdate) {
      this.addHeaderButton(this.bulkUpdateHeaderButton);
    }
    if (this.canSetActive) {
      this.addHeaderButton(this.setActiveHeaderButton);
    }
    if (this.canSetInactive) {
      this.addHeaderButton(this.setInactiveHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedRoomsHeaderButton);
    this.removeHeaderButton(this.graphicalSearchHeaderButton);
    this.removeHeaderButton(this.bulkUpdateHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.roomsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.roomsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public goToViewSelectedRooms() {
    this.spaceService.selectedRoomSummaries = [];
    for (let i: number = 0; i < this.spaceService.allRoomSummaries.length; i++) {
      const roomSummary: RoomSummary = this.spaceService.allRoomSummaries[i];
      if (roomSummary.selected) {
        this.spaceService.selectedRoomSummaries.push(roomSummary);
      }
    }
    if (this.spaceService.selectedRoomSummaries.length > 0) {
      this.spaceService.currentRoomPosition = 0;
      this.spaceService.retrieveRoom(this.spaceService.selectedRoomSummaries[this.spaceService.currentRoomPosition], true);
    } else {
      this.notificationService.errorMsg('Please select at least one room.');
    }
  }

  private goToGraphicalSearch(): void {
    const graphicalSearchRoomIds: Array<string> = [];

    for (let i: number = 0; i < this.spaceService.allRoomSummaries.length; i++) {
      const roomSummary: RoomSummary = this.spaceService.allRoomSummaries[i];
      if (roomSummary.selected) {
        graphicalSearchRoomIds.push(roomSummary.id);
      }
    }

    if (graphicalSearchRoomIds.length > 0) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SPACE_GRAPHICAL_SEARCH, {roomIds: graphicalSearchRoomIds});
    } else {
      this.notificationService.errorMsg('Please select at least one room.');
    }
  }

  public goToBulkUpdateViewSelectFields() {
    this.spaceService.selectedRoomSummaries = [];
    for (let i: number = 0; i < this.spaceService.allRoomSummaries.length; i++) {
      const roomSummary: RoomSummary = this.spaceService.allRoomSummaries[i];
      if (roomSummary.selected) {
        this.spaceService.selectedRoomSummaries.push(roomSummary);
      }
    }
    if (this.spaceService.selectedRoomSummaries.length === 0) {
      this.notificationService.errorMsg('At least one room must be selected to do a bulk update.');
      return;
    } else if (this.spaceService.selectedRoomSummaries.length > this.MAX_BULK_UPDATE_ROOMS) {
      this.notificationService.errorMsg('Only ' + this.MAX_BULK_UPDATE_ROOMS + ' rooms can be bulk updated at a time.');
      return;
    } else {
      this.spaceBulkUpdateService.buildRoomsSiteIds();
      this.spaceBulkUpdateService.clearBulkUpdates();
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_SELECT_FIELDS);
    }
  }

  public goToSetRecordStatus(state: string) {
    this.spaceService.selectedRoomSummaries = [];
    for (let i: number = 0; i < this.spaceService.allRoomSummaries.length; i++) {
      const roomSummary: RoomSummary = this.spaceService.allRoomSummaries[i];
      if (roomSummary.selected) {
        this.spaceService.selectedRoomSummaries.push(roomSummary);
      }
    }
    if (this.spaceService.selectedRoomSummaries.length === 0) {
      if (state === 'ACTIVE') {
        this.notificationService.errorMsg('At least one room must be selected to do a set active.');
      } else {
        this.notificationService.errorMsg('At least one room must be selected to do a set inactive.');
      }
      return;
    } else if (this.spaceService.selectedRoomSummaries.length > this.MAX_BULK_UPDATE_ROOMS) {
      this.notificationService.errorMsg('Only ' + this.MAX_BULK_UPDATE_ROOMS + ' rooms can be bulk updated at a time.');
      return;
    } else {
      this.spaceBulkUpdateService.setRecordStatus(state);
    }
  }
}
