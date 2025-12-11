import {InvShipmentItem} from './inv-shipment-item.model';
import {InvShipmentTrackingHistoryEvent} from './inv-shipment-tracking-history-event.model';

export class InvShipment {
  public shipmentDate: string;
  public trackingNumber: string;
  public shipperName: string;
  public shipFrom: string;
  public shipTo: string;
  public shipDesc: string;
  public shipStatus: string;
  public shipType: string;
  public shipCount: number;
  public shipmentDirection: string;
  public isHazardous: boolean;
  public requiresSignatureTally: boolean;
  public isRefrigerated: boolean;
  public isActive: boolean;
  public isFrozen: boolean;
  public shipmentItems: InvShipmentItem[];
  public trackingHistory: InvShipmentTrackingHistoryEvent[];

  constructor(obj?: InvShipment) {
    this.shipmentDate = obj && obj.shipmentDate || '';
    this.trackingNumber = obj && obj.trackingNumber || '';
    this.shipperName = obj && obj.shipperName || '';
    this.shipFrom = obj && obj.shipFrom || '';
    this.shipTo = obj && obj.shipTo || '';
    this.shipDesc = obj && obj.shipDesc || '';
    this.shipStatus = obj && obj.shipStatus || '';
    this.shipType = obj && obj.shipType || '';
    this.shipCount = obj && obj.shipCount || 0;
    this.shipmentDirection = obj && obj.shipmentDirection || '';
    this.isHazardous = obj && obj.isHazardous || false;
    this.requiresSignatureTally = obj && obj.requiresSignatureTally || false;
    this.isRefrigerated = obj && obj.isRefrigerated || false;
    this.isFrozen = obj && obj.isFrozen || false;
    this.isActive = obj && obj.isActive || false;

    if (obj && obj.shipmentItems) {
      this.shipmentItems = [];
      for (let i = 0; i < obj.shipmentItems.length; i++) {
        const newShipmentItem = new InvShipmentItem();
        newShipmentItem.id = obj.shipmentItems[i].id;
        newShipmentItem.itemId = obj.shipmentItems[i].itemId;
        newShipmentItem.itemDescription = obj.shipmentItems[i].itemDescription;
        newShipmentItem.quantity = obj.shipmentItems[i].quantity;
        newShipmentItem.unitOfSale = obj.shipmentItems[i].unitOfSale;
        newShipmentItem.documentNumber = obj.shipmentItems[i].documentNumber;
        newShipmentItem.isHazardous = obj.shipmentItems[i].isHazardous;
        newShipmentItem.requiresSignatureTally = obj.shipmentItems[i].requiresSignatureTally;
        newShipmentItem.isRefrigerated = obj.shipmentItems[i].isRefrigerated;
        newShipmentItem.isFrozen = obj.shipmentItems[i].isFrozen;
        this.shipmentItems.push(newShipmentItem);
      }
    } else {
      this.shipmentItems = [];
    }

    if (obj && obj.trackingHistory) {
      this.trackingHistory = [];
      for (let i = 0; i < obj.shipmentItems.length; i++) {
        const newTrackingHistory = new InvShipmentTrackingHistoryEvent();
        newTrackingHistory.id = obj.trackingHistory[i].id;
        newTrackingHistory.date = obj.trackingHistory[i].date;
        newTrackingHistory.status = obj.trackingHistory[i].status;
        newTrackingHistory.location = obj.trackingHistory[i].location;
      }
    } else {
      this.trackingHistory = [];
    }
  }
}
