import {ManifestDetail} from './manifest-detail.model';

export class PutAway {
  public id: string;
  public buyerRef: any;
  public createdBy: string;
  public createdDate: Date;
  public enterpriseProductIdentifier: string;
  public inventoryOwnerId: string;
  public inventoryRecordId: string;
  public itemDescription: string;
  public manifestItems: Array<ManifestDetail>;
  public packageUnitDescription: string;
  public queuedForPutQty: number;
  public receiptId: string;
  public unitPrice: number;

  // PT Only
  public createdDateFormatted: string;

  constructor(obj?: PutAway) {
    this.id = obj && obj.id || '';
    this.buyerRef = obj && obj.buyerRef || null;
    this.createdBy = obj && obj.createdBy || '';
    this.createdDate = obj && obj.createdDate || null;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.inventoryOwnerId = obj && obj.inventoryOwnerId || '';
    this.inventoryRecordId = obj && obj.inventoryRecordId || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.manifestItems = obj && obj.manifestItems || [];
    this.packageUnitDescription = obj && obj.packageUnitDescription || '';
    this.queuedForPutQty = obj && obj.queuedForPutQty || null;
    this.receiptId = obj && obj.receiptId || '';
    this.unitPrice = obj && obj.unitPrice || null;
    this.createdDateFormatted = obj && obj.createdDateFormatted || '';
  }
}
