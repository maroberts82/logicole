export class InstrumentType {
  public id: string;
  public code: string;
  public title: string;
  public description: string;

  constructor(obj?: InstrumentType) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.title = obj && obj.title || null;
    this.description = obj && obj.description || null;
  }
}
