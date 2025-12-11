import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ListApiService} from './list-api.service';
import {CartService} from '../../cart/services/cart.service';
import {WishlistApiService} from './wishlist-api.service';
import {Wishlist} from '../models/wishlist.model';
import {WishlistItem} from '../models/wishlist-item.model';
import {LoginService, NotificationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {CurrentUserProfile} from '@lc-app-models';
import {map, tap} from 'rxjs/operators';
import {Cart} from '../../cart/models/cart.model';
import { Catalog } from 'app/home/catalog/models/catalog.model';
import {CatalogOrderDeprecated} from '../../../catalog/models/catalog-order-deprecated.model';

@Injectable(
  {providedIn: 'root'}
)
export class ListService {

  public isPrivateList: boolean = true;
  public currentUser: CurrentUserProfile;
  public wishLists: Wishlist[] = [];

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private cartService: CartService,
              private listApiService: ListApiService,
              private wishlistApiService: WishlistApiService,
              private notificationService: NotificationService) {
    this.currentUser = this.loginService.getCurrentUser();
  }

  // public addToWishlist(listId: string, customerItemSourcing: Catalog) {
  public addToWishlist(listId: string, customerItemSourcing: CatalogOrderDeprecated) {
    const wishlistItem: WishlistItem = new WishlistItem();
    wishlistItem.productDescription = customerItemSourcing.itemSummary.longItemDescription;
    wishlistItem.sellerName = customerItemSourcing.sellerRef.sellerName;
    wishlistItem.quantity = customerItemSourcing.sellerPackageQuantity;
    wishlistItem.packageUnitDescription = customerItemSourcing.itemPackaging.packageUnitDescription;
    wishlistItem.price = customerItemSourcing.price;
    wishlistItem.enterpriseProductIdentifier = customerItemSourcing.enterpriseProductIdentifier;
    wishlistItem.customerItemSourcingId = customerItemSourcing.id;

    return this.wishlistApiService.addItemToWishlist(listId, wishlistItem);
  }

  public saveWishlist(name: string): Observable<Wishlist> {
    const wishlist: Wishlist = new Wishlist();
    wishlist.name = name;

    if (this.isPrivateList) {
      wishlist.userIdentifier = this.loginService.getCurrentUserProfileId();
    }
    return this.wishlistApiService.saveWishlist(wishlist);
  }

  public getWishLists(): Observable<Wishlist[]> {
    return this.wishlistApiService.getWishLists()
      .pipe(map(result => {
        this.wishLists = result;
        return this.wishLists;
    }));
  }

  public moveItemToWishlist(listId: string, newListId: string, customerItemSourcingId: string) {
    return this.wishlistApiService.moveItemToWishlist(listId, newListId, customerItemSourcingId);
  }

  public removeItemFromWishlist(listId: string, customerItemSourcingId: string) {
    return this.wishlistApiService.removeItemFromWishlist(listId, customerItemSourcingId);
  }

  public getPassThroughItemsList() {
    return this.listApiService.getPassThroughItemsList();
  }
}
