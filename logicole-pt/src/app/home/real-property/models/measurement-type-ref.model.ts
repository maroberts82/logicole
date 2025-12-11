export class MeasurementTypeRef {
  public id: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: MeasurementTypeRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
