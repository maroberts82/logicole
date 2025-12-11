import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepApiService} from '../../../services/slep-api.service';
import {EditInventoryStateService} from '../../services/edit-inventory-state.service';
import {InventoryManagementApiService} from '../../services/inventory-management-api.service';
import {SlepNsnStatusService} from '../../../services/slep-nsn-status.service';
import {NsnManagementApiService} from '../../../nsn-management/services/nsn-management-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'app-add-lots-to-inventory',
  templateUrl: './add-lots-to-inventory.component.html'
})
export class AddLotsToInventoryComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public SELECTED_ROW_CLASS = 'ag-row-selected';
  public RESULT_TOO_BIG = 'The result set is too large. Please enter the NSN and/or Lot Number to refine your search parameters.';
  public NO_RESULT_FOUND = 'No results found, please verify your NSN and Lot Number are correct.';

  public nsnStatusMap: Map<string, string> = new Map();
  public nsnList: Array<any> = [];

  public gridLoading: boolean = false;
  public searchNSNValue: string;
  public searchLotNumberValue: string = '';
  public addableLotNumberCount: number;
  public dataResultsMessage: string = 'No site selected. Please go back to the Edit Inventory page and select an inventory to edit.';
  public maxTableSize: number = 250;

  @ViewChild('lotsDataWrapper', {static: true})
  public lotsDataWrapper: LcDataWrapperComponent;
  public lotsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'addLotsToInventoryDataWrapper',
    title: 'Inventory Management - Add Lots to Inventory',
    titleIcon: 'fas fa-grip-horizontal',
    dataFields: [
      {name: 'status', label: 'Lot Status', filterable: true, sortable: true, exportable: false},
      {name: 'nsn', label: 'NSN', filterable: true, sortable: true, exportable: false},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, exportable: false},
      {name: 'lotNum', label: 'Lot Number', filterable: true, sortable: true, exportable: false},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: false},
      {name: 'unitOfIssueCode', label: 'Unit of Issue Code', filterable: true, sortable: true, exportable: false},
      {name: 'unitOfIssueQty', label: 'Unit of Issue Quantity', filterable: true, sortable: true, exportable: false},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: false},
      {name: 'origExpDate', label: 'Original Expiration Date', filterable: true, sortable: true, exportable: false},
      {name: 'expDate', label: 'Current Expiration Date', filterable: true, sortable: true, exportable: false},
      {name: 'recentProjectId', label: 'Most Recent Project ID', filterable: true, sortable: true, exportable: false}
    ],
    paginationSettings: {
      itemsPerPage: 20
    },
    sortSettings: {
      sortFields: [
        {name: 'status', label: 'Lot Status'},
        {name: 'nsn', label: 'NSN'},
        {name: 'nomenclature', label: 'Nomenclature'},
        {name: 'lotNum', label: 'Lot Number'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'unitOfIssueCode', label: 'Unit of Issue Code'},
        {name: 'unitOfIssueQty', label: 'Unit of Issue Quantity'},
        {name: 'ndc', label: 'NDC'},
        {name: 'origExpDate', label: 'Original Expiration Date'},
        {name: 'expDate', label: 'Current Expiration Date'},
        {name: 'recentProjectId', label: 'Most Recent Project ID'}
      ]
    },
    headerButtons: [],
    showRefresh: true
  };
  private addLotsToInventoryHeaderButton: LcHeaderButton = {
    actionId: 'addLotsToInventoryButton',
    text: 'Add',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add selected lots to inventory.',
      placement: 'right',
      ariaLabel: 'Add selected lots to inventory.'
    }
  };
  public gridData: any[] = [];
  public selectedRows: any[] = [];

  constructor(public editInventoryStateService: EditInventoryStateService,
              private loggerService: LoggerService,
              private inventoryManagementApiService: InventoryManagementApiService,
              private notificationService: NotificationService,
              private nsnManagementApiService: NsnManagementApiService,
              private slepService: SlepNsnStatusService,
              private slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.lotsDataWrapperSettings.headerButtons.push(this.addLotsToInventoryHeaderButton);
    this.getNsnStatusMap();
    this.checkQueryDataSize();
  }

  public goToEditInventory(): void {
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_EDIT_INVENTORY);
  }

  public addLotsToInventory(): void {
    if (this.selectedRows.length > 0) {
      for (let i = 0; i < this.selectedRows.length; i++) {
        // Quantity starts out as zero
        this.selectedRows[i].ohQuantity = 0;

        // Comment starts out as blank
        this.selectedRows[i].comment = '';

        // Updated date is today
        this.selectedRows[i].updatedDate = new Date().toLocaleDateString();
        this.editInventoryStateService.gridData.unshift(this.selectedRows[i]);
      }

      // The rows were added at the beginning of the table, and a re-populate is needed
      this.editInventoryStateService.repopulateNeeded = true;
      this.editInventoryStateService.skipDataSort = true;
      this.editInventoryStateService.setGridDirtyValue();

      this.notificationService.successMsg('The selected lots have been added to your inventory. Be sure to update the quantities.');
      this.goToEditInventory();
    } else {
      this.notificationService.warningMsg('Please select at least one lot.');
    }
  }

  public retrieveGridData(): void {
    this.inventoryManagementApiService.getAddableLotNumbers(this.editInventoryStateService.currentDodaac.dodaacId, this.searchNSNValue, this.searchLotNumberValue)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.gridData = this.inventoryManagementApiService.flattenAddableLotNumbersData(result);

        // Remove data that has been added to the site's inventory, but not saved yet
        const inventoryData = this.editInventoryStateService.gridData;
        this.gridData = this.gridData.filter(function (element) {
          for (let i = 0; i < inventoryData.length; i++) {
            if (inventoryData[i].nsn === element.nsn &&
              inventoryData[i].lotNum === element.lotNum) {

              return false;
            }
          }
          return true;
        });
        this.lotsDataWrapper.populateDataList(this.gridData);

        this.gridLoading = false;
      });
  }

  public checkQueryDataSize(): void {
    this.gridLoading = true;

    if (this.editInventoryStateService.currentDodaac &&
      !this.utilService.isNullOrEmpty(this.editInventoryStateService.currentDodaac.dodaacId)) {
      this.inventoryManagementApiService.getAddableLotNumbersCount(this.editInventoryStateService.currentDodaac.dodaacId, this.searchNSNValue, this.searchLotNumberValue)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          if ((this.addableLotNumberCount = result) != null && this.addableLotNumberCount > this.maxTableSize) {
            this.dataResultsMessage = this.RESULT_TOO_BIG + ' Max:' + this.maxTableSize + ' Current:' + this.addableLotNumberCount;
            this.lotsDataWrapper.populateDataList(null);
            this.gridLoading = false;
          } else if (this.addableLotNumberCount > 0) {
            this.dataResultsMessage = '';
            this.retrieveGridData();
          } else {
            this.dataResultsMessage = this.NO_RESULT_FOUND;
            this.lotsDataWrapper.populateDataList(null);
            this.gridLoading = false;
          }
        });
    } else {
      this.notificationService.warningMsg('You have not selected a site\'s inventory to add lots to. ' +
        'Please go back to the Edit Inventory page and select an inventory to edit.', 'Missing required search fields');
    }
  }

  public getNsnStatusMap(): void {
    this.nsnManagementApiService.getNsnList([], [this.slepService.ACTIVE]).pipe(takeUntil(this.destroy$)).subscribe(result => {
      for (let i: number = 0; i < result.length; i++) {
        const record: any = result[i];
        this.nsnStatusMap.set(
          record.nsn,
          record.nsnStatus
        );
        this.nsnList[i] = record.nsn;
      }
    });
  }

  private isRowSelectable(record: any): boolean {
    let rowSelectable: boolean = false;
    if (record != null) {
      rowSelectable = this.nsnStatusMap.get(record['nsn']) === this.slepService.ACTIVE;
    }
    return rowSelectable;
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public clickRow(row: HTMLTableRowElement, record) {
    if (this.isRowSelectable(record)) {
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
  }

  public isSelectedRow(record): boolean {
    if ( !this.isRowSelectable(record)) {
      return false;
    }

    const index = this.selectedRows.indexOf(record);
    if ( index >= 0 ) {
      return true;
    } else {
      return false;
    }
  }

  public dataUpdated(data) {
    this.gridData = data || [];
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
