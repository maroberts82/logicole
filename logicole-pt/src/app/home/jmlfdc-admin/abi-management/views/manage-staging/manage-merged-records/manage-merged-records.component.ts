import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {RouteConstants} from '../../../../../../constants';
import {MessageBoxConfiguration} from '@lc-app-models';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-manage-merged-records',
  templateUrl: './manage-merged-records.component.html'
})
export class ManageMergedRecordsComponent implements OnInit {

  private SELECTED_ROW_CLASS = 'ag-row-selected';
  public searchInput: string = '';
  public selectedRows: Array<any> = null;
  public loadingData: boolean;
  @ViewChild('mergeRecordsDataWrapper', { static: true })
  public mergeRecordsDataWrapper: LcDataWrapperComponent;
  public tableSettings: LcDataWrapperSettings = {
    id: 'abiStagingMergeRecordsTable',
    filterSettings: {
      fields: ['enterpriseProductIdentifier', 'manufacturer', 'manufacturerCatalogNumber', 'ndc', 'commonModel',
        'shortItemDescription', 'longItemDescription', 'productStatus', 'unspscCode', 'siteCount', 'equipmentCount', 'catalogSource', 'recordStatus'],
      placeholder: 'Filter Records'
    },
    sortSettings: {
      sortFields: [
        {label: 'Enterprise Product Identifier', name: 'enterpriseProductIdentifier'},
        {label: 'Manufacturer', name: 'manufacturer'},
        {label: 'Manufacturer Catalog Number', name: 'manufacturerCatalogNumber'},
        {label: 'National Drug Code (NDC)', name: 'ndc'},
        {label: 'Common Model', name: 'commonModel'},
        {label: 'Short Item Description', name: 'shortItemDescription'},
        {label: 'Long Item Description', name: 'longItemDescription'},
        {label: 'Product Status', name: 'productStatus'},
        {label: 'UNSPSC Code', name: 'unspscCode'},
        {label: 'Site Count', name: 'siteCount'},
        {label: 'Equipment Count', name: 'equipmentCount'},
        {label: 'Catalog Source', name: 'catalogSource'},
        {label: 'Record Status', name: 'recordStatus'}
      ],
      defaultSortField: 'enterpriseProductIdentifier',
      sortDirection: ''
    },
    headerButtons: [
      {
        text: 'Undo Merge',
        icon: 'fa-undo',
        actionId: 'undoMerge',
        tooltipSettings: {
          ariaLabel: 'Click here to undo the merge operation for the selected records',
          text: 'Click here to undo the merge operation for the selected records',
          placement: 'top'
        }
      }
    ],
    showRefresh: true,
    paginationSettings: {itemsPerPage: 20}
  };
  @ViewChild('confirmationMessageBox', { static: true })
  public confirmationMessageBox: LcMessageBoxComponent;
  public confirmationMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showCloseButton: false,
    showOkCancelButtons: false
  };

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              private abiRecordNavigationService: AbiRecordNavigationService,
              private abiDropDownListsService: DropDownListsApiService,
              private abiStagingJoinManagementService: AbiStagingJoinManagementApiService,
              private abiSelectedRowsService: AbiSelectedRowsService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.loadingData = false;
    this.abiRecordNavigationService.clearProductsData();
    this.abiRecordNavigationService.rowsReturned = 0;
    this.abiRecordNavigationService.clearLastSearchFilter();
  }

  public executeSearch(): void {
    this.loadingData = true;
    this.selectedRows = [];
    this.abiStagingJoinManagementService.getMergedRecordList(this.searchInput).subscribe(response => {
        this.abiRecordNavigationService.setProductsData(response);
        this.mergeRecordsDataWrapper.populateDataList(this.getProductsData());
        this.abiRecordNavigationService.rowsReturned = this.abiRecordNavigationService.getProductsData().length;
        this.abiRecordNavigationService.setLastSearchFilter(this.searchInput);
        this.loadingData = false;
      },
      () => this.loadingData = false
    );
  }

  private onUndoMergeClicked(): void {
    this.confirmationMessageBox.showDialog();
  }

  private onUndoYesButtonClicked(): void {
    this.abiSelectedRowsService.selectedRowsData = [];
    let numOperations = this.selectedRows.length;
    for (let i = 0; i < this.selectedRows.length; i++) {
      const record = this.selectedRows[i];
      this.abiStagingJoinManagementService.undoMerge(record.id).subscribe(() => {
          this.notificationService.successMsg('Merge operation has been reversed for Record ID ' + record.id + '.');
          numOperations--;
          if (numOperations <= 0) {
            this.executeSearch();
          }
        },
        () => {
          numOperations--;
          if (numOperations <= 0) {
            this.executeSearch();
          }
        }
      );
    }
  }

  public editClicked(rowData): void {
    this.abiRecordNavigationService.selectedRecord = rowData;
    this.abiStagingManagementService.setInitialRecord(rowData);

    const masterRecordId = this.abiRecordNavigationService.selectedRecord.id;
    this.abiStagingJoinManagementService.getJoinStagingRecordsState(masterRecordId).subscribe(response => {
      this.abiStagingJoinManagementService.joinStagingRecordsState = response;
      for (let i = 0; i < this.abiStagingJoinManagementService.joinStagingRecordsState.joinCandidates.length; i++) {
        this.abiStagingJoinManagementService.joinStagingRecordsState.joinCandidates[i].recordIdentifier = this.abiStagingJoinManagementService.getRecordIdentifier(i);
      }
      this.abiStagingJoinManagementService.showFinalizeMergedRecordButton = false;
      this.abiStagingJoinManagementService.showSaveMergedRecordButton = true;
      this.navigationService.navigateToState(RouteConstants.ABI_STAGING_EDIT_MERGED_RECORDS);
    });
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

  public detailsClicked(rowData): void {
    this.abiRecordNavigationService.selectedRecord = rowData;
    this.abiRecordNavigationService.setInitialRecord(rowData);

    const masterRecordId = this.abiRecordNavigationService.selectedRecord.id;
    this.abiStagingJoinManagementService.getJoinStagingRecordsState(masterRecordId).subscribe(response => {
      this.abiStagingJoinManagementService.joinStagingRecordsState = response;
      for (let i = 0; i < this.abiStagingJoinManagementService.joinStagingRecordsState.joinCandidates.length; i++) {
        this.abiStagingJoinManagementService.joinStagingRecordsState.joinCandidates[i].recordIdentifier = this.abiStagingJoinManagementService.getRecordIdentifier(i);
      }
      this.navigationService.navigateToState(RouteConstants.ABI_STAGING_VIEW_MERGED_DETAILS);
    });
  }

  public getProductsData(): Array<any> {
    return this.abiRecordNavigationService.getProductsData();
  }

  public refreshTable(): void {
    this.executeSearch();
  }

  public tableDataUpdated(data: any[]): void {
    this.abiRecordNavigationService.setProductsData(data || []);
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'undoMerge') {
      if (this.selectedRows.length > 0) {
        this.onUndoMergeClicked();
      } else {
        this.notificationService.errorMsg('Select a row first');
      }
    }
  }

  public confirmationButtonClicked(value: string): void {
    if (value === 'Yes') {
      this.onUndoYesButtonClicked();
    }
  }

}
