import {Component, HostListener, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {CartService} from './services/cart.service';
import {LoggerService} from '@lc-logger-service';
import {Cart} from './models/cart.model';
import {RouteConstants} from '@lc-constants/*';
import {CartItem} from './models/cart-item.model';
import {SidePanelService} from '../../../services/side-panel.service';
import {SellerGroup} from './models/seller-group.model';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {ListService} from '../lists/services/list.service';
import {NotificationService} from '@lc-services/*';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Subject, BehaviorSubject, Observable} from 'rxjs';
import {LcAddNewListMessageBoxComponent} from '../components/lc-add-new-list-message-box.component';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FilterField} from '../../../common-components/lc-data-wrapper/model/filter-field';
import {CatalogSearchService} from 'app/home/order/catalog/catalog-search/services/catalog-search.service';
import {UtilService} from '../../../services/util.service';
import {LcExpandCollapseComponent} from '../../../common-components/lc-expand-collapse/lc-expand-collapse.component';
import {CurrentUserBtRef} from 'app/common-components/lc-workflow/models/current-user-bt-ref.model';
import {OrderElementConstants} from "../constants/element.constants";
import {PermissionService} from "../../../services/permission.service";
import {RouteAssemblageConstants} from '../../assemblage/constants/route-assemblage.constants';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.scss']
})
export class CartComponent implements OnInit, OnDestroy {
  @Input() public application: string = '';
  public updatingCart: boolean = false;
  public itemToAddToList: CartItem;
  public newListName: string;
  public loadingCart: boolean = false;
  public searchingForBuyers: boolean = false;
  public searchText: string;
  public filterFields: string[] = [];
  public sortOrder: string;
  public totalPrice: Array<number> = [];
  public groupCollapseExpandMap: Map<string, boolean> = new Map<string, boolean>();
  public assignableCartUsers: Array<CurrentUserBtRef> = new Array<CurrentUserBtRef>();
  public loadingCartUsers: boolean = false;

  @ViewChild('supplierSection')
  public supplierSection: LcExpandCollapseComponent;

