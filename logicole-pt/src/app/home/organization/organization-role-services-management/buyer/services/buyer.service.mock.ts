import {Observable, of} from 'rxjs';
import {Buyer, BuyerShippingAddress} from '@lc-buyer-models';
import {BuyerSellerAccountDTO} from '../../../../order/models/buyer-seller-account-dto.model';
import {AuthorizedNode} from '../../../../finance/models/authorized-node.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {ProcessingBalance} from '../../../../finance/models/processing-balance.model';
import {FundingNode} from '../../../../finance/models/funding-node.model';
import {FundingNodeChild} from '../../../../finance/models/funding-node-child.model';

export class BuyerServiceMock {

  public currentBuyer: Buyer = new Buyer();

  public associatedBuyerSellerAccounts: Array<BuyerSellerAccountDTO> = [];
  public acceptedDocumentTypes: Array<any> = [
    'Document Type 1',
    'Document Type 2'
  ];

  constructor() {
    this.currentBuyer = new Buyer();
    this.currentBuyer.description = 'TEST';
    this.currentBuyer.isVerifyOrders = false;
    this.currentBuyer.isAutoReceipts = true;
    this.currentBuyer.isIssueIndicator = false;
  }

  public resetStates() {}

  public getMyBuyerList(): Observable<Array<Buyer>> {
    return of([]);
  }

  public getBuyerById(accountId: string): Observable<Buyer> {
    return of(new Buyer());
  }

  public getBuyerForCurrentOrganization(): Observable<Buyer> {
    return of(new Buyer());
  }

  public getBuyerForOrganization(organizationId: string): Observable<Buyer> {
    return of(new Buyer());
  }

  public getExpenseCenters(): Observable<Array<AuthorizedNode>> {
    const authNode = new AuthorizedNode();
    authNode.fundingNodeRef = new FundingNodeRef();
    authNode.processingBalance = new ProcessingBalance();
    return of([authNode]);
  }

  public addBuyerContact(contact?: any) {

  }

  public removeContact(contactToRemove) {
  }

  public clearContacts() {
  }

  private verifyDefaultContactWasSet() {
  }

  public customerAuthorizedSuppliersFormIsValid() {
    return true;
  }

  public customerContactFormIsValid() {
    return true;
  }

  public verifyContactForm() {
    return true;
  }

  public setDefaultContact(contactToUpdate){
  }

  public saveContacts() {
  }
  public customerAddressFormIsValid() {
    return true;
  }

  public removeShippingAddress(addressToRemove: BuyerShippingAddress) {
  }

  public verifyShippingAddressForm() {
    return true;
  }

  public setPrimaryShippingAddress(addressToUpdate){
  }

  public clearShippingAddresses() {
  }

  public addBuyerShippingAddress(address?: any) {
  }

  public saveShippingAddresses() {
  }

  public convertState(abbrev: string) {
    return '';
  }


  public verifyAccountInformationForm() {
    return true;
  }
  public customerInformationFormIsValid() {
    return true;
  }

  public loadBuyerAccounts() {
  }

  public save() {
  }

  public saveNew() {
  }

  public delete() {
  }

  public shippingAddressClicked() {
  }
  public shippingAddressChanged() {
  }

  public deleteBuyerAccount(id: string) {
  }

  public verifyNewAccountInformationForm() {

  }

  public createChildNode(projectCenterId: string, newExpenseCenter: FundingNodeChild): Observable<ProcessingBalance> {
    return of();
  }

  public getProjectCenters(): Observable<Array<FundingNode>> {
    return of([]);
  }
}
