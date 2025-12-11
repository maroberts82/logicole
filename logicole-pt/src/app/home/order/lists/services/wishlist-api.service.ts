import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {Wishlist} from '../models/wishlist.model';
import {WishlistItem} from '../models/wishlist-item.model';
import {AuthenticationService} from '@lc-services/*';

@Injectable(
  {providedIn: 'root'}
)
export class WishlistApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.WISHLIST_API, logger, http, authenticationService, loaderService);
  }

  public addItemToWishlist(listId: string, wishlistItem: WishlistItem) {
    return this.post(`addItemToWishlist?listId=${listId}`, wishlistItem);
  }

  public saveWishlist(wishlist: Wishlist) {
    return this.post('saveWishlist', wishlist);
  }

  public getWishLists() {
    return this.get('getWishLists');
  }

  public moveItemToWishlist(listId: string, newListId: string,  customerItemSourcingId: string) {
    return this.post('moveItemToWishlist?listId=' + listId + '&newListId=' + newListId + '&customerItemSourcingId=' + customerItemSourcingId, null);
  }

  public removeItemFromWishlist(listId: string, customerItemSourcingId: string) {
    return this.post('removeItemFromWishlist?listId=' + listId + '&customerItemSourcingId=' + customerItemSourcingId, null);
  }

}