  @ViewChild('cartComponentWrapper', {static: true})
  public cartComponentWrapper: LcDataWrapperComponent;
  public cartComponentWrapperSettings: LcDataWrapperSettings = {
    id: 'cartComponentWrapper',
    title: 'Cart',
    titleIcon: 'fas fa-shopping-cart',
    totalCountLabel: 'Total Suppliers',
    dataFields: [
      {name: 'sellerName', label: 'Supplier', filterable: false, sortable: true, exportable: false},
      {name: 'assignedSellerGroupCartUser.fullName', label: 'Assigned User', filterable: false, sortable: true, exportable: false},
      {name: 'catalogPurchase.catalog.sellerRef.sellerName', label: 'Supplier', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemRef.enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemRef.ndc', label: 'NDC', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.shortDescription', label: 'Item', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemRef.manufacturerCatalogNumber', label: 'Catalog Number', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemRef.manufacturer', label: 'Manufacturer', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.catalog.itemPackaging.packageUnitDescription', label: 'Packaging', filterable: true, sortable: false, exportable: false},
      {name: 'catalogPurchase.price', label: 'Item Price', filterable: true, sortable: false, exportable: false},
    ],
    showRefresh: true,
    headerButtons: [],
    sortSettings: {
      defaultSortField: 'sellerName'
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showHeading: true
  };
  public canSubmitOrder: boolean = false;
  public canAssignCartUser: boolean = false;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcAddNewListMessageBoxComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public buyerService: BuyerService,
              public cartService: CartService,
              private catalogSearchService: CatalogSearchService,
              public listService: ListService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public  sidePanelService: SidePanelService,
              private filterOn: FilterOnPipe,
              private utilService: UtilService,
              private permissionService: PermissionService) {
    this.canSubmitOrder = this.permissionService.checkElements(OrderElementConstants.CART_CHECKOUT);
    this.canAssignCartUser = this.permissionService.checkElements(OrderElementConstants.CART_ASSIGN_USER);
  }

  public ngOnInit() {
    this.loadData();
    this.subscribeToRefreshCartData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addItemToList(listAndItem) {
    this.addToList(listAndItem.list, listAndItem.item);
  }

  public addToList(list, item) {
    this.updatingCart = true;
    this.listService.addToWishlist(list.id, item.catalog)
      .pipe( tap(_ => {
          this.updatingCart = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
      if (result) {
        this.notificationService.successMsg(item.catalog.itemRef.shortItemDescription + ' has been added to '
          + list.name, 'Item Added');
        this.removeItemFromCart(item.id);
      } else {
        this.notificationService.errorMsg('Error adding this item to your wish list.');
      }
    });
  }

  public createList(item){
    this.itemToAddToList = item;
    this.messageBox.messageBoxOpen();
    // $('#newListNameInput')[0].focus();
    // if (this.dialogListNameInput) {
    //   this.dialogListNameInput.nativeElement.focus();
    // }
  }

  // public dialogShow() {
  //   if (this.dialogListNameInput) {
  //     this.dialogListNameInput.nativeElement.focus();
  //   }
  //   console.log('dialog show');
  // }

  public addToNewList(list){
    this.addToList(list, this.itemToAddToList);
  }

  public isNewListValid() {
    if (this.newListName) {
      return true;
    } else {
      this.notificationService.errorMsg('Please provide a List name.');
      return false;
    }
  }

  public checkout(group: SellerGroup){
    let selectedItemsGroup = this.utilService.deepCopy(group);
    selectedItemsGroup.items = selectedItemsGroup.items.filter(item => item.itemSelected);
    for (const item of selectedItemsGroup.items) {
      if (item.fundingNodeId === null){
        this.notificationService.errorMsg('Need to select a fund for: ' + item.catalogPurchase.catalog.itemRef.shortItemDescription,
          'Checkout Error');
        return;
      }
    }

    this.cartService.checkout(selectedItemsGroup)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        let hasExceptions: boolean = false;
        if (this.utilService.isNullOrEmpty(result)) {
          hasExceptions = true;
        }
        for (let i = 0; i < result.length; i++) {
          if (selectedItemsGroup.sellerId === result[i].sellerRef.id && result[i].exceptions.length > 0) {
            selectedItemsGroup.exceptions = result[i].exceptions;
            hasExceptions = true;
          }
        }
        if (hasExceptions) {
          return;
        }
        this.navigationService.navigateTo(this.application === 'AM' ? RouteAssemblageConstants.ASSEMBLAGE_CART_CHECKOUT : RouteConstants.ORDER_CART_CHECKOUT);

        //  this.validateCartItems(group);
      });
  }

  public getCart() {
    this.loadingCart = true;
    this.cartService.getCart(this.application)
      .pipe( finalize(() => {
        this.loadingCart = false;
      }),
      takeUntil(this.destroy$))
      .subscribe(result => {
        this.cartComponentWrapper.populateDataList(this.cartService.cart.sellerGroups);
        if (this.canAssignCartUser) {
          this.getAssignableCartUsers();
        }
        this.setSellerGroupCartUser();
        if (this.navigationService.isPreviousState(RouteConstants.ORDER_CATALOG_ITEM_DETAILS.name)) {
          this.assignCollaspeExpandMapValuesToSellerGroups();
        }
      });

  }

   public cartSearchDataDisplayUpdated(data: any): void {
    this.cartService.cart.sellerGroups = data.length ? data : [];
    this.assignCollaspeExpandMapValuesToSellerGroups();
  }

  public setGroupTotalPrice(group){
    let totalPrice = 0;
    for (let i = 0; i < group.items.length; i++) {
        // if (group.items[i].isSavedForLater === isSavedForLater) {
        totalPrice = group.items[i].cartPrice * group.items[i].quantity + totalPrice;
        // }
    }
    group.totalPrice = totalPrice;
  }

  public goBack(){
      this.navigationService.navigateTo(RouteConstants.ORDER_CATALOG);
  }

  // public goToLists(): void {
  //   this.navigationService.navigateTo(RouteConstants.ORDER_LISTS);
  // }

  public iconChange(group){
    group.collapsed = !group.collapsed;
  }

  // public isThereSavedForLaterItems(value){
  //   let result = false;
  //   // if(this.cart) {
  //   for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
  //     if ((this.filterOn.transform(this.cartService.cart.sellerGroups[i].items, 'isSavedForLater', value)).length > 0) {
  //       result = true;
  //       break;
  //     }
  //   }
  //   // }
  //   return result;
  // }


  // public moveToCart(cartItemId){
  //   this.cartService.moveToCart(this.cartService.cart.id, cartItemId).then((result) => {
  //
  //   });
  // }

  // public setTotalCartPrice(){
  //   this.totalPrice = 0;
  //   for (let i = 0; i < this.cart.items.length; i++){
  //     if (!this.cart.items[i].savedForLater) {
  //       this.totalPrice = this.totalPrice + this.cart.items[i].totalPrice;
  //     }
  //   }
  // }

  public removeItemFromCart(cartItemId){
    this.setGroupCollapseExpandMap();
    this.updatingCart = true;
    this.cartService.removeItemFromCart(cartItemId, this.application)
      .pipe( finalize(() => {
          this.updatingCart = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
        this.cartComponentWrapper.populateDataList(this.cartService.cart.sellerGroups);
         for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
          // this.groupCollapseExpandMap.forEach((value: boolean, key: string) => {
          //   if (this.cartService.cart.sellerGroups[i].sellerName === key) {
          //     this.cartService.cart.sellerGroups[i].collapsed = value;
          //   }
          // });
          this.assignCollaspeExpandMapValuesToSellerGroups();
          this.setGroupTotalPrice(this.cartService.cart.sellerGroups[i]);
        }
        this.setSellerGroupCartUser();
        this.notificationService.successMsg('Item successfully removed', 'Cart Update');

      });
  }

  public trackBySellerGroup(index: number, group: SellerGroup): string {
    return group.sellerId;
  }

  public validateCartItems(sellerGroup){
    this.updatingCart = true;
    return this.cartService.validateCartItems(sellerGroup)
      .pipe( finalize(() => {
          this.updatingCart = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
      for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
        if (sellerGroup.sellerName === this.cartService.cart.sellerGroups[i].sellerName) {
          this.cartService.cart.sellerGroups[i] = result;
          this.setGroupTotalPrice(this.cartService.cart.sellerGroups[i]);
          this.setSellerGroupCartUser();
        }
      }
      return;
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

  public refreshCarts(){
    this.getCart();
  }

  private loadData(){
    this.getCart();
  }

  private setGroupCollapseExpandMap(){
    this.groupCollapseExpandMap.clear();
    for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
      this.groupCollapseExpandMap.set(this.cartService.cart.sellerGroups[i].sellerName, this.cartService.cart.sellerGroups[i].collapsed);
    }
  }

  private collapseSellerGroups(){
    for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
      this.cartService.cart.sellerGroups[i].collapsed = true;
    }
  }

  private assignCollaspeExpandMapValuesToSellerGroups(){
    for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
      this.groupCollapseExpandMap.forEach((value: boolean, key: string) => {
        if (this.cartService.cart.sellerGroups[i].sellerName === key) {
          this.cartService.cart.sellerGroups[i].collapsed = value;
        }
      });
    }
  }

  private getAssignableCartUsers() {
    this.loadingCartUsers = true;
    this.cartService.getAssignableCartUsers().pipe
    (finalize(() => {
        this.loadingCartUsers = false;
      }),
      takeUntil(this.destroy$))
      .subscribe((result) => {
        this.assignableCartUsers = this.utilService.sortByName(result, 'fullName');
      });
  }

  public saveAssignedSellerGroupCartUser(sellerId:String, application:String, assignedUserRef: CurrentUserBtRef) {
    this.setGroupCollapseExpandMap();
    this.updatingCart = true;
    this.cartService.saveAssignedUserToCart(sellerId, application, assignedUserRef)
      .pipe( finalize(() => {
          this.updatingCart = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.cartService.cart = result;
        this.setSellerGroupCartUser();
        this.assignCollaspeExpandMapValuesToSellerGroups()
        this.cartComponentWrapper.populateDataList(this.cartService.cart.sellerGroups);
        this.notificationService.successMsg("Cart Assignment Saved");
      });
  }

  public setSellerGroupCartUser() {
    for (let i = 0; i < this.cartService.cart.sellerGroups.length; i++) {
      this.cartService.cart.sellerGroups[i].assignedSellerGroupCartUser =  this.cartService.cart.sellerGroups[i].items[0].assignedUserRef;
    }
  }

  private subscribeToRefreshCartData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.cartService.refreshCartDataRequired$,
      this.getCart.bind(this)
    );
  }

}
