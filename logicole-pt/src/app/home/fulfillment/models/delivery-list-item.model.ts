export class DeliveryListItem {
  public id: string;
  public assignedUser: string;
  public updatedBy: string;
  public updateDate: Date;
  public inventoryOwnerRef: any;
  public number: string;
  public pickDetailId: string;
  public pickListName: string;
  public itemDescription: string;
  public itemId: string;
  public itemLocationId: string;
  public locationName: string;
  public inPickQty: number;
  public quantityPicked: number;
  public sellerId: string;
  public status: string;
  public unitOfFulfillment: string;
  public unitOfFulfillmentQty: number;
  public inventoryOwnerId: string;
  public fulfillmentPrice: number;
  public extendedPrice: number;
  public backOrderQuantity: number;
  public controlledInventoryItemCode: string;
  public hazmatCode: string;
  public quantityRequested: number;
  public quantityReversed: number;


  constructor(obj?: DeliveryListItem) {
    this.id = obj && obj.id || '';
    this.assignedUser = obj && obj.assignedUser || '';
    this.updatedBy = obj && obj.updatedBy || '';
    this.updateDate = obj && obj.updateDate || null;
    this.inventoryOwnerRef = obj && obj.inventoryOwnerRef || null;
    this.number = obj && obj.number || '';
    this.pickDetailId = obj && obj.pickDetailId || '';
    this.pickListName = obj && obj.pickListName || '';
    this.itemDescription = obj && obj.itemDescription || '';
    this.itemId = obj && obj.itemId || '';
    this.itemLocationId = obj && obj.itemLocationId || '';
    this.locationName = obj && obj.locationName || '';
    this.inPickQty = obj && obj.inPickQty || null;
    this.quantityPicked = obj && obj.quantityPicked || null;
    this.sellerId = obj && obj.sellerId || '';
    this.status = obj && obj.status || '';
    this.unitOfFulfillment = obj && obj.unitOfFulfillment || '';
    this.inventoryOwnerId = obj && obj.inventoryOwnerId || '';
    this.fulfillmentPrice = obj && obj.fulfillmentPrice || 0;
    this.unitOfFulfillmentQty = obj && obj.unitOfFulfillmentQty || 0;
    this.extendedPrice = obj && obj.extendedPrice || 0;
    this.backOrderQuantity = obj && obj.backOrderQuantity || 0;
    this.controlledInventoryItemCode = obj && obj.controlledInventoryItemCode || '';
    this.hazmatCode = obj && obj.hazmatCode || '';
    this.quantityRequested = obj && obj.quantityRequested || 0;
    this.quantityReversed = obj && obj.quantityReversed || 0;

  }
}
