export class InvLossType {
  public id: string;
  public code: string;
  public description: string;
  public reasonCode: string;
  public isReversable: boolean;
  public qtyChangeInd: boolean;

  constructor(obj?: any);
  constructor(obj: InvLossType) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
    this.reasonCode = obj && obj.reasonCode || null;
    this.isReversable = obj && obj.isReversable || false;
    this.qtyChangeInd = obj && obj.qtyChangeInd || false;
  }
}
