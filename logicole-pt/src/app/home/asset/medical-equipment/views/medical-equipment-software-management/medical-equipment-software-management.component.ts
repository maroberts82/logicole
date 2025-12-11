import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementMedicalEquipmentConstants} from '../../constants/element-medical-equipment.constants';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {MedicalEquipmentSoftware} from '../../models/medical-equipment-software.model';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {RouteMedicalEquipmentConstants} from '../../constants/route-medical-equipment.constants';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';

@Component({
  selector: 'lc-medical-equipment-software-management',
  templateUrl: './medical-equipment-software-management.component.html',
  styleUrls: []
})
export class MedicalEquipmentSoftwareManagementComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('equipmentSoftwareSearchResultsWrapper')
  public equipmentSoftwareSearchResultsWrapperComponent: LcDataWrapperComponent;
  public equipmentSoftwareSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'equipmentSoftwareSearchResultsWrapper',
    title: 'Search Results',
    titleIcon: 'fas fa-search',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 200},
    headerButtons: [],
    dataFields: [
      {name: 'softwareNomenclatureRef.name', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'ownedByNodeRef.name', label: 'Organization', sortable: true, filterable: true, exportable: true},
      {name: 'softwareCompanyRef.name', label: 'Company', sortable: true, filterable: true, exportable: true},
      {name: 'version', label: 'Version', sortable: true, filterable: true, exportable: true},
      {name: 'softwareType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'operatingSystemRef.name', label: 'Operating System', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Nomenclature', fieldName: 'softwareNomenclatureRef.name'},
        {header: 'Organization', fieldName: 'ownedByNodeRef.name'},
        {header: 'Company', fieldName: 'softwareCompanyRef.name'},
        {header: 'Version', fieldName: 'version'},
        {header: 'Type', fieldName: 'softwareType'},
        {header: 'Operating System', fieldName: 'operatingSystemRef.name'}
      ],
      fileName: 'equipmentSoftwareSearchResults',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  public createElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_CREATE;

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Organization',
        aggregationIdentifier: 'organization',
        elasticSearchFieldName: 'organization',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Company',
        aggregationIdentifier: 'company',
        elasticSearchFieldName: 'company',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Nomenclature',
        aggregationIdentifier: 'nomenclature',
        elasticSearchFieldName: 'nomenclature',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Version',
        aggregationIdentifier: 'version',
        elasticSearchFieldName: 'version',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Type',
        aggregationIdentifier: 'type',
        elasticSearchFieldName: 'type',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public searchInput: string = '';
  public searchButtonClicked: boolean = false;
  public maxRecordInfoMessage: string = '';
  public equipmentSoftwarePagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public isSearchingSoftwareRecord: boolean = false;

  constructor(public sidePanelService: SidePanelService,
              private notificationService: NotificationService,
              public medicalEquipmentService: MedicalEquipmentService,
              private navigationService: StateNavigationService,
              public searchUtilityService: SearchUtilityService) { }

  public ngOnInit(): void {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public executeSearch(search?: string): void {
    if (search){
      this.searchInput = search;
    }

    if (this.isSearchAllowed()) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getEquipmentSoftwareSearchResultsAndAggregations();
    }
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.resetSearchFilters();
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getEquipmentSoftwareSearchResultsAndAggregations();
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

  private isSearchAllowed(): boolean {
    let canSearch = true;
    if (!this.searchInput) {
      canSearch = false;
    }
    return canSearch;
  }

  public trackById(index: number, equipmentSoftware: MedicalEquipmentSoftware) {
    return equipmentSoftware.id;
  }

  public getEquipmentSoftwareSearchResultsAndAggregations(): void {
    this.isSearchingSoftwareRecord = true;
    this.medicalEquipmentService.softwareSearchResults = [];
    this.medicalEquipmentService.getEquipmentSoftwareSearchResults(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.medicalEquipmentService.softwareSearchResults = response.results;
        this.equipmentSoftwareSearchResultsWrapperComponent.populateDataList(this.medicalEquipmentService.softwareSearchResults);

        this.evaluateRecordLimits(response.total, response.limit);

        if (response.aggregations) {
          this.updateSearchFilters(response.aggregations);
        }
        this.isSearchingSoftwareRecord = false;
      }, error => {
        this.isSearchingSoftwareRecord = false;
      });
  }

  public createNewEquipmentSoftware(): void {
    this.navigationService.navigateToState(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_NEW);
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public assetGroupsRecordDataUpdated(records: Array<MedicalEquipmentSoftware>): void {
    this.medicalEquipmentService.softwareSearchResults = records.length ? records : [];
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticSearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticSearch, 0);
  }

  public viewSoftwareDetails(record: MedicalEquipmentSoftware): void {
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_DETAILS,
      {
        'id': record.id
      });
  }

}
