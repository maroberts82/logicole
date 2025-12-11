export class PermitTypeRef {
  public id: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: PermitTypeRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
