import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {Offer} from '../models/offer.model';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {CatalogSearchApiService} from './catalog-search-api.service';
import {CatalogSearchProductApiService} from './catalog-search-product-api.service';
import {NotificationService} from '@lc-services/*';
import {BuyerService} from '../../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {FacetOption} from '@lc-app-models';
import {ListService} from 'app/home/order/lists/services/list.service';
import {Catalog} from 'app/home/catalog/models/catalog.model';
import {Item} from 'app/home/catalog/models/item.model';
import {OrderElementConstants} from '../../../constants/element.constants';
import {PermissionService} from '../../../../../services/permission.service';
import {CatalogPurchase} from '../../../models/catalog-purchase.model';
import {InventoryStorageLocationRef} from '../../../../inventory/models/inventory-storage-location-ref.model';
import {AssetReviewLocationsModel} from '../../../../assemblage/models/asset-review-locations.model';

@Injectable(
  {providedIn: 'root'}
)
export class CatalogSearchService {
  private savedSearchInput: string = '';
  public sourcingOptions: CatalogPurchase[] = [];
  public selectedCatalogItem: Item = new Item();
  public selectedSourcing: CatalogPurchase = new CatalogPurchase();
  public selectedNonCatalogSearchItem: CatalogPurchase = new CatalogPurchase();
  public searchInput: string = '';
  public selectedSearchType: string = '';
  public catalogPurchaseItems: CatalogPurchase[];
  public aggregations: any[];
  public facets: FacetOption[];
  public groupCollapseExpandMap: Map<string, boolean> = new Map<string, boolean>();
  public canAddToCart: boolean = false;
  public canAddToCatalog: boolean = false;
  public inventoryStorageLocationRefs: InventoryStorageLocationRef[];
  public displayAssemblageAssetReviewLocationDetails : AssetReviewLocationsModel [];

  constructor(private logger: LoggerService,
              private http: HttpClient,
              private notificationService: NotificationService,
              private catalogSearchApiService: CatalogSearchApiService,
              private catalogSearchProductApiService: CatalogSearchProductApiService,
              public listService: ListService,
              public buyerService: BuyerService,
              public permissionService: PermissionService) {
    this.canAddToCart = this.permissionService.checkElements(OrderElementConstants.CATALOG_ADD_ITEM_TO_CART);
    this.canAddToCatalog = this.permissionService.checkElements(OrderElementConstants.CATALOG_ADD_ITEM_TO_CATALOG);
  }

  public addToNewWishList(list) {
    this.addToWishList(list, this.selectedSourcing);
  }

  public addToWishList(list, customerItemSourcing) {
    this.listService.addToWishlist(list.id, customerItemSourcing).subscribe();
  }

  public getSavedSearchInput(): string {
    return this.savedSearchInput;
  }

  public setSavedSearchInput(value: string) {
    this.savedSearchInput = value;
  }

  public setSelectedItem(value: Item) {
    this.selectedCatalogItem = value;
  }

  public setSelectedCatalogItem(value: CatalogPurchase) {
    this.selectedSourcing = value;
  }

  public getItemDetails(id: string): Observable<Offer> {
    return this.catalogSearchApiService.getItemDetails(id);
  }

  public getPackageUnitDescription(catalogItem: Catalog) {
    return catalogItem.itemPackaging.packageUnitDescription;
  }

  public getCommodityClassListForCustomer(customerId: string) {
    return this.catalogSearchProductApiService.getCommodityClassListForCustomer(customerId);
  }

  public loadPackageUnit() {
    return this.catalogSearchApiService.getPackageUnitList();
  }

  public textSearchOffer(siteId: string, searchString: string) {
    return this.catalogSearchApiService.textSearchOffer(siteId, searchString);
  }

  public setSelectedNonCatalogSearchItem(value: CatalogPurchase) {
    this.selectedNonCatalogSearchItem = value;
  }

  public setGroupCollapseExpandMap(map: any){
    this.groupCollapseExpandMap = map;
  }

  // public retrieveItem(itemSummary: ItemSummary, goToDetails: boolean,
  //                        sectionAssetsTabPaneComponent?: SectionAssetsTabPaneComponent,
  //                        sectionRelatedRecordsTabPaneComponent?: SectionRelatedRecordsTabPaneComponent,
  //                        sectionAttachmentsComponent?: SectionAttachmentsComponent): void {
  //   this.addingNewSectionLikeSelectedSection = false;
  //   // use id to retrieve the complete Section record
  //   this.getSectionById(sectionSummary.id).subscribe(section => {
  //     this.logger.debug(`setSelectedSection() section: ${JSON.stringify(section)}`);
  //     this.setSelectedSection(section);
  //     if (goToDetails) {
  //       this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_VIEW); // Section Details page
  //     } else {
  //       if (sectionAssetsTabPaneComponent) {
  //         sectionAssetsTabPaneComponent.refreshAssetsPanel();
  //       }
  //       if (sectionRelatedRecordsTabPaneComponent) {
  //         sectionRelatedRecordsTabPaneComponent.refreshRelatedRecords();
  //       }
  //       if (sectionAttachmentsComponent) {
  //         sectionAttachmentsComponent.refreshAttachments();
  //       }
  //       // this.refreshSpaceDetailsDataRequired$.next(true);
  //     }
  //   });
  // }

}
