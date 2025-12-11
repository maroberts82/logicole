export class ZoneTypeRef {
  public id: string;
  public name: string;
  public description: string;
  public hashValue: number;

  constructor(obj?: ZoneTypeRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
