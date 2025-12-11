import {Component, OnInit, ViewChild} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {AbiProduct} from '../../models/abi-product';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiService} from '../../services/abi.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'lc-equivalent-products',
  templateUrl: './equivalent-products.component.html'
})
export class EquivalentProductsComponent implements OnInit {

  @ViewChild('dataWrapper', {static: true})
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'equivalentProductsWrapper',
    title: 'Equivalent Products',
    filterSettings: {
      fields: ['longItemDescription', 'enterpriseProductIdentifier', 'manufacturer', 'manufacturerCatalogNumber', 'ndc', 'siteCount', 'isPreferredProduct'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'longItemDescription', label: 'Long Item Description'},
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number'},
        {name: 'ndc', label: 'National Drug Code (NDC)'},
        {name: 'siteCount', label: 'Related Site Records'},
        {name: 'isPreferredProduct', label: 'Preferred Product'}
      ],
      defaultSortField: 'enterpriseProductIdentifier',
      sortDirection: ''
    },
    exportSettings: {
      columns: [
        {fieldName: 'longItemDescription', header: 'Long Item Description'},
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'manufacturer', header: 'Manufacturer'},
        {fieldName: 'manufacturerCatalogNumber', header: 'Manufacturer Catalog Number'},
        {fieldName: 'ndc', header: 'National Drug Code (NDC)'},
        {fieldName: 'siteCount', header: 'Related Site Records'},
        {fieldName: 'isPreferredProduct', header: 'Preferred Product'}
      ],
      fileName: 'equivalentProducts',
      generateHeaders: true,
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  public selectedProduct: AbiProduct;
  public rowData: Array<AbiProduct>;
  public showBackToAbiSearchButton: boolean;

  constructor(private abiProductSelectionsService: AbiProductSelectionService, private abiService: AbiService,
              private notificationService: NotificationService, private navigationService: StateNavigationService) {
    this.selectedProduct = this.abiProductSelectionsService.products[0];
    this.rowData = [];
  }

  public ngOnInit(): void {
    this.abiService.getProductsInSubstituteProductGroup(this.selectedProduct).subscribe(abiSearchResult => {
      this.rowData = abiSearchResult.hits.fields;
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

  public viewRelatedSiteRecords(abiProduct: AbiProduct): void {
    if (abiProduct) {
      this.abiProductSelectionsService.products = [abiProduct];
      this.navigationService.navigateToState(RouteConstants.ABI_RELATED_SITE_RECORDS);
    } else {
      this.notificationService.errorMsg('You must choose a product before viewing related site records.');
    }
  }

  public viewPreferredProduct(abiProduct: AbiProduct): void {
    if (abiProduct) {
      this.abiProductSelectionsService.products = [abiProduct];
      this.navigationService.navigateToState(RouteConstants.ABI_PREFERRED_PRODUCT);
    } else {
      this.notificationService.errorMsg('You must choose a product before viewing preferred products.');
    }
  }

  public dataUpdated(data: any[]): void {
    this.rowData = data || [];
  }

}
