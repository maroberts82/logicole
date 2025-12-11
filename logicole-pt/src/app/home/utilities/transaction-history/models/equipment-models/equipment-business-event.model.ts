export class EquipmentBusinessEvent {
  // TODO: Get the actual fields... these are only placeholders
  public id: string;
  public description: string;
  public amount: number;
  public quantity: number;
  public total: number;

  constructor(obj?: EquipmentBusinessEvent) {
    this.description = obj && obj.description || '';
    this.amount = obj && obj.amount;
    this.quantity = obj && obj.quantity;
    this.total = obj && obj.total;

  }
}
