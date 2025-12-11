export class UnspscRef {

  public id: string;
  public commodityId: string;
  public commodityTitle: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.commodityId = obj && obj.commodityId || '';
    this.commodityTitle = obj && obj.commodityTitle || '';
  }
}
