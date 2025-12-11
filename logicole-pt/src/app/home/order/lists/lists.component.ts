import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {RouteConstants} from '@lc-constants/*';
import {ListService} from './services/list.service';
import {BuyerList} from './models/buyer-list.model';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {CartService} from '../cart/services/cart.service';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {Cart} from '../cart/models/cart.model';
import {Wishlist} from './models/wishlist.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LcAddNewListMessageBoxComponent} from '../components/lc-add-new-list-message-box.component';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {CatalogService} from 'app/home/catalog/catalog-management/services/catalog.service';
import {CatalogSearchService} from '../catalog/catalog-search/services/catalog-search.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FilterField} from '../../../common-components/lc-data-wrapper/model/filter-field';
import {CatalogPurchase} from '../models/catalog-purchase.model';
import {CartItem} from '../cart/models/cart-item.model';
import {ReplenishmentRecord} from '../cart/models/replenishment-record.model';
import { OrderElementConstants } from '../constants/element.constants';
import { PermissionService } from 'app/services/permission.service';

@Component({
  selector: 'app-lists',
  templateUrl: 'lists.component.html'
})
export class ListsComponent implements OnInit, OnDestroy {

  public addingItemToCart: boolean;
  public activeListFlag: string = 'Items for Replenishment';
  public activeWishList: Wishlist;
  public isShowingCustomerList: boolean = true;
  public lists: Cart;
  public passThroughLists: Cart;
  public replenishmentLists: Cart;
  public listEndIndex: number;
  public listStartIndex: number;
  public loadingLists: boolean;
  public loadingPassThroughLists: boolean = false;
  public loadingReplenishmentList: boolean = false;
  public PAGE_SIZE: number = 5;
  public filterFields: string[] = [];
  public searchText: string;
  public sortOrder: string;
  public customerItemSourcing: CatalogPurchase = new CatalogPurchase();

