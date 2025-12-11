import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';

import {LcSearchFiltersComponent} from '@lc-common-components';

import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {AreaType} from '../../models/area-type';
import {ArchiveOrganization} from '../../models/archive-models/archive-organization.model';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {AreaConstants} from '../../models/area-constants';
import {LcSearchInputComponent} from '../../../../../common-components/lc-search-input/lc-search-input.component';
import {MaterielManagementArchiveDataComponent} from '../../components/material-management-archive-data/materiel-management-archive-data.component';
import {LiveTransactionHistoryComponent} from '../../components/live-transaction-history-data/live-transaction-history.component';
import {TransactionHistoryService} from '../../services/transaction-history.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {TransactionHistoryApiService} from '../../services/transaction-history-api.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {FacetSelectorService} from '../../services/facet-selector.service';
import {ETransactionType} from '../../models/e-transaction-type';
import {SearchInput} from '../../../../../models/search-input.model';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';
import {SystemApiService} from '../../../../../services/system-api.service';
import {EquipmentArchiveDataComponent} from '../../components/equipment-archive-data/equipment-archive-data.component';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {FilterElement} from '../../../../../models/filter-element.model';
import {EFieldValueComparator} from '../../../../../models/e-field-value-comparator.model';
import {RequestFilter} from '@lc-app-models';
import {TransactionHistorySearchInput} from '../../models/transaction-history-search-input.model';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';
import {ContentConstants} from "@lc-constants/*";


