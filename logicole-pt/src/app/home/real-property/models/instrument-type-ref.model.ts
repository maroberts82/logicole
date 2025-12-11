export class InstrumentTypeRef {
  public id: string;
  public code: string;
  public name: string;

  constructor(obj?: InstrumentTypeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.name = obj && obj.name || null;
  }
}
