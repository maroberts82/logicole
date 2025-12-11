import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {Subject} from 'rxjs';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Assemblage} from '../../models/assemblage.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../models/search-filter.model';
import {AssemblageService} from '../../services/assemblage.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {WindowService} from '../../../../services/window.service';
import {ProfileService} from '@lc-services/*';

@Component({
  selector: 'lc-assemblages',
  templateUrl: './assemblages.component.html'
})
export class AssemblagesComponent implements OnInit, OnDestroy {

  public searchOptionsCollapsed: boolean = false;
  public searchButtonClicked: boolean = false;
  public searchInput: string = '';
  public areResultsLoading: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;
  public scannerMode: boolean = false;
  public addButtonElement: string = ElementAssemblageConstants.ASSEMBLAGE_NEW;
  public inputPlaceHolderText: string = '';
  private scannerPlaceHolder: string = 'Scanner Input';
  private standardPlaceHolder: string = 'Enter search text for Assemblage';

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Assemblage',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'stockNumber', label: 'Stock Number', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'type', label: 'Type', filterable: true, sortable: true, exportable: true},
      {name: 'scope', label: 'Owner', filterable: true, sortable: true, exportable: true},
      {name: 'managed', label: 'Managed By', filterable: true, sortable: true, exportable: true},
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'displayAssociatedOrganization'
        },
        {
          header: 'Build Control Number',
          fieldName: 'buildControlNumber'
        },
        {
          header: 'Stock Number',
          fieldName: 'stockNumber'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Type',
          fieldName: 'type'
        },
        {
          header: 'Owner',
          fieldName: 'scope'
        },
        {
          header: 'Managed By',
          fieldName: 'managed'
        }
      ],
      generateHeaders: true,
      fileName: 'assemblages',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  public assemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Associated Organization',
        aggregationIdentifier: 'associatedOrganizationCode',
        elasticSearchFieldName: 'associatedOrganizationCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Identifier',
        aggregationIdentifier: 'identifier',
        elasticSearchFieldName: 'identifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Increment',
        aggregationIdentifier: 'increment',
        elasticSearchFieldName: 'increment',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Instance',
        aggregationIdentifier: 'instance',
        elasticSearchFieldName: 'instance',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Sub Assemblage',
        aggregationIdentifier: 'subAssemblage',
        elasticSearchFieldName: 'subAssemblage',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  constructor(public assemblageService: AssemblageService,
              private assemblageApiService: AssemblageApiService,
              public sidePanelService: SidePanelService,
              public searchUtilityService: SearchUtilityService,
              public windowService: WindowService,
              private navigationService: StateNavigationService,
              public profileService: ProfileService) {
  }

  public ngOnInit() {
    this.scannerMode = this.windowService.isTouchScreenDevice();
    this.inputPlaceHolderText = this.scannerMode ? this.scannerPlaceHolder : this.standardPlaceHolder;

    if (this.profileService.selectedProfile.isNonLogCustomer) {
      this.addButtonElement = 'noButton';
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchFacetsUpdated(): void {
    this.getAssemblageSearchResultsAndAggregations();
  }

  public executeSearch(search?: string): void {
    this.searchInput = search;
    this.searchButtonClicked = true;
    this.resetSearchFilters();
    this.getAssemblageSearchResultsAndAggregations();
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public getAssemblageSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageService.allAssemblageSearchSummaries = [];
    this.assemblageApiService.getAssemblageSearchResultsAndAggregations(
      this.searchInput,
      this.buildSearchCriteria(),
      this.scannerMode,
      '')
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.areResultsLoading = false;
        }))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  private processSearchResponse(response) {
    const assemblages = response.results;
    for (let i = 0; i < assemblages.length; i++) {
      assemblages[i].assemblage = assemblages[i].identifier.concat(' ').concat(assemblages[i].increment).concat(' ')
        .concat(assemblages[i].instance).concat(' ').concat(assemblages[i].subAssemblage);
      assemblages[i].displayAssociatedOrganization = assemblages[i].associatedOrganizationRef.code
        .concat(' - ').concat(assemblages[i].associatedOrganizationRef.name);
      this.assemblageService.allAssemblageSearchSummaries[i] = new Assemblage(assemblages[i]);
    }
    this.assemblageSearchWrapperComponent.populateDataList(this.assemblageService.allAssemblageSearchSummaries);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.areResultsLoading = false;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];

    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
    this.resetSearchFilters();
  }

  public assemblageSearchAllDataUpdated(data: any): void {
    this.assemblageService.allAssemblageSearchSummaries = data.length ? data : [];
  }

  public assemblageSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayAssemblageSearchSummaries = data.length ? data : [];
  }


  public trackActiveSectionSummary(index: number, assemblage: Assemblage) {
    return assemblage.id;
  }

  public onAssemblageSummaryClick(assemblage: Assemblage): void {
    this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
      'assemblage': assemblage,
      'newAssemblage': false
    });

  }

  public createNewAssemblage() {
    this.assemblageService.selectedAssemblage = new Assemblage();
    this.navigationService.navigateTo(RouteAssemblageConstants.ASSEMBLAGES_NEW);
  }

  public setScanMode(scannerSwitch: boolean) {
    if (scannerSwitch !== this.scannerMode) {
      this.scannerMode = !this.scannerMode;
      this.inputPlaceHolderText = this.scannerMode ? this.scannerPlaceHolder : this.standardPlaceHolder;
    }
  }

}
