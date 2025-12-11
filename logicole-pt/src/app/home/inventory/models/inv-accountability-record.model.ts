import {InvReturnCustomerNodeRef} from './inv-return-customer-node-ref.model';
import {InvStratificationRef} from './inv-stratification-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class InvAccountabilityRecord {
  public inventoryRecordId: string;
  public storageRecordId: string;
  public fromItemLocationId: string;
  public fromStratificationRef: InvStratificationRef;
  public lotNumber: string;
  public expirationDate: Date;
  public manufacturerDate: Date;
  public gainTypeId: string;
  public lossTypeId: string;
  public quantity: number;
  public externalDocument: string;
  public comments: string;
  public transportRequired: boolean;
  public returnCustomerNodeRef: OrganizationRef;
  public destructMethodId: string;
  public transferToStratificationRef: InvStratificationRef;
  public transferToStorageAreaId: string;
  public transferToLocationId: string;
  public issueCustomerCredit: boolean;
  public reduceCustomerDemand: boolean;
  public updateCustomerLocationBalance: boolean;
  public customerReturnReason: string;
  public issueQuantity: number;
  public recordDemand: boolean;
  public freeIssue: boolean;


  constructor(obj?: any);
  constructor(obj: InvAccountabilityRecord) {
    this.inventoryRecordId = obj && obj.inventoryRecordId || null;
    this.storageRecordId = obj && obj.storageRecordId || null;
    this.fromItemLocationId = obj && obj.fromItemLocationId || null;
    if (obj && obj.fromStratificationRef) {
      this.fromStratificationRef = new InvStratificationRef(obj.fromStratificationRef);
    } else {
      this.fromStratificationRef = new InvStratificationRef();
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
    this.gainTypeId = obj && obj.gainTypeId || null;
    this.lossTypeId = obj && obj.lossTypeId || null;
    this.quantity = obj && obj.quantity || 0;
    this.externalDocument = obj && obj.externalDocument || null;
    this.comments = obj && obj.comments || null;
    this.transportRequired = obj && obj.transportRequired || false;
    this.returnCustomerNodeRef = obj && obj.returnCustomerNodeRef || null;
    this.destructMethodId = obj && obj.destructMethodId || null;
    if (obj && obj.transferToStratificationRef) {
      this.transferToStratificationRef = new InvStratificationRef(obj.transferToStratificationRef);
    } else {
      this.transferToStratificationRef = new InvStratificationRef();
    }
    this.transferToStorageAreaId = obj && obj.transferToStorageAreaId || null;
    this.transferToLocationId = obj && obj.transferToLocationId || null;
    this.issueCustomerCredit = obj && obj.issueCustomerCredit || false;
    this.reduceCustomerDemand = obj && obj.reduceCustomerDemand || false;
    this.updateCustomerLocationBalance = obj && obj.updateCustomerLocationBalance || false;
    this.customerReturnReason = obj && obj.customerReturnReason || null;
    this.issueQuantity = obj?.issueQuantity ?? null;
    this.recordDemand = obj?.recordDemand ?? false;
    this.freeIssue = obj?.freeIssue ?? false;
  }
}
