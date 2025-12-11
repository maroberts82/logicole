export class CommodityClass {
  public id: string;
  public name: string;
  public type: string;
  public milServiceId: string;

  constructor(obj?: any);
  constructor(obj: CommodityClass){
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.type = obj && obj.type || '';
    this.milServiceId = obj && obj.milServiceId || '';
  }
}
