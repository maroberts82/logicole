import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {Buyer} from '@lc-buyer-models';
import {BuyerSellerAccountDTO} from '../../../../order/models/buyer-seller-account-dto.model';
import {BuyerSellerAccountSaveAttemptResponse} from '../../../../order/models/buyer-seller-account-save-attempt-response';
import {AuthorizedNode} from '../../../../finance/models/authorized-node.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {ProcessingBalance} from '../../../../finance/models/processing-balance.model';
import {FundingNode} from '../../../../finance/models/funding-node.model';
import {FundingNodeChild} from '../../../../finance/models/funding-node-child.model';

export class BuyerApiServiceMock {

  constructor() {
  }

  public getMyBuyerList() {
    return of([new Buyer()]);
  }

  public getBuyerById(id: string) {
    return of(new Buyer());
  }

  public getBuyerAuthorizedNodes(id: string) {
    const authorizedNode: AuthorizedNode = new AuthorizedNode();
    authorizedNode.fundingNodeRef = new FundingNodeRef();
    authorizedNode.fundingNodeRef.id = '';
    authorizedNode.processingBalance = new ProcessingBalance();
    return of([authorizedNode]);
  }

  public saveBuyer(buyer: Buyer) {
    return of(new Buyer());
  }

  public deleteBuyer(id: string) {
    return of(new Buyer());
  }

  public getBuyerSellerAccountListByBuyerId(buyerId: string) {
    return of([new BuyerSellerAccountDTO()]);
  }

  public saveBuyerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return of(new BuyerSellerAccountDTO());
  }

  public checkOkToSaveBuyerSellerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return of(new BuyerSellerAccountSaveAttemptResponse());
  }

  public deleteBuyerAccount(buyerAccount: BuyerSellerAccountDTO) {
    return of(new BuyerSellerAccountDTO());
  }

  public getBuyerForCurrentOrganization(): Observable<Buyer> {
    return of(new Buyer());
  }

  public createChildNode(id: string, childNode: FundingNodeChild): Observable<ProcessingBalance> {
    return of();
  }

  public getFundingNodesByOrgAndBuyer(orgId: string, buyerId: string): Observable<Array<FundingNode>> {
    return of([]);
  }
}
