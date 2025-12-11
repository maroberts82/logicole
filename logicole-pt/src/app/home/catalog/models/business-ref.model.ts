export class BusinessRef {
  public id: string = '';
  public businessName: string;
  public prefix: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.businessName = obj && obj.businessName || '';
    this.prefix = obj && obj.prefix || '';
  }
}

