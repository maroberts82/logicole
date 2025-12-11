import { Injectable } from '@angular/core';
import {BuyerSellerAccountDTO} from '../../models/buyer-seller-account-dto.model';
import {Observable, of} from 'rxjs';
import {Seller} from '@lc-seller-models';

@Injectable()
export class SellerApiServiceMock {

  public getPrimeVendorListByBuyerOrganizationId(id: string) {
    return of([new BuyerSellerAccountDTO()]);
  }

  public getSellerAccountsByUserProfileId(userProfileId: string) {
    return of(new Seller());
  }

  public getSellerAccount(id: string) {
    return of(new BuyerSellerAccountDTO());
  }

  public getInternalSellerList() {
    return of([new Seller()]);
  }

  public getSellersForNewAccount() {
    return of([new Seller()]);
  }

  public getSellerDTOList(): Observable<Seller[]> {
    return of([new Seller()]);
  }

  public getAllSellers() {
    return of([new Seller()]);
  }

  public getSellerList() {
    return of([new Seller()]);
  }

  public getSellerById(id: string) {
    return of(new Seller());
  }

  public getSellerListByType(id: string) {
    return of([new Seller()]);
  }

  public getBuyerSellerAccountListBySellerId(sellerName: string) {
    return of([new BuyerSellerAccountDTO()]);
  }

  public saveBuyerSellerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return of(new BuyerSellerAccountDTO());
  }
}
