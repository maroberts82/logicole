export class CommodityCodeRef {
  public id: string;
  public code: string;
  public type: string;
  public name: string;
  public commodityType: string;
  public commodityClassName: string;
  public usageType: string[];

  constructor(obj?: any);
  constructor(obj: CommodityCodeRef){
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
    this.type = obj && obj.type || '';
    this.commodityType = obj && obj.commodityType || '';
    this.commodityClassName = obj && obj.commodityClassName || '';
    this.usageType = obj && obj.usageType || [];
  }
}
