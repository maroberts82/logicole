import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {BuyerSellerAccountDTO} from '../../models/buyer-seller-account-dto.model';
import {AuthenticationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {Seller} from '@lc-seller-models';
import {SellerLocation} from '../../../fulfillment/models/seller-location.model';
import {SellerCallNumber} from '../../../fulfillment/models/seller-call-number.model';
import {BuyerSellerAccount} from '../../models/BuyerSellerAccount';
import {OrganizationSellerAccountNumber} from '../../models/OrganizationSellerAccountNumber';
import { UserSellerAccount } from 'app/home/fulfillment/models/user-seller-account.model';

@Injectable({
  providedIn: 'root'
})
export class SellerApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SELLER_API, logger, http, authenticationService, loaderService);
  }

  public getPrimeVendorListByBuyerOrganizationId(id: string) {
    return this.get('getPrimeVendorListByBuyerOrganizationId?Id=' + id);
  }

  public getSellerAccountsByUserProfileId(userProfileId: string) {
    return this.get('getSellerAccountsByUserProfileId?userProfileId=' + userProfileId);
  }

  public getSellerAccount(id: string) {
    return this.get('getSellerAccount?accountId=' + id);
  }

  public getInternalSellerList() {
    return this.get('getInternalSellerList');
  }

  public getSellerDTOList(): Observable<Seller[]> {
    return this.get('getSellerList');
  }

  public getAllSellers() {
    return this.get(`getAllSellers`);
  }

  public getSellersForNewAccount(organizationId: string) {
    return this.get('getSellersForNewAccount?organizationId=' + organizationId);
  }

  public getSellerList(externalIndicator: boolean) {
    return this.get(`getSellerList?externalIndicator=${externalIndicator}`);
  }

  public getSellerListByType(type: string) {
    return this.get('getSellerListByType?sellerType=' + type);
  }

  public getSellerListByTypes(types: string[]) {
    return this.post('getSellerListByTypes', types);
  }

  public getSellerById(id: string): Observable<Seller> {
    return this.get('getSellerById?sellerId=' + id);
  }

  public getSellerLocationsBySellerId(id: string): Observable<SellerLocation[]> {
    return this.get('getSellerLocationsBySellerId?sellerId=' + id);
  }

  public saveLocation(location: SellerLocation): Observable<SellerLocation[]> {
    return this.post('saveSellerLocation', location);
  }

  public deleteSellerLocation(locationId: string): Observable<SellerLocation[]> {
    return this.get('deleteSellerLocation?sellerId=' + locationId);
  }

  public saveNewSeller(seller: Seller): Observable<Seller> {
    return this.post('saveNewSeller', seller);
  }

  public save(seller: Seller): Observable<Seller> {
    return this.post('save', seller);
  }

  public getBuyerSellerAccountListBySellerId(sellerName: string) {
    return this.get('getBuyerSellerAccountListBySellerId?Id=' + sellerName);
  }

  public saveBuyerSellerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return this.post('saveBuyerSellerAccount', buyerAccount);
  }

  public getSellerTypes() {
    return this.get('getSellerTypes');
  }

  public getSellerForOrganizationIdentifier(orgId: string) {
    return this.get('getSellerForOrganizationIdentifier?organizationId=' + orgId);
  }

  public getSellerTypeOrderConfiguration(type: string) {
    return this.get('getSellerTypeOrderConfiguration?type=' + type);
  }

  public getCallNumber(sellerId: string): Observable<SellerCallNumber> {
    return this.get('getCallNumber?sellerId=' + sellerId);
  }

  public getBuyerSellerAccountBySellerAndBuyerId(buyerId: string, sellerId: string): Observable<BuyerSellerAccount> {
    return this.get('getBuyerSellerAccountBySellerAndBuyerId?buyerId='+ buyerId + '&sellerId=' + sellerId);
  }

  public getOrganizationSellerAccountNumber(sellerId: string): Observable<OrganizationSellerAccountNumber> {
    return this.get('getOrganizationSellerAccountNumber?sellerId=' + sellerId);
  }

  public saveOrganizationSellerAccountNumber(organizationSellerAccountNumber: OrganizationSellerAccountNumber) {
    return this.post('saveOrganizationSellerAccountNumber', organizationSellerAccountNumber);
  }

  public getUserSellerAccountNumber(sellerId: string): Observable<UserSellerAccount> {
    return this.get('getUserSellerAccountNumber?sellerId=' + sellerId);
  }

  public saveUserSellerAccount(userSellerAccount: UserSellerAccount) {
    return this.post('saveUserSellerAccount', userSellerAccount);
  }
}
