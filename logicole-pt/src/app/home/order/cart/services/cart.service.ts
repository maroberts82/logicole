import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {Cart} from '../models/cart.model';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {CartApiService} from './cart-api.service';
import {CurrentUserProfile} from '@lc-app-models';
import {ViewOrderApiService} from '../../view-orders/services/view-order-api.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {tap} from 'rxjs/operators';
import {SellerGroup} from '../models/seller-group.model';
import {BehaviorSubject, Observable} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {Catalog} from 'app/home/catalog/models/catalog.model';
import {OrderDTO} from '../../view-orders/models/order-dto.model';
import {CartItem} from '../models/cart-item.model';
import {SellerApiService} from '../../seller/services/seller-api.service';
import {UserSellerAccount} from '../../../fulfillment/models/user-seller-account.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchInput} from '../../../../models/search-input.model';
import { CurrentUserBtRef } from 'app/common-components/lc-workflow/models/current-user-bt-ref.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {Seller} from "@lc-seller-models";
import {ResponseDisplayRecord} from "../../../communications/models/response-display-record.model";
import {FundingNodeRef} from "../../../finance/models/funding-node-ref.model";

@Injectable(
  {providedIn: 'root'}
)
export class CartService {
  public cart: Cart = new Cart();
  public currentUser: CurrentUserProfile;
  public orderRequests: Array<OrderDTO> = [];
  public submittedOrders: Array<OrderDTO> = [];
  public userSellerAccount: UserSellerAccount = new UserSellerAccount();
  public selectedGroup: SellerGroup = new SellerGroup();
  public selectedGroupItemsMap: Map<number, CartItem>;
  public selectedItem: CartItem = new CartItem();
  public refreshCartDataRequired$ = new BehaviorSubject<boolean>(false);

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private filterOn: FilterOnPipe,
              private notificationService: NotificationService,
              private cartApiService: CartApiService,
              private sellerApiService: SellerApiService,
              private orderApiService: ViewOrderApiService,
              private utilService: UtilService) {
    this.currentUser = this.loginService.getCurrentUser();
  }

  public addNewItemToCart(item: Catalog, quantity: number) {
    return this.cartApiService.addNewItemToCart(item, quantity)
      .pipe(tap(result => {
        this.cart = result;
        return;
      }));
  }

  public addNewItemToCartForAssemblage(item: Catalog, assemblageId: string, quantity: number) {
    return this.cartApiService.addNewItemToCartForAssemblage(item, quantity, assemblageId)
      .pipe(tap(result => {
        this.cart = result;
        return;
      }));
  }

  public addReplenishmentItemToCart(item) {
    return this.cartApiService.addReplenishmentItemToCart(item)
      .pipe(tap(result => {
        this.cart = result;
        return this.cart;
      }, error => {
        return;
      }));
  }

  public checkout(group){
    this.submittedOrders = [];
    return this.cartApiService.cartCheckout(group).pipe(tap(result => {
      this.orderRequests = result;
      return;
    }));
  }

  public getCart(application: string){
    return this.cartApiService.getCart(application).pipe(tap(result => {
      this.cart = new Cart(result);
      return;
    }));
  }

  public getFundingNodes() : Observable<FundingNodeRef[]> {
    return this.cartApiService.getFundingNodes();
  }

  public getFundingCommodityCodeRef(): Observable<CommodityCodeRef[]> {
    return this.cartApiService.getFundingCommodityCodeRef();
  }

  public getOrderRequests(){
    return this.orderRequests;
  }

  public getSubmittedOrders(){
    return this.submittedOrders;
  }

  public submitOrder(order, currentIndex){
    return this.orderApiService.submitOrder(order)
      .pipe(tap(result => {
        let messages = '';
        for (let i = 0; i < result.length; i++) {
          if (result[i].fundingExceptions && result[i].fundingExceptions.length > 0) {
            for (let j = 0; j < result[i].fundingExceptions.length; j++) {
              messages = messages + result[i].fundingExceptions[j] + (result[i].fundingExceptions[j].endsWith('.') ? ' ' : '. ');
            }
          } else {
            this.submittedOrders.push(result[i].order);
          }
        }
        if (this.utilService.isNullOrEmpty(messages) || this.submittedOrders.length > 0) {
          this.orderRequests.splice(currentIndex, 1);
          this.refreshCartDataRequired$.next(true);
        }
        return;
      }));
  }

  public moveToCart(cartItemId){
    return this.cartApiService.moveItemToActiveCart(cartItemId)
      .pipe(tap(result => {
        this.cart = new Cart(result);
        return;
    }));
  }

  public removeItemFromCart(cartItemId, application) {
    return this.cartApiService.removeItemFromCart(cartItemId, application)
      .pipe(tap(result => {
        this.cart = result;
        return;
    }));
  }

  public saveForLater(cartItemId){
    return this.cartApiService.moveItemToSaveForLater(cartItemId)
      .pipe(tap(result => {
      this.cart = new Cart(result);
      return;
    }));
  }

  public updateFund(cartItemId, fundNodeId ){
    return this.cartApiService.updateItemFund(cartItemId, fundNodeId)
      .pipe(tap(result => {
        return result;
      }));
  }

  public updateIsNonSubmitOrder(cartItemId: string, isNonSubmitOrder: boolean) {
    return this.cartApiService.updateIsNonSubmitOrder(cartItemId, isNonSubmitOrder)
      .pipe(tap(result => {
        return result;
      }));
  }

  public updateQuantity(cartItemId, quantity ){
    return this.cartApiService.updateItemQuantity(cartItemId, quantity)
      .pipe(tap(result => {
        return result;
      }));
  }

  public validateCartItems(sellerGroup): Observable<SellerGroup>{
    return this.cartApiService.validateCartItems(sellerGroup);
  }

  public getAdviceCodes(){
    return this.cartApiService.getAdviceCodes();
  }

  public getDemandCodes(){
    return this.cartApiService.getDemandCodes();
  }

  public getPriorityCodesByDesignator(designator: string){
    return this.cartApiService.getPriorityCodesByDesignator(designator);
  }

  public getSignalCodes() {
    return this.cartApiService.getSignalCodes();
  }

  public getMediaStatusCodes() {
    return this.cartApiService.getMediaStatusCodes();
  }

  public getDistributionCodes() {
    return this.cartApiService.getDistributionCodes();
  }

  public updateCartItemPrice(cartItemId, price ){
    return this.cartApiService.updateCartItemPrice(cartItemId, price)
      .pipe(tap(result => {
        return result;
      }));
  }

  public updateCartItem(cartItem: CartItem){
    return this.cartApiService.updateCartItem(cartItem)
      .pipe(tap(result => {
        return result;
      }));
  }

  public getUserSellerAccountNumber(sellerId: string): Observable<UserSellerAccount>{
    return this.sellerApiService.getUserSellerAccountNumber(sellerId);
  }

  public getAssignableCartUsers(): Observable<CurrentUserBtRef>{
    return this.cartApiService.getAssignableCartUsers();
  }

  public saveAssignedUserToCart(sellerId: String, application: String, assignedUserRef: CurrentUserBtRef) {
    return this.cartApiService.saveAssignedUserToCart(sellerId, application, assignedUserRef);
  }


  public getNonCatalogPurchaseSearchResults(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.cartApiService.getNonCatalogPurchaseSearchResults(searchInput);
  }

  public getIsCartLocked(group: SellerGroup) {
    let isCartLocked = true;
    if (group.assignedSellerGroupCartUser?.pkiDn == this.currentUser.profile.pkiDn ||
      !group.assignedSellerGroupCartUser) {
      isCartLocked = false;
    }
    return isCartLocked;
  }
}
