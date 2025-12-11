export class RequirementEstimate {
  public itemCost: number;
  public itemDescription: string;
  public itemQuantity: number;
  public itemTotal: number;
  public itemUom: string;

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;

  constructor(obj?: RequirementEstimate) {
    this.itemCost = obj && obj.itemCost || null;
    this.itemDescription = obj && obj.itemDescription || '';
    this.itemQuantity = obj && obj.itemQuantity || null;
    this.itemTotal = obj && obj.itemTotal || null;
    this.itemUom = obj && obj.itemUom || '';

    // PT only
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.isNewRecord = obj && obj.isNewRecord || false;
  }
}
