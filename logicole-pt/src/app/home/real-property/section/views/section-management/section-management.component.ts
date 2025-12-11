import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {UtilService} from '../../../../../services/util.service';
import {SectionApiService} from '../../../services/section-api.service';
import {SectionService} from '../../../services/section.service';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {SectionSummary} from '../../models/section-summary.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Section} from '../../models/section.model';
import {SectionBulkUpdateService} from '../../../services/section-bulk-update.service';
import {SearchLength} from '../../../constants/search-length.constants';

@Component({
  selector: 'lc-section-management',
  templateUrl: './section-management.component.html',
  styles: []
})
export class SectionManagementComponent implements OnInit, OnDestroy {

  @ViewChild('sectionsWrapper')
  public sectionsWrapperComponent: LcDataWrapperComponent;
  public sectionsWrapperSettings: LcDataWrapperSettings = {
    id: 'sectionsWrapper',
    title: 'Sections',
    dataFields: [
      {name: 'sectionName', label: 'Section Name', filterable: true, sortable: true, exportable: true },
      {name: 'rpieCount', label: 'RPE Count', filterable: true, sortable: true, exportable: true},
      {name: 'installYear', label: 'Install Year', filterable: true, sortable: true, exportable: true},
      {name: 'sectionRating', label: 'Section Rating', filterable: true, sortable: true, exportable: true},
      {name: 'sectionConditionIndex', label: 'Section CSCI', filterable: true, sortable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', filterable: true, sortable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', filterable: true, sortable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', filterable: true, sortable: true, exportable: true},
      {name: 'system', label: 'Facility System', filterable: true, sortable: true, exportable: true},
      {name: 'subsystem', label: 'Facility Subsystem', filterable: true, sortable: true, exportable: true},
      {name: 'assemblyCategory', label: 'Assembly Category', filterable: true, sortable: true, exportable: true},
      {name: 'componentSubtypeRef.description', label: 'Component Subtype', filterable: true, sortable: true, exportable: true},
      {name: 'floorRef.identifier', label: 'Floor', filterable: true, sortable: true, exportable: true},
      {name: 'id', label: 'Section ID', filterable: true, sortable: true, exportable: true},
      {name: 'isRecordActiveFormatted', label: 'Record Status', filterable: true, sortable: true, exportable: true}
    ],

    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Section Name',
          fieldName: 'sectionName'
        },
        {
          header: 'RPE Count',
          fieldName: 'rpieCount'
        },
        {
          header: 'Install Year',
          fieldName: 'installYear'
        },
        {
          header: 'Section Rating',
          fieldName: 'sectionRating'
        },
        {
          header: 'Section CSCI',
          fieldName: 'sectionConditionIndex'
        },
        {
          header: 'Site Name',
          fieldName: 'siteName'
        },
        {
          header: 'Facility Name',
          fieldName: 'facilityRef.name'
        },
        {
          header: 'Facility Number',
          fieldName: 'facilityRef.facilityNumber'
        },
        {
          header: 'Facility System',
          fieldName: 'system'
        },
        {
          header: 'Facility Subsystem',
          fieldName: 'subsystem'
        },
        {
          header: 'Assembly Category',
          fieldName: 'assemblyCategory'
        },
        {
          header: 'Component Subtype',
          fieldName: 'componentSubtypeRef.description'
        },
        {
          header: 'Floor',
          fieldName: 'floorRef.identifier'
        },
        {
          header: 'Section ID',
          fieldName: 'id'
        },
        {
          header: 'Record Status',
          fieldName: 'isRecordActiveFormatted'
        }
      ],
      generateHeaders: true,
      fileName: 'section',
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

