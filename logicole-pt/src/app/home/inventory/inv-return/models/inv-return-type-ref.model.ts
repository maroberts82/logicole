export class InvReturnTypeRef {
  public id: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: InvReturnTypeRef) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
