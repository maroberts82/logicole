import {AfterContentChecked, Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {BulkAction} from '../../../models/bulk-action.model';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RouteConstants} from '@lc-constants/*';
import {AbiCatalogStagingRecord} from '../../../models/abi-catalog-staging-record.model';
import {AbiCatalogStatistics} from '../../../models/abi-catalog-statistics.model';
import {Subject, Subscription} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-view-staging-records',
  templateUrl: './view-staging-records.component.html'
})
export class ViewStagingRecordsComponent implements OnInit, AfterContentChecked, OnDestroy {

  private SELECTED_ROW_CLASS = 'ag-row-selected';
  public loadingData: boolean = false;
  public selectedRows: any[] = [];
  public selectedRowActionList: BulkAction[];
  public selectedRowAction: string = null;
  private completeProductsList: any[];
  private joinStagingRecordsState: any = null;
  public catalogStatistics: AbiCatalogStatistics;
  private searchCriteriaObject: any = {};
  public displayProducts: any[] = [];
  @ViewChild('productsDataWrapper', { static: true })
  public productsDataWrapper: LcDataWrapperComponent;
  public productDataWrapperSettings: LcDataWrapperSettings = {
    id: 'productDataWrapper',
    headerButtons: [
      {
        actionId: 'newStagingRecord',
        text: 'New Staging Record',
        icon: 'fa-plus',
        tooltipSettings: {
          text: 'Click here to create a new ABi Staging Record',
          ariaLabel: 'Click here to create a new ABi Staging Record',
          placement: 'top'
        }
      },
      {
        actionId: 'editStagingRecord',
        text: 'Edit',
        icon: 'fa-pencil-alt',
        tooltipSettings: {
          text: 'Click to edit selected ABi Staging Records',
          ariaLabel: 'Click to edit selected ABi Staging Records',
          placement: 'top'
        }
      },
      {
        actionId: 'selectAll',
        text: 'Select All',
        icon: 'fa-mouse-pointer',
        tooltipSettings: {
          text: 'Click to select all ABi Staging Records',
          ariaLabel: 'Click to select all ABi Staging Records',
          placement: 'top'
        }
      },
      {
        actionId: 'clearAll',
        text: 'Clear All',
        icon: 'fa-minus-circle',
        tooltipSettings: {
          text: 'Click to clear selections',
          ariaLabel: 'Click to clear selections',
          placement: 'top'
        }
      },
    ],
    dataFields: [
      {label: 'Enterprise Product Identifier', name: 'enterpriseProductIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Manufacturer', name: 'manufacturer', sortable: true, filterable: true, exportable: true},
      {label: 'Manufacturer Catalog Number', name: 'manufacturerCatalogNumber', sortable: true, filterable: true, exportable: true},
      {label: 'NDC', name: 'ndc', sortable: true, filterable: true, exportable: true},
      {label: 'Common Model', name: 'commonModel', sortable: true, filterable: true, exportable: true},
      {label: 'Short Item Description', name: 'shortItemDescription', sortable: true, filterable: true, exportable: true},
      {label: 'Long Item Description', name: 'longItemDescription', sortable: true, filterable: true, exportable: true},
      {label: 'Product Status', name: 'productStatus', sortable: true, filterable: true, exportable: true},
      {label: 'UNSPSC Code', name: 'unspscCode', sortable: true, filterable: true, exportable: true},
      {label: 'Site Count', name: 'siteCount', sortable: true, filterable: true, exportable: true},
      {label: 'Equipment Count', name: 'equipmentCount', sortable: true, filterable: true, exportable: true},
      {label: 'Catalog Source', name: 'catalogSource', sortable: true, filterable: true, exportable: true},
      {label: 'Record Status', name: 'recordStatus', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    exportSettings: {
      fileName: 'products',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  @ViewChild('stagingTable', { static: true })
  public stagingTable: ElementRef<HTMLTableElement>;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  constructor(private logger: LoggerService,
              public abiStagingManagementService: AbiStagingManagementApiService,
              private abiRecordNavigationService: AbiRecordNavigationService,
              private abiSelectedRowsService: AbiSelectedRowsService,
              private abiStagingJoinManagementService: AbiStagingJoinManagementApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private abiUtilityService: AbiUtilityApiService) {
  }

  public ngOnInit(): void {
    this.abiRecordNavigationService.clearProductsData();
    this.abiRecordNavigationService.rowsReturned = 0;
    this.abiRecordNavigationService.clearLastSearchFilter();
    this.initializeActionList();
    this.getCatalogStatistics();
  }

  public ngAfterContentChecked(): void {
    // Have to check current state as ngAfterContentChecked gets triggered on edit page after save
    if (this.abiRecordNavigationService.dataNeedsRefresh && this.navigationService.isCurrentState(RouteConstants.ABI_VIEW_STAGING_RECORDS.name)) {
      this.executeSearch(false);
      this.abiRecordNavigationService.dataNeedsRefresh = false;
    }
    // if (this.sub) {
    //   console.log(`${this.sub.closed}`);
    // }
  }

  private initializeActionList(): void {
    this.selectedRowActionList = [];
    this.selectedRowActionList.push({
      actionType: 'SET_UNSPSC',
      menuText: 'Set UNSPSC Code',
      description: 'need to fill this in...'
    });
    this.selectedRowActionList.push({
      actionType: 'SET_ATTRS',
      menuText: 'Set Attributes',
      description: 'need to fill this in...'
    });
    this.selectedRowActionList.push({
      actionType: 'JOIN_RECORDS',
      menuText: 'Merge Records',
      description: 'need to fill this in...'
    });
  }

  private getCatalogStatistics(): void {
    this.abiStagingManagementService.getStatistics()
      .pipe(takeUntil(this.destroy$))
      .subscribe(statistics => this.catalogStatistics = statistics);
  }

  public runAction(): void {
    this.abiSelectedRowsService.selectedRowsData = this.selectedRows;

    switch (this.selectedRowAction) {
      case 'SET_UNSPSC':
        this.navigationService.navigateTo(RouteConstants.ABI_STAGING_SET_UNSPSC);
        break;
      case 'SET_ATTRS':
        this.navigationService.navigateTo(RouteConstants.ABI_STAGING_SET_ATTRS);
        break;
      case 'JOIN_RECORDS':
        const recordIdList = [];
        for (let i = 0; i < this.abiSelectedRowsService.selectedRowsData.length; i++) {
          recordIdList.push(this.abiSelectedRowsService.selectedRowsData[i].id);
        }
        const initiateJsonSettings = {
          recordIdsToJoin: recordIdList,
          preferredRecordId: ''
        };

        initiateJsonSettings['preferredRecordId'] = this.abiSelectedRowsService.selectedRowsData[0].id;

        this.abiStagingJoinManagementService.initiateJoinRecordProcess(initiateJsonSettings).subscribe(response => {
          this.joinStagingRecordsState = response;
          for (let i = 0; i < this.joinStagingRecordsState.joinCandidates.length; i++) {
            this.joinStagingRecordsState.joinCandidates[i].recordIdentifier = this.abiStagingJoinManagementService.getRecordIdentifier(i);
          }
          this.abiStagingJoinManagementService.joinStagingRecordsState = this.joinStagingRecordsState;
          this.abiStagingJoinManagementService.showFinalizeMergedRecordButton = true;
          this.abiStagingJoinManagementService.showSaveMergedRecordButton = false;
          this.navigationService.navigateTo(RouteConstants.ABI_STAGING_MERGE_RECORDS);
        });
        break;
    }
  }

  public isResultSetTooLarge(): boolean {
    return Number(this.abiRecordNavigationService.rowsReturned) >= 1000;
  }

  private executeSearch(clearFilters: boolean): void {
    this.loadingData = true;
    const mode: string = this.getSearchMode();
    const matchOption: string = this.getMatchOption();
    this.selectedRows = [];
    this.clearSelections();
    this.getCatalogStatistics();
    if (this.abiUtilityService.isNullOrUndefined(clearFilters)) {
      clearFilters = true;
    }
    this.abiRecordNavigationService.clearProductsData();
    if (clearFilters) {
      this.abiRecordNavigationService.clearLastSearchFilter();
    }
    this.abiStagingManagementService.lastPageNumber = 1;
    this.productsDataWrapper.filterText= null;

    this.abiStagingManagementService.searchRecords(mode, matchOption, this.searchCriteriaObject.searchCriteria)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.abiRecordNavigationService.setProductsData(response);
          this.productsDataWrapper.populateDataList(response);
          this.abiRecordNavigationService.rowsReturned = this.abiRecordNavigationService.getProductsData().length;
          this.abiRecordNavigationService.setLastSearchFilter(this.searchCriteriaObject.searchCriteria);
          this.abiStagingManagementService.lastViewMode = this.searchCriteriaObject.viewMode;
          this.abiStagingManagementService.lastMatchOption = this.searchCriteriaObject.matchOption;
          this.loadingData = false;
        },
        () => this.loadingData = false
      );
  }

  private createRecord(): void {
    this.abiRecordNavigationService.selectedRecord = new AbiCatalogStagingRecord();
    this.abiRecordNavigationService.selectedRecord.recordStatus = 'Incomplete';
    this.abiRecordNavigationService.selectedRecord.catalogSource = 'Research';
    this.abiRecordNavigationService.clearProductsData();
    const productsData: Array<any> = [];
    productsData.push(this.abiRecordNavigationService.selectedRecord);
    this.abiRecordNavigationService.setProductsData(productsData);
    this.abiRecordNavigationService.selectedRecordIndex = 0;
    this.abiStagingManagementService.setInitialRecord(this.abiRecordNavigationService.getProductsData()[0]);
    this.abiStagingManagementService.resetSelectedRecord();
    this.navigationService.navigateToState(RouteConstants.ABI_EDIT_STAGING_RECORD);
  }

  private goToEditStagingRecords(): void {
    this.navigationService.navigateToState(RouteConstants.ABI_EDIT_STAGING_RECORD);
  }

  public onSearchCriteriaChanged(criteria: any): void {
    this.searchCriteriaObject = criteria;
  }

  public onSearchButtonClicked(criteria: any): void {
    this.searchCriteriaObject = criteria;
    this.executeSearch(true);
  }

  private getSearchMode(): string {
    return this.abiStagingManagementService.getBusinessTierSearchMode(this.searchCriteriaObject.viewMode);
  }

  private getMatchOption(): string {
    return this.abiStagingManagementService.getBusinessTierMatchOption(this.searchCriteriaObject.matchOption);
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'newStagingRecord') {
      this.createRecord();
    } else if (actionId === 'editStagingRecord') {
      if (this.selectedRows.length) {
        this.abiRecordNavigationService.setProductsData(this.selectedRows);
        this.abiStagingManagementService.setInitialRecord(this.selectedRows[0]);
      } else {
        this.abiRecordNavigationService.setProductsData(this.completeProductsList);
        this.abiStagingManagementService.setInitialRecord(this.abiRecordNavigationService.getProductsData()[0]);
      }
      this.goToEditStagingRecords();
    } else if (actionId === 'selectAll') {
      this.selectAllRecords();
    } else if (actionId === 'clearAll') {
      this.clearSelections();
    }
  }

  public productListUpdated(data: any[]): void {
    this.displayProducts = data || [];
  }

  public trackByRecordId(index: number, record: any): string {
    return record.id;
  }

  public clickRow(row: HTMLTableRowElement, record: any): void {
    const classList = row.classList;
    if (classList.contains(this.SELECTED_ROW_CLASS)) {
      classList.remove(this.SELECTED_ROW_CLASS);
      const index = this.selectedRows.indexOf(record);
      this.selectedRows.splice(index, 1);
    } else {
      classList.add(this.SELECTED_ROW_CLASS);
      this.selectedRows.push(record);
    }
  }

  public refreshTable(): void {
    this.executeSearch(false);
  }

  private selectAllRecords(): void {
    this.selectedRows = [];
    this.abiRecordNavigationService.getProductsData().forEach(stagingRecord => {
      this.selectedRows.push(stagingRecord);
    });
    const rowCollection = this.stagingTable.nativeElement.rows;
    for (let i = 1, collectionLength = rowCollection.length; i < collectionLength; i++) {
      const row = rowCollection.item(i);
      const classList = row.classList;
      if (!classList.contains(this.SELECTED_ROW_CLASS)) {
        classList.add(this.SELECTED_ROW_CLASS);
      }
    }
  }

  private clearSelections(): void {
    this.selectedRows = [];
    const rowCollection = this.stagingTable.nativeElement.rows;
    for (let i = 1, collectionLength = rowCollection.length; i < collectionLength; i++) {
      const row = rowCollection.item(i);
      const classList = row.classList;
      if (classList.contains(this.SELECTED_ROW_CLASS)) {
        classList.remove(this.SELECTED_ROW_CLASS);
      }
    }
  }

  public allDataUpdated(data: any[]): void {
    this.completeProductsList = data || [];
    this.clearSelections();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
