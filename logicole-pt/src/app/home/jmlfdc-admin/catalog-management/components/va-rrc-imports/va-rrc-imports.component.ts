import {AfterContentChecked, Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ItemCatalogImportDataApiService} from '../../services/item-catalog-import-data-api.service';
import {CatalogImportData} from '../../models/catalog-import-data.model';
import {UtilService} from '../../../../../services/util.service';


@Component({
  selector: 'lc-va-rrc-imports',
  templateUrl: './va-rrc-imports.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class VaRrcImportsComponent implements OnInit, OnDestroy, OnChanges {
  @Input() catalogImportData: Array<CatalogImportData> = [];
  @Input() selectedTaskRequestId: string;

  // public searchResults: Array<CatalogImportData> = [];
  public selectedRows: Array<CatalogImportData> = [];
  public selectedRowIds: Array<string> = [];

  @ViewChild('catalogImportDataWrapper', {static: true})
  public taskRequestWrapperComponent: LcDataWrapperComponent;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  // @ViewChild('itemInfoForm') public importsForm: NgForm;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'importDataWrapper',
    title: 'Catalog Import Data',
    headerButtons: [
      {
        text: 'Process',
        actionId: 'process',
        icon: 'fa-compress-arrows-alt',
        tooltipSettings: {
          text: 'Process selected records',
          placement: 'top',
          ariaLabel: 'process selected records'
        }
      },
      {
        text: 'Delete',
        actionId: 'delete',
        icon: 'fa-trash',
        tooltipSettings: {
          text: 'Delete selected records',
          placement: 'top',
          ariaLabel: 'delete selected records'
        }
      }
    ],
    dataFields: [
      {name: 'abiManufacturerCatalogNumber', label: 'ABI Manufacturer Catalog Number', filterable: true, sortable: true, exportable: true},
      {name: 'abiManufacturerName', label: 'ABI Manufacturer Name', filterable: true, sortable: true, exportable: true},
      {name: 'burdenedPriceAmount', label: 'Burdened Priice Amount', filterable: true, sortable: true, exportable: true},
      {name: 'commodityClassName', label: 'Commodity Class Name', filterable: true, sortable: true, exportable: true},
      {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'ipPackCode', label: 'Pack Code', filterable: true, sortable: true, exportable: true},
      {name: 'ipPackQuantity', label: 'Pack Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'itemId', label: 'Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'itemSerial', label: 'Item Serial', filterable: true, sortable: true, exportable: true},
      {name: 'longItemDescription', label: 'Long Item Description', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturerName', label: 'Manufacturer Name', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'National Drug Code', filterable: true, sortable: true, exportable: true},
      {name: 'processedDate', label: 'Processed Date', filterable: true, sortable: true, exportable: true},
      {name: 'processingStatus', label: 'Processing Status', filterable: true, sortable: true, exportable: true},
      {name: 'requestDate', label: 'Request Date', filterable: true, sortable: true, exportable: true},
      {name: 'shortItemDescription', label: 'Short Item Description', filterable: true, sortable: true, exportable: true},
      {name: 'supplierName', label: 'Supplier Name', filterable: true, sortable: true, exportable: true},
    ],
    sortSettings: {
      sortFields: [
        {label: 'ABI Manufacturer Catalog Number', name: 'abiManufacturerCatalogNumber'},
        {label: 'ABI Manufacturer Name', name: 'abiManufacturerName'},
        {label: 'Burdened Priice Amount', name: 'burdenedPriceAmount'},
        {label: 'Commodity Class Name', name: 'commodityClassName'},
        {label: 'Enterprise Product Identifier', name: 'enterpriseProductIdentifier'},
        {label: 'Item Identifier', name: 'itemId'},
        {label: 'Item Serial', name: 'itemSerial'},
        {label: 'Long Item Description', name: 'longItemDescription'},
        {label: 'Manufacturer Catalog Number', name: 'manufacturerCatalogNumber'},
        {label: 'Manufacturer Name', name: 'manufacturerName'},
        {label: 'National Drug Code (NDC)', name: 'ndc'},
        {label: 'Pack Code', name: 'ipPackCode'},
        {label: 'Pack Quantity', name: 'ipPackQuantity'},
        {label: 'Processed Date', name: 'processedDate'},
        {label: 'Processing Status', name: 'processingStatus'},
        {label: 'Request Date', name: 'requestDate'},
        {label: 'Short Item Description', name: 'shortItemDescription'},
        {label: 'Supplier Name', name: 'supplierName'},
      ],
      defaultSortField: 'itemId',
      sortDirection: '-'
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      columns: [
        {
          header: 'Item Identifier',
          fieldName: 'itemId'
        },
        {
          header: 'Manufacturer Name',
          fieldName: 'manufacturerName'
        },
        {
          header: 'Manufacturer Catalog Number',
          fieldName: 'manufacturerCatalogNumber'
        },
        {
          header: 'National Drug Code (NDC)',
          fieldName: 'ndc'
        },
        {
          header: 'Short Item Description',
          fieldName: 'shortItemDescription'
        },
        {
          header: 'Pack Code',
          fieldName: 'ipPackCode'
        },
        {
          header: 'Pack Quantity',
          fieldName: 'ipPackQuantity'
        },
        {
          header: 'Supplier Name',
          fieldName: 'supplierName'
        },
      ],
      fileName: 'catalogDataImport',
      generateHeaders: true,
      exportAsExcelCsv: true,
    },
    showRefresh: true
  };

  constructor(
    private logger: LoggerService,
    private itemCatalogImportDataApiService: ItemCatalogImportDataApiService,
    private notificationService: NotificationService,
    private utilService: UtilService,
  ) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['selectedTaskRequestId']) {
      this.selectedTaskRequestId = changes.selectedTaskRequestId.currentValue;
      this.getCatalogImportData();
    }
  }

  public getCatalogImportData(): void {
    this.catalogImportData = [];
    if (!this.utilService.isNullOrEmpty(this.selectedTaskRequestId)) {
      this.itemCatalogImportDataApiService.getCatalogImportDataByRequestId(this.selectedTaskRequestId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(results => {
          if (results) {
            this.catalogImportData = results;
            this.resetSelected();
          }
          this.populateDataWrapper();
        }, error => {
          this.logger.error(JSON.stringify(error));
          this.notificationService.errorMsg('An error occurred while processing selected records.');
        });
    }
    this.populateDataWrapper();
  }

  selectRecord(record: CatalogImportData) {
    record.selected = !record.selected;
    this.onCheckboxClicked(record);
  }

  public onCheckboxClicked(record: CatalogImportData): void {
    if (record.selected === false) {
      const index = this.selectedRows.indexOf(record);
      this.selectedRows.splice(index, 1);
      this.selectedRowIds.splice(index, 1);
    } else {
      this.selectedRows.push(record);
      this.selectedRowIds.push(record.id)
    }
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'process':
        this.processSelectedRecords();
        break;
      case 'delete':
        this.deleteSelectedRecords();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public processSelectedRecords(): void {
    const selectedIds: Array<string> = [];
    this.selectedRows.forEach((row) => {
      selectedIds.push(row.id);
    });
    this.itemCatalogImportDataApiService.processCatalogImportDataIdList(selectedIds)
      .pipe(takeUntil(this.destroy$))
      .subscribe(results => {
          if (results) {
            this.notificationService.infoMsg(results.length + ' records were queued for processing.');
            this.getCatalogImportData();
          }
        },
        error => {
          this.logger.error(JSON.stringify(error));
          this.notificationService.errorMsg('An error occurred while processing selected records.');
        }
      );
  }

  public deleteSelectedRecords():void {
    this.itemCatalogImportDataApiService.deleteSelectedCatalogImportData(this.selectedRowIds).subscribe(() => {
      this.getCatalogImportData();
    });
  }

  public dataDisplayUpdated(data: CatalogImportData[], tbody): void {
    this.catalogImportData = data.length ? data : [];
  }

  private populateDataWrapper() {
    this.taskRequestWrapperComponent.populateDataList(this.catalogImportData);
  }

  public trackByRecordId(index: number, record: CatalogImportData) {
    return record.id;
  }

  public resetSelected() {
    this.selectedRows = [];
    this.selectedRowIds = [];
  }

  public onRefreshClick() {
    this.getCatalogImportData();
  }

}
