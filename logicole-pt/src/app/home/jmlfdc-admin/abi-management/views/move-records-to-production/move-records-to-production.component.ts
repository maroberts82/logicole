import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '../../../../../services/core';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {AbiStagingMoveRecordsApiService} from '../../services/abi-staging-move-records-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-move-records-to-production',
  templateUrl: './move-records-to-production.component.html'
})
export class MoveRecordsToProductionComponent implements OnInit {

  private SELECTED_ROW_CLASS = 'ag-row-selected';
  public loadingData: boolean = false;
  public confirmMessage: string;
  private confirmMode: string;
  public selectedRowIds: Array<any> = null;
  @ViewChild('approvedRecordsDataWrapper', { static: true })
  public approvedRecordsDataWrapper: LcDataWrapperComponent;
  public approvedRecordsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'approvedRecordsDataWrapper',
    title: 'ABi Staging: Approved Records',
    filterSettings: {
      fields: ['enterpriseProductIdentifier', 'manufacturer', 'manufacturerCatalogNumber', 'ndc', 'commonModel',
        'shortItemDescription', 'longItemDescription', 'productStatus', 'unspscCode', 'siteCount', 'equipmentCount', 'catalogSource', 'recordStatus'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number'},
        {name: 'ndc', label: 'NDC'},
        {name: 'commonModel', label: 'Common Model'},
        {name: 'shortItemDescription', label: 'Short Item Description'},
        {name: 'longItemDescription', label: 'Long Item Description'},
        {name: 'productStatus', label: 'Product Status'},
        {name: 'unspscCode', label: 'UNSPSC Code'},
        {name: 'siteCount', label: 'Site Count'},
        {name: 'equipmentCount', label: 'Equipment Count'},
        {name: 'catalogSource', label: 'Catalog Source'},
        {name: 'recordStatus', label: 'Record Status'}
      ],
      sortDirection: '',
      defaultSortField: 'enterpriseProductIdentifier'
    },
    exportSettings: {
      columns: [
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'manufacturer', header: 'Manufacturer'},
        {fieldName: 'manufacturerCatalogNumber', header: 'Manufacturer Catalog Number'},
        {fieldName: 'ndc', header: 'NDC'},
        {fieldName: 'commonModel', header: 'Common Model'},
        {fieldName: 'shortItemDescription', header: 'Short Item Description'},
        {fieldName: 'longItemDescription', header: 'Long Item Description'},
        {fieldName: 'productStatus', header: 'Product Status'},
        {fieldName: 'unspscCode', header: 'UNSPSC Code'},
        {fieldName: 'siteCount', header: 'Site Count'},
        {fieldName: 'equipmentCount', header: 'Equipment Count'},
        {fieldName: 'catalogSource', header: 'Catalog Source'},
        {fieldName: 'recordStatus', header: 'Record Status'}
      ],
      fileName: 'abiStagingApprovedRecords',
      generateHeaders: true,
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  public yesNoMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };
  @ViewChild('yesNoMessageBox', { static: true })
  public yesNoMessageBox: LcMessageBoxComponent;

  constructor(private logger: LoggerService,
              private abiStagingMoveRecordsService: AbiStagingMoveRecordsApiService,
              private notificationService: NotificationService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              public abiRecordNavigationService: AbiRecordNavigationService) {
  }

  public ngOnInit(): void {
    this.executeSearch();
  }

  private executeSearch(): void {
    this.loadingData = true;
    this.selectedRowIds = [];
    const mode: string = 'APPROVED';
    const matchOption: string = 'CONTAINS';

    this.abiRecordNavigationService.clearProductsData();
    this.abiRecordNavigationService.clearLastSearchFilter();
    this.abiStagingManagementService.searchRecords(mode, matchOption, '').subscribe(response => {
        this.abiRecordNavigationService.setProductsData(response);
        this.abiRecordNavigationService.rowsReturned = this.abiRecordNavigationService.getProductsData().length;
        this.abiRecordNavigationService.clearLastSearchFilter();
        this.abiStagingManagementService.lastViewMode = 'Show Approved Records';
        this.approvedRecordsDataWrapper.populateDataList(response);
        this.loadingData = false;
      },
      () => this.loadingData = false
    );
  }

  public onMoveSelectedRecordsToProductionClicked(): void {
    this.confirmMessage = 'Are you sure you wish to publish the selected records?';
    this.confirmMode = 'PublishSelected';
    this.yesNoMessageBox.showDialog();
  }

  public onMoveAllRecordsToProductionClicked(): void {
    this.confirmMessage = 'Are you sure you wish to publish all of the approved records?';
    this.confirmMode = 'PublishAll';
    this.yesNoMessageBox.showDialog();
  }

  public yesNoMessageBoxButtonClicked(action: string): void {
    if (action === 'Yes') {
      switch (this.confirmMode) {
        case 'PublishSelected':
          this.onMoveSelectedRecordsToProduction();
          break;
        case 'PublishAll':
          this.onMoveAllRecordsToProduction();
          break;
        default:
          break;
      }
    }
  }

  public onMoveSelectedRecordsToProduction(): void {
    this.abiStagingMoveRecordsService.moveStagingRecordsToProduction(this.selectedRowIds).subscribe(response => {
      this.showResponseMessages(response);
      this.executeSearch();
    });
  }

  public onMoveAllRecordsToProduction(): void {
    this.abiStagingMoveRecordsService.moveApprovedStagingRecordsToProduction().subscribe(response => {
      this.showResponseMessages(response);
      this.executeSearch();
    });
  }

  private showResponseMessages(response): void {
    if (response.idsThatWereMoved && response.idsThatWereMoved.length) {
      this.notificationService.successMsg(`${response.idsThatWereMoved.length} records were published to the production catalog.`);
    }
    if (response.idsThatWereNotMoved && response.idsThatWereNotMoved.length) {
      this.notificationService.warningMsg(`${response.idsThatWereNotMoved.length} records could not be published to the production catalog.`);
    }
  }

  public clickRow(row: HTMLTableRowElement, record: any): void {
    const classList = row.classList;
    if (classList.contains(this.SELECTED_ROW_CLASS)) {
      classList.remove(this.SELECTED_ROW_CLASS);
      const index = this.selectedRowIds.indexOf(record.id);
      this.selectedRowIds.splice(index, 1);
    } else {
      classList.add(this.SELECTED_ROW_CLASS);
      this.selectedRowIds.push(record.id);
    }
  }

  public dataUpdated(data: any[]): void {
    this.abiRecordNavigationService.setProductsData(data || []);
  }

}