@Component({
  selector: 'lc-transaction-history-shell',
  templateUrl: './transaction-history-shell.component.html'
})
export class TransactionHistoryShellComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;

  public isOrganizationRequired: boolean = false;

  public types: Array<ETransactionType> = new Array<ETransactionType>();
  public selectedType: ETransactionType;

  public areas: Array<AreaType> = new Array<AreaType>();
  public selectedArea: AreaType;

  public selectedOrg: ArchiveOrganization = null;
  public organizationList: ArchiveOrganization[] = [];

  public dateRange: Date[];
  public startDate: Date = new Date();
  public endDate: Date = new Date();

  public searchText: string = '';
  public searchPlaceholder: string = 'Transaction Search (At least 3 characters are required)';
  public searchableFields: string[];

  public searchFacets: Array<FacetConfigurationAndOptions> = [];

  public isLoading: boolean;

  @ViewChild('thSearchForm')
  private thSearchForm: NgForm;

  @ViewChild(LcSearchFiltersComponent, {static: false})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild(LcSearchInputComponent, {static: true})
  public searchInputComponent: LcSearchInputComponent;

  @ViewChild('liveTransactions', {static: true})
  public transactionHistoryComponent: LiveTransactionHistoryComponent;

  @ViewChild('material', {static: true})
  public materialManagementArchiveDataComponent: MaterielManagementArchiveDataComponent;

  @ViewChild('equipment', {static: true})
  public equipmentArchiveDataComponent: EquipmentArchiveDataComponent;

  constructor(public sidePanelService: SidePanelService,
              private utilService: UtilService,
              private transactionHistoryService: TransactionHistoryService,
              private transactionHistoryApiService: TransactionHistoryApiService,
              private legacyDmlssHistoryService: LegacyDmlssHistoryService,
              private legacyDmlssHistoryApiService: LegacyDmlssHistoryService,
              private systemApiService: SystemApiService,
              private searchUtilityService: SearchUtilityService,
              private loggerService: LoggerService,
              private notificationService: NotificationService,
              public facetSelectorService: FacetSelectorService,
              private organizationService: OrganizationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.areas = [];
    this.types = [];
    if (this.permissionService.checkElements(ElementUtilitiesConstants.LIVE_TRANSACTION_HISTORY_SHELL)) {
      this.types.push(ETransactionType.ACTIVE);
    }
    if (this.permissionService.checkElements(ElementUtilitiesConstants.ARCHIVE_TRANSACTION_HISTORY_SHELL)) {
      this.types.push(ETransactionType.ARCHIVE);
    }
    this.selectedType = this.types[0];

    this.loadAreas();

    const minDate: Date = new Date();
    minDate.setFullYear(minDate.getFullYear() - 1);
    const maxDate: Date = new Date();
    this.dateRange = [minDate, maxDate];

    this.loadOrganizationSelections();
    this.initializeDates();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private initializeDates() {
    this.startDate.setMonth(this.startDate.getMonth() - 3);
    this.endDate = new Date();
    this.dateRange = [this.startDate, this.endDate];
  }

  private loadOrganizationSelections() {
    this.organizationService.getArchiveOrganizations().pipe(tap((t) => {
      t.map(org => {
        org.displayName = this.legacyDmlssHistoryService.getArchiveOrgDisplayName(org.name, org.identifier);
      });
    }), takeUntil(this.destroy$)).subscribe((data) => {
      this.organizationList = data;
    });
  }

  public loadAreas() {
    this.transactionHistoryService.selectionList = new Array<AreaType>();
    this.transactionHistoryApiService.getTransactionHistoryServices()
      .pipe(takeUntil(this.destroy$)).subscribe(response => {
      response.sort();
      for (const serviceArea of response) {
        this.transactionHistoryService.selectionList.push(new AreaType(ETransactionType.ACTIVE, serviceArea));
      }
      this.transactionHistoryService.getArchiveTransactionAreas();
      this.typeChanged(ETransactionType.ACTIVE);

      // Added because on load, the area defaults to the first in the list. Facets don't display unless you change the area.
      this.areaChanged(this.transactionHistoryService.selectionList[0]);
    });
  }

  public clearSearchInput(): void {
    this.searchInputComponent.inputSearchText = '';
  }

  public resetSearchFilters(): void {
    if (this.searchFiltersComponent) {
      this.searchFiltersComponent.reset();
    }
  }

  public typeChanged(value: any) {
    this.areas = [];
    this.selectedArea = null;
    if (value) {
      this.areas = this.transactionHistoryService.getServiceSelections(value);
    }
  }

  public areaChanged(aValue: AreaType): void {
    this.selectedArea = null;
    if (aValue) {
      this.selectedArea = aValue;
      this.searchFacets = this.facetSelectorService.getFacets(aValue);
      this.searchableFields = this.facetSelectorService.getSearchableFields(aValue);
      this.isOrganizationRequired = aValue.area === AreaConstants.MATERIAL_MANAGEMENT;
    }
  }

  public onFacetUpdate() {
    this.executeSearch();
  }

  public refreshData() {
    this.executeSearch();
  }

  public executeSearch() {

    if (!this.isSearchValid()) {
      return false;
    }

    this.setChildVisibility();

    const searchInput = new SearchInput();
    searchInput.searchText = this.searchInputComponent.inputSearchText;

    if (this.selectedType === ETransactionType.ACTIVE.toString()) {
      searchInput.searchCriteria = this.buildSearchCriteria('eventDate');
      this.setLiveTransactionData(searchInput);
    } else {

      switch (this.selectedArea.area) {
        case AreaConstants.MATERIAL_MANAGEMENT:
          const transactionHistorySearchInput: TransactionHistorySearchInput = new TransactionHistorySearchInput();
          transactionHistorySearchInput.operator = 'and';
          transactionHistorySearchInput.filters = this.buildElasticSearchCriteria('occurredDate');
          transactionHistorySearchInput.queryString = this.searchInputComponent.inputSearchText;
          this.setMaterialManagementData(transactionHistorySearchInput);
          break;
        case AreaConstants.EQUIPMENT:
          this.setEquipmentData( this.searchInputComponent.inputSearchText, this.buildElasticSearchCriteria('occurredDate'));
          break;
        case AreaConstants.REAL_PROPERTY:
          break;
      }

    }
  }

  private isSearchValid(): boolean {
    let isValid = true;

    if (this.thSearchForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.thSearchForm));
      return false;
    }

    return isValid;
  }

  private setLiveTransactionData(searchInput: SearchInput) {
    this.transactionHistoryApiService.getTransactionHistorySearchResults(this.selectedArea.area, searchInput)
      .pipe(
        takeUntil(this.destroy$)).subscribe(response => {
      this.transactionHistoryComponent.processSearchResponse(response);
      if (response.aggregations) {
        this.updateSearchFilters(response.aggregations);
      }
    });

  }

  private setMaterialManagementData(transactionHistorySearchInput: TransactionHistorySearchInput) {
    this.isLoading = true;
    this.legacyDmlssHistoryService.getMaterialManagementHistorySearchResults(transactionHistorySearchInput)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoading = false; }))
      .subscribe(response => {
          this.materialManagementArchiveDataComponent.processSearchResponse(response);
          this.parseElasticAggregations(response);
        }
      );
  }

  private setEquipmentData(searchText: string, searchCriteria: any[]) {
    this.isLoading = true;
    this.legacyDmlssHistoryService.getEquipmentArchiveTransactionsSearchResults(searchText, searchCriteria)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoading = false; }))
      .subscribe(response => {
          this.equipmentArchiveDataComponent.processSearchResponse(response);
          this.parseEquipmentElasticAggregations(response);
        }
      );
  }

  private parseEquipmentElasticAggregations(elasticSearchResults): void {
    let aggregation = {};
    if (elasticSearchResults && elasticSearchResults.aggregations) {
      aggregation = elasticSearchResults.aggregations;

      /*Use distinctCount for Equip aggregations */
      Object.keys(aggregation).forEach(function(key) {
        let buckets = aggregation[key].buckets;
        buckets.forEach((b) => {
          if (b.distinctCount?.value) {
            b.doc_count = b.distinctCount.value;
          }
        });
      });

    }
    this.searchFiltersComponent.updateSearchFilters(aggregation, elasticSearchResults.total);
  }

  private parseElasticAggregations(elasticSearchResults): void {
    let aggregation = {};
    if (elasticSearchResults && elasticSearchResults.aggregations) {
      aggregation = elasticSearchResults.aggregations;
    }
    this.searchFiltersComponent.updateSearchFilters(aggregation, elasticSearchResults.total);
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  private buildSearchCriteria(propertyName: string): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];
    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    this.dateRange[0] = this.startDate;
    this.dateRange[1] = this.endDate;

    // Add Date Range to the search criteria
    const dateRangeFilter: SearchCriterion = new SearchCriterion();
    dateRangeFilter.propName = propertyName;
    dateRangeFilter.propValues = this.dateRange;
    dateRangeFilter.method = 'between';
    searchCriteria.push(dateRangeFilter);

    return searchCriteria;
  }

  private buildElasticSearchCriteria(propertyName: string): RequestFilter[] {
    const lcSearchFilters = this.getLcSearchFilters();

    this.dateRange[0] = this.startDate;
    this.dateRange[1] = this.endDate;

    if (this.dateRange && this.dateRange.length == 2) {
      // Add Date Range to the search criteria
      let dateRangeFilter: RequestFilter = new RequestFilter();
      dateRangeFilter.operator = 'and';
      let fromDate: FilterElement = new FilterElement();
      fromDate.field = propertyName;
      fromDate.dateValue = this.dateRange[0];
      fromDate.operator = EFieldValueComparator.GREATER_THAN;
      let toDate: FilterElement = new FilterElement();
      toDate.field = propertyName;
      toDate.dateValue = this.dateRange[1];
      toDate.operator = EFieldValueComparator.LESS_THAN_EQUALS;

      dateRangeFilter.fromDate = fromDate;
      dateRangeFilter.toDate = toDate;
      lcSearchFilters.push(dateRangeFilter);
   }

    if (this.selectedOrg) {
      let orgFilter: RequestFilter = new RequestFilter();
      orgFilter.operator = 'and';
      let value: FilterElement = new FilterElement();
      value.field = 'dodaac';
      value.value = this.selectedOrg.identifier;
      orgFilter.fieldValues.push(value);
      lcSearchFilters.push(orgFilter);
    }

    return lcSearchFilters;
  }

  private getLcSearchFilters(): Array<RequestFilter> {
    const searchFilters = [];

    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private setChildVisibility() {
    this.transactionHistoryComponent.shown = false;
    this.materialManagementArchiveDataComponent.shown = false;
    this.equipmentArchiveDataComponent.shown = false;

    // Live Business Event Table
    if (this.selectedType === ETransactionType.ACTIVE.toString()) {
      this.transactionHistoryComponent.shown = true;
    } else {

      // Archive Transaction History Tables
      if (this.selectedArea.area === AreaConstants.MATERIAL_MANAGEMENT) {
        this.materialManagementArchiveDataComponent.shown = true;
      } else if (this.selectedArea.area === AreaConstants.EQUIPMENT) {
        this.equipmentArchiveDataComponent.shown = true;
      } else if (this.selectedArea.area === AreaConstants.REAL_PROPERTY) {
        this.notificationService.infoMsg('Real Property Archive Table coming soon');
      } else {
        this.loggerService.info('no archive child visibility set');
      }

    }
  }

}
