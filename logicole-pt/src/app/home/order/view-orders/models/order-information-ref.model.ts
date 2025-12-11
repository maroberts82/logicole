import {SellerRef} from '../../../fulfillment/models/seller-ref.model';
import {BuyerRef} from '../../models/buyer-ref.model';
import {CurrentUserBtRef} from '../../../../common-components/lc-workflow/models/current-user-bt-ref.model';
import {FundingNodeRef} from '../../../finance/models/funding-node-ref.model';
import {PurchaseCardRef} from '../../../finance/models/purchase-card-ref.model';
import {BuyerShippingAddress} from '@lc-buyer-models';

export class OrderInformationRef {
  public id: string;
  public orderIdentifier: string;
  public callNumber: string;
  public ecatCallNumber: string;
  public contractNumber: string;
  public sellerRef: SellerRef;
  public buyerRef: BuyerRef;
  public createdBy: CurrentUserBtRef;
  public datePlaced: Date;
  public fundingNodeRef: FundingNodeRef;
  public purchaseCardRef: PurchaseCardRef;
  public shippingAddress: BuyerShippingAddress;
  public totalPrice: number;
  public orderStatus: string;
  public isStandingOrder: boolean;
  public vendorReferenceNumber: string;

  constructor(obj?: OrderInformationRef) {
    this.id = obj && obj.id;
    this.orderIdentifier = obj && obj.orderIdentifier;
    this.callNumber = obj && obj.callNumber;
    this.ecatCallNumber = obj && obj.ecatCallNumber;
    this.contractNumber = obj && obj.contractNumber;
    this.sellerRef = obj && obj.sellerRef;
    this.buyerRef = obj && obj.buyerRef;
    this.createdBy = obj && obj.createdBy;
    this.datePlaced = obj && obj.datePlaced;
    this.fundingNodeRef = obj && obj.fundingNodeRef;
    this.purchaseCardRef = obj && obj.purchaseCardRef;
    this.shippingAddress = obj && obj.shippingAddress;
    this.totalPrice = obj && obj.totalPrice;
    this.orderStatus = obj && obj.orderStatus;
    this.isStandingOrder = obj && obj.isStandingOrder;
    this.vendorReferenceNumber = obj && obj.vendorReferenceNumber;
  }
}




