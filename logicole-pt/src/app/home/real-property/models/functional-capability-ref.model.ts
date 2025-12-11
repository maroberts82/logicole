export class FunctionalCapabilityRef {
  public id: string;
  public code: string;
  public definition: string;
  public hashValue: number;

  constructor(obj?: FunctionalCapabilityRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.definition = obj && obj.definition || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
