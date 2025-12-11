export class InvDefaultSupplierRef {
  public id: string;
  public name: string;
  public hashValue: number;
  public isExternal: boolean;
  public type: string;

  constructor(obj?: any);
  constructor(obj: InvDefaultSupplierRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
    this.isExternal = obj && obj.isExternal || false;
    this.type = obj && obj.type || null;
  }
}
