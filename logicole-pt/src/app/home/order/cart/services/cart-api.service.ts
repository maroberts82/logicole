import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiService} from '../../../../services/api.service';
import {CartItem} from '../models/cart-item.model';
import {LoaderService} from '../../../../services/loader.service';
import {SellerGroup} from '../models/seller-group.model';
import {AuthenticationService} from '@lc-services/*';
import {Catalog} from 'app/home/catalog/models/catalog.model';
import {SearchInput} from '../../../../models/search-input.model';
import {CurrentUserBtRef} from 'app/common-components/lc-workflow/models/current-user-bt-ref.model';

@Injectable(
  {providedIn: 'root'}
)
export class CartApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CART_API, logger, http, authenticationService, loaderService);
  }

  public addNewItemToCart(item: Catalog, quantity: number) {
    return this.post('addNewItemToCart?quantity=' + quantity , item);
  }

  public addNewItemToCartForAssemblage(item: Catalog, quantity: number, assemblageId: string) {
    return this.post('addNewItemToCart?quantity=' + quantity + '&assemblageId=' + assemblageId , item);
  }

  public addReplenishmentItemToCart(item: CartItem) {
    return this.post('addReplenishmentItemToCart', item);
  }

  public cartCheckout(group: SellerGroup) {
    return this.post('cartCheckout', group);
  }

  public getFundingNodes() {
    return this.get('getFundingNodes');
  }

  public getCart(application: string) {
    return this.get('getCartByBuyerId?application=' + application);
  }

  public moveItemToActiveCart(cartItemId: string) {
    return this.get('moveItemToActiveCart?cartItemId=' + cartItemId);
  }

  public moveItemToSaveForLater(cartItemId: string) {
    return this.get('moveItemToSaveForLater?cartItemId=' + cartItemId);
  }

  public removeItemFromCart(cartItemId: string, application: string) {
    return this.get('removeItemFromCart?cartItemId=' + cartItemId + '&application=' + application);
  }

  public updateItemFund(cartItemId: string, fundNodeId: string) {
    return this.get('updateCartItemFund?cartItemId=' + cartItemId + '&fundNodeId=' + fundNodeId);
  }

  public updateIsNonSubmitOrder(cartItemId: string, isNonSubmitOrder: boolean) {
    return this.get('updateCartItemIsNonSubmitOrder?cartItemId=' + cartItemId + '&isNonSubmitOrder=' + isNonSubmitOrder);
  }

  public updateItemQuantity(cartItemId: string, quantity: number) {
    return this.get('updateCartItemQuantity?cartItemId=' + cartItemId + '&quantity=' + quantity);
  }

  public validateCartItems(sellerGroup: SellerGroup) {
    return this.post('validateCartItems', sellerGroup);
  }

  public getAdviceCodes() {
    return this.get('getAdviceCodes');
  }

  public getDemandCodes() {
    return this.get('getDemandCodes');
  }

  public getPriorityCodesByDesignator(designator: string) {
    return this.get('getPriorityCodesByDesignator?designator=' + designator);
  }

  public getSignalCodes() {
    return this.get('getSignalCodes');
  }

  public getMediaStatusCodes() {
    return this.get('getMediaStatusCodes');
  }

  public getDistributionCodes() {
    return this.get('getDistributionCodes');
  }

  public updateCartItemPrice(cartItemId: string, price: number) {
    return this.post('updateCartItemPrice?cartItemId=' + cartItemId, price);
  }

  public updateCartItem(cartItem: CartItem){
    return this.post('updateCartItem', cartItem);
  }

  public getCatalogSearch(searchInput: SearchInput) {
    return this.post('getCatalogPurchaseSearchResults', searchInput);
  }

  public getAssignableCartUsers(){
    return this.get('getAssignableCartUsers');
  }

  public saveAssignedUserToCart(sellerId: String, application: String, assignedUserRef: CurrentUserBtRef) {
     return this.post('saveAssignedUserToCart?sellerId=' + sellerId + '&application=' + application, assignedUserRef);
  }

  public getNonCatalogPurchaseSearchResults(searchInput: SearchInput) {
    return this.post('getNonCatalogPurchaseSearchResults', searchInput);
  }

  public getFundingCommodityCodeRef() {
    return this.get('getFundingCommodityCodeRef');
  }
}
