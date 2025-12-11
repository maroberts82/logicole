export class InvDemand {
  public demandDate: Date;
  public demandQty: number;
  public demandDateStr: string;

  constructor(obj?: any);
  constructor(obj: InvDemand) {
    this.demandDate = obj && obj.demandDate || new Date();
    this.demandQty = obj && obj.demandQty || 0;
    this.demandDateStr = obj && obj.demandDateStr || '';
  }
}