  private viewSelectedSectionHeaderButton: LcHeaderButton = {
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


  public canShowAdvanced: boolean = false;
  public canShowViewSelectedSection: boolean = false;
  public canSetActive: boolean = false;
  public canSetInactive: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  public sectionPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchInput: string = '';
  public searchOptionsCollapsed: boolean = false;
  public searchButtonClicked: boolean = false;
  public maxRecordInfoMessage: string = '';
  public createElement: string = ElementConstants.REAL_PROPERTY_SECTION_CREATE;

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Facility System',
        aggregationIdentifier: 'system',
        elasticSearchFieldName: 'system',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Subsystem',
        aggregationIdentifier: 'subsystem',
        elasticSearchFieldName: 'subsystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Install Year',
        aggregationIdentifier: 'installyear',
        elasticSearchFieldName: 'installyear',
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
    {
      config: {
        displayLabel: 'Assembly Category',
        aggregationIdentifier: 'assemblyCategory',
        elasticSearchFieldName: 'assemblyCategory',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Component Subtype',
        aggregationIdentifier: 'componentSubtype',
        elasticSearchFieldName: 'componentSubtype',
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

  public linkedExternalOption: string = 'Linked';
  public notLinkedExternalOption: string = 'Not Linked';
  public externalAllOption: string = 'All';
  public selectedExternalValue: string = 'All';

  public redRatingOption: string = 'RED';
  public amberRatingOption: string = 'AMBER';
  public greenRatingOption: string = 'GREEN';
  public allRatingOption: string = 'ALL';
  public selectedRatingValue: string = 'ALL';
  private LINKED_TO_SMS: string = 'linkedToSMS';

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private sectionApiService: SectionApiService,
              public sectionService: SectionService,
              private sectionBulkUpdateService: SectionBulkUpdateService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.sectionService.addingNewSectionLikeSelectedSection = false;
    this.canShowAdvancedOptions();
    if (this.canShowAdvanced) {
      this.sectionsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
    this.subscribeToRefreshSectionManagementData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.sectionsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    // If status is Active or Inactive, add filter
    // If status is All, no need for filter
    if (this.lcStatusFilterComponent.isFilterRequired()) {
      const statusFilter = this.lcStatusFilterComponent.buildFilter();
      searchCriteria.push(statusFilter);
    }

    if (this.selectedExternalValue !== this.externalAllOption) {
      searchCriteria.push(this.buildExternalFilter());
    }

    if (this.selectedRatingValue !== this.allRatingOption) {
      searchCriteria.push(this.buildRatingFilter());
    }

    // get the array of search filters that is output from lc-search-filters common component
    const lcSearchFilters = this.getLcSearchFilters();
    // convert the filters from lc-search-filters format to the new PT/BT request API format
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;
    this.canShowViewSelectedSection = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_VIEW);
    this.canSetActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_BULK_ACTIVE);
    this.canSetInactive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_BULK_INACTIVE);

    if (this.canShowViewSelectedSection || this.canSetActive || this.canSetInactive) {
      this.canShowAdvanced = true;
    }
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
    this.sectionsWrapperComponent.populateDataList([]);
    this.resetSearchFilters();
  }

  public executeSearch(search: string): void {
    if (search) {
      this.searchInput = search;
    } else {
      this.searchInput = '';
    }

    if (this.searchInput && this.searchInput.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getSectionSearchResultsAndAggregations();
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

  public getSectionSearchResultsAndAggregations(): void {
    this.sectionService.areSectionSummariesLoading = true;
    this.sectionService.allSectionSummaries = [];
    this.sectionService.getSectionSearchResultsAndAggregations(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.processSearchResponse(response);
        }
      );
  }

  public goToNewSectionView() {
    this.sectionService.addingNewSectionLikeSelectedSection = false;
    this.sectionService.selectedSection = new Section();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SECTION);
  }

