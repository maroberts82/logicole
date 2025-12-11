import {InvStratificationRef} from './inv-stratification-ref.model';

export class InvAccountabilityLog {
  public id: string;
  public accountabilityType: string;
  public accountabilityCode: string;
  public description: string;
  public reasonCode: string;
  public inventoryRecordRefId: string;
  public itemLocationId: string;
  public storageRecordId: string;
  public quantity: number;
  public externalDocnum: string;
  public comments: string;
  public stratificationRef: InvStratificationRef;
  public lotNumber: string;
  public expirationDate: Date;
  public manufacturerDate: Date;
  // TODO change to PackageUnit
  public unitOfInventory: string;
  public unitOfInventoryPrice: number;
  public unitOfInventoryQty: number;
  public commodityType: string;
  public createdDate: string;
  public createdBy: string;
  public customerReturnReason: string;

  constructor(obj?: any);
  constructor(obj: InvAccountabilityLog) {
    this.id = obj && obj.id || null;
    this.accountabilityType = obj && obj.accountabilityType || null;
    this.accountabilityCode = obj && obj.accountabilityCode || null;
    this.description = obj && obj.description || null;
    this.reasonCode = obj && obj.reasonCode || null;
    this.inventoryRecordRefId = obj && obj.inventoryRecordRefId || null;
    this.itemLocationId = obj && obj.itemLocationId || null;
    this.storageRecordId = obj && obj.storageRecordId || null;
    this.quantity = obj && obj.quantity || 0;
    this.externalDocnum = obj && obj.externalDocnum || null;
    this.comments = obj && obj.comments || null;
    if (obj && obj.stratificationRef) {
      this.stratificationRef = new InvStratificationRef(obj.stratificationRef);
    } else {
      this.stratificationRef = new InvStratificationRef();
    }
    this.lotNumber = obj && obj.lotNumber || null;
    if (obj && obj.expirationDate) {
      this.expirationDate = new Date(obj.expirationDate);
    } else {
      this.expirationDate = null;
    }
    if (obj && obj.manufacturerDate) {
      this.manufacturerDate = new Date(obj.manufacturerDate);
    } else {
      this.manufacturerDate = null;
    }
    this.unitOfInventory = obj && obj.unitOfInventory || null;
    this.unitOfInventoryPrice = obj && obj.unitOfInventoryPrice || 0;
    this.unitOfInventoryQty = obj && obj.unitOfInventoryQty || 0;
    this.commodityType = obj && obj.commodityType || null;
    this.createdDate = obj && obj.createdDate || null;
    this.createdBy = obj && obj.createdBy || null;
    this.customerReturnReason = obj && obj.customerReturnReason || null;
  }
}
