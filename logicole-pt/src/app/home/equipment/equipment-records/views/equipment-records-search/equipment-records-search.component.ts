import {Component, ElementRef, OnDestroy, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {EquipmentRecordPaginationService} from '../../services/equipment-record-pagination.service';
import {EquipmentRecordSearchService} from '../../services/equipment-record-search.service';
import {EquipmentStatusFilterComponent} from '../../components/equipment-status-filter/equipment-status-filter.component';
import {EquipmentViewFilterComponent} from '../../components/equipment-view-filter/equipment-view-filter.component';
import {AcquisitionCostFilterComponent} from '../../components/acquisition-cost-filter/acquisition-cost-filter.component';
import {UtilService} from '../../../../../services/util.service';
import {InterceptorService} from '../../../../../services/interceptor.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-equipment-records-search',
  templateUrl: './equipment-records-search.component.html',
  providers: [
    SidePanelService,
    ArraySortPipePipe
  ]
})
export class EquipmentRecordsSearchComponent implements OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchOptionsCollapsed: boolean = false;
  public searchFacets: Array<any> = [
    {
      config: {
        displayLabel: 'Organization ID',
        aggregationIdentifier: 'siteDodaac',
        elasticSearchFieldName: 'siteDodaac',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Item ID',
        aggregationIdentifier: 'itemId',
        elasticSearchFieldName: 'itemId',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Nomenclature',
        aggregationIdentifier: 'deviceText',
        elasticSearchFieldName: 'deviceText',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'equipmentManufacturer',
        elasticSearchFieldName: 'equipmentManufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Common Model',
        aggregationIdentifier: 'commonModel',
        elasticSearchFieldName: 'commonModel',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Nameplate Model',
        aggregationIdentifier: 'nameplateModel',
        elasticSearchFieldName: 'nameplateModel',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Manufacturer Serial Number',
        aggregationIdentifier: 'meMfgSerialId',
        elasticSearchFieldName: 'meMfgSerialId',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Customer Organization ID',
        aggregationIdentifier: 'orgID',
        elasticSearchFieldName: 'orgID',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Customer Name',
        aggregationIdentifier: 'custOrgNM',
        elasticSearchFieldName: 'custOrgNM',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Custodian Name',
        aggregationIdentifier: 'custodianName',
        elasticSearchFieldName: 'custodianName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Assemblage Description',
        aggregationIdentifier: 'assemblageDescription',
        elasticSearchFieldName: 'assmDescrDetail',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Assemblage Number',
        aggregationIdentifier: 'assemblageNumber',
        elasticSearchFieldName: 'assmNumDetail',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Maintenance Activity',
        aggregationIdentifier: 'maintActivityOrgNm',
        elasticSearchFieldName: 'maintActivityOrgNm',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    }
  ];

  public searchInput: string = '';
  public searchButtonClicked: boolean;
  public records: EquipmentRecord[];
  public allRecords: EquipmentRecord[];
  private totalRecordCount: number;
  private maxRecordCount: number = 500;
  public maxRecordInfoMessage: string;
  private equipmentRecordAggregations: any;
  public currentViewState: string = 'Table';
  public multiSelectMode: boolean = false;
  private multiSelectFirstIndex: number = -1;
  private multiSelectLastIndex: number = -1;
  public recordsLoading: boolean = false;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'equipRecsWrapper',
    title: '',
    contentSettings: {
      contentViews: [
        {id: 'Table', label: 'Table', showFiltering: true, showSorting: true, showPagination: true},
        {id: 'Card', label: 'Card', showFiltering: true, showSorting: true, showPagination: true}
      ],
      defaultViewId: 'Table',
      ariaLabel: 'Update the selection to change the view of the data.  Views available are Table view or Card view.',
      currentSelectionInAriaLabel: true
    },
    filterSettings: {
      fields: ['meEcnId', 'orgID', 'itemId', 'deviceText', 'equipmentManufacturer', 'commonModel', 'nameplateModel', 'meMfgSerialId', 'orgID',
        'custOrgNM', 'custodianName', 'equipmentLocation', 'ownership', 'assmDescrDetail', 'assemblageNumber', 'acquisitionCost', 'acquisitionDate',
        'maintActivityOrgNm', 'equipmentStatus'],
      placeholder: 'Filter Equipment Records',
      ariaLabel: 'The text entered into this field will filter results. Only rows containing the text entered will be displayed.'
    },
    sortSettings: {
      sortFields: [
        {label: 'Equipment Control Number', name: 'meEcnId'},
        {label: 'Organization ID', name: 'orgID'},
        {label: 'Item ID', name: 'itemId'},
        {label: 'Nomenclature', name: 'deviceText'},
        {label: 'Manufacturer', name: 'equipmentManufacturer'},
        {label: 'Common Model', name: 'commonModel'},
        {label: 'Nameplate Model', name: 'nameplateModel'},
        {label: 'Manufacturer Serial Number', name: 'meMfgSerialId'},
        {label: 'Customer Organization ID', name: 'orgID'},
        {label: 'Customer Name', name: 'custOrgNM'},
        {label: 'Custodian Name', name: 'custodianName'},
        {label: 'Assemblage Description', name: 'assmDescrDetail'},
        {label: 'Assemblage Number', name: 'assemblageNumber'},
        {label: 'Acquisition Cost', name: 'acquisitionCost'},
        {label: 'Acquisition Date', name: 'acquisitionDate'},
        {label: 'Maintenance Activity', name: 'maintActivityOrgNm'},
        {label: 'Equipment Status', name: 'equipmentStatus'}
      ],
      defaultSortField: 'deviceText',
      sortDirection: ''
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    headerButtons: [
      {
        text: 'View Multiple Records',
        actionId: 'view',
        icon: 'fa-eye',
        tooltipSettings: {
          text: 'View equipment record selections',
          placement: 'top',
          ariaLabel: 'View Multiple Records Button. Select one or more of the records found, then Click this button to display the details of the selected records.'
        }
      },
      {
        text: 'Select All',
        actionId: 'selectAll',
        icon: 'fa-mouse-pointer',
        tooltipSettings: {
          text: 'Select all equipment records',
          placement: 'top',
          ariaLabel: 'Select All Button. Select all equipment records in the results. Then, click the View Multiple Records Button to display the details of those records.'
        }
      },
      {
        text: 'Clear All',
        actionId: 'clearAll',
        icon: 'fa-minus-circle',
        tooltipSettings: {
          text: 'Clear equipment record selections',
          placement: 'top',
          ariaLabel: 'Clear All Button. Clear equipment record selections.'
        }
      }
    ],
    exportSettings: {
      columns: [
        {
          header: 'Equipment Control Number',
          fieldName: 'meEcnId'
        },
        {
          header: 'Organization ID',
          fieldName: 'orgID'
        },
        {
          header: 'Item ID',
          fieldName: 'itemId'
        },
        {
          header: 'Nomenclature',
          fieldName: 'deviceText'
        },
        {
          header: 'Manufacturer',
          fieldName: 'equipmentManufacturer'
        },
        {
          header: 'Common Model',
          fieldName: 'commonModel'
        },
        {
          header: 'Nameplate Model',
          fieldName: 'nameplateModel'
        },
        {
          header: 'Manufacturer Serial Number',
          fieldName: 'meMfgSerialId'
        },
        {
          header: 'Customer Organization ID',
          fieldName: 'orgID'
        },
        {
          header: 'Customer Name',
          fieldName: 'custOrgNM'
        },
        {
          header: 'Custodian Name',
          fieldName: 'custodianName'
        },
        {
          header: 'Assemblage Description',
          fieldName: 'assmDescrDetail'
        },
        {
          header: 'Assemblage Number',
          fieldName: 'assemblageNumber'
        },
        {
          header: 'Acquisition Cost',
          fieldName: 'acquisitionCost'
        },
        {
          header: 'Acquisition Date',
          fieldName: 'acquisitionDateFormatForCsv'
        },
        {
          header: 'Maintenance Activity',
          fieldName: 'maintActivityOrgNm'
        },
        {
          header: 'Equipment Status',
          fieldName: 'equipmentStatus'
        }
      ],
      generateHeaders: true,
      fileName: 'equipmentRecords',
      exportAsExcelCsv: true,
    },
  };

  @ViewChild(EquipmentStatusFilterComponent, { static: true })
  public equipmentStatusFilterComponent: EquipmentStatusFilterComponent;

  @ViewChild(EquipmentViewFilterComponent, { static: true })
  public equipmentViewFilterComponent: EquipmentViewFilterComponent;

  @ViewChild(AcquisitionCostFilterComponent, { static: true })
  public acquisitionCostFilterComponent: AcquisitionCostFilterComponent;

  @ViewChild(LcSearchFiltersComponent, { static: true })
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild(LcDataWrapperComponent, { static: true })
  public dataWrapperComponent: LcDataWrapperComponent;

  @ViewChild('equipmentTable')
  public equipmentTable: ElementRef<HTMLTableElement>;

  constructor(private arraySortPipePipe: ArraySortPipePipe,
              private equipmentRecordPaginationService: EquipmentRecordPaginationService,
              private equipmentRecordSearchService: EquipmentRecordSearchService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public sidePanelService: SidePanelService,
              private utilService: UtilService,
              private interceptorService: InterceptorService) {
  }

  private static convertOwnershipCodeToString(ownershipCode: number) {
    let returnString: string = ownershipCode.toString();
    if (ownershipCode === 1) {
      returnString = 'ORGANIZATIONAL';
    } else if (ownershipCode === 2) {
      returnString = 'OPERATING LEASED';
    } else if (ownershipCode === 3) {
      returnString = 'OTHER GOV. OWNED';
    } else if (ownershipCode === 4) {
      returnString = 'NON-GOV. OWNED';
    } else if (ownershipCode === 5) {
      returnString = 'CAPITAL LEASED';
    } else {
      returnString = ownershipCode.toString();
    }
    return returnString;
  }

  public executeSearch(): void {
    if (this.isSearchAllowed()) {
      this.resetSearchFilters();
      this.getEquipmentRecords();
      this.searchButtonClicked = true;
    }
  }

  public resetSearchOptions(): void {
    this.acquisitionCostFilterComponent.reset();
    this.equipmentStatusFilterComponent.reset();
    this.equipmentViewFilterComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getEquipmentRecords();
  }

  private resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  private getEquipmentRecords(): void {
    this.recordsLoading = true;
    this.resetSelectRange();
    const filters = this.buildFilters();
    const searchWithinResults = this.searchFiltersComponent.searchWithinResultsKeywords;
    this.equipmentRecordSearchService.getEquipmentRecords(this.searchInput, filters, searchWithinResults)
      .pipe(takeUntil(this.destroy$))
      .subscribe(records => {
        this.parseSummaryEquipmentRecordResults(records);
        this.recordsLoading = false;
      }, error => {
        this.logger.error(JSON.stringify(error));
        this.searchButtonClicked = false;
        this.recordsLoading = false;
        if (error.status === 470) {
          const msg: string = this.interceptorService.findCustomMessage(error.error);
          this.notificationService.warningMsg(msg);
        } else {
          this.notificationService.errorMsg('An error occurred while performing search.');
        }
      });
  }

  private buildFilters(): Array<any> {
    const requestFilters = [];

    const statusFilter = this.equipmentStatusFilterComponent.buildFilter();
    requestFilters.push(statusFilter);

    const viewFilters = this.equipmentViewFilterComponent.buildFilters();
    viewFilters.forEach(filter => requestFilters.push(filter));

    const costFilter = this.acquisitionCostFilterComponent.buildFilter();
    requestFilters.push(costFilter);

    const facetFilters = this.searchFiltersComponent.buildFilters();
    facetFilters.forEach(filter => requestFilters.push(filter));

    return requestFilters;
  }

  private parseSummaryEquipmentRecordResults(results): void {
    if (results && results.hits.fields && Array.isArray(results.hits.fields)) {
      this.processEquipmentRecordSearchResult(results);
      this.processEquipmentRecordAggregations(results);
    } else {
      this.logger.warn('Equipment Records - Warning: No data returned');
    }
  }

  private processEquipmentRecordSearchResult(results: any): void {
    this.records = [];
    this.allRecords = [];

    if (results && results.total) {
      this.totalRecordCount = results.total;
      if (this.totalRecordCount > this.maxRecordCount) {
        this.maxRecordInfoMessage = `${this.totalRecordCount} items found. Only ${this.maxRecordCount} items have been returned. Please refine your search.`;
        this.notificationService.infoMsg(this.maxRecordInfoMessage);
      }
    }

    const equipmentRecordSearchResults = results.hits;
    if (equipmentRecordSearchResults.hasOwnProperty('fields')) {

      for (let i = 0; i < equipmentRecordSearchResults.fields.length; i++) {
        const equipmentRecord: EquipmentRecord = new EquipmentRecord();
        equipmentRecord.meId = equipmentRecordSearchResults.fields[i].meId;
        equipmentRecord.orgID = equipmentRecordSearchResults.fields[i].siteDodaac;
        equipmentRecord.meEcnId = equipmentRecordSearchResults.fields[i].meEcnId;
        equipmentRecord.itemId = equipmentRecordSearchResults.fields[i].itemId;
        equipmentRecord.shortItemDescription = equipmentRecordSearchResults.fields[i].itemDesc;
        equipmentRecord.equipmentStatus = (equipmentRecordSearchResults.fields[i].deleteInd === 'N') ? 'Active' : 'Inactive';
        equipmentRecord.deviceClassText = equipmentRecordSearchResults.fields[i].deviceClassText;
        equipmentRecord.deviceText = equipmentRecordSearchResults.fields[i].deviceText;
        equipmentRecord.equipmentManufacturer = equipmentRecordSearchResults.fields[i].equipmentManufacturer;
        equipmentRecord.commonModel = equipmentRecordSearchResults.fields[i].commonModel;
        equipmentRecord.nameplateModel = equipmentRecordSearchResults.fields[i].nameplateModel;
        equipmentRecord.meMfgSerialId = equipmentRecordSearchResults.fields[i].meMfgSerialId;
        equipmentRecord.meMfgSerialId = equipmentRecordSearchResults.fields[i].meMfgSerialId;
        equipmentRecord.custOrgNM = equipmentRecordSearchResults.fields[i].custOrgNM;
        equipmentRecord.custodianName = equipmentRecordSearchResults.fields[i].custodianName;

        equipmentRecord.assmDescrDetail = equipmentRecordSearchResults.fields[i].assmDescrDetail;
        equipmentRecord.assmNumDetail = equipmentRecordSearchResults.fields[i].assmNumDetail;
        equipmentRecord.acquisitionCost = equipmentRecordSearchResults.fields[i].acquisitionCost;

        const acquisitionDate = equipmentRecordSearchResults.fields[i].acquisitionDate;
        equipmentRecord.acquisitionDate = (acquisitionDate) ? new Date(acquisitionDate.toString()) : null;

        equipmentRecord.acquisitionDateFormatForCsv = !this.utilService.isNullOrEmpty(equipmentRecord.acquisitionDate)
          ? new Date(equipmentRecord.acquisitionDate).toString() : null;

        if (equipmentRecordSearchResults.fields[i].hasOwnProperty('maintActivityOrgNm') && equipmentRecordSearchResults.fields[i].maintActivityOrgNm.length > 0) {
          equipmentRecord.maintActivityOrgNm = equipmentRecordSearchResults.fields[i].maintActivityOrgNm;
        }
        equipmentRecord.eiAccntblCd  = equipmentRecordSearchResults.fields[i].eiAccntblCd;
        equipmentRecord.eiMaintReqrCd = equipmentRecordSearchResults.fields[i].eiMaintReqrCd;
        equipmentRecord.sendToEhr = equipmentRecordSearchResults.fields[i].sendToEhr;
        this.records.push(equipmentRecord);
        this.allRecords.push(equipmentRecord);
      }
    }

    this.dataWrapperComponent.populateDataList(this.records);
  }

  private processEquipmentRecordAggregations(results): void {
    if (results && results.aggregations) {
      this.equipmentRecordAggregations = results.aggregations;
    } else {
      this.logger.warn('Warning: No aggregations returned');
    }

    if (this.equipmentRecordAggregations.ownership && this.equipmentRecordAggregations.ownership.buckets.length > 0) {
      for (let i = 0; i < this.equipmentRecordAggregations.ownership.buckets.length; i++) {
        this.equipmentRecordAggregations.ownership.buckets[i].key = EquipmentRecordsSearchComponent.convertOwnershipCodeToString(this.equipmentRecordAggregations.ownership.buckets[i].key);
      }
    }

    this.searchFiltersComponent.updateSearchFilters(this.equipmentRecordAggregations, this.records.length);
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.totalRecordCount = 0;
    this.searchButtonClicked = false;
  }

  private viewSelectedRecords(): void {
    let equipmentRecordParams: Array<any> = [];
    this.resetSelectRange();

    equipmentRecordParams = this.allRecords.filter(eachRecord => eachRecord.selected).map(eachRecord => {
      return {
        dodaac: eachRecord.orgID,
        meId: eachRecord.meId
      };
    });

    if (equipmentRecordParams.length) {
      this.equipmentRecordPaginationService.setRecordParams(equipmentRecordParams);
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_RECORD_DETAILS, {
        'dodaac': equipmentRecordParams[0].dodaac,
        'meId': equipmentRecordParams[0].meId
      });
    } else {
      let errorMessage: string = 'No equipment records selected. In Table View, click the checkbox on one or more rows to select them. ';
      errorMessage += 'In Card View, click the card header text or click the checkbox in one or more card headers to select them.';
      this.notificationService.errorMsg(errorMessage);
    }
  }

  public viewRecord(record: EquipmentRecord) {
    const equipmentRecordParams: Array<any> = [];
    const equipmentRecordParam = {
      dodaac: record.orgID,
      meId: record.meId
    };
    equipmentRecordParams.push(equipmentRecordParam);
    this.equipmentRecordPaginationService.setRecordParams(equipmentRecordParams);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_RECORD_DETAILS, {
      'dodaac': equipmentRecordParams[0].dodaac,
      'meId': equipmentRecordParams[0].meId
    });
  }

  private selectAllRecords(): void {
    this.clearSelections();
    this.records.forEach(eachRecord => eachRecord.selected = true);
    this.syncRecords();
    this.resetSelectRange();
  }

  private clearSelections(): void {
    this.records.forEach(eachRecord => eachRecord.selected = false);
    this.allRecords.forEach(cardRecord => cardRecord.selected = false);
    this.resetSelectRange();
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  private isSearchAllowed(): boolean {
    let canSearch = true;
    if (!this.acquisitionCostFilterComponent.allowSearch()) {
      canSearch = false;
      this.notificationService.warningMsg('One of the Acquisition Cost values is not valid. Please correct this and try again.');
    } else if (this.searchInput && this.searchInput.length < 3) {
      canSearch = false;
      this.notificationService.warningMsg('The search term you entered is too general.  Please enter a better description of the equipment record(s) you would like to see');
    } else if (!this.searchInput) {
      canSearch = false;
      this.notificationService.warningMsg('Please enter equipment record search criteria (ECN, Item ID, Nomenclature, etc) that describes the equipment record(s) you would like to see');
    }
    return canSearch;
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public headerButtonClicked(actionId: string) {
    switch (actionId) {
      case 'view':
        this.viewSelectedRecords();
        break;
      case 'selectAll':
        this.selectAllRecords();
        break;
      case 'clearAll':
        this.clearSelections();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public contentViewChanged(viewId: string): void {
    this.currentViewState = viewId;
    this.resetSelectRange();
  }

  public dataDisplayUpdated(data: any): void {
    this.records = data.length ? data : [];
    this.syncRecords();
  }

  private syncRecords() {
    for (let i = 0; i < this.records.length; i++) {
      this.setSelectedInAllRecords(this.records[i]);
    }
  }

  private setSelectedInAllRecords(recordToFind: EquipmentRecord) {
    for (let i = 0; i < this.allRecords.length; i++) {
      if (this.allRecords[i].meId === recordToFind.meId) {
        this.allRecords[i].selected = recordToFind.selected;
        break;
      }
    }
  }

  public trackByRecordId(index: number, record: EquipmentRecord) {
    return record._id;
  }

  public clickRow(toggleState: boolean, record: EquipmentRecord, index: number) {
    if (toggleState) {
      record.selected = !record.selected;
    }
    this.trackSelectRange(record, index);
    this.setSelectedInAllRecords(record);
  }

  public getIsTableRowSelected(record: EquipmentRecord) {
    if (record.selected) {
      return 'This row is selected.';
    } else {
      return 'This row is not selected.';
    }
  }

  public startSelectRange() {
    this.multiSelectFirstIndex = -1;
    this.multiSelectLastIndex = -1;
  }

  private trackSelectRange(record: EquipmentRecord, index: number) {
    if (this.multiSelectMode && record.selected) {
      if (this.multiSelectFirstIndex === -1) {
        // first selection made
        this.multiSelectFirstIndex = index;
      } else if (this.multiSelectLastIndex === -1) {
        // second selection made, select all in range
        this.multiSelectLastIndex = index;
        this.selectAllInRange();
        this.resetSelectRange();
      }
    } else if (this.multiSelectMode && !record.selected) {
      this.resetSelectRange();
    }
  }
  private selectAllInRange() {
    if (this.multiSelectFirstIndex < this.multiSelectLastIndex) {
      for (let i = this.multiSelectFirstIndex + 1; i < this.multiSelectLastIndex; i++) {
        this.records[i].selected = true;
      }
    } else if (this.multiSelectFirstIndex > this.multiSelectLastIndex) {
      for (let i = this.multiSelectLastIndex + 1; i < this.multiSelectFirstIndex; i++) {
        this.records[i].selected = true;
      }
    }
  }
  private resetSelectRange() {
    this.multiSelectMode = false;
    this.multiSelectFirstIndex = -1;
    this.multiSelectLastIndex = -1;
  }
  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}

