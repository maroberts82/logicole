import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../../services/api.service';
import {Buyer, BuyerShippingAddress} from '@lc-buyer-models';
import {LoaderService} from '../../../../../services/loader.service';
import {BuyerSellerAccountDTO} from '../../../../order/models/buyer-seller-account-dto.model';
import {AuthenticationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {FundingNode} from '../../../../finance/models/funding-node.model';
import {ProcessingBalance} from '../../../../finance/models/processing-balance.model';
import {FundingNodeChild} from '../../../../finance/models/funding-node-child.model';

@Injectable(
  {providedIn: 'root'}
)
export class BuyerApiService extends ApiService{

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.BUYER_API, logger, http, authenticationService, loaderService);
  }

  public getMyBuyerList() {
    return this.get('getMyBuyerList');
  }

  public getBuyerById(id: string) {
    return this.get('getBuyerById?id=' + id);
  }

  public getBuyerAuthorizedNodes(id: string) {
    return this.get('getBuyerAuthorizedNodes?id=' + id);
  }

  public saveBuyer(buyer: Buyer) {
    return this.post('saveBuyer', buyer);
  }

  public deleteBuyer(id: string) {
    return this.get('deleteBuyer?id=' + id);
  }

  public getBuyerSellerAccountList() {
    return this.get('getBuyerSellerAccountList');
  }

  public getBuyerSellerAccountListForOrganization(organizationId: string) {
    return this.get('getBuyerSellerAccountListForOrganization?organizationId=' + organizationId);
  }

  public saveBuyerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return this.post('saveBuyerSellerAccount', buyerAccount);
  }

  public checkOkToSaveBuyerSellerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return this.post('checkOkToSaveBuyerSellerAccount', buyerAccount);
  }

  public deleteBuyerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return this.post('deleteBuyerSellerAccount', buyerAccount);
  }

  public getBuyerForOrganization(organizationId: string): Observable<Buyer> {
    return this.get('getBuyerForOrganization?organizationId=' + organizationId);
  }

  public saveBuyersShippingAddress(address: BuyerShippingAddress){
    return this.post('saveBuyersShippingAddress', address);
  }

  public getFundingNodesByOrgAndBuyer(orgId: string, buyerId: string): Observable<Array<FundingNode>> {
    return this.get('getFundingNodesByOrgAndBuyer?orgId=' + orgId + '&buyerId=' + buyerId);
  }

  public createFundingNodeChild(id: string, childNode: FundingNodeChild): Observable<ProcessingBalance> {
    return this.post(`createFundingNodeChild?id=` + id, childNode);
  }
}