  @ViewChild('listComponentWrapper', {static: true})
  public listComponentWrapper: LcDataWrapperComponent;
  public listComponentWrapperSettings: LcDataWrapperSettings = {
    id: 'listComponentWrapper',
    title: 'Customer Lists',
    titleIcon: 'fas fa-list-alt',
    dataFields: [
      {name: 'catalog.sellerRef.sellerName', label: 'Seller', filterable: true, sortable: true, exportable: false},
      {name: 'catalog.enterpriseProductIdentifier', label: 'Enterprise Product #', filterable: true, sortable: false, exportable: false},
      {name: 'catalog.itemRef.shortItemDescription', label: 'Description', filterable: true, sortable: false, exportable: false},
    ],
    showRefresh: false,
    headerButtons: [],
    sortSettings: {
      defaultSortField: 'catalog.sellerRef.sellerName'
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showHeading: true
  };

  @ViewChild('messageBox', {static: true})
  public messageBox: LcAddNewListMessageBoxComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public canReplenishmentItemAddToCart: boolean = false;

  constructor(private logger: LoggerService,
              private cartService: CartService,
              public buyerService: BuyerService,
              private catalogSearchService: CatalogSearchService,
              public listService: ListService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private filterOn: FilterOnPipe,
              private utilService: UtilService,
              public customerItemSourcingService: CatalogService,
              public itemService: ItemService,
              private permissionService: PermissionService) {
    this.canReplenishmentItemAddToCart = this.permissionService.checkElements(OrderElementConstants.REPLENISHMENT_ADD_ITEM_TO_CART);
  }

  public ngOnInit() {
    this.loadActiveBuyerForCurrentUser();
    this.sortOrder = 'sellerName';
    this.activeListFlag = 'Items for Replenishment';
    this.isShowingCustomerList = true;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getLists() {
    this.replenishmentLists = null;
    this.passThroughLists = null;
    this.lists = null;
    this.loadingLists = true;
    this.getPassThroughItemsList();
  }

  public getWishlists() {
    this.loadingLists = true;
    this.listService.getWishLists()
      .pipe(finalize(() => {
          this.loadingLists = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        if (this.utilService.isNullOrUndefined(this.activeWishList)) {
          this.setActiveWishListFlag(result[0]);
        }
      });
  }

  public updateFilterFields(dataWrapperFields: FilterField[]){
    this.filterFields = [];
    for (const field of dataWrapperFields){
      if (field.selected) {
        this.filterFields.push(field.name);
      }
    }
  }

  public setActiveList(){
    if (this.activeListFlag === 'Items for Replenishment'){
      this.lists = this.replenishmentLists;
    }

    if (this.activeListFlag === 'Passthrough Items') {
      this.lists = this.passThroughLists;
    }
  }

  public getList(listName: string){
    this.activeListFlag = listName;
    this.lists = null;
    if (this.activeListFlag === 'Items for Replenishment'){
      this.replenishmentLists = null;
    }

    if (this.activeListFlag === 'Passthrough Items') {
      this.passThroughLists = null;
      this.getPassThroughItemsList();
    }
  }

  public getItemCount(){
    let count = 0;
    if (this.lists) {
      for (const group of this.lists.sellerGroups) {
        count = count + group.items.length;
      }
    }
    return count;
  }

  public getReplenishmentQuantitySum(cartItem: CartItem) {
    let sum = 0;
    if (cartItem && cartItem.replenishmentRecords.length > 0) {
      for (const record of cartItem.replenishmentRecords) {
        sum = sum + record.replenishmentLocation.replenishmentQty;
      }
    }
    return sum;
  }

  public getReplenishmentItemCount() {
    let count = 0;
    if (this.replenishmentLists) {
      for (const group of this.replenishmentLists.sellerGroups) {
        count = count + group.items.length;
      }
    }
    return count;
  }

  public getPassThroughItemCount() {
    let count = 0;
    if (this.passThroughLists) {
      for (const group of this.passThroughLists.sellerGroups) {
        count = count + group.items.length;
      }
    }
    return count;
  }

  public async goToDetails(catalogPurchase: CatalogPurchase) {
    this.catalogSearchService.selectedSourcing = catalogPurchase;
    this.itemService.getItemDetails(catalogPurchase.catalog.itemRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.catalogSearchService.setSelectedItem(result);
        /*  todo Amy 12/17/21 when we're ready to incorporate AM records.
        if (this.application === 'AM') {
          this.catalogSearchService.selectedSourcing.assemblageRef = this.getAssemblageRef();
        }
        this.navigationService.navigateTo(this.application === 'AM' ? RouteAssemblageConstants.ASSEMBLAGE_CATALOG_ITEM_DETAILS : RouteConstants.ORDER_CATALOG_ITEM_DETAILS);*/
        this.navigationService.navigateTo(RouteConstants.ORDER_CATALOG_ITEM_DETAILS);
      });
  }

  // public moveAllItemsToCart(items: Array<BuyerList>){
  //   this.notificationService.warningMsg('This functionality has not been implemented yet', 'Cart Update');
  // }

  public addReplenishmentItemToCart(item: CartItem) {
    this.addingItemToCart = true;
    this.cartService.addReplenishmentItemToCart(item)
      .pipe(finalize(() => {
          this.addingItemToCart = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        if (result) {
          this.lists = result;
        }
      });
  }

  public openModal() {
    this.messageBox.messageBoxOpen();
  }

  public async moveToCart(item) {
    this.addingItemToCart = true;
    this.customerItemSourcing.catalog = await this.customerItemSourcingService.getCatalogById(item.customerItemSourcingId).toPromise();
    this.cartService.addNewItemToCart(this.customerItemSourcing.catalog, item.quantity)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.deleteWishlistItem(this.activeWishList, item);
          this.notificationService.successMsg(this.customerItemSourcing.catalog.longDescription + ' has been added to the cart',
            'Cart Update');
        }
      });
  }

  public moveToList(currentList, newList, item) {
    this.listService.moveItemToWishlist(currentList.id, newList.id, item.customerItemSourcingId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.activeWishList = result;
        this.getWishlists();
        this.notificationService.successMsg(item.productDescription + ' successfully moved to ' + newList.name, 'Item Moved');
    });
  }

  public deleteWishlistItem(currentList, wishlistItem) {
    this.listService.removeItemFromWishlist(currentList.id, wishlistItem.customerItemSourcingId)
      .pipe( finalize(() => {
          this.addingItemToCart = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.activeWishList = result;
          this.getWishlists();
        }
      });
  }


  public setListGroup(showCustomerList: boolean) {
    this.isShowingCustomerList = showCustomerList;
    if (showCustomerList) {
      this.getLists();
    } else {
      this.activeWishList = null;
      this.getWishlists();
    }
  }

  public setActiveWishListFlag(list) {
    this.activeWishList = list;
  }

  private getPassThroughItemsList() {
    this.loadingPassThroughLists = true;
    return this.listService.getPassThroughItemsList()
      .pipe( finalize(() => {
          this.loadingPassThroughLists = false;
          this.loadingLists = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        console.log('pass through lists', result);
        this.passThroughLists = result;
        this.listComponentWrapper.populateDataList(this.passThroughLists.sellerGroups);
        this.setActiveList();
        return true;
      });
  }

  private loadActiveBuyerForCurrentUser() {
    this.getLists();
  }
}
