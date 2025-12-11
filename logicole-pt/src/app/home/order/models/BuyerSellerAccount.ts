export class BuyerSellerAccount {
  public buyerId: string;
  public sellerId: string;
  public contractId: string;
  public minimumOrderValue: number;
  public maximumOrderValue: number;
  public url: string;
  public login: string;
  public submissionFormType: string;
  public customerAccountNumber: string;
  public locationId: string;
  public autoFulfillmentIndicator: boolean;
  public autoReceiptsIndicator: boolean;
  public userAccountNumber: string;

  constructor(obj?: BuyerSellerAccount) {
    this.buyerId = obj && obj.buyerId || null;
    this.sellerId = obj && obj.sellerId || null;
    this.contractId = obj && obj.contractId || null;
    this.autoFulfillmentIndicator = obj && obj.autoFulfillmentIndicator || false;
    this.autoReceiptsIndicator = obj && obj.autoReceiptsIndicator || true;
    this.minimumOrderValue = obj && obj.minimumOrderValue || null;
    this.maximumOrderValue = obj && obj.maximumOrderValue || null;
    this.url = obj && obj.url || null;
    this.login = obj && obj.login || null;
    this.submissionFormType = obj && obj.submissionFormType || null;
    this.customerAccountNumber = obj && obj.customerAccountNumber || null;
    this.locationId = obj && obj.locationId || null;
    this.userAccountNumber = obj && obj.userAccountNumber || null;
  }
}
