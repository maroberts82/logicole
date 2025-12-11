import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SpaceService} from '../../../services/space.service';
import {SpaceApiService} from '../../../services/space-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Occupant} from '../../models/occupant.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {UtilService} from '../../../../../services/util.service';
import {PermissionService} from '../../../../../services/permission.service';
import {OccupantSummary} from '../../models/occupant-summary.model';
import {SearchLength} from '../../../constants/search-length.constants';

@Component({
  selector: 'lc-space-occupants',
  templateUrl: './space-occupants.component.html',
  styles: []
})
export class SpaceOccupantsComponent implements OnInit, OnDestroy {

  @ViewChild('occupantsWrapper')
  public occupantsWrapperComponent: LcDataWrapperComponent;
  public occupantsWrapperSettings: LcDataWrapperSettings = {
    id: 'occupantsWrapper',
    title: 'Occupants',
    dataFields: [
      {name: 'siteRef.name', label: 'Site', sortable: true, filterable: true, exportable: true},
      {name: 'customerId', label: 'Service Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'customerName', label: 'Service Name', sortable: true, filterable: true, exportable: true},
      {name: 'departmentId', label: 'Department Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'departmentName', label: 'Department Name', sortable: true, filterable: true, exportable: true},
      {name: 'meprsCode', label: 'Medical Expense and Performance Reporting System Code', sortable: true, filterable: true, exportable: true},
      {name: 'officeSymbol', label: 'Office Symbol', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Responsible Organization', sortable: true, filterable: true, exportable: true},
      {name: 'isActiveFormatted', label: 'Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Site', fieldName: 'siteRef.name'},
        {header: 'Service Identifier', fieldName: 'customerId'},
        {header: 'Service Name', fieldName: 'customerName'},
        {header: 'Department Identifier', fieldName: 'departmentId'},
        {header: 'Department Name', fieldName: 'departmentName'},
        {header: 'Medical Expense and Performance Reporting System Code', fieldName: 'meprsCode'},
        {header: 'Office Symbol', fieldName: 'officeSymbol'},
        {header: 'Responsible Organization', fieldName: 'managedByNodeRef.name'},
        {header: 'Status', fieldName: 'isActiveFormatted'},
      ],
      generateHeaders: true,
      fileName: 'occupants',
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

  private viewSelectedOccupantsHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  private graphicalSearchHeaderButton: LcHeaderButton = {
    text: 'Graphical Search',
    actionId: 'graphicalSearch',
    icon: 'fas fa-search'
  };

  public canShowAdvanced: boolean = false;
  public canShowViewSelectedOccupants: boolean = false;
  public canShowGraphicalSearch: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  public occupantsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchText: string = '';
  public searchButtonClicked: boolean = false;
  public searchOptionsCollapsed: boolean = false;
  public maxRecordInfoMessage: string = '';

  public newButtonElement = ElementConstants.REAL_PROPERTY_SPACE_OCCUPANT_CREATE;

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Department Name',
        aggregationIdentifier: 'departmentName',
        elasticSearchFieldName: 'departmentName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Medical Expense and Performance Reporting System (MEPRS) Code',
        aggregationIdentifier: 'meprsCode',
        elasticSearchFieldName: 'meprsCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcStatusFilterComponent, {static: true})
  public lcStatusFilterComponent: LcStatusFilterComponent;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private arraySortPipe: ArraySortPipePipe,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public  realPropertyLookupService: RealPropertyLookupService,
              public  searchUtilityService: SearchUtilityService,
              public  sidePanelService: SidePanelService,
              public  spaceService: SpaceService,
              public  spaceApiService: SpaceApiService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.resetOccupantArrays();
    this.canShowAdvancedOptions();
    if (this.canShowAdvanced) {
      this.occupantsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private resetOccupantArrays() {
    this.spaceService.allCurrentOccupants = [];
    this.spaceService.displayedCurrentOccupants = [];
    this.spaceService.selectedOccupants = [];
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

    return searchCriteria;
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchText = '';
    this.occupantsWrapperComponent.populateDataList([]);
    this.resetSearchFilters();
  }

  public executeSearch(search: string): void {
    this.searchText = (search || '').trim();
    if (this.searchText.length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getOccupantsSearchResultsAndAggregations();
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

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'viewSelected':
        this.goToViewSelectedOccupants();
        break;
      case 'graphicalSearch':
        this.goToGraphicalSearch();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.spaceService.allCurrentOccupants.length; i++) {
      this.spaceService.allCurrentOccupants[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.occupantsWrapperComponent.populateDataList(this.spaceService.allCurrentOccupants);
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;

    this.canShowViewSelectedOccupants = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW);
    this.canShowGraphicalSearch = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_OCCUPANT_GRAPHICAL_SEARCH);

    if (this.canShowViewSelectedOccupants || this.canShowGraphicalSearch) {
      this.canShowAdvanced = true;
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;

    if (this.canShowViewSelectedOccupants) {
      this.addHeaderButton(this.viewSelectedOccupantsHeaderButton);
    }

    if (this.canShowGraphicalSearch) {
      this.addHeaderButton(this.graphicalSearchHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedOccupantsHeaderButton);
    this.removeHeaderButton(this.graphicalSearchHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.occupantsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.occupantsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public goToViewSelectedOccupants() {
    this.spaceService.selectedOccupants = [];
    for (let i: number = 0; i < this.spaceService.allCurrentOccupants.length; i++) {
      const occupant: OccupantSummary = this.spaceService.allCurrentOccupants[i];
      if (occupant.selected) {
        this.spaceService.selectedOccupants.push(occupant);
      }
    }
    if (this.spaceService.selectedOccupants.length > 0) {
      this.spaceService.currentOccupantPosition = 0;
      this.spaceApiService.getOccupantById(this.spaceService.selectedOccupants[this.spaceService.currentOccupantPosition].occupantId).pipe(takeUntil(this.destroy$)).subscribe(occupant => {
        this.spaceService.setSelectedOccupant(occupant);
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW); // Details page
      });
    } else {
      this.notificationService.errorMsg('Please select at least one occupant.');
    }
  }

  public getOccupantsSearchResultsAndAggregations(): void {
    this.spaceService.areOccupantsLoading = true;
    this.resetOccupantArrays();
    this.spaceService.getOccupantsSearchResultsAndAggregations(
      this.searchText,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          const occupants = response.results;
          for (let i = 0; i < occupants.length; i++) {
            this.spaceService.allCurrentOccupants[i] = new OccupantSummary(occupants[i]);
            this.spaceService.allCurrentOccupants[i].isActiveFormatted = this.utilService.getActiveFormatted(occupants[i].isActive);
          }
          this.occupantsWrapperComponent.populateDataList(this.spaceService.allCurrentOccupants);

          this.evaluateRecordLimits(response.total, response.limit);

          if (response.aggregations) {
            this.updateSearchFilters(response.aggregations);
          }
          this.spaceService.areOccupantsLoading = false;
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

  public goToNewOccupantView() {
    this.spaceService.selectedOccupant = new Occupant();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SPACE_OCCUPANT);
  }

  public onOccupantClick(id: string): void {
    this.spaceApiService.getOccupantById(id).pipe(takeUntil(this.destroy$)).subscribe(occupant => {
      this.spaceService.setSelectedOccupant(occupant);
      this.spaceService.selectedOccupants = [];
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW); // Details page
    });
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public resetSearchOptions(): void {
    this.lcStatusFilterComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getOccupantsSearchResultsAndAggregations();
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackActiveOccupant(index: number, occupant: OccupantSummary) {
    return occupant.occupantId;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  private goToGraphicalSearch(): void {
    const graphicalSearchRoomIds: Array<string> = [];

    for (let i: number = 0; i < this.spaceService.allCurrentOccupants.length; i++) {
      const occupant: OccupantSummary = this.spaceService.allCurrentOccupants[i];
      if (occupant.selected) {
        for (let j: number = 0; j < occupant.roomIdList.length; j++) {
          const roomId: string = occupant.roomIdList[j];

          if (graphicalSearchRoomIds.indexOf(roomId) < 0) {
            graphicalSearchRoomIds.push(roomId);
          }
        }
      }
    }

    if (graphicalSearchRoomIds.length > 0) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SPACE_OCCUPANT_GRAPHICAL_SEARCH, {roomIds: graphicalSearchRoomIds});
    } else {
      this.notificationService.errorMsg('Please select at least one occupant with a room.');
    }
  }

  private refreshSearch(): void {
    this.searchText = (this.searchText || '').trim();
    if (this.searchText.length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.executeSearch(this.searchText);
    }
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.spaceService.refreshSpaceOccupants$,
      this.refreshSearch.bind(this)
    );
  }
}

