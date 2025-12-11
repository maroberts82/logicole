import {Seller} from '@lc-seller-models';
import {Note} from '@lc-app-models';
import {Buyer, BuyerShippingAddress} from '@lc-buyer-models';
import {SellerTypeOrderConfiguration} from '../../../fulfillment/models/seller-type-order-configuration.model';
import {OrderItemRef} from './order-item-ref.model';
import {PurchaseCardRef} from '../../../finance/models/purchase-card-ref.model';
import { FundingNodeRef } from 'app/home/finance/models/funding-node-ref.model';

export class OrderInformation {
  public id: string;
  public orderIdentifier: string;
  public buyer: Buyer;
  public callNumber: string;
  public ecatCallNumber: string;
  public contractNumber: string;
  public vendorReferenceNumber: string;
  public isStandingOrder: boolean;
  public contractExpirationDate: Date;
  public createdBy: any;
  public createdDate: Date;
  public datePlaced: Date;
  public dateReceived: Date;
  public dateCancelled: Date;
  public delayedDeliveryDate: Date;
  public requiredDeliveryDate: Date;
  public deliveryMethod: any;
  public fiscalYear: string;
  public fundingNodeRef: any;
  public isNonSubmitOrder: boolean;
  public isEmergencyOrder: boolean;
  public isCreditOrder: boolean;
  public isHoldingOrder: boolean;
  public seller: Seller;
  public sellerTypeOrderConfiguration: SellerTypeOrderConfiguration;
  public shippingAddress: BuyerShippingAddress;
  public shippingAddressList: Array<any>;
  public orderItemRefs: Array<OrderItemRef>;
  public primeVendorDelayedDelivery: any;
  public notes: Array<Note> = [];
  public shippingHandling: number;
  public exceptions: Array<string>;
  public purchaseCards: any[];
  public purchaseCardRef: PurchaseCardRef;
  public shippingFundingNodeRef: FundingNodeRef;


  // PT Only
  public totalCost: number;
  public totalItems: number;
  public orderStatus: string;

  constructor(obj?: OrderInformation) {
    this.id = obj && obj.id;
    this.orderIdentifier = obj && obj.orderIdentifier;
    this.buyer = obj && obj.buyer;
    this.callNumber = obj && obj.callNumber;
    this.ecatCallNumber = obj && obj.ecatCallNumber;
    this.contractNumber = obj && obj.contractNumber;
    this.vendorReferenceNumber = obj && obj.vendorReferenceNumber;
    this.isStandingOrder = obj && obj.isStandingOrder || false;
    this.contractExpirationDate = obj && obj.contractExpirationDate;
    this.createdBy = obj && obj.createdBy;
    this.createdDate = obj && obj.createdDate;
    this.datePlaced = obj && obj.datePlaced;
    this.dateReceived = obj && obj.dateReceived;
    this.dateCancelled = obj && obj.dateCancelled;
    this.delayedDeliveryDate = obj && obj.delayedDeliveryDate;
    this.deliveryMethod = obj && obj.deliveryMethod;
    this.fiscalYear = obj && obj.fiscalYear;
    this.fundingNodeRef = obj && obj.fundingNodeRef;
    this.isNonSubmitOrder = obj && obj.isNonSubmitOrder || false;
    this.isEmergencyOrder = obj && obj.isEmergencyOrder || false;
    this.isCreditOrder = obj && obj.isCreditOrder || false;
    this.isHoldingOrder = obj && obj.isHoldingOrder || false;
    this.seller = obj && obj.seller;
    this.sellerTypeOrderConfiguration = obj && obj.sellerTypeOrderConfiguration || new SellerTypeOrderConfiguration();
    this.shippingAddress = obj && obj.shippingAddress;
    this.shippingAddressList = obj && obj.shippingAddressList || [];
    this.notes = obj && obj.notes || [];
    this.shippingHandling = obj && obj.shippingHandling || 0;
    this.orderItemRefs = obj && obj.orderItemRefs || [];
    this.exceptions = obj && obj.exceptions || [];
    this.purchaseCards = obj && obj.purchaseCards || [];
    this.purchaseCardRef = obj && obj.purchaseCardRef;
    this.shippingFundingNodeRef = obj && obj.shippingFundingNodeRef;

  }
}
