import {Component, Injectable, Input, OnInit, ViewChild} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {Item} from 'app/home/catalog/models/item.model';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ItemSummary} from '../../../../item-management/models/item-summary.model';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {SuggestedItem} from 'app/home/catalog/models/suggested-item.model';
import {BehaviorSubject} from 'rxjs';
import {isNullOrUndefined} from '@uirouter/core';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';
import {CatalogItem} from '../../../../models/catalog-item.model';

@Component({
  selector: 'lc-suggested-items',
  templateUrl: './suggested-items.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})

export class SuggestedItemsComponent implements OnInit {
  @Input() public searchMode: string = 'item'; // 'item' or 'catalog'

  public newItem: SuggestedItem = new SuggestedItem();
  public suggestedItems: Array<SuggestedItem> = this.itemService.suggestedItems;
  @ViewChild('catalogSearchWrapper')
  public catalogSearchWrapper: LcDataWrapperComponent;
  public catalogSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogSearchWrapper',
    title: 'Suggested Items',
    dataFields: [
      {name: 'source', label: 'Record Source', filterable: true, sortable: true, exportable: true},
      {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'catalogItemIdentifier', label: 'Catalog Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'longItemDescription', label: 'Item', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
    ],
    showRefresh: false,
    headerButtons: [],
    exportSettings: {
      columns: [
        {fieldName: 'source', header: 'Record Source'},
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'catalogItemIdentifier', header: 'Catalog Item Identifier'},
        {fieldName: 'longItemDescription', header: 'Item'},
        {fieldName: 'manufacturer', header: 'Manufacturer'},
        {fieldName: 'manufacturerCatalogNumber', header: 'Manufacturer Catalog Number'},
        {fieldName: 'ndc', header: 'NDC'},
      ],
      generateHeaders: true,
      fileName: 'suggestedItems',
      exportAsExcelCsv: true,
    },
    sortSettings: {
      sortFields: [
        {name: 'source', label: 'Record Source'},
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier'},
        {name: 'catalogItemIdentifier', label: 'Catalog Item Identifier'},
        {name: 'longItemDescription', label: 'Item'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number'},
        {name: 'ndc', label: 'NDC'},
      ],
      defaultSortField: 'catalogItemIdentifier',
      sortDirection: '-'
    },
    paginationSettings: {
      itemsPerPage: 50
    }
  };

  constructor(
    public itemService: ItemService,
    public catalogService: CatalogService,
    public logger: LoggerService,
    public utilService: UtilService,
    private navigationService: StateNavigationService
  ) {

  }

  public ngOnInit() {
    if (this.searchMode.toLowerCase() === "item") {
      this.catalogSearchWrapperSettings.sortSettings.defaultSortField = 'enterpriseProductIdentifier';
    } else {
      this.catalogSearchWrapperSettings.sortSettings.defaultSortField = 'catalogItemIdentifier';
    }
  }

  public catalogSearchDataDisplayUpdated(data: any): void {
    this.suggestedItems = data.length ? data : [];
  }

  public showDetails(item: SuggestedItem) {
    this.itemService.selectedItem = this.utilService.deepCopy(item);
    this.itemService.selectedItemSummary = this.getItemSummary(this.itemService.selectedItem);

    this.itemService.suggestedItems = [];
    this.itemService.showSuggestedItemSearchResults = false;

    this.itemService.isItemInfoFormEnabled = true;
    this.itemService.addingItemToCatalog = false;
    this.itemService.addingToItem = true;
    this.itemService.suggestedItem= item;

    if (item.source === 'Medical Master Catalog' ||
      ((!this.utilService.isArrayNullOrEmpty(item.mmcProductIdentifiers)) && (item.mmcProductIdentifiers.length > 0))) {
      this.itemService.isMMCItem = true;
    }
    if (this.searchMode.toLowerCase() === 'catalog') {
      this.catalogService.selectedCatalogItemRecord = this.getNewCatalogRecordForItem(item);
      this.itemService.addingToItem = false;
      if (!this.utilService.isNullOrUndefined(item.catalogId)) {
        this.itemService.addingItemToCatalog = false;
        this.catalogService.editingCatalogRecord = true;
        this.catalogService.addingCatalogRecordToCatalog = false;
      } else {
        this.itemService.addingItemToCatalog = true;
        this.catalogService.editingCatalogRecord = false;
        this.catalogService.addingCatalogRecordToCatalog = true;
      }
      this.navigationService.navigateTo(RouteConstants.CATALOG_DETAILS);
    } else {
      console.log('item id' + item.id);
      if (this.utilService.isNullOrUndefined(item.id)) {
        this.itemService.setNewItemState();
        this.itemService.newItem = true;
        this.itemService.addingToItem = true;
        this.itemService.addingItemToCatalog = false;
        this.itemService.editingItemInItem = false;
      }
      else {
        this.itemService.setNewItemState();
        this.itemService.addingToItem = false;
        this.itemService.newItem = false;
        this.itemService.addingItemToCatalog = false;
        this.itemService.editingItemInItem = true;
      }
      this.navigationService.navigateTo(RouteConstants.ITEM_DETAILS);
    }
  }

  public getItemSummary(item: Item): ItemSummary {
    const itemSummary = new ItemSummary();
    itemSummary.manufacturer = item.manufacturer;
    itemSummary.manufacturerCatalogNumber = item.manufacturerCatalogNumber;
    itemSummary.id = item.id;
    itemSummary.enterpriseProductIdentifier = item.enterpriseProductIdentifier;
    itemSummary.longItemDescription = item.longItemDescription;
    itemSummary.ndc = item.ndc;
    // itemSummary.nsn;
    itemSummary.commodityType = item.commodityType;
    itemSummary.productNoun = item.productNoun;
    itemSummary.productType = item.productType;
    itemSummary.productGroup = item.productGroup;
    itemSummary.productSubstituteGroup = item.productSubstituteGroup;
    // itemSummary.isPreferredItem =  item.preferredProductIndicator;
    itemSummary.productImages = item.productImages;
    itemSummary.brandGeneric = item.brandGeneric;
    itemSummary.brandName = item.brandName;
    itemSummary.genericName = item.genericName;
    itemSummary.latexCode = item.latexCode;

    return itemSummary;
  }

  public getNewCatalogRecordForItem(item: Item): CatalogItem {
    const newCatalogItem: CatalogItem = new CatalogItem();
    newCatalogItem.item = item;
    newCatalogItem.catalogItemIdentifier = newCatalogItem.item.enterpriseProductIdentifier;
    newCatalogItem.shortDescription = newCatalogItem.item.shortItemDescription;
    newCatalogItem.longDescription = newCatalogItem.item.longItemDescription;
    return newCatalogItem;
  }
}
