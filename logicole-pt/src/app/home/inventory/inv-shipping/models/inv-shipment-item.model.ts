export class InvShipmentItem {
  public id: string;
  public itemId: string;
  public itemDescription: string;
  public quantity: number;
  public unitOfSale: string;
  public documentNumber: string;
  public isHazardous: boolean;
  public requiresSignatureTally: boolean;
  public isRefrigerated: boolean;
  public isFrozen: boolean;

  constructor(obj?: InvShipmentItem) {
    this.id = obj && obj.id || '';
    this.itemId = obj && obj.itemId || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.quantity = obj && obj.quantity || 0;
    this.unitOfSale = obj && obj.unitOfSale || '';
    this.documentNumber = obj && obj.documentNumber || '';
    this.isHazardous = obj && obj.isHazardous || false;
    this.requiresSignatureTally = obj && obj.requiresSignatureTally || false;
    this.isRefrigerated = obj && obj.isRefrigerated || false;
    this.isFrozen = obj && obj.isFrozen || false;
  }
}
