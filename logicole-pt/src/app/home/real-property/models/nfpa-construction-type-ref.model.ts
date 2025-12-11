export class NfpaConstructionTypeRef {
  public id: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: NfpaConstructionTypeRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
