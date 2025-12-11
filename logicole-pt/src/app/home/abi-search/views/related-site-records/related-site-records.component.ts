import {Component, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {AbiProduct} from '../../models/abi-product';
import {SiteCatalogItem} from '../../models/site-catalog-item';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiService} from '../../services/abi.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'lc-related-site-records',
  templateUrl: './related-site-records.component.html'
})
export class RelatedSiteRecordsComponent implements OnInit {

  @ViewChild('dataWrapper', {static: true})
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'relatedSiteRecordsWrapper',
    title: 'Related Site Records',
    filterSettings: {
      fields: ['siteDodaac', 'siteName', 'itemId', 'longItemDesc', 'manufacturerNm', 'manufCatNum',
        'ndc', 'supplierNm', 'sosTypeCd', 'orderCost', 'orderCount', 'burdenedPriceAmt', 'displayedSosSerialOnePack'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'siteDodaac', label: 'Site DoDAAC'},
        {name: 'siteName', label: 'Site Name'},
        {name: 'itemId', label: 'Item Id'},
        {name: 'longItemDesc', label: 'Long Item Description'},
        {name: 'manufacturerNm', label: 'Manufacturer'},
        {name: 'manufCatNum', label: 'Manufacturer Catalog Number'},
        {name: 'ndc', label: 'National Drug Code (NDC)'},
        {name: 'supplierNm', label: 'Primary Supplier Name'},
        {name: 'sosTypeCd', label: 'SOS Type Code'},
        {name: 'orderCost', label: 'Annual Order Cost'},
        {name: 'orderCount', label: 'Annual Order Count'},
        {name: 'burdenedPriceAmt', label: 'Price'},
        {name: 'displayedSosSerialOnePack', label: 'Packaging'}
      ],
      defaultSortField: 'siteDodaac',
      sortDirection: ''
    },
    exportSettings: {
      columns: [
        {fieldName: 'siteDodaac', header: 'Site DoDAAC'},
        {fieldName: 'siteName', header: 'Site Name'},
        {fieldName: 'itemId', header: 'Item Id'},
        {fieldName: 'longItemDesc', header: 'Long Item Description'},
        {fieldName: 'manufacturerNm', header: 'Manufacturer'},
        {fieldName: 'manufCatNum', header: 'Manufacturer Catalog Number'},
        {fieldName: 'ndc', header: 'National Drug Code (NDC)'},
        {fieldName: 'supplierNm', header: 'Primary Supplier Name'},
        {fieldName: 'sosTypeCd', header: 'SOS Type Code'},
        {fieldName: 'orderCost', header: 'Annual Order Cost'},
        {fieldName: 'orderCount', header: 'Annual Order Count'},
        {fieldName: 'burdenedPriceAmt', header: 'Price'},
        {fieldName: 'displayedSosSerialOnePack', header: 'Packaging'}
      ],
      fileName: 'relatedSiteRecords',
      generateHeaders: true,
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  public selectedProduct: AbiProduct;
  public rowData: Array<Partial<SiteCatalogItem>>;
  public showBackToAbiSearchButton: boolean;

  constructor(private abiProductSelectionsService: AbiProductSelectionService, private abiService: AbiService,
              private navigationService: StateNavigationService) {
    this.selectedProduct = this.abiProductSelectionsService.products ? this.abiProductSelectionsService.products[0] : new AbiProduct();
    this.rowData = [{}];
  }

  public ngOnInit(): void {
    this.abiService.getSiteCatalogItems(this.selectedProduct)
      .subscribe(result => {
        this.rowData = result.map(item => {
          return {
            ...item
          };
        });
      this.dataWrapper.populateDataList(this.rowData);
    });
    this.showBackToAbiSearchButton = !this.navigationService.isPreviousState(RouteConstants.ABI_SEARCH.name);
  }

  public goToPreviousState(): void {
    this.navigationService.back();
  }

  public goToAbiSearch(): void {
    this.navigationService.navigateToState(RouteConstants.ABI_SEARCH);
  }

  public dataUpdated(data: any[]): void {
    this.rowData = data || [];
  }

}
