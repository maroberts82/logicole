export class AttributeTypeRef {
  public id: string;
  public type: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: AttributeTypeRef) {
    this.id = obj && obj.id || null;
    this.type = obj && obj.type || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
