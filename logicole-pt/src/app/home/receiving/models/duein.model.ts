import {Catalog} from '../../catalog/models/catalog.model';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';
import {SellerRef} from '../../fulfillment/models/seller-ref.model';
import {ReplenishmentRecord} from '../../order/cart/models/replenishment-record.model';
import {InventoryStorageLocationRef} from '../../inventory/models/inventory-storage-location-ref.model';
import {InvRecordRef} from '../../inventory/models/inv-record-ref.model';
import {OrderInformationRef} from '../../order/view-orders/models/order-information-ref.model';
import {BuyerRef} from '../../order/models/buyer-ref.model';

export class DueIn {
  public id: string;
  public price: number;
  public createdDate: Date;
  public createdBy: string;
  public documentNumber: string;
  public quantity: number;
  public orderLineNumber: number;
  public fundingNodeRef: FundingNodeRef;
  public catalog: Catalog;
  public orderInformationRef: OrderInformationRef;
  public orderItemLineId: string;
  public buyerRef: BuyerRef;
  public sellerRef: SellerRef;
  public replenishmentRecord: ReplenishmentRecord;
  public inventoryLocationRefList: Array<InventoryStorageLocationRef>;
  public stratificationList: Array<InvRecordRef>;
  public hasHARAlerts: boolean;
  public alertForRestrictionAcknowledged: boolean;
  public callNumber: string;
  public processStatusList: string[];
  public isRestricted: boolean;
  public alertForHARAcknowledged: boolean;
  public hasRestrictionAlert: boolean;
  public isDeliveryListProcessed: boolean;


  // PT Only
  public createdDateFormatted: string;
  public selected: boolean;
  public dueoutQuantity: number; // Note: BT non-camelcase on 'dueout'

  constructor(obj?: DueIn) {
    this.id = obj && obj.id || '';
    this.price = obj && obj.price || null;
    this.createdDate = obj && obj.createdDate || null;
    this.createdBy = obj && obj.createdBy || '';
    this.documentNumber = obj && obj.documentNumber || '';
    this.quantity = obj && obj.quantity || null;
    this.orderLineNumber = obj && obj.orderLineNumber || null;
    this.fundingNodeRef = obj && obj.fundingNodeRef || null;
    this.catalog = obj && obj.catalog || null;
    this.orderInformationRef = obj && obj.orderInformationRef || null;
    this.orderItemLineId = obj && obj.orderItemLineId || '';
    this.buyerRef = obj && obj.buyerRef || null;
    this.sellerRef = obj && obj.sellerRef || null;
    this.replenishmentRecord = obj && obj.replenishmentRecord || null;
    this.inventoryLocationRefList = obj && obj.inventoryLocationRefList || [];
    this.stratificationList = obj && obj.stratificationList || [];
    this.hasHARAlerts = obj && obj.hasHARAlerts || false;
    this.alertForRestrictionAcknowledged = obj && obj.alertForRestrictionAcknowledged || false;
    this.createdDateFormatted = obj && obj.createdDateFormatted || '';
    this.callNumber = obj && obj.callNumber || '';
    this.selected = obj && obj.selected || false;
    this.processStatusList = obj && obj.processStatusList || [];
    this.isRestricted = obj && obj.isRestricted || false;
    this.alertForHARAcknowledged = obj && obj.alertForHARAcknowledged || false;
    this.hasRestrictionAlert = obj && obj.hasRestrictionAlert || false;
    this.dueoutQuantity = obj?.dueoutQuantity || 0;
    this.isDeliveryListProcessed = obj && obj.isDeliveryListProcessed;
  }
}
