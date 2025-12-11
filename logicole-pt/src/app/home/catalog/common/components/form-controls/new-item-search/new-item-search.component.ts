import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ItemService} from '../../../../item-management/services/item.service';
import {UtilService} from '../../../../../../services/util.service';
import {AbiTypeaheadApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-typeahead-api.service';
import {Item} from '../../../../models/item.model';
import {ItemSummary} from '../../../../item-management/models/item-summary.model';
import {SuggestedItem} from '../../../../models/suggested-item.model';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';

@Component({
  selector: 'new-item-search',
  templateUrl: './new-item-search.component.html'
})
export class NewItemSearchComponent implements OnInit, OnDestroy {
  @Input() public searchMode: string = 'item'; // 'item' or 'catalog'

  public labels: any = {};
  public isMCRorNDCRequired: boolean = true;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public itemService: ItemService,
              public catalogService: CatalogService,
              private logger: LoggerService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              public itemTypeAheadService: AbiTypeaheadApiService,
              private stateNavigationService: StateNavigationService) {
    this.labels = {
      manufacturer: 'Manufacturer',
      manufacturerCatalogNumber: 'Manufacturer Catalog Number',
      ndc: 'National Drug Code (NDC)',
    };
  }


  public ngOnInit() {
    this.setIsRequired();
    if (!this.isMCRorNDCRequired && !this.utilService.isNullOrUndefined(this.itemService.suggestedSearchItem)) {
      this.itemService.showSuggestedItemSearchResults = true;
    }
    if (this.itemService.suggestedItems && (this.itemService.suggestedItems.length === 0)) {
      this.itemService.showSuggestedItemSearchResults = false;
    }
  }

  public onSkipClicked(): void {
    this.itemService.selectedItem = new Item();
    this.itemService.selectedItemSummary = new ItemSummary();


    this.itemService.selectedItem.manufacturer = this.itemService.suggestedSearchItem.manufacturer;
    this.itemService.selectedItem.manufacturerCatalogNumber = this.itemService.suggestedSearchItem.manufacturerCatalogNumber;
    this.itemService.selectedItem.ndc = this.itemService.suggestedSearchItem.ndc;


    this.itemService.selectedItemSummary.manufacturer = this.itemService.suggestedSearchItem.manufacturer;
    this.itemService.selectedItemSummary.manufacturerCatalogNumber = this.itemService.suggestedSearchItem.manufacturerCatalogNumber;
    this.itemService.selectedItemSummary.ndc = this.itemService.suggestedSearchItem.ndc;

    this.itemService.addingItemToCatalog = false;
    this.itemService.addingToItem = true;
    this.itemService.isMMCItem = false;

    if (this.searchMode.toLowerCase() === 'catalog') {
      this.itemService.isNewCatalogItemSearch = false;
      this.itemService.selectedItem.catalogSource = 'CATALOG';
      this.stateNavigationService.navigateTo(RouteConstants.CATALOG_DETAILS);
    } else {
      this.itemService.setNewItemState();
      this.itemService.selectedItem.catalogSource = 'ITEM';
      this.stateNavigationService.navigateTo(RouteConstants.ITEM_DETAILS);
    }
  }

  public onSearchForSuggestions(): void {
    if (this.isMCRorNDCRequired) {
      this.notificationService.warningMsg('Either a ManufacturerCatalogNumber or an NDC is required for a search.');
    } else {
      this.getSuggestions();
    }
  }

  public setIsRequired() {
    this.isMCRorNDCRequired = (this.itemService.suggestedSearchItem.manufacturerCatalogNumber ||
      this.itemService.suggestedSearchItem.ndc) ? false : true;
  }

  public onChangeManufacturer(value) {
    if (!this.utilService.isNullOrUndefined(this.itemService.suggestedSearchItem.manufacturer)) {
      this.itemService.suggestedSearchItem.ndc = null;
    }
  }

  public onChangeManufacturerCatalogNumber() {
    if (!this.utilService.isNullOrUndefined(this.itemService.suggestedSearchItem.manufacturerCatalogNumber)) {
      this.itemService.suggestedSearchItem.ndc = null;
    }
    this.setIsRequired();
  }

  public onChangeNDC() {
    if (!this.utilService.isNullOrUndefined(this.itemService.suggestedSearchItem.ndc)) {
      this.itemService.suggestedSearchItem.manufacturer = null;
      this.itemService.suggestedSearchItem.manufacturerCatalogNumber = null;
    }
    this.setIsRequired();
  }

  public getSuggestions() {
    this.itemService.showSuggestedItemSearchResults = false;
    if (this.itemService.suggestedSearchItem) {
      const mfrName: string = this.utilService.isNullOrUndefined(this.itemService.suggestedSearchItem.manufacturer) ? '' :
        this.itemService.suggestedSearchItem.manufacturer;
      const mfrPartNum: string = this.utilService.isNullOrUndefined(this.itemService.suggestedSearchItem.manufacturerCatalogNumber) ? '' :
        this.itemService.suggestedSearchItem.manufacturerCatalogNumber;
      const ndc: string = this.utilService.isNullOrUndefined(this.itemService.suggestedSearchItem.ndc) ? '' :
        this.itemService.suggestedSearchItem.ndc;
      if (this.searchMode.toLowerCase() === 'item') {
        this.getSuggestedItems(mfrName, mfrPartNum, ndc);
      } else {
        this.getSuggestedCatalogItems(mfrName, mfrPartNum, ndc);
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public goToPreviousState(): void {
    this.itemService.showSuggestedItemSearchResults = false;
    if (this.searchMode.toLowerCase() === 'catalog') {
      this.itemService.addingItemToCatalog = false;
      this.itemService.isNewCatalogItemSearch = false;
      this.stateNavigationService.navigateTo(RouteConstants.CUSTOMER_ITEM_SOURCING_SEARCH);
    } else {
      this.itemService.addingItemToCatalog = false;
      this.stateNavigationService.navigateTo(RouteConstants.ENTERPRISE_ITEM_SEARCH);
    }
  }

  private getSuggestedItems(mfrName: string, mfrPartNum: string, ndc): void {
    this.itemService.findExistingItems(mfrName, mfrPartNum, ndc)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.itemService.showSuggestedItemSearchResults = true;
        this.itemService.suggestedItems = result;
      });
  }

  private getSuggestedCatalogItems(mfrName: string, mfrPartNum: string, ndc): void {
    this.catalogService.findExistingCatalogItems(mfrName, mfrPartNum, ndc)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.itemService.showSuggestedItemSearchResults = true;
        this.itemService.suggestedItems = result;
      });
  }
}
