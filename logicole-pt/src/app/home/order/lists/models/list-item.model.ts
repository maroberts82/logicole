
export class ListItem {
  public id: string;
  public addedBy: string;
  public addedDate: Date;
  public inventoryRecordRef: any;
  public customerItemSourcing: any;
  public requestedQuantity: number;
  public CartRef: any;

  constructor(obj?: ListItem) {
    this.id = obj && obj.id;
    this.addedBy = obj && obj.addedBy;
    this.addedDate = obj && obj.addedDate;
    this.inventoryRecordRef = obj && obj.inventoryRecordRef;
    this.customerItemSourcing = obj && obj.customerItemSourcing;
    this.requestedQuantity = obj && obj.requestedQuantity;
    this.CartRef = obj && obj.CartRef;
  }
}