  public goToViewSelectedSections() {
    this.sectionService.addingNewSectionLikeSelectedSection = false;
    this.sectionService.selectedSection = new Section();
    const sectionIds: string[] = this.sectionService.allSectionSummaries.filter(section => section['selected']).map(section => section.id);
    if (sectionIds.length > 0) {
      this.sectionService.pagedSectionIds = sectionIds;
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': 'multi'});
    } else {
      this.notificationService.warningMsg('Please select one or more sections.');
    }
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
        this.goToViewSelectedSections();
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

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedSectionHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  public onSectionSummaryClick($event: MouseEvent, sectionSummary: SectionSummary): void {
    this.sectionService.addingNewSectionLikeSelectedSection = false;
    this.sectionService.selectedSection = new Section();
    this.sectionService.pagedSectionIds = [];
    $event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': sectionSummary.id});
  }

  private processSearchResponse(response) {
    const sectionSummaries = response.results;
    for (let i = 0; i < sectionSummaries.length; i++) {
      this.sectionService.allSectionSummaries[i] = new SectionSummary(sectionSummaries[i]);
      this.sectionService.allSectionSummaries[i].isRecordActiveFormatted = this.utilService.getActiveFormatted(sectionSummaries[i].isRecordActive);
      this.sectionService.allSectionSummaries[i].sectionRating = this.sectionService.getCondition(sectionSummaries[i].sectionConditionIndex).displayText;
    }
    this.sectionsWrapperComponent.populateDataList(this.sectionService.allSectionSummaries);

    this.evaluateRecordLimits(response.total, response.limit);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.sectionService.areSectionSummariesLoading = false;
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
    if (this.searchInput && this.searchInput.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.searchButtonClicked = true;
      this.sectionService.areSectionSummariesLoading = true;
      this.sectionService.allSectionSummaries = [];

      this.sectionService.getSectionSearchResultsAndAggregations(
        this.searchInput,
        this.buildSearchCriteria())
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
            this.processSearchResponse(response);

            // After refreshing the Section Management Summary Table
            // we must then re-select the selected sections prior to the
            // refresh to put the state of the table back to what it was
            for (let i: number = 0; i < this.sectionService.selectedSectionSummaries.length; i++) {
              for (let j: number = 0; j < this.sectionService.allSectionSummaries.length; j++) {
                if (this.sectionService.selectedSectionSummaries[i].id === this.sectionService.allSectionSummaries[j].id) {
                  this.sectionService.allSectionSummaries[j].selected = true;
                  break;
                }
              }
            }
          }
        );
    }
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.sectionsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public resetSearchOptions(): void {
    this.lcStatusFilterComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getSectionSearchResultsAndAggregations();
  }

  public sectionAllDataUpdated(data: any): void {
    this.sectionService.allSectionSummaries = data.length ? data : [];
  }

  public sectionDataDisplayUpdated(data: any): void {
    this.sectionService.displayedSectionSummaries = data.length ? data : [];
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    if (this.canShowViewSelectedSection) {
      this.addHeaderButton(this.viewSelectedSectionHeaderButton);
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

  private subscribeToRefreshSectionManagementData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.sectionService.refreshSectionManagementDataRequired$,
      this.refreshSummaryTableAndRestoreCompleteState.bind(this)
    );
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.sectionService.allSectionSummaries.length; i++) {
      this.sectionService.allSectionSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.sectionsWrapperComponent.populateDataList(this.sectionService.allSectionSummaries);
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackActiveSectionSummary(index: number, sectionSummary: SectionSummary) {
    return sectionSummary.id;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public goToSetRecordStatus(state: string) {
    this.sectionService.selectedSectionSummaries = [];
    for (let i: number = 0; i < this.sectionService.allSectionSummaries.length; i++) {
      const sectionSummary: SectionSummary = this.sectionService.allSectionSummaries[i];
      if (sectionSummary.selected) {
        this.sectionService.selectedSectionSummaries.push(sectionSummary);
      }
    }
    if (this.sectionService.selectedSectionSummaries.length === 0) {
      if (state === 'ACTIVE') {
        this.notificationService.errorMsg('Please select at least one section to be set active.');
      } else {
        this.notificationService.errorMsg('Please select at least one section to be set inactive.');
      }
      return;
    } else {
      this.sectionBulkUpdateService.setRecordStatus(state);
    }
  }

  public selectExternalValue(value: string) {
    this.selectedExternalValue = value;
    this.executeSearch(this.searchInput);
  }

  public buildExternalFilter(): any {
    const propertyName: string = this.LINKED_TO_SMS;
    const propertyValues: boolean[] = [];
    const method: string = 'in';
    if (this.selectedExternalValue === this.linkedExternalOption) {
      propertyValues.push(true);
    } else if (this.selectedExternalValue === this.notLinkedExternalOption) {
      propertyValues.push(false);
    }

    return {
      propName: propertyName,
      propValues: propertyValues,
      method: method
    };
  }

  public selectRatingStatus(rating: string): void {
    this.selectedRatingValue = rating;
    this.executeSearch(this.searchInput);
  }

  public buildRatingFilter(): any {
    const propertyValues: number[] = [];

    switch (this.selectedRatingValue) {
      case this.redRatingOption:
      case this.amberRatingOption:
      case this.greenRatingOption:
        propertyValues.push(
          this.sectionService.getConditionFloorByType(this.selectedRatingValue),
          this.sectionService.getConditionCeilingByType(this.selectedRatingValue)
        );
        break;
      case this.allRatingOption:
      default:
        propertyValues.push(0, 100);
        break;
    }

    return {
      propName: 'sectionRating',
      propValues: propertyValues,
      method: 'between'
    };
  }
}
