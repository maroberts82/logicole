import {ReplenishmentRecord} from './replenishment-record.model';
import {DueOut} from '../../../fulfillment/models/dueout.model';
import {BuyerRef} from '../../models/buyer-ref.model';
import {CatalogPurchase} from '../../models/catalog-purchase.model';
import {AdviceCodeRef} from "./advice-code-ref.model";
import {DemandCodeRef} from "./demand-code-ref.model";
import {PriorityCodeRef} from "./priority-code-ref.model";
import {SignalCodeRef} from "./signal-code-ref.model";
import {MediaStatusCodeRef} from "./media-status-code-ref.model";
import {DistributionCodeRef} from './distribution-code-ref.model';

export class CartItem {
  public id: string;
  public addedDate: Date;
  public addedBy: any;
  public buyerRef: BuyerRef;
  public cartPrice: number;
  public assignedUserRef: any;
  public delayedDeliveryDate: string;
  public deliveryType: string;
  public dueOut: DueOut;
  public fundingNodeId: string;
  public isHoldingOrder: boolean;
  public isEmergencyOrder: boolean;
  public isInCart: boolean;
  public isNonSubmitOrder: boolean;
  public isPassThroughItem: boolean;
  public isReplenishmentItem: boolean;
  public isFreeBuyItem: boolean;
  public quantity: number;
  public changedQuantity: number;
  public quantityRequested: number;
  public requiredDeliveryDate: Date;
  public replenishmentRecords: Array<ReplenishmentRecord>;
  public specialHandling: string;
  public catalogPurchase: CatalogPurchase;
  public specialOptions: string;

  public adviceCodeRef: AdviceCodeRef;
  public demandCodeRef: DemandCodeRef;
  public priorityCodeRef: PriorityCodeRef;
  public projectCode: string;
  public distributionCodeRef: DistributionCodeRef;
  public signalCodeRef: SignalCodeRef;
  public mediaStatusCodeRef: MediaStatusCodeRef;
  public supplementalAddress: string;

  // PT only
  public changedPrice: number;
  public itemSelected: boolean = true;

  constructor(obj?: CartItem) {
    this.id = obj && obj.id || '';
    this.addedDate = obj && obj.addedDate || null;
    this.addedBy = obj && obj.addedBy || null;
    this.buyerRef = obj && obj.buyerRef || null;
    this.cartPrice = obj && obj.cartPrice || 0;
    this.assignedUserRef = obj && obj.assignedUserRef || {};
    this.delayedDeliveryDate = obj && obj.delayedDeliveryDate || '';
    this.deliveryType = obj && obj.deliveryType || '';
    this.dueOut = obj && obj.dueOut || null;
    this.fundingNodeId = obj && obj.fundingNodeId || '';
    this.isHoldingOrder = obj && obj.isHoldingOrder || false;
    this.isEmergencyOrder = obj && obj.isEmergencyOrder || false;
    this.isInCart = obj && obj.isInCart || false;
    this.isNonSubmitOrder = obj && obj.isNonSubmitOrder || false;
    this.isPassThroughItem = obj && obj.isPassThroughItem || false;
    this.isReplenishmentItem = obj && obj.isReplenishmentItem || false;
    this.isFreeBuyItem = obj && obj.isFreeBuyItem || false;
    this.quantity = obj && obj.quantity || 0;
    this.quantityRequested = obj && obj.quantityRequested || 0;
    this.requiredDeliveryDate = obj && obj.requiredDeliveryDate || null;
    this.replenishmentRecords = obj && obj.replenishmentRecords || [];
    this.specialHandling = obj && obj.specialHandling || '';
    this.catalogPurchase = obj && obj.catalogPurchase || null;
    this.specialOptions = obj && obj.specialOptions || '';
    this.adviceCodeRef = obj && obj.adviceCodeRef;
    this.demandCodeRef = obj && obj.demandCodeRef;
    this.priorityCodeRef = obj && obj.priorityCodeRef;
    this.projectCode = obj && obj.projectCode;
    this.distributionCodeRef = obj && obj.distributionCodeRef;
    this.supplementalAddress = obj && obj.supplementalAddress || null;
    this.mediaStatusCodeRef = obj && obj.mediaStatusCodeRef;
    this.signalCodeRef = obj && obj.signalCodeRef;
  }
}
