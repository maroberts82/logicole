import {AfterViewChecked, ChangeDetectorRef, Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild, OnChanges} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {CartService} from '../services/cart.service';
import {ListService} from '../../lists/services/list.service';
import {CartItem} from '../models/cart-item.model';
import {SellerGroup} from '../models/seller-group.model';
import {Wishlist} from '../../lists/models/wishlist.model';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {CatalogSearchService} from 'app/home/order/catalog/catalog-search/services/catalog-search.service';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {RouteAssemblageConstants} from '../../../assemblage/constants/route-assemblage.constants';
import {CatalogPurchase} from '../../models/catalog-purchase.model';
import {OrderElementConstants} from '../../constants/element.constants';
import {PermissionService} from '../../../../services/permission.service';
import {CatalogService} from '../../../catalog/catalog-management/services/catalog.service';
import {CatalogSummary} from '../../../catalog/catalog-management/models/catalog-summary.model';

@Component({
    selector: 'lc-cart-items',
    templateUrl: './cart-items.component.html'
})
export class CartItemsComponent implements OnInit, OnDestroy, OnChanges, AfterViewChecked {
  @Input() public application: string;
  @Input() public groupIndex: number;
  @Input() public group: SellerGroup;
  @Input() public isDisabled: boolean;
  @Output() public removeItem: EventEmitter<string> = new EventEmitter<string>();
  @Output() public addItemToList: EventEmitter<{list: Wishlist, item: CartItem}> = new EventEmitter<{list: Wishlist, item: CartItem}>();
  @Output() public createNewList: EventEmitter<CartItem> = new EventEmitter<CartItem>();
  public groupCollapseExpandMap: Map<string, boolean> = new Map<string, boolean>();
  public itemId: string;
  public selectedCatalogSummary: CatalogSummary = new CatalogSummary();

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBox2Component;
  public messageBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    modalSize: 'medium'
  };
  @ViewChild('cartItemsComponentWrapper', {static: false})
  public cartItemsWrapperComponent: LcDataWrapperComponent;
  public cartItemsWrapperSettings: LcDataWrapperSettings = {
    id: 'cartItemsComponentWrapper',
    title: 'Cart Items',
    showRefresh: false,
    showHeading: false
  };
  public cartItemsPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public isCreatingNewList: boolean;
  public isCartLocked: boolean = true;
  public canUpdateRemoveItem: boolean = false;
  public isAllSelected: boolean;
  public cartItemSelectedMap: Map<string, boolean> = new Map<string, boolean>();


  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public catalogSearchService: CatalogSearchService,
                public cartService: CartService,
                public listService: ListService,
                private navigationService: StateNavigationService,
                private notificationService: NotificationService,
                private utilService: UtilService,
                public itemService: ItemService,
                public catalogService: CatalogService,
                private cdr: ChangeDetectorRef,
                private permissionService: PermissionService) {
    this.canUpdateRemoveItem = this.permissionService.checkElements(OrderElementConstants.CART_REMOVE_ITEM_UPDATE);
    this.isAllSelected = true;
  }

  public ngOnInit() {
    if (!this.utilService.isNullOrUndefined(this.group)) {
      this.group.items.forEach(item => {
        item.itemSelected = true;
      });
      this.setCartItemSelectedMap();
    }
  }

  public ngOnChanges(changes) {
    this.setIsCartLocked();
    this.setCartItemSelectedFromMap();
  }

  public ngAfterViewChecked() {
    this.cdr.detectChanges();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getWishLists() {
    this.listService.getWishLists().subscribe();
  }

  public editCartItemDetails(cartItem: CartItem, group: SellerGroup){
    let index = 1;
    if (!this.cartService.selectedGroupItemsMap) {
      this.cartService.selectedGroupItemsMap = new Map();
    } else {
      this.cartService.selectedGroupItemsMap.clear();
    }
    this.group.items.forEach((item) => {
      this.cartService.selectedGroupItemsMap.set(index++, item);
    });
    this.cartService.selectedGroup = group;
    this.cartService.selectedItem = cartItem;
    this.navigationService.navigateToState(RouteConstants.ORDER_CART_ITEM_DETAILS);
  }

  public goToDetails(catalogPurchase: CatalogPurchase){
    this.catalogSearchService.setSelectedCatalogItem(catalogPurchase);
    this.catalogSearchService.selectedSourcing = catalogPurchase;
    this.catalogSearchService.selectedSourcing.orderQuantity = 1;
    this.setGroupCollapseExpandMap();
    this.catalogService.selectedCatalogSummary = this.selectedCatalogSummary = this.utilService.deepCopy(catalogPurchase.catalog);
    this.catalogService.resetStates();
    this.itemService.getItemDetails(catalogPurchase.item.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.catalogSearchService.setSelectedItem(result);
        this.navigationService.navigateTo(this.application === 'AM' ? RouteAssemblageConstants.ASSEMBLAGE_CART_ITEM_DETAILS : RouteConstants.CART_CATALOG_ITEM_DETAILS);
      });
  }

  public cartItemsDataDisplayUpdated(data: any): void {
    if (data && data.length > 0) {
      this.group.items = data.length ? data : [];
    }
  }

  public removeItemFromCart(itemId: string) {
    this.removeItem.emit(itemId);
    this.getAssignedCartUser();
  }

  public addToList(list: Wishlist, item: CartItem) {
    this.addItemToList.emit({list, item});
  }

  public createList(item: CartItem) {
    this.createNewList.emit(item);
  }

  public trackById(index: number, item: any): string {
    return item.id;
  }

  private setIsCartLocked() {
    this.isCartLocked = this.cartService.getIsCartLocked(this.group);
  }

  private setGroupCollapseExpandMap() {
    this.groupCollapseExpandMap.clear();
    for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
      this.groupCollapseExpandMap.set(this.cartService.cart.sellerGroups[i].sellerName, this.cartService.cart.sellerGroups[i].collapsed);
    }
    this.catalogSearchService.setGroupCollapseExpandMap(this.groupCollapseExpandMap);
  }

  private setCartItemSelectedMap() {
    this.cartItemSelectedMap.clear();
    this.group.items.forEach(item => {
      this.cartItemSelectedMap.set(item.id, item.itemSelected);
    });
  }

  public setCartItemSelectedFromMap() {
    this.group.items.forEach(item => {
      item.itemSelected = this.cartItemSelectedMap.get(item.id);
    });
  }

  public getAssignedCartUser() {
    for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
      const sellerId = this.cartService.cart.sellerGroups[i].sellerId;
      for (let j = 0; j< this.cartService.cart.sellerGroups[i].items.length; j++) {
        const item=this.cartService.cart.sellerGroups[i].items[j];
        this.cartService.cart.sellerGroups[i].assignedSellerGroupCartUser = item.assignedUserRef;
        break;   //assign first assigned user and exit
      }
    };
  }

  public onSelectAllClick(): void {
    this.group.items.forEach(item => item.itemSelected = this.isAllSelected);
    this.setCartItemSelectedMap();
   }

  public onSelectClick(item: CartItem) :void {
    this.cartItemSelectedMap.set(item.id, item.itemSelected);
    if (this.isAllSelected = true) {
      this.isAllSelected = false;
    }
  }

}
