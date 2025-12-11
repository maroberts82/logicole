import {Component, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {AbiProduct} from '../../models/abi-product';
import {SiteEquipmentRecord} from '../../models/site-equipment-record';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiService} from '../../services/abi.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'lc-site-equipment',
  templateUrl: './site-equipment.component.html'
})
export class SiteEquipmentComponent implements OnInit {

  @ViewChild('dataWrapper', {static: true})
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'siteEquipmentWrapper',
    title: 'Site Equipment',
    filterSettings: {
      fields: ['siteDodaac', 'siteName', 'itemId', 'ecn', 'equipmentManufacturer', 'manufacturerCatalogNumber',
        'nameplateModel', 'commonModel', 'longItemDescription', 'enterpriseProductIdentifier', 'deviceCode', 'deviceText', 'deviceClassCode', 'deviceClassText', 'acquisitionCost', 'acquisitionDate',
        'networkConnected', 'ehrIndicator'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'siteDodaac', label: 'Site DoDAAC'},
        {name: 'siteName', label: 'Site Name'},
        {name: 'itemId', label: 'Item Id'},
        {name: 'ecn', label: 'ECN'},
        {name: 'equipmentManufacturer', label: 'Manufacturer'},
        {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number'},
        {name: 'nameplateModel', label: 'Nameplate Model'},
        {name: 'commonModel', label: 'Common Model'},
        {name: 'longItemDescription', label: 'Long Item Description'},
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier'},
        {name: 'deviceCode', label: 'Device Code'},
        {name: 'deviceText', label: 'Device Text'},
        {name: 'deviceClassCode', label: 'Device Class Code'},
        {name: 'deviceClassText', label: 'Device Class Text'},
        {name: 'acquisitionCost', label: 'Acquisition Cost'},
        {name: 'acquisitionDate', label: 'Acquisition Date'},
        {name: 'networkConnected', label: 'Network Connected'},
        {name: 'ehrIndicator', label: 'EHR Indicator'}
      ],
      defaultSortField: 'siteDodaac',
      sortDirection: ''
    },
    exportSettings: {
      columns: [
        {fieldName: 'siteDodaac', header: 'Site DoDAAC'},
        {fieldName: 'siteName', header: 'Site Name'},
        {fieldName: 'itemId', header: 'Item Id'},
        {fieldName: 'ecn', header: 'ECN'},
        {fieldName: 'equipmentManufacturer', header: 'Manufacturer'},
        {fieldName: 'manufacturerCatalogNumber', header: 'Manufacturer Catalog Number'},
        {fieldName: 'nameplateModel', header: 'Nameplate Model'},
        {fieldName: 'commonModel', header: 'Common Model'},
        {fieldName: 'longItemDescription', header: 'Long Item Description'},
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'deviceCode', header: 'Device Code'},
        {fieldName: 'deviceText', header: 'Device Text'},
        {fieldName: 'deviceClassCode', header: 'Device Class Code'},
        {fieldName: 'deviceClassText', header: 'Device Class Text'},
        {fieldName: 'acquisitionCost', header: 'Acquisition Cost'},
        {fieldName: 'acquisitionDate', header: 'Acquisition Date'},
        {fieldName: 'networkConnected', header: 'Network Connected'},
        {fieldName: 'ehrIndicator', header: 'EHR Indicator'}
      ],
      fileName: 'siteEquipment',
      generateHeaders: true,
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 20
    }
  };

  public selectedProduct: AbiProduct;
  public rowData: Array<SiteEquipmentRecord>;
  public showBackToAbiSearchButton: boolean;

  constructor(private abiProductSelectionsService: AbiProductSelectionService, private abiService: AbiService,
              private navigationService: StateNavigationService) {
    this.selectedProduct = this.abiProductSelectionsService.products[0];
    this.rowData = [];
  }

  public ngOnInit(): void {
    this.abiService.retrieveSiteEquipmentRecords(this.selectedProduct.enterpriseProductIdentifier).subscribe(result => {
      this.rowData = result;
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
